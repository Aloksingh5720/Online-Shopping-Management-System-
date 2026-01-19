// Product.java (Updated)
package com.Ecomerce.demo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private double price;
    private int stock;
    private String category; // Keep for backward compatibility

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category categoryEntity; // New field for Category entity

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ProductImage> images;

    // Add active flag
    private boolean active = true;
}