package com.ecommerce.shopping.controller;

import com.ecommerce.common.security.CurrentUser;
import com.ecommerce.shopping.dto.AdminOrderListResponse;
import com.ecommerce.shopping.dto.OrderResponse;
import com.ecommerce.shopping.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopping.service.AdminOrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/admin/orders")
public class AdminOrderController {

	private final AdminOrderService adminOrderService;

	public AdminOrderController(AdminOrderService adminOrderService) {
		this.adminOrderService = adminOrderService;
	}

	@GetMapping
	public AdminOrderListResponse list(
			@RequestParam(required = false) String status,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		return adminOrderService.list(status, page, pageSize);
	}

	@GetMapping("/{id}")
	public OrderResponse get(@PathVariable String id) {
		return adminOrderService.get(id);
	}

	@PatchMapping("/{id}/status")
	public OrderResponse updateStatus(@PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest request) {
		return adminOrderService.updateStatus(CurrentUser.userId(), id, request.status());
	}
}
