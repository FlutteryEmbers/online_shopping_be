package com.example.shoppingapplicationbeckend.dto;

import com.example.shoppingapplicationbeckend.model.Product;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatsInfo {
    @JsonView(Views.Public.class)
    private Product product;

    @JsonView(Views.Public.class)
    private String info;
}

