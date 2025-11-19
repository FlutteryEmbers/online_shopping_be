package com.example.shoppingapplicationbeckend.service;

import com.example.shoppingapplicationbeckend.dao.UserDao;
import com.example.shoppingapplicationbeckend.dao.ProductDao;
import com.example.shoppingapplicationbeckend.model.User;
import com.example.shoppingapplicationbeckend.model.Product;
import com.example.shoppingapplicationbeckend.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.shoppingapplicationbeckend.exception.ApiException;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class WatchlistService {

    private final UserDao userDao;
    private final ProductDao productDao;

    @Autowired
    public WatchlistService(UserDao userDao, ProductDao productDao) {
        this.userDao = userDao;
        this.productDao = productDao;
    }

    // Add product to user's watchlist
    public Set<Product> addToWatchlist(Long productId) {
        Long userId = SecurityUtil.getCurrentUserId();
        Optional<User> userOpt = userDao.findById(userId);
        if (!userOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
        }

        Optional<Product> productOpt = productDao.findById(productId);
        if (!productOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Product not found with id: " + productId);
        }

        User user = userOpt.get();
        Product product = productOpt.get();

        Integer availableQuantity = product.getQuantity();
        if (availableQuantity == null || availableQuantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Product out of stock with id: " + productId);
        }

        Set<Product> watchlist = user.getWatchlist();
        if (watchlist == null) {
            watchlist = new HashSet<>();
            user.setWatchlist(watchlist);
        } else {
            for (Product existing : watchlist) {
                if (existing != null && productId.equals(existing.getProductId())) {
                    return new HashSet<>(watchlist);
                }
            }
        }
        watchlist.add(product);

        userDao.update(user);
        return new HashSet<>(watchlist);
    }

    // Remove product from user's watchlist
    public Set<Product> removeFromWatchlist(Long productId) {
        Long userId = SecurityUtil.getCurrentUserId();
        Optional<User> userOpt = userDao.findById(userId);
        if (!userOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
        }

        Optional<Product> productOpt = productDao.findById(productId);
        if (!productOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Product not found with id: " + productId);
        }

        User user = userOpt.get();
        Product product = productOpt.get();

        Set<Product> watchlist = user.getWatchlist();
        if (watchlist == null || watchlist.isEmpty()) {
            return Collections.emptySet();
        }

        Product toRemove = null;
        for (Product existing : watchlist) {
            if (existing != null && productId.equals(existing.getProductId())) {
                toRemove = existing;
                break;
            }
        }
        if (toRemove == null) {
            return new HashSet<>(watchlist);
        }
        watchlist.remove(toRemove);

        Set<User> watchers = product.getWatchers();
        if (watchers != null && !watchers.isEmpty()) {
            watchers.removeIf(existing ->
                    existing != null && userId.equals(existing.getUserId()));
        }

        userDao.update(user);
        return new HashSet<>(watchlist);
    }



    // Get user's watchlist
    @Transactional(readOnly = true)
    public Set<Product> getUserWatchlist() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "No authenticated user found.");
        }
        boolean isAdmin = SecurityUtil.isAdmin();
        Optional<User> userOpt = userDao.findById(userId);
        if (!userOpt.isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found with id: " + userId);
        }

        Set<Product> watchlist = userOpt.get().getWatchlist();
        if (watchlist == null || watchlist.isEmpty()) {
            return Collections.emptySet();
        }

        if (!isAdmin) {
            return watchlist;
        }

        Set<Product> inStock = new HashSet<>();
        for (Product product : watchlist) {
            if (product == null) {
                continue;
            }

            Integer quantity = product.getQuantity();
            if (quantity != null && quantity > 0) {
                inStock.add(product);
            }
        }

        return inStock.isEmpty() ? Collections.emptySet() : inStock;
    }
}
