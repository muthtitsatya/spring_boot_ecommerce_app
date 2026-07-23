package com.ecommerce.shopping.client;

import com.ecommerce.common.exception.ApiException;
import org.springframework.http.HttpStatus;

public class ProductClientFallbackException extends ApiException {

	public ProductClientFallbackException(String productId) {
		super(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "No product exists with id " + productId);
	}
}
