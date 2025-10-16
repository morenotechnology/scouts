package uao.edu.co.scouts_project.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

/**
 * Helper para extraer información del usuario actual desde el SecurityContext/JWT.
 * Intenta leer varios nombres de claim comunes para compatibilidad con diferentes emisores.
 */
public final class CurrentUser {

    private CurrentUser() {}

    public static Long getCurrentMemberId() {
        Jwt jwt = getJwt();
        if (jwt == null) return null;
        // try common claim names
        Object v = firstNonNull(jwt.getClaims(), "member_id", "memberId", "sub_member_id", "subMemberId");
        if (v == null) return null;
        try {
            if (v instanceof Number) return ((Number) v).longValue();
            return Long.parseLong(String.valueOf(v));
        } catch (Exception e) {
            return null;
        }
    }

    public static String getCurrentTenantId() {
        Jwt jwt = getJwt();
        if (jwt == null) return null;
        Object v = firstNonNull(jwt.getClaims(), "tenant_id", "tenantId", "tid", "tenant");
        return v == null ? null : String.valueOf(v);
    }

    private static Jwt getJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt) return (Jwt) principal;
        // Some setups store Jwt as details or attributes; try to inspect
        if (auth.getDetails() instanceof Jwt) return (Jwt) auth.getDetails();
        return null;
    }

    private static Object firstNonNull(Map<String, Object> claims, String... keys) {
        if (claims == null) return null;
        for (String k : keys) {
            if (claims.containsKey(k) && claims.get(k) != null) return claims.get(k);
        }
        return null;
    }
}
