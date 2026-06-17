package ecommerce.ecommerceapp.controller;

import ecommerce.ecommerceapp.domain.Order;
import ecommerce.ecommerceapp.service.CheckoutService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    public record OrderResponse(Long orderId, BigDecimal total, Instant createdAt,
                                List<Line> lines) {
        public record Line(Long productId, int quantity, BigDecimal unitPrice) { }
    }

    @PostMapping
    public OrderResponse checkout(@AuthenticationPrincipal UserDetails user) {
        Order o = checkoutService.checkout(user.getUsername());
        List<OrderResponse.Line> lines = o.getItems().stream()
                .map(i -> new OrderResponse.Line(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(o.getId(), o.getTotal(), o.getCreatedAt(), lines);
    }
}
