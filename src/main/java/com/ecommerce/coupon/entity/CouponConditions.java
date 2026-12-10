package com.ecommerce.coupon.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Structured eligibility conditions for a coupon, grouped by cart, product, and user attributes.
 */
public class CouponConditions {

    public static final String KEY_MIN_CART_VALUE = "min_cart_value";

    @JsonProperty("cart_attributes")
    private Map<String, Object> cartAttributes = new LinkedHashMap<>();

    @JsonProperty("product_attributes")
    private Map<String, Object> productAttributes = new LinkedHashMap<>();

    @JsonProperty("user_attributes")
    private Map<String, Object> userAttributes = new LinkedHashMap<>();

    public CouponConditions() {
    }

    public CouponConditions(
            Map<String, Object> cartAttributes,
            Map<String, Object> productAttributes,
            Map<String, Object> userAttributes) {
        setCartAttributes(cartAttributes);
        setProductAttributes(productAttributes);
        setUserAttributes(userAttributes);
    }

    public Map<String, Object> getCartAttributes() {
        return Collections.unmodifiableMap(cartAttributes);
    }

    public void setCartAttributes(Map<String, Object> cartAttributes) {
        this.cartAttributes = copyMap(cartAttributes);
    }

    public Map<String, Object> getProductAttributes() {
        return Collections.unmodifiableMap(productAttributes);
    }

    public void setProductAttributes(Map<String, Object> productAttributes) {
        this.productAttributes = copyMap(productAttributes);
    }

    public Map<String, Object> getUserAttributes() {
        return Collections.unmodifiableMap(userAttributes);
    }

    public void setUserAttributes(Map<String, Object> userAttributes) {
        this.userAttributes = copyMap(userAttributes);
    }

    /**
     * Extracts the minimum cart value requirement from {@code cart_attributes}, if configured.
     */
    @JsonIgnore
    public Optional<BigDecimal> getMinCartValue() {
        Object raw = cartAttributes.get(KEY_MIN_CART_VALUE);
        if (raw == null) {
            return Optional.empty();
        }
        if (raw instanceof BigDecimal decimal) {
            return Optional.of(decimal);
        }
        if (raw instanceof Number number) {
            return Optional.of(new BigDecimal(number.toString()));
        }
        if (raw instanceof String str && !str.isBlank()) {
            try {
                return Optional.of(new BigDecimal(str.trim()));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(
                        "Invalid numeric value for " + KEY_MIN_CART_VALUE + ": " + raw, ex);
            }
        }
        throw new IllegalArgumentException("Unsupported type for " + KEY_MIN_CART_VALUE + ": " + raw);
    }

    private static Map<String, Object> copyMap(Map<String, Object> source) {
        return source == null ? new LinkedHashMap<>() : new LinkedHashMap<>(source);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CouponConditions that)) {
            return false;
        }
        return Objects.equals(cartAttributes, that.cartAttributes)
                && Objects.equals(productAttributes, that.productAttributes)
                && Objects.equals(userAttributes, that.userAttributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cartAttributes, productAttributes, userAttributes);
    }

    @Override
    public String toString() {
        return "CouponConditions{"
                + "cartAttributes=" + cartAttributes
                + ", productAttributes=" + productAttributes
                + ", userAttributes=" + userAttributes
                + '}';
    }
}
