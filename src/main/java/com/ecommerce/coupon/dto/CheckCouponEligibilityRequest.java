package com.ecommerce.coupon.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for checking whether a coupon can be applied to a user's cart.
 */
public record CheckCouponEligibilityRequest(
        @NotBlank(message = "coupon is required")
        @JsonProperty("coupon")
        String coupon,

        @JsonProperty("cart_id")
        Long cartId
) {
}
