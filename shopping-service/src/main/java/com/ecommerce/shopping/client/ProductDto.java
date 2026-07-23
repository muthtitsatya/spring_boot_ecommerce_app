package com.ecommerce.shopping.client;

import java.util.List;

public record ProductDto(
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

	public int unitPrice() {
		return offPrice != null ? offPrice : price;
	}

	public boolean requiresSize() {
		return sizes != null;
	}
}
