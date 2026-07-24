package com.ecommerce.common.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {

	private CurrentUser() {
	}

	public static String userId() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getPrincipal() == null) {
			throw new IllegalStateException("No authenticated user in context");
		}
		return auth.getPrincipal().toString();
	}

	public static String role() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			throw new IllegalStateException("No authenticated user in context");
		}
		return auth.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(a -> a.startsWith("ROLE_"))
				.map(a -> a.substring("ROLE_".length()))
				.findFirst()
				.orElse(null);
	}

	public static boolean isAdmin() {
		return Role.ADMIN.name().equals(role());
	}
}
