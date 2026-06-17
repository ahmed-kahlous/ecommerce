package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.*;
import ecommerce.ecommerceapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.Semaphore;

@Service
public class CheckoutService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final NotificationService notificationService; // batch 5 (async)
    private final Semaphore checkoutThrottle;               // batch 7 (capacity control)

    public CheckoutService(CartRepository cartRepository,
                           OrderRepository orderRepository,
                           InventoryService inventoryService,
                           NotificationService notificationService,
                           Semaphore checkoutThrottle) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        this.checkoutThrottle = checkoutThrottle;
    }

    /**
     * Public entry point. NOTE: intentionally NOT @Transactional.
     *
     * We acquire the throttle semaphore HERE, before any transaction/DB connection is
     * opened. This is the correct ordering: a request that has to wait for a checkout
     * slot waits at the semaphore WITHOUT holding a Hikari connection. Only once it has
     * a slot do we delegate to doCheckout(), which opens the transaction. This prevents
     * the anti-pattern of blocking while a scarce DB connection is pinned.
     *
     * The fair Semaphore (FIFO, size 15) caps concurrent checkouts below the Hikari
     * pool size (20) so checkout backpressures at the semaphore, not the pool, giving
     * clean and predictable behavior under the 100+ concurrent-user stress test.
     */
    public Order checkout(String username) {
        // acquireUninterruptibly keeps the request semantics simple. Swap to a timed
        // tryAcquire(...) if you prefer fast-fail (HTTP 503) under saturation instead
        // of queuing.
        checkoutThrottle.acquireUninterruptibly();
        try {
            return doCheckout(username);
        } finally {
            // Always release, even if the transaction rolled back, so a failed checkout
            // never permanently consumes a concurrency slot.
            checkoutThrottle.release();
        }
    }

    /**
     * ACID checkout. The whole method is ONE transaction: either every line's stock is
     * deducted and the order persists, or any failure (insufficient stock) rolls the
     * entire thing back, leaving inventory untouched. Deduction uses the pessimistic
     * path so concurrent checkouts of the same product can never oversell.
     *
     * Package-private + called via the Spring proxy from checkout(): because this is a
     * separate bean method invoked through the injected proxy boundary, @Transactional
     * is honored. (Self-invocation within the same bean would bypass the proxy and the
     * transaction — that's why the throttle wrapper and the transactional work are kept
     * as distinct method calls.)
     */
    @Transactional
    public Order doCheckout(String username) {
        Cart cart = cartRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No cart for user " + username));
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        Order order = new Order(username);
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            // Pessimistic lock + deduct; throws InsufficientStockException -> rolls back
            // everything done above in this transaction.
            inventoryService.deductPessimistic(item.getProduct().getId(), item.getQuantity());

            BigDecimal unit = item.getProduct().getPrice();
            order.getItems().add(new OrderItem(order, item.getProduct().getId(),
                    item.getQuantity(), unit));
            total = total.add(unit.multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        order.setTotal(total);
        Order saved = orderRepository.save(order);

        // Empty the cart within the same transaction so a committed order always
        // corresponds to a cleared cart.
        cart.getItems().clear();
        cartRepository.save(cart);

        // Publish the order-placed event. NotificationService binds the async invoice +
        // email/SMS work to AFTER_COMMIT, so it only fires once this transaction durably
        // commits and never blocks/rolls back the checkout.
        notificationService.onOrderPlaced(saved);

        return saved;
    }
}
