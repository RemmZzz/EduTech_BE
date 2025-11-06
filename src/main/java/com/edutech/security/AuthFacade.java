package com.edutech.security;

public interface AuthFacade {
    Long userId();                 // null nếu không có
    String email();                // fallback = Authentication.getName()
    boolean hasRole(String role);  // chấp nhận "ADMIN" hoặc "ROLE_ADMIN"
    boolean isAuthenticated();
}
