package com.ecommerce.product.dto;

public record ProductsSummaryResponse(long totalProducts, long availableCount, long unavailableCount) {
}
