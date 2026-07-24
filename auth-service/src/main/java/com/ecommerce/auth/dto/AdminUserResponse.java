package com.ecommerce.auth.dto;

import com.ecommerce.auth.model.User;

import java.time.Instant;

public record AdminUserResponse(String id, String email, String name, String role, Instant createdAt) {

	public static AdminUserResponse from(User user) {
		return new AdminUserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole().name(),
				user.getCreatedAt());
	}
}
