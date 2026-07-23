package com.ecommerce.shopping.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.shopping.client.ProductClient;
import com.ecommerce.shopping.client.ProductDto;
import com.ecommerce.shopping.dto.AddCartItemRequest;
import com.ecommerce.shopping.dto.CartItemResponse;
import com.ecommerce.shopping.dto.CartResponse;
import com.ecommerce.shopping.model.CartItem;
import com.ecommerce.shopping.repository.CartItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

	private final CartItemRepository cartItemRepository;
	private final ProductClient productClient;

	public CartService(CartItemRepository cartItemRepository, ProductClient productClient) {
		this.cartItemRepository = cartItemRepository;
		this.productClient = productClient;
	}

	public CartResponse getCart(String userId) {
		List<CartItem> items = cartItemRepository.findByUserId(userId);
		return toCartResponse(items);
	}

	@Transactional
	public CartItemResponse addItem(String userId, AddCartItemRequest request) {
		ProductDto product = fetchProduct(request.productId());
		if (!product.isAvailable()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "PRODUCT_UNAVAILABLE", "Product is not available");
		}
		if (product.requiresSize() && (request.selectedSize() == null || request.selectedSize().isBlank())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "SIZE_REQUIRED", "selected_size is required for this product");
		}

		CartItem item = cartItemRepository.findByUserIdAndProductId(userId, request.productId())
				.map(existing -> {
					existing.setQuantity(existing.getQuantity() + request.quantity());
					if (request.selectedSize() != null) {
						existing.setSelectedSize(request.selectedSize());
					}
					return existing;
				})
				.orElseGet(() -> new CartItem(userId, request.productId(), request.quantity(), request.selectedSize()));
		cartItemRepository.save(item);
		return toItemResponse(item, product);
	}

	@Transactional
	public void updateQuantity(String userId, String productId, int quantity) {
		if (quantity < 0) {
			throw new ApiException(HttpStatus.CONFLICT, "NEGATIVE_QUANTITY", "quantity cannot be negative");
		}
		CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CART_ITEM_NOT_FOUND", "No cart item for product " + productId));
		if (quantity == 0) {
			cartItemRepository.delete(item);
			return;
		}
		item.setQuantity(quantity);
		cartItemRepository.save(item);
	}

	@Transactional
	public void removeItem(String userId, String productId) {
		cartItemRepository.findByUserIdAndProductId(userId, productId)
				.ifPresent(cartItemRepository::delete);
	}

	@Transactional
	public void clearCart(String userId) {
		cartItemRepository.deleteByUserId(userId);
	}

	private CartResponse toCartResponse(List<CartItem> items) {
		List<CartItemResponse> responses = items.stream()
				.map(item -> toItemResponse(item, fetchProduct(item.getProductId())))
				.toList();
		int total = responses.stream().mapToInt(CartItemResponse::lineTotal).sum();
		return new CartResponse(responses, total);
	}

	private CartItemResponse toItemResponse(CartItem item, ProductDto product) {
		int unitPrice = product.unitPrice();
		return new CartItemResponse(item.getProductId(), item.getQuantity(), item.getSelectedSize(),
				unitPrice, unitPrice * item.getQuantity());
	}

	private ProductDto fetchProduct(String productId) {
		try {
			return productClient.getProduct(productId);
		} catch (Exception ex) {
			throw new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "No product exists with id " + productId);
		}
	}
}
