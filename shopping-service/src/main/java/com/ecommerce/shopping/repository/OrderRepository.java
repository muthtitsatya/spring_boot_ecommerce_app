package com.ecommerce.shopping.repository;

import com.ecommerce.shopping.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

	List<Order> findByUserId(String userId);

	Page<Order> findByStatus(String status, Pageable pageable);

	long countByStatus(String status);
}
