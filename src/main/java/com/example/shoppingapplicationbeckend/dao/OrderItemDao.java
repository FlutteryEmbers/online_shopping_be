package com.example.shoppingapplicationbeckend.dao;

import com.example.shoppingapplicationbeckend.model.OrderItem;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Repository
public class OrderItemDao {

    private final SessionFactory sessionFactory;

    @Autowired
    public OrderItemDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public OrderItem save(OrderItem orderItem) {
        getCurrentSession().save(orderItem);
        return orderItem;
    }

    public List<OrderItem> findCompletedItemsByUserId(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        NativeQuery<OrderItem> query = getCurrentSession().createNativeQuery(
                "SELECT oi.* FROM order_item oi " +
                "INNER JOIN `order` o ON oi.order_id = o.order_id " +
                "WHERE o.user_id = :userId AND o.order_status = :completedStatus",
                OrderItem.class);
        query.setParameter("userId", userId);
        query.setParameter("completedStatus", "COMPLETED");
        return query.getResultList();
    }
}
