package com.ecommerce.shopping.dto;

import com.ecommerce.shopping.client.ProductDto;

import java.util.List;

public record FavoriteListResponse(List<ProductDto> items) {
}
