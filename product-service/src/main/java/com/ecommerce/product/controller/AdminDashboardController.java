package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductsSummaryResponse;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminDashboardController {

	private final ProductRepository productRepository;

	public AdminDashboardController(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@GetMapping("/v1/admin/dashboard/products-summary")
	public ProductsSummaryResponse productsSummary() {
		long total = productRepository.count();
		long available = productRepository.countByIsAvailable(true);
		return new ProductsSummaryResponse(total, available, total - available);
	}
}
