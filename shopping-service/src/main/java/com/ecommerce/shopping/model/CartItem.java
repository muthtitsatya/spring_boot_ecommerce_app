package com.ecommerce.shopping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.IdClass;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "cart_items")
@IdClass(CartItem.CartItemId.class)
public class CartItem {

	@Id
	@Column(name = "user_id")
	private String userId;

	@Id
	@Column(name = "product_id")
	private String productId;

	private int quantity;

	@Column(name = "selected_size")
	private String selectedSize;

	@Column(name = "created_at")
	private Instant createdAt = Instant.now();

	protected CartItem() {
	}

	public CartItem(String userId, String productId, int quantity, String selectedSize) {
		this.userId = userId;
		this.productId = productId;
		this.quantity = quantity;
		this.selectedSize = selectedSize;
	}

	public String getUserId() {
		return userId;
	}

	public String getProductId() {
		return productId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public String getSelectedSize() {
		return selectedSize;
	}

	public void setSelectedSize(String selectedSize) {
		this.selectedSize = selectedSize;
	}

	public static class CartItemId implements Serializable {
		private String userId;
		private String productId;

		public CartItemId() {
		}

		public CartItemId(String userId, String productId) {
			this.userId = userId;
			this.productId = productId;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof CartItemId that)) return false;
			return Objects.equals(userId, that.userId) && Objects.equals(productId, that.productId);
		}

		@Override
		public int hashCode() {
			return Objects.hash(userId, productId);
		}
	}
}
