package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing {@link User} entities.
 */
public interface UserRepository extends JpaRepository<User, Long> {
}
