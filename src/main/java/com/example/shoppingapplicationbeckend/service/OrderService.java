package com.example.shoppingapplicationbeckend.service;

import com.example.shoppingapplicationbeckend.dao.OrderDao;
import com.example.shoppingapplicationbeckend.dao.OrderItemDao;
import com.example.shoppingapplicationbeckend.dao.ProductDao;
import com.example.shoppingapplicationbeckend.dao.UserDao;
import com.example.shoppingapplicationbeckend.model.Order;
import com.example.shoppingapplicationbeckend.model.OrderItem;
import com.example.shoppingapplicationbeckend.model.Product;
import com.example.shoppingapplicationbeckend.model.User;
import com.example.shoppingapplicationbeckend.exception.NotEnoughInventoryException;
import com.example.shoppingapplicationbeckend.dto.OrderItemRequest;
import com.example.shoppingapplicationbeckend.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import com.example.shoppingapplicationbeckend.exception.ApiException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserDao userDao;
    private final ProductDao productDao;

    @Autowired
    public OrderService(OrderDao orderDao, OrderItemDao orderItemDao, 
                       UserDao userDao, ProductDao productDao) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userDao = userDao;
        this.productDao = productDao;
    }

    // Create order
    public Order createOrderWithItems(Long userId, List<OrderItemRequest> items) {
        // Validate user exists
        Optional<User> userOpt = userDao.findById(userId);
        if (!userOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
        }

        // Validate all products exist and have sufficient stock BEFORE creating order
        for (OrderItemRequest item : items) {
            Optional<Product> productOpt = productDao.findById(item.getProductId());
            if (!productOpt.isPresent()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Product not found with id: " + item.getProductId());
            }

            Product product = productOpt.get();
            if (product.getQuantity() < item.getQuantity()) {
                throw new NotEnoughInventoryException(
                    item.getProductId(), 
                    item.getQuantity(), 
                    product.getQuantity()
                );
            }
        }

        User user = userOpt.get();
        Order order = new Order();
        order.setUser(user);
        order.setDatePlaced(Instant.now());
        order.setOrderStatus("PROCESSING");
        Order savedOrder = orderDao.save(order);

        // Add items
        for (OrderItemRequest item : items) {
            Product product = productDao.findById(item.getProductId()).get();
            
            // Create order item with price snapshots
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setWholesalePrice(product.getWholesalePrice());
            orderItem.setPurchasedPrice(product.getRetailPrice());
            // orderItem.setTotalPrice(item.getQuantity() * product.getRetailPrice());
            orderItemDao.save(orderItem);

            // Decrement product stock
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productDao.update(product);
        }

        return savedOrder;
    }

    public Order createOrderForCurrentUser(List<OrderItemRequest> items) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        return createOrderWithItems(currentUserId, items);
    }

    // Get order by ID
    public Optional<Order> getOrderById(Long orderId) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        boolean isAdmin = SecurityUtil.isAdmin();
        Optional<Order> orderOpt = orderDao.findById(orderId);

        if (!orderOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Order not found with id:" + orderId);
        }

        Order order = orderOpt.get();
        if (!isAdmin) {
            User owner = order.getUser();
            Long ownerId = owner != null ? owner.getUserId() : null;
            if (ownerId == null || !ownerId.equals(currentUserId)) {
                throw new AccessDeniedException("Limited Access");
            }
        }

        return orderOpt;
    }

    public List<Order> getOrdersForCurrentUserContext() {
        if (SecurityUtil.isAdmin()) {
            return getAllOrders();
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new AccessDeniedException("Access denied");
        }

        Optional<User> userOpt = userDao.findById(currentUserId);
        if (!userOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found with id: " + currentUserId);
        }
        return orderDao.findByUser(userOpt.get());
    }

    // Get all orders (Admin functionality)
    public List<Order> getAllOrders() {
        return orderDao.findAll();
    }

    // Cancel order and restore stock
    public Order cancelOrder(Long orderId) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        boolean isAdmin = SecurityUtil.isAdmin();
        Optional<Order> orderOpt = orderDao.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Order not found with id: " + orderId);
        }

        Order order = orderOpt.get();
        // If not admin, ensure the order belongs to the current user
        if (!isAdmin) {
            if (currentUserId == null || order.getUser() == null || order.getUser().getUserId() == null ||
                !order.getUser().getUserId().equals(currentUserId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own orders");
            }
        }
        String currentStatus = order.getOrderStatus();

        if ("CANCELED".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Order is already canceled");
        }
        if ("COMPLETED".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot cancel a completed order");
        }
        if (!"PROCESSING".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only processing orders can be canceled");
        }

        // Restore product stock for each item in the order
        List<OrderItem> items = order.getItems();
        if (items != null) {
            for (OrderItem item : items) {
                Product product = item.getProduct();
                if (product != null) {
                    product.setQuantity(product.getQuantity() + item.getQuantity());
                    productDao.update(product);
                }
            }
        }

        // Update order status to CANCELED
        order.setOrderStatus("CANCELED");
        return orderDao.update(order);
    }

    // Complete order (admin only)
    @Transactional
    public Order completeOrder(Long orderId) {
        Optional<Order> orderOpt = orderDao.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Order not found with id: " + orderId);
        }

        Order order = orderOpt.get();
        String currentStatus = order.getOrderStatus();

        if ("CANCELED".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot complete a canceled order");
        }

        if ("COMPLETED".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Order is already completed");
        }

        if (!"PROCESSING".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only processing orders can be completed");
        }

        // Update order status to COMPLETED
        order.setOrderStatus("COMPLETED");
        return orderDao.update(order);
    }
}

