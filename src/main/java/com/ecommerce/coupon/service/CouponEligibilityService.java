package com.ecommerce.coupon.service;

import com.ecommerce.coupon.dto.CheckCouponEligibilityRequest;
import com.ecommerce.coupon.dto.CheckCouponEligibilityResponse;
import com.ecommerce.coupon.entity.Cart;
import com.ecommerce.coupon.entity.CartItem;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.entity.Product;
import com.ecommerce.coupon.entity.User;
import com.ecommerce.coupon.entity.UserCouponState;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.repository.CartRepository;
import com.ecommerce.coupon.repository.CouponRepository;
import com.ecommerce.coupon.repository.UserCouponRepository;
import com.ecommerce.coupon.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Evaluates whether a coupon is eligible for a user's cart and computes the applicable discount.
 */
@Service
public class CouponEligibilityService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CouponRepository couponRepository;
    private final UserCouponRepository userCouponRepository;

    public CouponEligibilityService(
            UserRepository userRepository,
            CartRepository cartRepository,
            CouponRepository couponRepository,
            UserCouponRepository userCouponRepository) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.couponRepository = couponRepository;
        this.userCouponRepository = userCouponRepository;
    }

    /**
     * Checks coupon eligibility for the given user and cart, evaluating {@code cart_attributes} conditions.
     */
    @Transactional(readOnly = true)
    public CheckCouponEligibilityResponse checkEligibility(
            Long userId,
            Long cartId,
            CheckCouponEligibilityRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(cartId, "cartId must not be null");
        Objects.requireNonNull(request, "request must not be null");

        if (request.cartId() != null && !request.cartId().equals(cartId)) {
            throw new IllegalArgumentException(
                    "Path cart_id " + cartId + " does not match request cart_id " + request.cartId());
        }

        String couponCode = request.coupon() == null ? null : request.coupon().trim();
        if (couponCode == null || couponCode.isBlank()) {
            throw new IllegalArgumentException("coupon must not be blank");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found with id: " + cartId));

        if (!Objects.equals(cart.getUser().getId(), user.getId())) {
            throw new IllegalArgumentException("Cart " + cartId + " does not belong to user " + userId);
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(couponCode)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with code: " + couponCode));

        BigDecimal cartTotal = cart.getTotalValue().setScale(2, RoundingMode.HALF_UP);

        if (!coupon.isActive()) {
            return CheckCouponEligibilityResponse.ineligible(
                    coupon.getCode(), cartId, userId, cartTotal, "Coupon is not active");
        }

        if (cart.getItems().isEmpty()) {
            return CheckCouponEligibilityResponse.ineligible(
                    coupon.getCode(), cartId, userId, cartTotal, "Cart has no items");
        }

        if (coupon.isSingleUse() && isAlreadyUsedByUser(userId, coupon.getId())) {
            return CheckCouponEligibilityResponse.ineligible(
                    coupon.getCode(),
                    cartId,
                    userId,
                    cartTotal,
                    "Single-use coupon has already been used by user");
        }

        Optional<String> cartConditionFailure = evaluateCartAttributes(coupon.getConditions(), cartTotal);
        if (cartConditionFailure.isPresent()) {
            return CheckCouponEligibilityResponse.ineligible(
                    coupon.getCode(), cartId, userId, cartTotal, cartConditionFailure.get());
        }

        Optional<String> productConditionFailure = evaluateProductAttributes(coupon.getConditions(), cart);
        if (productConditionFailure.isPresent()) {
            return CheckCouponEligibilityResponse.ineligible(
                    coupon.getCode(), cartId, userId, cartTotal, productConditionFailure.get());
        }

        BigDecimal discountAmount = calculateDiscount(coupon, cartTotal);
        BigDecimal finalAmount = cartTotal.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);

        return CheckCouponEligibilityResponse.eligible(
                coupon.getCode(), cartId, userId, cartTotal, discountAmount, finalAmount);
    }

    private boolean isAlreadyUsedByUser(Long userId, Long couponId) {
        return userCouponRepository.findByUserIdAndCouponId(userId, couponId)
                .map(userCoupon -> userCoupon.getState() == UserCouponState.USED)
                .orElse(false);
    }

    Optional<String> evaluateCartAttributes(CouponConditions conditions, BigDecimal cartTotal) {
        if (conditions == null) {
            return Optional.empty();
        }
        Optional<BigDecimal> minCartValueOpt = conditions.getMinCartValue();
        if (minCartValueOpt.isPresent()) {
            BigDecimal minCartValue = minCartValueOpt.get();
            if (cartTotal.compareTo(minCartValue) < 0) {
                return Optional.of("Cart total value " + cartTotal
                        + " is below minimum required cart value " + minCartValue);
            }
        }
        return Optional.empty();
    }

    Optional<String> evaluateProductAttributes(CouponConditions conditions, Cart cart) {
        if (conditions == null || conditions.getProductAttributes().isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> requiredAttributes = conditions.getProductAttributes();
        boolean anyProductMatches = cart.getItems().stream()
                .map(CartItem::getProduct)
                .anyMatch(product -> matchesAllAttributes(product, requiredAttributes));

        if (!anyProductMatches) {
            return Optional.of("No product in cart matches required product_attributes: " + requiredAttributes);
        }
        return Optional.empty();
    }

    private static boolean matchesAllAttributes(Product product, Map<String, Object> requiredAttributes) {
        for (Map.Entry<String, Object> entry : requiredAttributes.entrySet()) {
            Object expectedRaw = entry.getValue();
            if (expectedRaw == null) {
                continue;
            }
            Optional<String> actual = product.getAttribute(entry.getKey());
            if (actual.isEmpty()) {
                return false;
            }
            if (!actual.get().trim().equalsIgnoreCase(expectedRaw.toString().trim())) {
                return false;
            }
        }
        return true;
    }

    BigDecimal calculateDiscount(Coupon coupon, BigDecimal cartTotal) {
        BigDecimal rawDiscount = switch (coupon.getType()) {
            case FLAT -> coupon.getDiscountValue();
            case PERCENTAGE -> cartTotal.multiply(coupon.getDiscountValue())
                    .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        };

        BigDecimal capped = rawDiscount;
        if (coupon.getMaxDiscountValue() != null) {
            capped = capped.min(coupon.getMaxDiscountValue());
        }
        return capped.min(cartTotal).setScale(2, RoundingMode.HALF_UP);
    }
}
