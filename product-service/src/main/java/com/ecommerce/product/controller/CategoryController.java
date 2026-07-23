package com.ecommerce.product.controller;

import com.ecommerce.product.dto.CategoryListResponse;
import com.ecommerce.product.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/categories")
public class CategoryController {

	private final ProductService productService;

	public CategoryController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	public CategoryListResponse list() {
		return productService.listCategories();
	}
}
