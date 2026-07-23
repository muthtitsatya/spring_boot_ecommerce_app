package com.ecommerce.shopping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {

	@Id
	private String id;

	@Column(name = "order_id", nullable = false)
	private String orderId;

	@Column(name = "product_id")
	private String productId;

	private int quantity;

	@Column(name = "unit_price")
	private int unitPrice;

	protected OrderItem() {
	}

	public OrderItem(String id, String orderId, String productId, int quantity, int unitPrice) {
		this.id = id;
		this.orderId = orderId;
		this.productId = productId;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	public String getOrderId() {
		return orderId;
	}

	public String getProductId() {
		return productId;
	}

	public int getQuantity() {
		return quantity;
	}

	public int getUnitPrice() {
		return unitPrice;
	}

	public int lineTotal() {
		return quantity * unitPrice;
	}
}
