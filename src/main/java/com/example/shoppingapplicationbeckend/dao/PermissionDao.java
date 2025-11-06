package com.example.shoppingapplicationbeckend.dao;

import com.example.shoppingapplicationbeckend.model.Permission;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class PermissionDao {
    
    private final SessionFactory sessionFactory;
    
    @Autowired
    public PermissionDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }
    
    public void save(Permission permission) {
        getCurrentSession().save(permission);
    }
    
    public List<Permission> findByUserId(Long userId) {
        Query<Permission> query = getCurrentSession()
                .createQuery("FROM Permission WHERE userId = :userId", Permission.class);
        query.setParameter("userId", userId);
        return query.getResultList();
    }
}
