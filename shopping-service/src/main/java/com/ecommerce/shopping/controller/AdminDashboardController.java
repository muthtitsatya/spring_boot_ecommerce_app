package com.ecommerce.shopping.controller;

import com.ecommerce.shopping.dto.OrdersSummaryResponse;
import com.ecommerce.shopping.repository.OrderRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
public class AdminDashboardController {

	private final OrderRepository orderRepository;

	public AdminDashboardController(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	@GetMapping("/v1/admin/dashboard/orders-summary")
	public OrdersSummaryResponse ordersSummary() {
		var orders = orderRepository.findAll();
		long total = orders.size();
		long revenue = orders.stream().mapToLong(o -> o.getTotalPrice()).sum();
		long pending = orderRepository.countByStatus("pending");
		Instant weekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
		long recent = orders.stream().filter(o -> o.getCreatedAt().isAfter(weekAgo)).count();
		return new OrdersSummaryResponse(total, revenue, pending, recent);
	}
}
