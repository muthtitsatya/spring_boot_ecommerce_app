package com.ecommerce.shopping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	private String id;

	@Column(name = "user_id", nullable = false)
	private String userId;

	private String status;

	@Column(name = "total_price")
	private int totalPrice;

	@Column(name = "shipping_line1")
	private String shippingLine1;

	@Column(name = "shipping_city")
	private String shippingCity;

	@Column(name = "shipping_country")
	private String shippingCountry;

	@Column(name = "created_at")
	private Instant createdAt = Instant.now();

	protected Order() {
	}

	public Order(String id, String userId, int totalPrice, String line1, String city, String country) {
		this.id = id;
		this.userId = userId;
		this.status = "pending";
		this.totalPrice = totalPrice;
		this.shippingLine1 = line1;
		this.shippingCity = city;
		this.shippingCountry = country;
	}

	public String getId() {
		return id;
	}

	public String getUserId() {
		return userId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getTotalPrice() {
		return totalPrice;
	}

	public String getShippingLine1() {
		return shippingLine1;
	}

	public String getShippingCity() {
		return shippingCity;
	}

	public String getShippingCountry() {
		return shippingCountry;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
