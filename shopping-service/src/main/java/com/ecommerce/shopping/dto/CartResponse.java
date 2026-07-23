package com.ecommerce.shopping.dto;

import java.util.List;

public record CartResponse(List<CartItemResponse> items, int totalPrice) {
}
