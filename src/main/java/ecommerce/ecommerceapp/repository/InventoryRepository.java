package ecommerce.ecommerceapp.repository;

import ecommerce.ecommerceapp.domain.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    // PESSIMISTIC LOCKING:
    // PESSIMISTIC_WRITE issues "SELECT ... FOR UPDATE", so the row is locked at the
    // DB level the moment it's read. Other transactions block until this one commits.
    // We use this on the hot checkout/deduction path where contention on a popular
    // product is high: serializing access here prevents repeated optimistic-retry
    // storms and guarantees no oversell, at the cost of throughput on that one row.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);
}
