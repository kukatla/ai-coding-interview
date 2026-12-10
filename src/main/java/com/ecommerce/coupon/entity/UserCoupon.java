package com.ecommerce.coupon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;

/**
 * Tracks a user's usage state and redemption count for a specific coupon.
 */
@Entity
@Table(
        name = "user_coupons",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_user_coupons_user_coupon", columnNames = {"user_id", "coupon_id"})
        }
)
public class UserCoupon extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 32)
    private UserCouponState state = UserCouponState.AVAILABLE;

    @Min(0)
    @Column(name = "used_counter", nullable = false)
    private int usedCounter = 0;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    protected UserCoupon() {
    }

    public UserCoupon(User user, Coupon coupon) {
        this.user = Objects.requireNonNull(user, "User must not be null");
        this.coupon = Objects.requireNonNull(coupon, "Coupon must not be null");
    }

    /**
     * Marks this coupon as used by the user at the given timestamp, enforcing single-use rules.
     */
    public void markUsed(Instant usedAt) {
        Objects.requireNonNull(usedAt, "Usage timestamp must not be null");
        if (coupon.isSingleUse() && this.state == UserCouponState.USED) {
            throw new IllegalStateException(
                    "Single-use coupon '" + coupon.getCode() + "' has already been used by user");
        }
        this.state = UserCouponState.USED;
        this.usedCounter += 1;
        this.lastUsedAt = usedAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public UserCouponState getState() {
        return state;
    }

    public void setState(UserCouponState state) {
        this.state = Objects.requireNonNull(state, "State must not be null");
    }

    public int getUsedCounter() {
        return usedCounter;
    }

    public void setUsedCounter(int usedCounter) {
        if (usedCounter < 0) {
            throw new IllegalArgumentException("Used counter must be non-negative");
        }
        this.usedCounter = usedCounter;
    }

    public Instant getLastUsedAt() {
        return lastUsedAt;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserCoupon other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
