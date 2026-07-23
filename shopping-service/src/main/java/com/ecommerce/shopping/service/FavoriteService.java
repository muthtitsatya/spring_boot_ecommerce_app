package com.ecommerce.shopping.service;

import com.ecommerce.common.exception.ApiException;
import com.ecommerce.shopping.client.ProductClient;
import com.ecommerce.shopping.client.ProductDto;
import com.ecommerce.shopping.dto.FavoriteListResponse;
import com.ecommerce.shopping.model.FavoriteItem;
import com.ecommerce.shopping.repository.FavoriteItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

	private final FavoriteItemRepository favoriteItemRepository;
	private final ProductClient productClient;

	public FavoriteService(FavoriteItemRepository favoriteItemRepository, ProductClient productClient) {
		this.favoriteItemRepository = favoriteItemRepository;
		this.productClient = productClient;
	}

	public FavoriteListResponse listFavorites(String userId) {
		var products = favoriteItemRepository.findByUserId(userId).stream()
				.map(favorite -> fetchProduct(favorite.getProductId()))
				.toList();
		return new FavoriteListResponse(products);
	}

	@Transactional
	public void addFavorite(String userId, String productId) {
		fetchProduct(productId);
		if (favoriteItemRepository.findByUserId(userId).stream().noneMatch(f -> f.getProductId().equals(productId))) {
			favoriteItemRepository.save(new FavoriteItem(userId, productId));
		}
	}

	@Transactional
	public void removeFavorite(String userId, String productId) {
		favoriteItemRepository.deleteById(new FavoriteItem.FavoriteItemId(userId, productId));
	}

	private ProductDto fetchProduct(String productId) {
		try {
			return productClient.getProduct(productId);
		} catch (Exception ex) {
			throw new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "No product exists with id " + productId);
		}
	}
}
