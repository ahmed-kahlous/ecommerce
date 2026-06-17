package ecommerce.ecommerceapp.repository;

import ecommerce.ecommerceapp.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> { }
