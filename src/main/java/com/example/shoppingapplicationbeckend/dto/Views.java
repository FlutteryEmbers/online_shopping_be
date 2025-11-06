package com.example.shoppingapplicationbeckend.dto;

/**
 * JSON Views for role-based field visibility
 */
public class Views {
    /**
     * Public view - fields visible to all users (including non-authenticated)
     */
    public static class Public {}
    
    /**
     * User view - fields visible to authenticated users (ROLE_USER)
     */
    public static class User extends Public {}
    
    /**
     * Admin view - fields visible to admin users (ROLE_ADMIN)
     */
    public static class Admin extends User {}
}
