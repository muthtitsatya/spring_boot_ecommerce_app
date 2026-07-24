package com.ecommerce.auth.dto;

public record UpdateUserRequest(String name, String email, String role) {
}
