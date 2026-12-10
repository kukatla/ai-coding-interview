package com.ecommerce.coupon.dto;

import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Request payload for creating a coupon as defined in the service specification.
 */
public record CreateCouponRequest(
        @NotBlank(message = "code is required")
        @Size(max = 64, message = "code must not exceed 64 characters")
        @JsonProperty("code")
        String code,

        @NotNull(message = "type is required")
        @JsonProperty("type")
        CouponType type,

        @NotNull(message = "discount_value is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "discount_value must be greater than zero")
        @JsonProperty("discount_value")
        BigDecimal discountValue,

        @DecimalMin(value = "0.0", inclusive = false, message = "max_discount_value must be greater than zero")
        @JsonProperty("max_discount_value")
        BigDecimal maxDiscountValue,

        @JsonProperty("single_use")
        Boolean singleUse,

        @JsonProperty("active")
        Boolean active,

        @JsonProperty("conditions")
        CouponConditions conditions
) {

    public boolean resolvedSingleUse() {
        return Boolean.TRUE.equals(singleUse);
    }

    public boolean resolvedActive() {
        return active == null || active;
    }

    public CouponConditions resolvedConditions() {
        return conditions != null ? conditions : new CouponConditions();
    }
}
