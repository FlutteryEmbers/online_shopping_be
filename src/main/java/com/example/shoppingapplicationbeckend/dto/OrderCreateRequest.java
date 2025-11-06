package com.example.shoppingapplicationbeckend.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;
import javax.validation.Valid;
import java.util.List;
import lombok.*;

@Getter@Setter
@NoArgsConstructor@AllArgsConstructor
public class OrderCreateRequest {
    @NotNull(message = "Order items are required")
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderItemRequest> order;

    private Long userId;
}