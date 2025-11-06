package com.example.shoppingapplicationbeckend.model;
import java.util.*;
import javax.persistence.*;
import java.time.Instant;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.*;

@Entity @Table(name = "`order`")
@Getter@Setter@AllArgsConstructor@NoArgsConstructor
@ToString(exclude = {"user", "items"})
@Builder
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    @JsonView(Views.Public.class)
    private Long orderId;

    @Column(name = "date_placed")
    @JsonView(Views.Public.class)
    private Instant datePlaced;

    @Column(name = "order_status", nullable = false)
    @JsonView(Views.Public.class)
    private String orderStatus; // PROCESSING, COMPLETED, CANCELED

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonView(Views.Public.class)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonView(Views.Public.class)
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "updated_at")
    @JsonView(Views.Public.class)
    private Instant updatedAt;
}
