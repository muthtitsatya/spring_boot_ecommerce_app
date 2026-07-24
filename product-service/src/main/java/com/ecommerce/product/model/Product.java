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

	public Product(String id, String name, String type, int price, Integer offPrice, boolean isAvailable,
			double rating, String about, List<String> images, List<String> sizesNumerical,
			List<String> sizesCategorical) {
		this.id = id;
		this.name = name;
		this.type = type;
		this.price = price;
		this.offPrice = offPrice;
		this.isAvailable = isAvailable;
		this.rating = rating;
		this.about = about;
		this.images = images;
		this.sizesNumerical = sizesNumerical;
		this.sizesCategorical = sizesCategorical;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public int getPrice() {
		return price;
	}

	public void setPrice(int price) {
		this.price = price;
	}

	public Integer getOffPrice() {
		return offPrice;
	}

	public void setOffPrice(Integer offPrice) {
		this.offPrice = offPrice;
	}

	public boolean isAvailable() {
		return isAvailable;
	}

	public void setAvailable(boolean available) {
		isAvailable = available;
	}

	public double getRating() {
		return rating;
	}

	public void setRating(double rating) {
		this.rating = rating;
	}

	public String getAbout() {
		return about;
	}

	public void setAbout(String about) {
		this.about = about;
	}

	public List<String> getImages() {
		return images;
	}

	public void setImages(List<String> images) {
		this.images = images;
	}

	public List<String> getSizesNumerical() {
		return sizesNumerical;
	}

	public void setSizesNumerical(List<String> sizesNumerical) {
		this.sizesNumerical = sizesNumerical;
	}

	public List<String> getSizesCategorical() {
		return sizesCategorical;
	}

	public void setSizesCategorical(List<String> sizesCategorical) {
		this.sizesCategorical = sizesCategorical;
	}

	public int unitPrice() {
		return offPrice != null ? offPrice : price;
	}
}
