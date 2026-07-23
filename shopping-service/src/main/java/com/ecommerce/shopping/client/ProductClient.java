package com.ecommerce.shopping.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", path = "/v1/products")
public interface ProductClient {

	@GetMapping("/{id}")
	ProductDto getProduct(@PathVariable("id") String id);
}
