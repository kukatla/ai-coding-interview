package com.ecommerce.coupon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.ecommerce.coupon.dto.CheckCouponEligibilityRequest;
import com.ecommerce.coupon.dto.CheckCouponEligibilityResponse;
import com.ecommerce.coupon.dto.ResponseStatus;
import com.ecommerce.coupon.entity.Cart;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.entity.Product;
import com.ecommerce.coupon.entity.User;
import com.ecommerce.coupon.entity.UserCoupon;
import com.ecommerce.coupon.entity.UserCouponState;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.repository.CartRepository;
import com.ecommerce.coupon.repository.CouponRepository;
import com.ecommerce.coupon.repository.UserCouponRepository;
import com.ecommerce.coupon.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CouponEligibilityServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private UserCouponRepository userCouponRepository;

    private CouponEligibilityService eligibilityService;

    private User user;
    private Product milk;
    private Cart cart;

    @BeforeEach
    void setUp() {
        eligibilityService = new CouponEligibilityService(
                userRepository, cartRepository, couponRepository, userCouponRepository);

        user = new User("Asha", "asha@example.com", "Mumbai", true);
        ReflectionTestUtils.setField(user, "id", 1L);

        milk = new Product("Milk", new BigDecimal("500.00"), "amul", "dairy");
        ReflectionTestUtils.setField(milk, "id", 10L);

        cart = new Cart(user);
        ReflectionTestUtils.setField(cart, "id", 100L);
        cart.addItem(milk, 2); // total = 1000.00
    }

    @Test
    void eligibleWhenCartAndProductAttributesMatchRegardlessOfUserAttributes() {
        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 1000),
                Map.of("vendor", "amul"),
                Map.of("region", "Bangalore"));
        Coupon coupon = new Coupon(
                "FLAT100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("500"),
                false,
                conditions);
        ReflectionTestUtils.setField(coupon, "id", 5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("FLAT100")).thenReturn(Optional.of(coupon));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("FLAT100", 100L));

        assertEquals(ResponseStatus.SUCCESS, response.status());
        assertTrue(response.eligible());
        assertEquals(new BigDecimal("1000.00"), response.cartTotal());
        assertEquals(new BigDecimal("100.00"), response.discountAmount());
        assertEquals(new BigDecimal("900.00"), response.finalAmount());
    }

    @Test
    void ineligibleWhenNoProductMatchesVendorAmulCondition() {
        Product bread = new Product("Whole Wheat Bread", new BigDecimal("500.00"), "britannia", "bakery");
        ReflectionTestUtils.setField(bread, "id", 11L);
        Cart nonAmulCart = new Cart(user);
        ReflectionTestUtils.setField(nonAmulCart, "id", 102L);
        nonAmulCart.addItem(bread, 2); // total = 1000.00, meets min_cart_value but wrong vendor

        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 500),
                Map.of("vendor", "amul"),
                Map.of());
        Coupon coupon = new Coupon(
                "AMUL100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("100"),
                false,
                conditions);
        ReflectionTestUtils.setField(coupon, "id", 12L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(102L)).thenReturn(Optional.of(nonAmulCart));
        when(couponRepository.findByCodeIgnoreCase("AMUL100")).thenReturn(Optional.of(coupon));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 102L, new CheckCouponEligibilityRequest("AMUL100", 102L));

        assertEquals(ResponseStatus.SUCCESS, response.status());
        assertFalse(response.eligible());
        assertEquals(new BigDecimal("0.00"), response.discountAmount());
        assertEquals(new BigDecimal("1000.00"), response.finalAmount());
        assertTrue(response.message().contains("product_attributes"));
    }

    @Test
    void eligibleWhenCartContainsAtLeastOneMatchingAmulProduct() {
        Product bread = new Product("Whole Wheat Bread", new BigDecimal("100.00"), "britannia", "bakery");
        ReflectionTestUtils.setField(bread, "id", 11L);
        Cart mixedCart = new Cart(user);
        ReflectionTestUtils.setField(mixedCart, "id", 103L);
        mixedCart.addItem(bread, 1);
        mixedCart.addItem(milk, 1); // amul vendor

        CouponConditions conditions = new CouponConditions(
                Map.of(),
                Map.of("vendor", "amul"),
                Map.of());
        Coupon coupon = new Coupon(
                "AMUL50",
                CouponType.FLAT,
                new BigDecimal("50"),
                new BigDecimal("50"),
                false,
                conditions);
        ReflectionTestUtils.setField(coupon, "id", 13L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(103L)).thenReturn(Optional.of(mixedCart));
        when(couponRepository.findByCodeIgnoreCase("AMUL50")).thenReturn(Optional.of(coupon));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 103L, new CheckCouponEligibilityRequest("AMUL50", 103L));

        assertTrue(response.eligible());
        assertEquals(new BigDecimal("50.00"), response.discountAmount());
        assertEquals(new BigDecimal("550.00"), response.finalAmount());
    }

    @Test
    void ineligibleWhenCartTotalBelowMinCartValue() {
        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 1500),
                Map.of(),
                Map.of());
        Coupon coupon = new Coupon(
                "BIGCART",
                CouponType.FLAT,
                new BigDecimal("200"),
                null,
                false,
                conditions);
        ReflectionTestUtils.setField(coupon, "id", 6L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("BIGCART")).thenReturn(Optional.of(coupon));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("BIGCART", null));

        assertFalse(response.eligible());
        assertEquals(new BigDecimal("0.00"), response.discountAmount());
        assertEquals(new BigDecimal("1000.00"), response.finalAmount());
        assertTrue(response.message().contains("below minimum required cart value"));
    }

    @Test
    void percentageCouponAppliesMaxDiscountCap() {
        Coupon coupon = new Coupon(
                "SAVE30",
                CouponType.PERCENTAGE,
                new BigDecimal("30"),
                new BigDecimal("150"),
                false,
                new CouponConditions());
        ReflectionTestUtils.setField(coupon, "id", 7L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("SAVE30")).thenReturn(Optional.of(coupon));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("SAVE30", 100L));

        assertTrue(response.eligible());
        assertEquals(new BigDecimal("150.00"), response.discountAmount());
        assertEquals(new BigDecimal("850.00"), response.finalAmount());
    }

    @Test
    void ineligibleWhenSingleUseCouponAlreadyUsed() {
        Coupon coupon = new Coupon(
                "ONCE",
                CouponType.FLAT,
                new BigDecimal("50"),
                null,
                true,
                new CouponConditions());
        ReflectionTestUtils.setField(coupon, "id", 8L);

        UserCoupon usedRecord = new UserCoupon(user, coupon);
        usedRecord.markUsed(Instant.parse("2026-12-10T10:00:00Z"));
        assertEquals(UserCouponState.USED, usedRecord.getState());

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("ONCE")).thenReturn(Optional.of(coupon));
        when(userCouponRepository.findByUserIdAndCouponId(1L, 8L)).thenReturn(Optional.of(usedRecord));

        CheckCouponEligibilityResponse response = eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("ONCE", 100L));

        assertFalse(response.eligible());
        assertEquals("Single-use coupon has already been used by user", response.message());
    }

    @Test
    void ineligibleWhenCouponInactiveOrCartEmpty() {
        Coupon inactive = new Coupon(
                "OLD",
                CouponType.FLAT,
                new BigDecimal("50"),
                null,
                false,
                new CouponConditions());
        inactive.setActive(false);
        ReflectionTestUtils.setField(inactive, "id", 9L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("OLD")).thenReturn(Optional.of(inactive));

        CheckCouponEligibilityResponse inactiveResp = eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("OLD", 100L));
        assertFalse(inactiveResp.eligible());
        assertEquals("Coupon is not active", inactiveResp.message());

        Cart emptyCart = new Cart(user);
        ReflectionTestUtils.setField(emptyCart, "id", 101L);
        Coupon active = new Coupon(
                "LIVE",
                CouponType.FLAT,
                new BigDecimal("50"),
                null,
                false,
                new CouponConditions());
        ReflectionTestUtils.setField(active, "id", 11L);

        when(cartRepository.findById(101L)).thenReturn(Optional.of(emptyCart));
        when(couponRepository.findByCodeIgnoreCase("LIVE")).thenReturn(Optional.of(active));

        CheckCouponEligibilityResponse emptyResp = eligibilityService.checkEligibility(
                1L, 101L, new CheckCouponEligibilityRequest("LIVE", 101L));
        assertFalse(emptyResp.eligible());
        assertEquals("Cart has no items", emptyResp.message());
    }

    @Test
    void rejectsCartBelongingToAnotherUserAndMismatchedCartId() {
        User anotherUser = new User("Ravi", "ravi@example.com", "Bangalore", false);
        ReflectionTestUtils.setField(anotherUser, "id", 2L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(anotherUser));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));

        assertThrows(IllegalArgumentException.class, () -> eligibilityService.checkEligibility(
                2L, 100L, new CheckCouponEligibilityRequest("FLAT100", 100L)));

        assertThrows(IllegalArgumentException.class, () -> eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("FLAT100", 999L)));
    }

    @Test
    void throwsNotFoundWhenCouponDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findById(100L)).thenReturn(Optional.of(cart));
        when(couponRepository.findByCodeIgnoreCase("MISSING")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> eligibilityService.checkEligibility(
                1L, 100L, new CheckCouponEligibilityRequest("MISSING", 100L)));
    }
}
