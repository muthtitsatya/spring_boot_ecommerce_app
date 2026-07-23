package com.ecommerce.product.dto;

import com.ecommerce.product.model.Product;

import java.util.List;

public record ProductResponse(
		String id,
		String name,
		String type,
		int price,
		Integer offPrice,
		boolean isAvailable,
		double rating,
		String about,
		List<String> images,
		Sizes sizes) {

	public record Sizes(List<String> numerical, List<String> categorical) {
	}

	public static ProductResponse from(Product product) {
		Sizes sizes = null;
		if (product.getSizesNumerical() != null || product.getSizesCategorical() != null) {
			sizes = new Sizes(product.getSizesNumerical(), product.getSizesCategorical());
		}
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getType(),
				product.getPrice(),
				product.getOffPrice(),
				product.isAvailable(),
				product.getRating(),
				product.getAbout(),
				product.getImages(),
				sizes);
	}
}
