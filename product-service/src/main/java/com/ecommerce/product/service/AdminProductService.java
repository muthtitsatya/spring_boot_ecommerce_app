package com.ecommerce.product.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.ProductListResponse;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.UpdateProductRequest;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdminProductService {

	private final ProductRepository productRepository;
	private final AuditLogService auditLogService;

	public AdminProductService(ProductRepository productRepository, AuditLogService auditLogService) {
		this.productRepository = productRepository;
		this.auditLogService = auditLogService;
	}

	public ProductListResponse list(String search, int page, int pageSize) {
		Page<Product> result = (search == null || search.isBlank())
				? productRepository.findAll(PageRequest.of(page - 1, pageSize))
				: productRepository.findByNameContainingIgnoreCase(search, PageRequest.of(page - 1, pageSize));
		var items = result.getContent().stream().map(ProductResponse::from).toList();
		return new ProductListResponse(items, page, pageSize, result.getTotalElements());
	}

	@Transactional
	public ProductResponse create(String actorId, CreateProductRequest request) {
		Product product = new Product(UUID.randomUUID().toString(), request.name(), request.type(), request.price(),
				request.offPrice(), request.isAvailable(), request.rating(), request.about(), request.images(),
				request.sizesNumerical(), request.sizesCategorical());
		productRepository.save(product);
		auditLogService.record(actorId, "CREATE", product.getId(), "created product " + product.getName());
		return ProductResponse.from(product);
	}

	@Transactional
	public ProductResponse update(String actorId, String id, UpdateProductRequest request) {
		Product product = find(id);
		if (request.name() != null) {
			product.setName(request.name());
		}
		if (request.type() != null) {
			product.setType(request.type());
		}
		if (request.price() != null) {
			product.setPrice(request.price());
		}
		if (request.offPrice() != null) {
			product.setOffPrice(request.offPrice());
		}
		if (request.isAvailable() != null) {
			product.setAvailable(request.isAvailable());
		}
		if (request.rating() != null) {
			product.setRating(request.rating());
		}
		if (request.about() != null) {
			product.setAbout(request.about());
		}
		if (request.images() != null) {
			product.setImages(request.images());
		}
		if (request.sizesNumerical() != null) {
			product.setSizesNumerical(request.sizesNumerical());
		}
		if (request.sizesCategorical() != null) {
			product.setSizesCategorical(request.sizesCategorical());
		}
		productRepository.save(product);
		auditLogService.record(actorId, "UPDATE", product.getId(), "updated product " + product.getName());
		return ProductResponse.from(product);
	}

	@Transactional
	public void delete(String actorId, String id) {
		Product product = find(id);
		productRepository.delete(product);
		auditLogService.record(actorId, "DELETE", id, "deleted product " + product.getName());
	}

	private Product find(String id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "No product exists with id " + id));
	}
}
