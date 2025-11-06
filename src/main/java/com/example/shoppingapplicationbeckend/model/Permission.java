package com.example.shoppingapplicationbeckend.model;

import javax.persistence.*;

@Entity
@Table(name = "permission")
public class Permission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Long permissionId;
    
    @Column(name = "value", nullable = false)
    private String value;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    // Constructors
    public Permission() {
    }
    
    public Permission(String value, Long userId) {
        this.value = value;
        this.userId = userId;
    }
    
    // Getters and Setters
    public Long getPermissionId() {
        return permissionId;
    }
    
    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    @Override
    public String toString() {
        return "Permission{" +
                "permissionId=" + permissionId +
                ", value='" + value + '\'' +
                ", userId=" + userId +
                '}';
    }
}
