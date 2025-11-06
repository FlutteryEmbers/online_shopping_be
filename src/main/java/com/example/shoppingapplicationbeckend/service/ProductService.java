package com.example.shoppingapplicationbeckend.service;

import com.example.shoppingapplicationbeckend.dao.OrderItemDao;
import com.example.shoppingapplicationbeckend.dao.ProductDao;
import com.example.shoppingapplicationbeckend.model.Order;
import com.example.shoppingapplicationbeckend.model.OrderItem;
import com.example.shoppingapplicationbeckend.model.Product;
import com.example.shoppingapplicationbeckend.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    private final ProductDao productDao;
    private final OrderItemDao orderItemDao;

    @Autowired
    public ProductService(ProductDao productDao, OrderItemDao orderItemDao) {
        this.productDao = productDao;
        this.orderItemDao = orderItemDao;
    }

    // Create new product
    public Product createProduct(String name, String description, Double retailPrice, 
                               Double wholesalePrice, Integer quantity) {
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Product name is required");
        }
        if (retailPrice == null || retailPrice <= 0) {
            throw new RuntimeException("Valid retail price is required");
        }
        if (wholesalePrice == null || wholesalePrice <= 0) {
            throw new RuntimeException("Valid wholesale price is required");
        }
        if (quantity == null || quantity < 0) {
            throw new RuntimeException("Valid quantity is required");
        }
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setRetailPrice(retailPrice);
        product.setWholesalePrice(wholesalePrice);
        product.setQuantity(quantity);
        Instant now = Instant.now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);

        return productDao.save(product);
    }

    // Get product by ID
    public Optional<Product> getProductById(Long productId) {
        boolean isAdmin = SecurityUtil.isAdmin();
        Optional<Product> productOpt= productDao.findById(productId);
        if (!productOpt.isPresent()) throw new RuntimeException("Order not found with id:" + productId);
        Product product = productOpt.get();
        if (!isAdmin && product.getQuantity() == 0) throw new RuntimeException("Limited Access with id" + productId);
        return productOpt;
    }

    // Update product
    public Product updateProduct(Long productId, String name, String description, 
                               Double retailPrice, Double wholesalePrice, Integer quantity) {
        Optional<Product> productOpt = productDao.findById(productId);
        if (!productOpt.isPresent()) {
            throw new RuntimeException("Product not found with id: " + productId);
        }

        Product product = productOpt.get();

        if (name != null) {
            if (name.trim().isEmpty()) {
                throw new RuntimeException("Product name cannot be empty");
            }
            product.setName(name.trim());
        }

        if (description != null) {
            product.setDescription(description);
        }

        if (retailPrice != null) {
            if (retailPrice <= 0) {
                throw new RuntimeException("Retail price must be positive");
            }
            product.setRetailPrice(retailPrice);
        }

        if (wholesalePrice != null) {
            if (wholesalePrice <= 0) {
                throw new RuntimeException("Wholesale price must be positive");
            }
            product.setWholesalePrice(wholesalePrice);
        }

        if (quantity != null) {
            if (quantity < 0) {
                throw new RuntimeException("Quantity cannot be negative");
            }
            product.setQuantity(quantity);
        }

        if (product.getRetailPrice() < product.getWholesalePrice()) {
            throw new RuntimeException("Retail price should be greater than or equal to wholesale price");
        }

        product.setUpdatedAt(Instant.now());
        return productDao.update(product);
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        boolean isAdmin = SecurityUtil.isAdmin();
        return isAdmin?productDao.findAll(): productDao.findByQuantityGreaterThan(0);
    }

    @Transactional(readOnly = true)
    public List<Product> getFrequentProductsForUser(Long userId, int limit) {
        if (userId == null || limit <= 0) {
            return Collections.emptyList();
        }

        List<OrderItem> orderItems = orderItemDao.findCompletedItemsByUserId(userId);
        if (orderItems.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Long> quantityByProductId = new HashMap<>();
        Map<Long, Product> productById = new HashMap<>();
        for (OrderItem item : orderItems) {
            if (item == null) {
                continue;
            }
            Product product = item.getProduct();
            if (product == null) {
                continue;
            }
            Long productId = product.getProductId();
            if (productId == null) {
                continue;
            }
            Integer itemQuantity = item.getQuantity();
            if (itemQuantity == null || itemQuantity <= 0) {
                continue;
            }
            quantityByProductId.merge(productId, itemQuantity.longValue(), Long::sum);
            productById.putIfAbsent(productId, product);
        }

        if (quantityByProductId.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<Long, Long>> entries = new ArrayList<>(quantityByProductId.entrySet());
        entries.sort((left, right) -> {
            int compareQuantity = Long.compare(right.getValue(), left.getValue());
            if (compareQuantity != 0) {
                return compareQuantity;
            }
            return Long.compare(left.getKey(), right.getKey());
        });

        List<Product> frequentProducts = new ArrayList<>(Math.min(limit, entries.size()));
        for (Map.Entry<Long, Long> entry : entries) {
            if (frequentProducts.size() >= limit) {
                break;
            }
            Product product = productById.get(entry.getKey());
            if (product != null) {
                frequentProducts.add(product);
            }
        }

        return frequentProducts;
    }

    public List<Product> getMostRecentlyPurchasedProductsForUser(int limit){
        if (limit <= 0) {
            return Collections.emptyList();
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            return Collections.emptyList();
        }

        List<OrderItem> orderItems = orderItemDao.findCompletedItemsByUserId(currentUserId);
        if (orderItems.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Instant> latestPurchaseByProductId = new HashMap<>();
        Map<Long, Product> productById = new HashMap<>();
        for (OrderItem item : orderItems) {
            if (item == null) {
                continue;
            }

            Product product = item.getProduct();
            if (product == null) {
                continue;
            }

            Long productId = product.getProductId();
            if (productId == null) {
                continue;
            }

            Order order = item.getOrder();
            Instant orderDate = null;
            if (order != null) {
                Instant datePlaced = order.getDatePlaced();
                Instant updatedAt = order.getUpdatedAt();
                if (datePlaced != null) {
                    orderDate = datePlaced;
                }
                if (updatedAt != null && (orderDate == null || updatedAt.isAfter(orderDate))) {
                    orderDate = updatedAt;
                }
            }

            if (orderDate == null) {
                continue;
            }

            Instant currentLatest = latestPurchaseByProductId.get(productId);
            if (currentLatest == null || orderDate.isAfter(currentLatest)) {
                latestPurchaseByProductId.put(productId, orderDate);
                productById.put(productId, product);
            } else {
                productById.putIfAbsent(productId, product);
            }
        }

        if (latestPurchaseByProductId.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<Long, Instant>> entries = new ArrayList<>(latestPurchaseByProductId.entrySet());
        entries.sort((left, right) -> {
            int compare = right.getValue().compareTo(left.getValue());
            if (compare != 0) {
                return compare;
            }
            return Long.compare(left.getKey(), right.getKey());
        });

        List<Product> recentProducts = new ArrayList<>(Math.min(limit, entries.size()));
        for (Map.Entry<Long, Instant> entry : entries) {
            if (recentProducts.size() >= limit) {
                break;
            }
            Product product = productById.get(entry.getKey());
            if (product != null) {
                recentProducts.add(product);
            }
        }

        return recentProducts;
    }

    public List<Product> getMostProfitableProductsAdmin(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }

        List<Product> products = productDao.findAll();
        if (products.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Double> profitByProductId = new HashMap<>();
        Map<Long, Product> productById = new HashMap<>();

        for (Product product : products) {
            if (product == null) {
                continue;
            }

            Long productId = product.getProductId();
            if (productId == null) {
                continue;
            }

            Double retailPrice = product.getRetailPrice();
            if (retailPrice == null) {
                continue;
            }

            List<OrderItem> orderItems = product.getOrderItems();
            if (orderItems == null || orderItems.isEmpty()) {
                continue;
            }

            for (OrderItem orderItem : orderItems) {
                if (orderItem == null) {
                    continue;
                }

                Order order = orderItem.getOrder();
                if (order == null) {
                    continue;
                }

                String status = order.getOrderStatus();
                if (status == null || !"COMPLETED".equalsIgnoreCase(status)) {
                    continue;
                }

                Integer quantity = orderItem.getQuantity();
                if (quantity == null || quantity <= 0) {
                    continue;
                }

                Double wholesalePrice = orderItem.getWholesalePrice();
                if (wholesalePrice == null) {
                    continue;
                }

                double profitContribution = (retailPrice - wholesalePrice) * quantity;
                profitByProductId.merge(productId, profitContribution, Double::sum);
                productById.putIfAbsent(productId, product);
            }
        }

        if (profitByProductId.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<Long, Double>> entries = new ArrayList<>(profitByProductId.entrySet());
        entries.sort((left, right) -> {
            int compare = Double.compare(right.getValue(), left.getValue());
            if (compare != 0) {
                return compare;
            }
            return Long.compare(left.getKey(), right.getKey());
        });

        List<Product> profitableProducts = new ArrayList<>(Math.min(limit, entries.size()));
        for (Map.Entry<Long, Double> entry : entries) {
            if (profitableProducts.size() >= limit) {
                break;
            }
            Product product = productById.get(entry.getKey());
            if (product != null) {
                profitableProducts.add(product);
            }
        }

        return profitableProducts;
    }

    public List<Product> getMostPopularProductsAdmin(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }

        List<Product> products = productDao.findAll();
        if (products.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Long> quantityByProductId = new HashMap<>();
        Map<Long, Product> productById = new HashMap<>();

        for (Product product : products) {
            if (product == null) {
                continue;
            }

            Long productId = product.getProductId();
            if (productId == null) {
                continue;
            }

            List<OrderItem> orderItems = product.getOrderItems();
            if (orderItems == null || orderItems.isEmpty()) {
                continue;
            }

            for (OrderItem orderItem : orderItems) {
                if (orderItem == null) {
                    continue;
                }

                Order order = orderItem.getOrder();
                if (order == null) {
                    continue;
                }

                String status = order.getOrderStatus();
                if (status == null || !"COMPLETED".equalsIgnoreCase(status)) {
                    continue;
                }

                Integer quantity = orderItem.getQuantity();
                if (quantity == null || quantity <= 0) {
                    continue;
                }

                quantityByProductId.merge(productId, quantity.longValue(), Long::sum);
                productById.putIfAbsent(productId, product);
            }
        }

        if (quantityByProductId.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<Long, Long>> entries = new ArrayList<>(quantityByProductId.entrySet());
        entries.sort((left, right) -> {
            int compareQuantity = Long.compare(right.getValue(), left.getValue());
            if (compareQuantity != 0) {
                return compareQuantity;
            }
            return Long.compare(left.getKey(), right.getKey());
        });

        List<Product> popularProducts = new ArrayList<>(Math.min(limit, entries.size()));
        for (Map.Entry<Long, Long> entry : entries) {
            if (popularProducts.size() >= limit) {
                break;
            }
            Product product = productById.get(entry.getKey());
            if (product != null) {
                popularProducts.add(product);
            }
        }

        return popularProducts;
    }
}

