package com.ecommerce.shopping.controller;

import com.ecommerce.common.security.CurrentUser;
import com.ecommerce.shopping.dto.CreateOrderRequest;
import com.ecommerce.shopping.dto.OrderListResponse;
import com.ecommerce.shopping.dto.OrderResponse;
import com.ecommerce.shopping.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(CurrentUser.userId(), request));
	}

	@GetMapping
	public OrderListResponse list() {
		return orderService.listOrders(CurrentUser.userId());
	}

	@GetMapping("/{id}")
	public OrderResponse get(@PathVariable String id) {
		return orderService.getOrder(CurrentUser.userId(), id);
	}
}
