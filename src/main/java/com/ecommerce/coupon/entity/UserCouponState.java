package com.ecommerce.coupon.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/**
 * Usage state of a {@link Coupon} for a specific {@link User}.
 */
public enum UserCouponState {
    AVAILABLE,
    USED;

    @JsonCreator
    public static UserCouponState fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("User coupon state must not be null or blank");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (UserCouponState state : values()) {
            if (state.name().equals(normalized)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unsupported user coupon state: " + value);
    }

    @JsonValue
    public String toJson() {
        return name().toLowerCase(Locale.ROOT);
    }
}
