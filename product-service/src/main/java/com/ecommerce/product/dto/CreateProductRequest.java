package com.ecommerce.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record CreateProductRequest(
		@NotBlank String name,
		@NotBlank String type,
		@PositiveOrZero int price,
		Integer offPrice,
		boolean isAvailable,
		double rating,
		String about,
		List<String> images,
		List<String> sizesNumerical,
		List<String> sizesCategorical) {
}
