package com.ecommerce.shopping.dto;

import java.util.List;

public record OrderListResponse(List<OrderResponse> items) {
}
