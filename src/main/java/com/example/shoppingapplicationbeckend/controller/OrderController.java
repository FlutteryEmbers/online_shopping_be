package com.example.shoppingapplicationbeckend.controller;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.example.shoppingapplicationbeckend.model.Order;
import com.example.shoppingapplicationbeckend.model.OrderItem;
import com.example.shoppingapplicationbeckend.service.OrderService;
import com.example.shoppingapplicationbeckend.exception.NotEnoughInventoryException;
import com.example.shoppingapplicationbeckend.dto.*;
import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create New Order with Items
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderCreateRequest orderRequest) {
        try {
            Order createdOrder = orderService.createOrderForCurrentUser(orderRequest.getOrder());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (NotEnoughInventoryException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Get Order by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            Optional<Order> order = orderService.getOrderById(id);
            if (order.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(order.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("error", "Order not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Get All Orders (matches Postman collection /orders/all)
    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = orderService.getOrdersForCurrentUserContext();
            return ResponseEntity.ok(ApiResponse.success(orders));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Cancel Order (User and Admin)
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        try {
            Order canceledOrder = orderService.cancelOrder(id);
            return ResponseEntity.ok(ApiResponse.success("Order canceled successfully", canceledOrder));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Complete Order (Admin)
    @PatchMapping("/{id}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable Long id) {
        try {
            Order completedOrder = orderService.completeOrder(id);
            return ResponseEntity.ok(ApiResponse.success("Order completed successfully", completedOrder));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }
}
