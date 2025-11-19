package com.example.shoppingapplicationbeckend.service;

import com.example.shoppingapplicationbeckend.dao.PermissionDao;
import com.example.shoppingapplicationbeckend.dao.UserDao;
import com.example.shoppingapplicationbeckend.model.Permission;
import com.example.shoppingapplicationbeckend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.shoppingapplicationbeckend.exception.ApiException;

import java.time.Instant;

@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final PermissionDao permissionDao;

    @Autowired
    public UserService(UserDao userDao, PermissionDao permissionDao) {
        this.userDao = userDao;
        this.permissionDao = permissionDao;
    }

    // User Registration with plain text password
    public User registerUser(String username, String email, String password) {
        if (userDao.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "User with email " + email + " already exists");
        }
        if (userDao.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "User with username " + username + " already exists");
        }
        User newUser = new User();
        Instant now = Instant.now();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setRole(0); // Default role: 0=USER
        newUser.setCreatedAt(now);
        newUser.setUpdatedAt(now);
        
        User savedUser = userDao.save(newUser);
        
        // Create default ROLE_USER permission for new user
        Permission userPermission = new Permission("ROLE_USER", savedUser.getUserId());
        permissionDao.save(userPermission);
        
        return savedUser;
    }

    // Check if user exists
    public boolean userExistsByEmail(String email) {
        return userDao.existsByEmail(email);
    }

    public boolean userExistsByUsername(String username) {
        return userDao.existsByUsername(username);
    }
}
