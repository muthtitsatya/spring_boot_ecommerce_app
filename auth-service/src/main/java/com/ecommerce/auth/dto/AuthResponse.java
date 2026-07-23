package com.ecommerce.auth.dto;

public record AuthResponse(String userId, String token, String refreshToken) {
}
