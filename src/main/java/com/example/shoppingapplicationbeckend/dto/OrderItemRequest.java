package com.example.shoppingapplicationbeckend.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import lombok.*;

@Getter@Setter
@NoArgsConstructor@AllArgsConstructor
public class OrderItemRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
}