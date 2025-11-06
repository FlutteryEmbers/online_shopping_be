package com.example.shoppingapplicationbeckend.dao;

import com.example.shoppingapplicationbeckend.model.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductDao {

    private final SessionFactory sessionFactory;

    @Autowired
    public ProductDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public Product save(Product product) {
        getCurrentSession().save(product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        Product product = getCurrentSession().get(Product.class, id);
        return Optional.ofNullable(product);
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        Query<Product> query = getCurrentSession().createQuery("FROM Product", Product.class);
        return query.getResultList();
    }

    public Product update(Product product) {
        getCurrentSession().update(product);
        return product;
    }

    @Transactional(readOnly = true)
    public List<Product> findByQuantityGreaterThan(Integer quantity) {
        Query<Product> query = getCurrentSession()
                .createQuery("FROM Product WHERE quantity > :quantity", Product.class);
        query.setParameter("quantity", quantity);
        return query.getResultList();
    }

    @Transactional(readOnly = true)
    public List<Product> findTopPurchasedProductsByUser(Long userId, int limit) {
        if (userId == null || limit <= 0) {
            return Collections.emptyList();
        }

        String hql =
            "SELECT oi.product FROM OrderItem oi " +
            "JOIN oi.order o " +
            "WHERE o.user.userId = :userId AND o.orderStatus = :completedStatus " +
            "GROUP BY oi.product " +
            "ORDER BY SUM(oi.quantity) DESC, oi.product.productId ASC";

        Query<Product> query = getCurrentSession().createQuery(hql, Product.class);
        query.setParameter("userId", userId);
        query.setParameter("completedStatus", "COMPLETED");
        query.setMaxResults(limit);
        return query.getResultList();
    }
}
