package com.ecommerce.coupon.service;

import com.ecommerce.coupon.dto.CreateCouponRequest;
import com.ecommerce.coupon.dto.CreateCouponResponse;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.exception.DuplicateResourceException;
import com.ecommerce.coupon.repository.CouponRepository;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling coupon creation and validation.
 */
@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    /**
     * Validates and persists a new coupon definition.
     */
    @Transactional
    public CreateCouponResponse createCoupon(CreateCouponRequest request) {
        Objects.requireNonNull(request, "request must not be null");

        String normalizedCode = request.code() == null ? null : request.code().trim();
        if (normalizedCode == null || normalizedCode.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        if (couponRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Coupon already exists with code: " + normalizedCode);
        }

        CouponConditions conditions = request.resolvedConditions();
        conditions.getMinCartValue().ifPresent(minCartValue -> {
            if (minCartValue.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("min_cart_value must not be negative");
            }
        });

        Coupon coupon = new Coupon(
                normalizedCode,
                request.type(),
                request.discountValue(),
                request.maxDiscountValue(),
                request.resolvedSingleUse(),
                conditions
        );
        coupon.setActive(request.resolvedActive());

        Coupon savedCoupon = couponRepository.save(coupon);
        return CreateCouponResponse.success(savedCoupon);
    }
}
