package ecommerce.ecommerceapp.controller;

import ecommerce.ecommerceapp.dto.ProductDto;
import ecommerce.ecommerceapp.service.ProductService;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public record CreateProductRequest(@NotBlank String name, @NotNull @Positive BigDecimal price) { }

    @GetMapping
    public List<ProductDto> list() {
        return productService.listAll();
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable Long id) {
        return productService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(@RequestBody CreateProductRequest req) {
        return ResponseEntity.status(201).body(productService.create(req.name(), req.price()));
    }
}
