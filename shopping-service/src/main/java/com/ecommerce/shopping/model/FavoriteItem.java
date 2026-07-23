package com.ecommerce.shopping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "favorite_items")
@IdClass(FavoriteItem.FavoriteItemId.class)
public class FavoriteItem {

	@Id
	@Column(name = "user_id")
	private String userId;

	@Id
	@Column(name = "product_id")
	private String productId;

	@Column(name = "created_at")
	private Instant createdAt = Instant.now();

	protected FavoriteItem() {
	}

	public FavoriteItem(String userId, String productId) {
		this.userId = userId;
		this.productId = productId;
	}

	public String getUserId() {
		return userId;
	}

	public String getProductId() {
		return productId;
	}

	public static class FavoriteItemId implements Serializable {
		private String userId;
		private String productId;

		public FavoriteItemId() {
		}

		public FavoriteItemId(String userId, String productId) {
			this.userId = userId;
			this.productId = productId;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof FavoriteItemId that)) return false;
			return Objects.equals(userId, that.userId) && Objects.equals(productId, that.productId);
		}

		@Override
		public int hashCode() {
			return Objects.hash(userId, productId);
		}
	}
}
