package com.ecommerce.shopping.controller;

import com.ecommerce.common.security.CurrentUser;
import com.ecommerce.shopping.dto.FavoriteListResponse;
import com.ecommerce.shopping.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/favorites")
public class FavoriteController {

	private final FavoriteService favoriteService;

	public FavoriteController(FavoriteService favoriteService) {
		this.favoriteService = favoriteService;
	}

	@GetMapping
	public FavoriteListResponse list() {
		return favoriteService.listFavorites(CurrentUser.userId());
	}

	@PutMapping("/{productId}")
	public ResponseEntity<Void> add(@PathVariable String productId) {
		favoriteService.addFavorite(CurrentUser.userId(), productId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{productId}")
	public ResponseEntity<Void> remove(@PathVariable String productId) {
		favoriteService.removeFavorite(CurrentUser.userId(), productId);
		return ResponseEntity.noContent().build();
	}
}
