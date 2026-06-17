package ecommerce.ecommerceapp.dto;

import ecommerce.ecommerceapp.domain.Product;
import java.io.Serializable;
import java.math.BigDecimal;

public record ProductDto(Long id, String name, BigDecimal price, int availableStock)
        implements Serializable {

    public static ProductDto from(Product p) {
        int stock = p.getInventory() != null ? p.getInventory().getQuantity() : 0;
        return new ProductDto(p.getId(), p.getName(), p.getPrice(), stock);
    }
}
