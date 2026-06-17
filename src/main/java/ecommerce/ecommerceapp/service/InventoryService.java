package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.Inventory;
import ecommerce.ecommerceapp.repository.InventoryRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public void deductPessimistic(Long productId, int qty) {
        Inventory inv = inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new IllegalArgumentException("No inventory for product " + productId));
        if (inv.getQuantity() < qty) {
            // Throwing here rolls back the surrounding @Transactional checkout.
            throw new InsufficientStockException(
                    "Insufficient stock for product " + productId
                            + " (have " + inv.getQuantity() + ", need " + qty + ")");
        }
        inv.setQuantity(inv.getQuantity() - qty);
        // No explicit save needed: managed entity flushes on commit.
    }

    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttempts = 5, backoff = @Backoff(delay = 50))
    @Transactional
    public void adjustOptimistic(Long productId, int delta) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("No inventory for product " + productId));
        int updated = inv.getQuantity() + delta;
        if (updated < 0) {
            throw new InsufficientStockException("Adjustment would make stock negative");
        }
        inv.setQuantity(updated);
        // On flush, Hibernate's "WHERE version = ?" guards against a lost update.
    }
}
