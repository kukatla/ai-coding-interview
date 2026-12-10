package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing {@link Product} entities.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
