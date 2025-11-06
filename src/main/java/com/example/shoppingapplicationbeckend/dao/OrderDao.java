package com.example.shoppingapplicationbeckend.dao;

import com.example.shoppingapplicationbeckend.model.Order;
import com.example.shoppingapplicationbeckend.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderDao {

    private final SessionFactory sessionFactory;

    @Autowired
    public OrderDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public Order save(Order order) {
        getCurrentSession().save(order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        Order order = getCurrentSession().get(Order.class, id);
        return Optional.ofNullable(order);
    }


    public List<Order> findAll() {
        Query<Order> query = getCurrentSession().createQuery("FROM Order", Order.class);
        return query.getResultList();
    }

    public Order update(Order order) {
        getCurrentSession().update(order);
        return order;
    }

    public List<Order> findByUser(User user) {
        Query<Order> query = getCurrentSession()
                .createQuery("FROM Order WHERE user = :user", Order.class);
        query.setParameter("user", user);
        return query.getResultList();
    }
}
