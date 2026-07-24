package com.ecommerce.shopping.dto;

import java.util.List;

public record AdminOrderListResponse(List<OrderResponse> items, int page, int pageSize, long total) {
}
