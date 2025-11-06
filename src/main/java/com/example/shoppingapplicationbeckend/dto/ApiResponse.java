package com.example.shoppingapplicationbeckend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic API response wrapper for consistent API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    @JsonView(Views.Public.class)
    private boolean success;

    @JsonView(Views.Public.class)
    private String message;

    @JsonView(Views.Public.class)
    private T data;

    @JsonView(Views.Public.class)
    private String error;
    
    // Static factory methods for common responses
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = true;
        response.data = data;
        return response;
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = true;
        response.message = message;
        response.data = data;
        return response;
    }
    
    public static <T> ApiResponse<T> success(String message) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = true;
        response.message = message;
        return response;
    }
    
    public static <T> ApiResponse<T> error(String error) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = false;
        response.error = error;
        return response;
    }
    
    public static <T> ApiResponse<T> error(String message, String error) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = false;
        response.message = message;
        response.error = error;
        return response;
    }
}
