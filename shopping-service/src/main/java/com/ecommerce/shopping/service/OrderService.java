package com.ecommerce.shopping.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.shopping.client.ProductClient;
import com.ecommerce.shopping.dto.CreateOrderRequest;
import com.ecommerce.shopping.dto.OrderItemResponse;
import com.ecommerce.shopping.dto.OrderListResponse;
import com.ecommerce.shopping.dto.OrderResponse;
import com.ecommerce.shopping.dto.ShippingAddress;
import com.ecommerce.shopping.model.CartItem;
import com.ecommerce.shopping.model.Order;
import com.ecommerce.shopping.model.OrderItem;
import com.ecommerce.shopping.repository.CartItemRepository;
import com.ecommerce.shopping.repository.OrderItemRepository;
import com.ecommerce.shopping.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CartItemRepository cartItemRepository;
	private final ProductClient productClient;

	public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			CartItemRepository cartItemRepository, ProductClient productClient) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.cartItemRepository = cartItemRepository;
		this.productClient = productClient;
	}

	@Transactional
	public OrderResponse createOrder(String userId, CreateOrderRequest request) {
		List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
		if (cartItems.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "CART_EMPTY", "Cannot checkout an empty cart");
		}

		record Priced(CartItem cartItem, int unitPrice) {
		}
		List<Priced> priced = cartItems.stream()
				.map(cartItem -> new Priced(cartItem, productClient.getProduct(cartItem.getProductId()).unitPrice()))
				.toList();
		int total = priced.stream().mapToInt(p -> p.unitPrice() * p.cartItem().getQuantity()).sum();

		String orderId = "ord_" + UUID.randomUUID();
		Order order = new Order(orderId, userId, total, request.shippingAddress().line1(),
				request.shippingAddress().city(), request.shippingAddress().country());
		orderRepository.save(order);

		List<OrderItem> items = priced.stream()
				.map(p -> new OrderItem(UUID.randomUUID().toString(), orderId, p.cartItem().getProductId(),
						p.cartItem().getQuantity(), p.unitPrice()))
				.toList();
		orderItemRepository.saveAll(items);

		cartItemRepository.deleteByUserId(userId);
		return toResponse(order, items);
	}

	public OrderListResponse listOrders(String userId) {
		List<Order> orders = orderRepository.findByUserId(userId);
		return new OrderListResponse(orders.stream()
				.map(order -> toResponse(order, orderItemRepository.findByOrderId(order.getId())))
				.toList());
	}

	public OrderResponse getOrder(String userId, String orderId) {
		Order order = orderRepository.findById(orderId)
				.filter(o -> o.getUserId().equals(userId))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "No order exists with id " + orderId));
		return toResponse(order, orderItemRepository.findByOrderId(orderId));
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
