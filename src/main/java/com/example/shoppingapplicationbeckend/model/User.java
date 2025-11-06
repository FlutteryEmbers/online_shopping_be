package com.example.shoppingapplicationbeckend.model;
import java.util.*;
import javax.persistence.*;
import java.time.Instant;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.*;

@Entity @Table(name = "user")
@Getter@Setter@AllArgsConstructor@NoArgsConstructor
@ToString(exclude = {"password", "orders", "watchlist"})
@Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    @JsonView(Views.Public.class)
    private Long userId;

    @JsonView(Views.Public.class)
    private String email;
    
    @JsonIgnore  // Never expose password in JSON
    private String password;
    
    @JsonView(Views.Admin.class)
    private Integer role;          // 0=USER, 1=ADMIN (kept for backward compatibility)
    
    @JsonView(Views.Public.class)
    private String username;

    @Column(name = "created_at")
    @JsonView(Views.Public.class)
    private Instant createdAt;
    
    @Column(name = "updated_at")
    @JsonView(Views.Public.class)
    private Instant updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = false)
    @JsonIgnore  // Don't include orders when serializing user (prevents circular reference)
    private List<Order> orders = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "watchlist",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    @JsonIgnore  // Don't include watchlist when serializing user
    private Set<Product> watchlist = new HashSet<>();
}