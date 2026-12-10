package com.ecommerce.coupon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a promotional coupon with discount rules and attribute-based eligibility conditions.
 */
@Entity
@Table(name = "coupons")
public class Coupon extends BaseEntity {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private CouponType type;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "max_discount_value", precision = 12, scale = 2)
    private BigDecimal maxDiscountValue;

    @Column(name = "single_use", nullable = false)
    private boolean singleUse;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Convert(converter = CouponConditionsConverter.class)
    @Column(name = "conditions", columnDefinition = "TEXT")
    private CouponConditions conditions = new CouponConditions();

    protected Coupon() {
    }

    public Coupon(
            String code,
            CouponType type,
            BigDecimal discountValue,
            BigDecimal maxDiscountValue,
            boolean singleUse,
            CouponConditions conditions) {
        setCode(code);
        setType(type);
        setDiscountValue(discountValue);
        setMaxDiscountValue(maxDiscountValue);
        this.singleUse = singleUse;
        setConditions(conditions);
        validateDiscountRange();
    }

    private void validateDiscountRange() {
        if (this.type == CouponType.PERCENTAGE && this.discountValue.compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100");
        }
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        this.code = code.trim();
    }

    public CouponType getType() {
        return type;
    }

    public void setType(CouponType type) {
        this.type = Objects.requireNonNull(type, "Coupon type must not be null");
        if (this.discountValue != null) {
            validateDiscountRange();
        }
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        if (discountValue == null || discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount value must be greater than zero");
        }
        this.discountValue = discountValue;
        if (this.type != null) {
            validateDiscountRange();
        }
    }

    public BigDecimal getMaxDiscountValue() {
        return maxDiscountValue;
    }

    public void setMaxDiscountValue(BigDecimal maxDiscountValue) {
        if (maxDiscountValue != null && maxDiscountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Max discount value must be greater than zero");
        }
        this.maxDiscountValue = maxDiscountValue;
    }

    public boolean isSingleUse() {
        return singleUse;
    }

    public void setSingleUse(boolean singleUse) {
        this.singleUse = singleUse;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public CouponConditions getConditions() {
        return conditions;
    }

    public void setConditions(CouponConditions conditions) {
        this.conditions = conditions == null ? new CouponConditions() : conditions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coupon other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
