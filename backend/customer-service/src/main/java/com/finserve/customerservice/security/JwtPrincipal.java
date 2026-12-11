package com.finserve.customerservice.security;

public record JwtPrincipal(Long userId, String email, String role, Long customerId) {
    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }
}
