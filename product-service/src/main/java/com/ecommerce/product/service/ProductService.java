package com.ecommerce.product.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.product.dto.CategoryListResponse;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.dto.ProductListResponse;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public ProductListResponse listProducts(String type, int page, int pageSize) {
		Page<Product> result;
		if (type == null || type.isBlank() || "all".equalsIgnoreCase(type)) {
			result = productRepository.findAll(PageRequest.of(page - 1, pageSize));
		} else {
			result = productRepository.findByType(type, PageRequest.of(page - 1, pageSize));
		}
		List<ProductResponse> items = result.getContent().stream().map(ProductResponse::from).toList();
		return new ProductListResponse(items, page, pageSize, result.getTotalElements());
	}

	public ProductResponse getProduct(String id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "No product exists with id " + id));
		return ProductResponse.from(product);
	}

	public CategoryListResponse listCategories() {
		var counts = productRepository.countByType();
		long total = counts.stream().mapToLong(c -> c.getProductCount()).sum();
		List<CategoryResponse> items = new java.util.ArrayList<>();
		items.add(new CategoryResponse("all", total));
		counts.forEach(c -> items.add(new CategoryResponse(c.getType(), c.getProductCount())));
		return new CategoryListResponse(items);
	}
}
