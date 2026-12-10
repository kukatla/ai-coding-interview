package com.ecommerce.coupon.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CouponEntitiesTest {

    @Test
    void couponConditionsRoundTripViaConverter() {
        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 1000),
                Map.of("vendor", "amul"),
                Map.of("region", "Bangalore"));

        CouponConditionsConverter converter = new CouponConditionsConverter();
        String json = converter.convertToDatabaseColumn(conditions);
        CouponConditions restored = converter.convertToEntityAttribute(json);

        assertEquals(Optional.of(new BigDecimal("1000")), restored.getMinCartValue());
        assertEquals("amul", restored.getProductAttributes().get("vendor"));
        assertEquals("Bangalore", restored.getUserAttributes().get("region"));
    }

    @Test
    void percentageCouponRejectsDiscountOverOneHundred() {
        assertThrows(IllegalArgumentException.class, () -> new Coupon(
                "BAD150",
                CouponType.PERCENTAGE,
                new BigDecimal("150"),
                new BigDecimal("500"),
                false,
                new CouponConditions()));
    }

    @Test
    void cartAggregatesItemsAndComputesTotalValue() {
        User user = new User("Asha", "asha@example.com", "Bangalore", true);
        Product milk = new Product("Milk", new BigDecimal("60.00"), "amul", "dairy");
        Product butter = new Product("Butter", new BigDecimal("250.00"), "amul", "dairy");

        Cart cart = new Cart(user);
        cart.addItem(milk, 2);
        cart.addItem(milk, 1);
        cart.addItem(butter, 1);

        assertEquals(2, cart.getItems().size());
        assertEquals(new BigDecimal("430.00"), cart.getTotalValue());
        assertTrue(cart.removeItem(butter));
        assertFalse(cart.removeItem(butter));
        assertEquals(new BigDecimal("180.00"), cart.getTotalValue());
    }

    @Test
    void userCouponEnforcesSingleUseAndIncrementsCounterForMultiUse() {
        User user = new User("Ravi", "ravi@example.com", "Bangalore", false);
        Coupon singleUse = new Coupon(
                "WELCOME100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("100"),
                true,
                new CouponConditions());
        Coupon multiUse = new Coupon(
                "SAVE10",
                CouponType.PERCENTAGE,
                new BigDecimal("10"),
                new BigDecimal("500"),
                false,
                new CouponConditions());

        Instant now = Instant.parse("2026-12-10T12:00:00Z");

        UserCoupon singleUserCoupon = new UserCoupon(user, singleUse);
        singleUserCoupon.markUsed(now);
        assertEquals(UserCouponState.USED, singleUserCoupon.getState());
        assertEquals(1, singleUserCoupon.getUsedCounter());
        assertThrows(IllegalStateException.class, () -> singleUserCoupon.markUsed(now));

        UserCoupon multiUserCoupon = new UserCoupon(user, multiUse);
        multiUserCoupon.markUsed(now);
        multiUserCoupon.markUsed(now.plusSeconds(60));
        assertEquals(UserCouponState.USED, multiUserCoupon.getState());
        assertEquals(2, multiUserCoupon.getUsedCounter());
    }

    @Test
    void userAndProductResolveFirstClassAndCustomAttributes() {
        User user = new User("Neha", "neha@example.com", "Bangalore", true);
        user.putAttribute("tier", "gold");

        assertEquals(Optional.of("Bangalore"), user.getAttribute("region"));
        assertEquals(Optional.of("true"), user.getAttribute("new_user"));
        assertEquals(Optional.of("gold"), user.getAttribute("tier"));

        Product product = new Product("Cheese", new BigDecimal("120.00"), "amul", "dairy");
        product.putAttribute("organic", "true");

        assertEquals(Optional.of("amul"), product.getAttribute("vendor"));
        assertEquals(Optional.of("dairy"), product.getAttribute("category"));
        assertEquals(Optional.of("true"), product.getAttribute("organic"));
    }
}
