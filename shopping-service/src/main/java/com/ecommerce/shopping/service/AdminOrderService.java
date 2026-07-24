package com.ecommerce.shopping.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.shopping.dto.AdminOrderListResponse;
import com.ecommerce.shopping.dto.OrderItemResponse;
import com.ecommerce.shopping.dto.OrderResponse;
import com.ecommerce.shopping.dto.ShippingAddress;
import com.ecommerce.shopping.model.Order;
import com.ecommerce.shopping.model.OrderItem;
import com.ecommerce.shopping.repository.OrderItemRepository;
import com.ecommerce.shopping.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class AdminOrderService {

	private static final Set<String> VALID_STATUSES = Set.of("pending", "paid", "shipped", "delivered", "cancelled");

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final AuditLogService auditLogService;

	public AdminOrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			AuditLogService auditLogService) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.auditLogService = auditLogService;
	}

	public AdminOrderListResponse list(String status, int page, int pageSize) {
		Page<Order> result = (status == null || status.isBlank())
				? orderRepository.findAll(PageRequest.of(page - 1, pageSize))
				: orderRepository.findByStatus(status, PageRequest.of(page - 1, pageSize));
		var items = result.getContent().stream()
				.map(order -> toResponse(order, orderItemRepository.findByOrderId(order.getId())))
				.toList();
		return new AdminOrderListResponse(items, page, pageSize, result.getTotalElements());
	}

	public OrderResponse get(String id) {
		Order order = find(id);
		return toResponse(order, orderItemRepository.findByOrderId(id));
	}

	@Transactional
	public OrderResponse updateStatus(String actorId, String id, String status) {
		if (!VALID_STATUSES.contains(status.toLowerCase())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_STATUS", "Unknown order status: " + status);
		}
		Order order = find(id);
		String previous = order.getStatus();
		order.setStatus(status.toLowerCase());
		orderRepository.save(order);
		auditLogService.record(actorId, "UPDATE_STATUS", id, "status " + previous + " -> " + order.getStatus());
		return toResponse(order, orderItemRepository.findByOrderId(id));
	}

	private Order find(String id) {
		return orderRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "No order exists with id " + id));
	}

	private OrderResponse toResponse(Order order, List<OrderItem> items) {
		List<OrderItemResponse> itemResponses = items.stream()
				.map(i -> new OrderItemResponse(i.getProductId(), i.getQuantity(), i.getUnitPrice(), i.lineTotal()))
				.toList();
		var shippingAddress = new ShippingAddress(order.getShippingLine1(), order.getShippingCity(), order.getShippingCountry());
		return new OrderResponse(order.getId(), order.getUserId(), itemResponses, order.getTotalPrice(), order.getStatus(),
				shippingAddress, order.getCreatedAt());
	}
}
