package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductListResponse;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	public ProductListResponse list(
			@RequestParam(required = false) String type,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		return productService.listProducts(type, page, pageSize);
	}

	@GetMapping("/{id}")
	public ProductResponse get(@PathVariable String id) {
		return productService.getProduct(id);
	}
}
