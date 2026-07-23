package com.ecommerce.shopping.repository;

import com.ecommerce.shopping.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {

	List<OrderItem> findByOrderId(String orderId);
}
