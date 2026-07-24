package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {

	Page<Product> findByType(String type, Pageable pageable);

	Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

	long countByIsAvailable(boolean isAvailable);

	@Query("select p.type as type, count(p) as productCount from Product p group by p.type")
	List<CategoryProjection> countByType();
}
