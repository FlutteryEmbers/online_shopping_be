package com.example.shoppingapplicationbeckend.model;

import java.util.*;
import javax.persistence.*;
import java.time.Instant;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.*;

@Entity @Table(name = "product")
@Getter@Setter@AllArgsConstructor@NoArgsConstructor
@ToString@Builder
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    @JsonView(Views.Public.class)
    private Long productId;

    @JsonView(Views.Public.class)
    private String name;
    
    @JsonView(Views.Public.class)
    private String description;
    
    @JsonView(Views.Public.class)
    private Integer quantity;
    
    @Column(name = "retail_price")
    @JsonView(Views.Public.class)
    private Double retailPrice;
    
    @Column(name = "wholesale_price") 
    @JsonView(Views.Admin.class)
    private Double wholesalePrice;

    @Column(name = "created_at") private Instant createdAt;
    @Column(name = "updated_at") private Instant updatedAt;

    // Optional back-reference for convenience (no cascade remove!)
    @OneToMany(mappedBy = "product", fetch=FetchType.EAGER)
    @JsonIgnore  // Don't serialize in API responses
    private List<OrderItem> orderItems;

    // Inverse side of the Many-to-Many
    @ManyToMany(mappedBy = "watchlist", fetch=FetchType.EAGER)
    @JsonIgnore
    private Set<User> watchers = new HashSet<>();

    // getters/setters
}
