package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.Product;
import ecommerce.ecommerceapp.dto.ProductDto;
import ecommerce.ecommerceapp.repository.ProductRepository;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Cached in Redis under "products::all". Invalidated whenever a product changes.
    @Cacheable(value = "products", key = "'all'")
    @Transactional(readOnly = true)
    public List<ProductDto> listAll() {
        return productRepository.findAll().stream().map(ProductDto::from).toList();
    }

    @Cacheable(value = "product", key = "#id")
    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        return ProductDto.from(p);
    }

    // Evict both caches on write so the next read repopulates from the DB.
    @Caching(evict = {
            @CacheEvict(value = "products", key = "'all'"),
            @CacheEvict(value = "product", key = "#result.id()")
    })
    @Transactional
    public ProductDto create(String name, java.math.BigDecimal price) {
        Product saved = productRepository.save(new Product(name, price));
        return ProductDto.from(saved);
    }
}
