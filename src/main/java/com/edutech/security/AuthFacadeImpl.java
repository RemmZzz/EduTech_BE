package com.edutech.security;

import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

@Component
public class AuthFacadeImpl implements AuthFacade {

    @Override
    public Long userId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();
        if (principal == null) return null;

        // 1) CustomUserDetails: getId()/getUserId()
        Long id = tryCallLong(principal, "getId");
        if (id != null) return id;
        id = tryCallLong(principal, "getUserId");
        if (id != null) return id;

        // 2) Principal là Jwt (spring oauth2-resource-server) -> đọc claims
        if (principal.getClass().getName().equals("org.springframework.security.oauth2.jwt.Jwt")) {
            Map<?,?> claims = tryGetClaims(principal);
            if (claims != null) {
                Object v = firstNonNull(
                        claims.get("user_id"), claims.get("uid"),
                        claims.get("id"), claims.get("sub")
                );
                if (v != null) {
                    try { return Long.valueOf(v.toString()); } catch (NumberFormatException ignored) {}
                }
            }
        }

        // 3) Fallback: name là số
        try { return Long.valueOf(auth.getName()); } catch (NumberFormatException ignored) {}
        return null;
    }

    @Override
    public String email() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();

        if (principal instanceof UserDetails ud) {
            String email = tryCallString(ud, "getEmail");
            return (email != null && !email.isBlank()) ? email : ud.getUsername();
        }

        if (principal != null && principal.getClass().getName().equals("org.springframework.security.oauth2.jwt.Jwt")) {
            Map<?,?> claims = tryGetClaims(principal);
            if (claims != null) {
                Object v = firstNonNull(claims.get("email"), claims.get("preferred_username"), claims.get("sub"));
                if (v != null) return v.toString();
            }
        }
        return auth.getName();
    }

    @Override
    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        String need = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> Objects.equals(a, need));
    }

    @Override
    public boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated();
    }

    // -------- helpers --------
    private static Map<?,?> tryGetClaims(Object jwt) {
        try {
            Method m = jwt.getClass().getMethod("getClaims");
            Object v = m.invoke(jwt);
            if (v instanceof Map<?,?> map) return map;
        } catch (Exception ignored) {}
        return null;
    }
    private static Long tryCallLong(Object target, String method) {
        try {
            Method m = target.getClass().getMethod(method);
            Object v = m.invoke(target);
            return v == null ? null : Long.valueOf(v.toString());
        } catch (Exception ignored) { return null; }
    }
    private static String tryCallString(Object target, String method) {
        try {
            Method m = target.getClass().getMethod(method);
            Object v = m.invoke(target);
            return v == null ? null : v.toString();
        } catch (Exception ignored) { return null; }
    }
    private static Object firstNonNull(Object... arr) {
        if (arr == null) return null;
        for (Object o : arr) if (o != null) return o;
        return null;
    }
}
