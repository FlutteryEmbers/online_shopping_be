package com.example.shoppingapplicationbeckend.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import lombok.*;

@Getter@Setter
@NoArgsConstructor@AllArgsConstructor
public class ProductRequest {
    @NotBlank(message = "Product name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Retail price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Retail price must be greater than 0")
    private Double retailPrice;
    
    @NotNull(message = "Wholesale price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Wholesale price must be greater than 0")
    private Double wholesalePrice;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;
}