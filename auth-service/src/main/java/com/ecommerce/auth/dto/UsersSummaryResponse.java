package com.ecommerce.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UsersSummaryResponse(
		long totalUsers,
		long adminCount,
		long customerCount,
		@JsonProperty("new_users_last_7_days") long newUsersLast7Days) {
}
