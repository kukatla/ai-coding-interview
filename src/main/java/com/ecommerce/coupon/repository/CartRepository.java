package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing {@link Cart} entities.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {
}
