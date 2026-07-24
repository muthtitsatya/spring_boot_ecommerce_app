package com.ecommerce.product.dto;

import java.util.List;

public record UpdateProductRequest(
		String name,
		String type,
		Integer price,
		Integer offPrice,
		Boolean isAvailable,
		Double rating,
		String about,
		List<String> images,
		List<String> sizesNumerical,
		List<String> sizesCategorical) {
}
