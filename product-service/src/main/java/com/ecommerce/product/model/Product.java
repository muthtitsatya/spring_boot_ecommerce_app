package com.ecommerce.product.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "products")
public class Product {

	@Id
	private String id;

	private String name;

	private String type;

	private int price;

	@Column(name = "off_price")
	private Integer offPrice;

	@Column(name = "is_available")
	private boolean isAvailable;

	private double rating;

	private String about;

	@Convert(converter = StringListConverter.class)
	private List<String> images;

	@Column(name = "sizes_numerical")
	@Convert(converter = StringListConverter.class)
	private List<String> sizesNumerical;

	@Column(name = "sizes_categorical")
	@Convert(converter = StringListConverter.class)
	private List<String> sizesCategorical;

	protected Product() {
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getType() {
		return type;
	}

	public int getPrice() {
		return price;
	}

	public Integer getOffPrice() {
		return offPrice;
	}

	public boolean isAvailable() {
		return isAvailable;
	}

	public double getRating() {
		return rating;
	}

	public String getAbout() {
		return about;
	}

	public List<String> getImages() {
		return images;
	}

	public List<String> getSizesNumerical() {
		return sizesNumerical;
	}

	public List<String> getSizesCategorical() {
		return sizesCategorical;
	}

	public int unitPrice() {
		return offPrice != null ? offPrice : price;
	}
}
