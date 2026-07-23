package com.ecommerce.product.dto;

import java.util.List;

public record ProductListResponse(List<ProductResponse> items, int page, int pageSize, long total) {
}
