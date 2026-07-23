package com.ecommerce.shopping.repository;

import com.ecommerce.shopping.model.FavoriteItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteItemRepository extends JpaRepository<FavoriteItem, FavoriteItem.FavoriteItemId> {

	List<FavoriteItem> findByUserId(String userId);
}
