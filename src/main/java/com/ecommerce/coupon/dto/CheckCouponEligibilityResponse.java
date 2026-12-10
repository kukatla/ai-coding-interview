package com.ecommerce.coupon.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Response payload indicating whether a coupon is eligible for a cart and the resulting discount.
 */
public record CheckCouponEligibilityResponse(
        @JsonProperty("status") ResponseStatus status,
        @JsonProperty("eligible") boolean eligible,
        @JsonProperty("coupon_code") String couponCode,
        @JsonProperty("cart_id") Long cartId,
        @JsonProperty("user_id") Long userId,
        @JsonProperty("cart_total") BigDecimal cartTotal,
        @JsonProperty("discount_amount") BigDecimal discountAmount,
        @JsonProperty("final_amount") BigDecimal finalAmount,
        @JsonProperty("message") String message
) {

    public static CheckCouponEligibilityResponse eligible(
            String couponCode,
            Long cartId,
            Long userId,
            BigDecimal cartTotal,
            BigDecimal discountAmount,
            BigDecimal finalAmount) {
        return new CheckCouponEligibilityResponse(
                ResponseStatus.SUCCESS,
                true,
                couponCode,
                cartId,
                userId,
                cartTotal,
                discountAmount,
                finalAmount,
                "Coupon is eligible for this cart"
        );
    }

    public static CheckCouponEligibilityResponse ineligible(
            String couponCode,
            Long cartId,
            Long userId,
            BigDecimal cartTotal,
            String reason) {
        return new CheckCouponEligibilityResponse(
                ResponseStatus.SUCCESS,
                false,
                couponCode,
                cartId,
                userId,
                cartTotal,
                BigDecimal.ZERO.setScale(2),
                cartTotal,
                reason
        );
    }
}
