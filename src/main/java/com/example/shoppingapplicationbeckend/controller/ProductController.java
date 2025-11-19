package com.example.shoppingapplicationbeckend.controller;

import com.example.shoppingapplicationbeckend.model.Product;
import com.example.shoppingapplicationbeckend.service.ProductService;
import com.example.shoppingapplicationbeckend.util.JsonViewSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import com.example.shoppingapplicationbeckend.dto.*;
import com.example.shoppingapplicationbeckend.security.SecurityUtil;

@RestController
@CrossOrigin
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final JsonViewSupport jsonViewSupport;

    @Autowired
    public ProductController(ProductService productService, JsonViewSupport jsonViewSupport) {
        this.productService = productService;
        this.jsonViewSupport = jsonViewSupport;
    }

    // Create New Product
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        try {
            Product createdProduct = productService.createProduct(
                productRequest.getName(), 
                productRequest.getDescription(), 
                productRequest.getRetailPrice(), 
                productRequest.getWholesalePrice(), 
                productRequest.getQuantity()
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Product created successfully", createdProduct));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // Get Product by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            if (product.isPresent()) {
                return jsonViewSupport.respondOk(ApiResponse.success(product.get()));
            } else {
                return jsonViewSupport.respond(HttpStatus.NOT_FOUND, ApiResponse.error("Product not found"));
            }
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error(e.getMessage()));
        }
    }

    // Get All Products (Feature requirement: filter out-of-stock for users, show all for admins)
    @GetMapping("/all")
    public ResponseEntity<?> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            return jsonViewSupport.respondOk(ApiResponse.success(products));
        } catch (Exception e) {
            e.printStackTrace();
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }

    // Update Product (Admin only)
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(@PathVariable Long id, @RequestBody ProductRequest productRequest) {
        try {
            String name = productRequest.getName();
            String description = productRequest.getDescription();
            Double retailPrice = productRequest.getRetailPrice();
            Double wholesalePrice = productRequest.getWholesalePrice();
            Integer quantity = productRequest.getQuantity();
            
            Product updatedProduct = productService.updateProduct(id, name, description, retailPrice, wholesalePrice, quantity);
            return ResponseEntity.ok(ApiResponse.success(updatedProduct));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("error", e.getMessage()));
        }
    }



    // User Statistics - Most Frequently Purchased Products
    @GetMapping("/frequent/{limit}")
    public ResponseEntity<?> getMostFrequentlyPurchasedProducts(@PathVariable int limit) {
        try {
            Long currentUserId = SecurityUtil.getCurrentUserId();
            if (currentUserId == null) {
                return jsonViewSupport.respond(HttpStatus.UNAUTHORIZED, ApiResponse.error("User not authenticated"));
            }

            List<ProductStatsInfo> frequentProducts = productService.getFrequentProductsForUser(currentUserId, limit);
            if (frequentProducts.isEmpty()) {
                return jsonViewSupport.respondOk(ApiResponse.success("No frequent products available yet", frequentProducts));
            }

            return jsonViewSupport.respondOk(ApiResponse.success(
                "Frequent products retrieved successfully",
                frequentProducts
            ));
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }

    // User Statistics - Most Recently Purchased Products
    @GetMapping("/recent/{limit}")
    public ResponseEntity<?> getMostRecentlyPurchasedProducts(@PathVariable int limit) {
        try {
            List<ProductStatsInfo> products = productService.getMostRecentlyPurchasedProductsForUser(limit);
            return jsonViewSupport.respondOk(ApiResponse.success(products));
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }

    // Admin Statistics - Most Profitable Products
    @GetMapping("/profit/{limit}")
    public ResponseEntity<?> getMostProfitableProducts(@PathVariable int limit) {
        try {
            List<ProductStatsInfo> result = productService.getMostProfitableProductsAdminWithProfit(limit);
            return jsonViewSupport.respondOk(ApiResponse.success("Most profitable products with total profit", result));
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }

    // Admin Statistics - Most Popular Products (Top Selling)
    @GetMapping("/popular/{limit}")
    public ResponseEntity<?> getMostPopularProducts(@PathVariable int limit) {
        try {
            List<ProductStatsInfo> products = productService.getMostPopularProductsAdmin(limit);
            return jsonViewSupport.respondOk(ApiResponse.success(products));
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }

    @GetMapping("/sale_total")
    public ResponseEntity<?> getProductsBySaleTotal() {
        try {
            ProductStatsInfo productsInfo = productService.getProductsBySaleTotal();
            return jsonViewSupport.respondOk(ApiResponse.success(productsInfo));
        } catch (Exception e) {
            return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiResponse.error("error", e.getMessage()));
        }
    }
}
