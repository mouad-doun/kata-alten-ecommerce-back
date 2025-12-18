package fr.alten.producttrial.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "PRODUCTS")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="code", nullable = false, unique = true)
    private String code;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="description", length = 1000)
    private String description;

    @Column(name="image")
    private String image;

    @Column(name="category")
    private String category;

    @Column(name="price")
    private double price;

    @Column(name="quantity")
    private int quantity;

    @Column(name="internal_reference")
    private String internalReference;

    @Column(name="shell_id")
    private Long shellId;

    @Enumerated(EnumType.STRING)
    @Column(name="inventory_status")
    private InventoryStatus inventoryStatus;

    @Column(name="rating")
    private double rating;

    @Column(name="created_at")
    private Long createdAt;

    @Column(name="updated_at")
    private Long updatedAt;

    public enum InventoryStatus {
        INSTOCK, LOWSTOCK, OUTOFSTOCK
    }
}
