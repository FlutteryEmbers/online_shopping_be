package com.example.shoppingapplicationbeckend.controller;

import com.example.shoppingapplicationbeckend.model.Product;
import com.example.shoppingapplicationbeckend.model.User;
import com.example.shoppingapplicationbeckend.service.WatchlistService;
import com.example.shoppingapplicationbeckend.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;


@RestController
@RequestMapping("/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {

    private final WatchlistService watchlistService;

    @Autowired
    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    // Get User's Watchlist
    @GetMapping("/products/all")
    public ResponseEntity<?> getAllWatchlistProducts() {
        try {
            Set<Product> watchlist = watchlistService.getUserWatchlist(); // Changed to filter in-stock only
            return ResponseEntity.ok(ApiResponse.success(watchlist));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Add Product to Watchlist
    @PostMapping("/product/{productId}")
    public ResponseEntity<?> addToWatchlist(@PathVariable Long productId) {
        try {
            Set<Product> updatedWatchlist = watchlistService.addToWatchlist(productId);
            return ResponseEntity.ok(ApiResponse.success("Product added to watchlist", updatedWatchlist));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }

    // Remove Product from Watchlist
    @DeleteMapping("/product/{productId}")
    public ResponseEntity<?> removeFromWatchlist(@PathVariable Long productId) {
        try {
            Set<Product> updatedWatchlist = watchlistService.removeFromWatchlist(productId);
            return ResponseEntity.ok(ApiResponse.success("Product removed from watchlist", updatedWatchlist));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }
}
