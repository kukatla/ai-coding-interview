package com.ecommerce.coupon.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/**
 * Supported discount calculation strategies for a coupon.
 */
public enum CouponType {
    FLAT,
    PERCENTAGE;

    @JsonCreator
    public static CouponType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Coupon type must not be null or blank");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (CouponType type : values()) {
            if (type.name().equals(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unsupported coupon type: " + value);
    }

    @JsonValue
    public String toJson() {
        return name().toLowerCase(Locale.ROOT);
    }
}
