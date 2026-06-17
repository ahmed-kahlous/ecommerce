package ecommerce.ecommerceapp.repository;

import ecommerce.ecommerceapp.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCreatedAtBetween(Instant start, Instant end);
}
