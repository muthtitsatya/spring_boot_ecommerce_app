package com.ecommerce.shopping.repository;

import com.ecommerce.shopping.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, CartItem.CartItemId> {

	List<CartItem> findByUserId(String userId);

	Optional<CartItem> findByUserIdAndProductId(String userId, String productId);

	void deleteByUserId(String userId);
}
