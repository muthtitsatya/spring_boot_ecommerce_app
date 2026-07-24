package com.ecommerce.shopping.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrdersSummaryResponse(
		long totalOrders,
		long totalRevenue,
		long pendingCount,
		@JsonProperty("orders_last_7_days") long ordersLast7Days) {
}
