package com.ecommerce.coupon.dto;

import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * JSON response payload for coupon creation operations, representing either success or failure.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateCouponResponse(
        @JsonProperty("status") ResponseStatus status,
        @JsonProperty("message") String message,
        @JsonProperty("coupon") CouponSummary coupon,
        @JsonProperty("errors") List<String> errors
) {

    public static CreateCouponResponse success(Coupon savedCoupon) {
        Objects.requireNonNull(savedCoupon, "Saved coupon must not be null");
        return new CreateCouponResponse(
                ResponseStatus.SUCCESS,
                "Coupon created successfully",
                CouponSummary.from(savedCoupon),
                null
        );
    }

    public static CreateCouponResponse failure(String message, List<String> errors) {
        return new CreateCouponResponse(
                ResponseStatus.FAILURE,
                message,
                null,
                errors == null || errors.isEmpty() ? List.of(message) : List.copyOf(errors)
        );
    }

    /**
     * Summary representation of a persisted {@link Coupon}.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CouponSummary(
            @JsonProperty("coupon_id") Long couponId,
            @JsonProperty("code") String code,
            @JsonProperty("type") CouponType type,
            @JsonProperty("discount_value") BigDecimal discountValue,
            @JsonProperty("max_discount_value") BigDecimal maxDiscountValue,
            @JsonProperty("single_use") boolean singleUse,
            @JsonProperty("active") boolean active,
            @JsonProperty("conditions") CouponConditions conditions
    ) {
        public static CouponSummary from(Coupon coupon) {
            return new CouponSummary(
                    coupon.getId(),
                    coupon.getCode(),
                    coupon.getType(),
                    coupon.getDiscountValue(),
                    coupon.getMaxDiscountValue(),
                    coupon.isSingleUse(),
                    coupon.isActive(),
                    coupon.getConditions()
            );
        }
    }
}
