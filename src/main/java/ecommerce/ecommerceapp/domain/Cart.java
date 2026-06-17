package ecommerce.ecommerceapp.domain;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; // owner; one active cart per user

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<CartItem> items = new ArrayList<>();

    public Cart() { }

    public Cart(String username) { this.username = username; }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public List<CartItem> getItems() { return items; }
}
