package com.ecommerce.shopping.controller;

import com.ecommerce.common.security.CurrentUser;
import com.ecommerce.shopping.dto.AddCartItemRequest;
import com.ecommerce.shopping.dto.CartItemResponse;
import com.ecommerce.shopping.dto.CartResponse;
import com.ecommerce.shopping.dto.UpdateCartItemRequest;
import com.ecommerce.shopping.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/cart")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public CartResponse getCart() {
		return cartService.getCart(CurrentUser.userId());
	}

	@PostMapping("/items")
	public ResponseEntity<CartItemResponse> addItem(@Valid @RequestBody AddCartItemRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addItem(CurrentUser.userId(), request));
	}

	@PatchMapping("/items/{productId}")
	public ResponseEntity<Void> updateQuantity(@PathVariable String productId, @RequestBody UpdateCartItemRequest request) {
		cartService.updateQuantity(CurrentUser.userId(), productId, request.quantity());
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/items/{productId}")
	public ResponseEntity<Void> removeItem(@PathVariable String productId) {
		cartService.removeItem(CurrentUser.userId(), productId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping
	public ResponseEntity<Void> clearCart() {
		cartService.clearCart(CurrentUser.userId());
		return ResponseEntity.noContent().build();
	}
}
