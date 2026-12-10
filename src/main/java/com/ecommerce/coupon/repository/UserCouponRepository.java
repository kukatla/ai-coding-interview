package com.ecommerce.coupon.repository;

import com.ecommerce.coupon.entity.UserCoupon;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing {@link UserCoupon} usage records.
 */
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    Optional<UserCoupon> findByUserIdAndCouponId(Long userId, Long couponId);
}
