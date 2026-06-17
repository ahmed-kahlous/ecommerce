package ecommerce.ecommerceapp.controller;

import ecommerce.ecommerceapp.domain.Cart;
import ecommerce.ecommerceapp.dto.ProductDto;
import ecommerce.ecommerceapp.service.CartService;
import jakarta.validation.constraints.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    public record AddItemRequest(@NotNull Long productId, @Positive int quantity) { }

    public record CartLine(Long productId, String name, int quantity) { }

    @GetMapping
    public List<CartLine> view(@AuthenticationPrincipal UserDetails user) {
        Cart cart = cartService.getOrCreateCart(user.getUsername());
        return cart.getItems().stream()
                .map(i -> new CartLine(i.getProduct().getId(),
                        i.getProduct().getName(), i.getQuantity()))
                .toList();
    }

    @PostMapping("/items")
    public List<CartLine> add(@AuthenticationPrincipal UserDetails user,
                              @RequestBody AddItemRequest req) {
        cartService.addItem(user.getUsername(), req.productId(), req.quantity());
        return view(user);
    }

    @DeleteMapping("/items/{productId}")
    public List<CartLine> remove(@AuthenticationPrincipal UserDetails user,
                                 @PathVariable Long productId) {
        cartService.removeItem(user.getUsername(), productId);
        return view(user);
    }
}
