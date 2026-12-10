package com.ecommerce.coupon.controller;

import com.ecommerce.coupon.dto.CheckCouponEligibilityRequest;
import com.ecommerce.coupon.dto.CheckCouponEligibilityResponse;
import com.ecommerce.coupon.service.CouponEligibilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing coupon eligibility checks for a user's cart.
 */
@RestController
public class CouponEligibilityController {

    private final CouponEligibilityService couponEligibilityService;

    public CouponEligibilityController(CouponEligibilityService couponEligibilityService) {
        this.couponEligibilityService = couponEligibilityService;
    }

    /**
     * Checks if a coupon can be applied to the specified user's cart.
     */
    @PostMapping({
        "/api/v1/users/{userId}/cart/{cartId}/checkCouponEligibility",
        "/api/v1/users/{userId}/cart/{cartId}/checkCouponElibility"
    })
    public ResponseEntity<CheckCouponEligibilityResponse> checkCouponEligibility(
            @PathVariable Long userId,
            @PathVariable Long cartId,
            @Valid @RequestBody CheckCouponEligibilityRequest request) {
        CheckCouponEligibilityResponse response =
                couponEligibilityService.checkEligibility(userId, cartId, request);
        return ResponseEntity.ok(response);
    }
}
