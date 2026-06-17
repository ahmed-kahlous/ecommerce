package ecommerce.ecommerceapp.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    // OPTIMISTIC LOCKING:
    // Hibernate increments @Version on every update and adds "WHERE version = ?"
    // to the UPDATE. If two transactions read the same stock concurrently, the
    // second commit fails with OptimisticLockException instead of silently
    // overwriting the first. We use this for the common low-contention read path
    // because it avoids holding DB locks and scales better under load.
    @Version
    @Column(nullable = false)
    private long version;

    public Inventory() { }

    public Inventory(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public long getVersion() { return version; }
}
