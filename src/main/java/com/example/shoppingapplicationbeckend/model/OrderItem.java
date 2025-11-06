package com.example.shoppingapplicationbeckend.model;
import java.util.*;
import javax.persistence.*;
import java.time.Instant;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.*;

@Entity @Table(name = "order_item")
@Getter@Setter@AllArgsConstructor@NoArgsConstructor
@ToString(exclude = {"order", "product"})
@Builder
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    @JsonView(Views.Public.class)
    private Long itemId;

    @Column(name = "quantity", nullable = false)
    @JsonView(Views.Public.class)
    private Integer quantity;

    @Column(name = "purchased_price")
    @JsonView(Views.Public.class)
    private Double purchasedPrice;

    @Column(name = "wholesale_price", nullable = false)
    @JsonView(Views.Admin.class)
    private Double wholesalePrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore  // Prevent circular reference - don't serialize parent order
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}
