package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.*;
import ecommerce.ecommerceapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Cart getOrCreateCart(String username) {
        return cartRepository.findByUsername(username)
                .orElseGet(() -> cartRepository.save(new Cart(username)));
    }

    @Transactional
    public Cart addItem(String username, Long productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        Cart cart = getOrCreateCart(username);
        // Merge if the product is already in the cart, otherwise add a new line.
        cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .ifPresentOrElse(
                        i -> i.setQuantity(i.getQuantity() + quantity),
                        () -> cart.getItems().add(new CartItem(cart, product, quantity)));
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItem(String username, Long productId) {
        Cart cart = getOrCreateCart(username);
        cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));
        return cartRepository.save(cart);
    }
}
