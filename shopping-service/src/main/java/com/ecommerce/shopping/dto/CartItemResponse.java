package com.ecommerce.shopping.dto;

public record CartItemResponse(String productId, int quantity, String selectedSize, int unitPrice, int lineTotal) {
}
