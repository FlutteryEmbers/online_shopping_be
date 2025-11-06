package com.example.shoppingapplicationbeckend.security.services;

import com.example.shoppingapplicationbeckend.dao.PermissionDao;
import com.example.shoppingapplicationbeckend.dao.UserDao;
import com.example.shoppingapplicationbeckend.model.Permission;
import com.example.shoppingapplicationbeckend.model.User;
import com.example.shoppingapplicationbeckend.security.jwt.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserDao userDao;
    
    @Autowired
    private PermissionDao permissionDao;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOpt = userDao.findByUsername(username);
        
        if (!userOpt.isPresent()) {
            userOpt = userDao.findByEmail(username);
        }
        
        if (!userOpt.isPresent()) {
            throw new UsernameNotFoundException("User Not Found with username: " + username);
        }
        
        User user = userOpt.get();
        
        // Load user permissions
        List<Permission> permissions = permissionDao.findByUserId(user.getUserId());

        return UserPrincipal.create(user, permissions);
    }
}