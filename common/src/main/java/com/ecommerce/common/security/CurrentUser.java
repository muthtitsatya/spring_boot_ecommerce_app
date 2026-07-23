package com.ecommerce.common.security;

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
}
