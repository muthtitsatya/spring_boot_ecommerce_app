package com.ecommerce.shopping.dto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(String orderId, String userId, List<OrderItemResponse> items, int totalPrice,
		String status, ShippingAddress shippingAddress, Instant createdAt) {
}
