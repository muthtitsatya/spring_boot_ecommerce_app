package com.ecommerce.shopping.dto;

public record OrderItemResponse(String productId, int quantity, int unitPrice, int lineTotal) {
}
