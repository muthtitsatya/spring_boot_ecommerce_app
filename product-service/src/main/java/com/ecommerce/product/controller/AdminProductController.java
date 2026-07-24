package com.ecommerce.product.controller;

import com.ecommerce.common.security.CurrentUser;
import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.ProductListResponse;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.UpdateProductRequest;
import com.ecommerce.product.service.AdminProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/admin/products")
public class AdminProductController {

	private final AdminProductService adminProductService;

	public AdminProductController(AdminProductService adminProductService) {
		this.adminProductService = adminProductService;
	}

	@GetMapping
	public ProductListResponse list(
			@RequestParam(required = false) String search,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		return adminProductService.list(search, page, pageSize);
	}

	@PostMapping
	public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(adminProductService.create(CurrentUser.userId(), request));
	}

	@PutMapping("/{id}")
	public ProductResponse update(@PathVariable String id, @RequestBody UpdateProductRequest request) {
		return adminProductService.update(CurrentUser.userId(), id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable String id) {
		adminProductService.delete(CurrentUser.userId(), id);
		return ResponseEntity.noContent().build();
	}
}
