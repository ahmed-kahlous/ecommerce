package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.Order;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.context.ApplicationEventPublisher;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ApplicationEventPublisher publisher;
    private final InvoiceService invoiceService;

    public NotificationService(ApplicationEventPublisher publisher,
                               InvoiceService invoiceService) {
        this.publisher = publisher;
        this.invoiceService = invoiceService;
    }

    /** Event emitted when an order is placed (called from CheckoutService). */
    public record OrderPlacedEvent(Order order) { }

    /**
     * Called inside the checkout transaction. We only PUBLISH an event here; we do not
     * do the work yet. The listener below is bound to AFTER_COMMIT, guaranteeing emails
     * /SMS/invoices fire only once the order is durably committed. If checkout rolls
     * back, the event is discarded and no customer is notified about a phantom order.
     */
    public void onOrderPlaced(Order order) {
        publisher.publishEvent(new OrderPlacedEvent(order));
    }

    // AFTER_COMMIT + @Async: runs on the async pool, off the request thread, post-commit.
    @Async("asyncExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        Order order = event.order();
        invoiceService.generateInvoice(order);
        sendEmail(order);
        sendSms(order);
    }

    private void sendEmail(Order order) {
        log.info("[email] Order confirmation sent for order {} to user {} on thread {}",
                order.getId(), order.getUsername(), Thread.currentThread().getName());
    }

    private void sendSms(Order order) {
        log.info("[sms] Dispatch SMS for order {} to user {} on thread {}",
                order.getId(), order.getUsername(), Thread.currentThread().getName());
    }
}
