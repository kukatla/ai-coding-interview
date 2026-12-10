package com.ecommerce.coupon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecommerce.coupon.dto.CreateCouponRequest;
import com.ecommerce.coupon.dto.CreateCouponResponse;
import com.ecommerce.coupon.dto.ResponseStatus;
import com.ecommerce.coupon.entity.Coupon;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.exception.DuplicateResourceException;
import com.ecommerce.coupon.repository.CouponRepository;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    private CouponService couponService;

    @BeforeEach
    void setUp() {
        couponService = new CouponService(couponRepository);
    }

    @Test
    void createCouponPersistsFlatCouponWithConditions() {
        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 1000),
                Map.of("vendor", "amul"),
                Map.of("region", "Bangalore"));

        when(couponRepository.existsByCodeIgnoreCase("FLAT10")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });

        CreateCouponRequest request = new CreateCouponRequest(
                "FLAT10",
                CouponType.FLAT,
                new BigDecimal("10"),
                new BigDecimal("500"),
                true,
                null,
                conditions);

        CreateCouponResponse response = couponService.createCoupon(request);

        assertEquals(ResponseStatus.SUCCESS, response.status());
        assertEquals(1L, response.coupon().couponId());
        assertEquals("FLAT10", response.coupon().code());
        assertEquals(CouponType.FLAT, response.coupon().type());
        assertEquals(new BigDecimal("10"), response.coupon().discountValue());
        assertEquals(new BigDecimal("500"), response.coupon().maxDiscountValue());
        assertTrue(response.coupon().singleUse());
        assertTrue(response.coupon().active());
        assertEquals("amul", response.coupon().conditions().getProductAttributes().get("vendor"));
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void createCouponDefaultsOptionalFlags() {
        when(couponRepository.existsByCodeIgnoreCase("SAVE20")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 2L);
            return saved;
        });

        CreateCouponRequest request = new CreateCouponRequest(
                "SAVE20",
                CouponType.PERCENTAGE,
                new BigDecimal("20"),
                new BigDecimal("500"),
                null,
                null,
                null);

        CreateCouponResponse response = couponService.createCoupon(request);

        assertFalse(response.coupon().singleUse());
        assertTrue(response.coupon().active());
    }

    @Test
    void createCouponRejectsDuplicateCode() {
        when(couponRepository.existsByCodeIgnoreCase("FLAT10")).thenReturn(true);

        CreateCouponRequest request = new CreateCouponRequest(
                "FLAT10",
                CouponType.FLAT,
                new BigDecimal("100"),
                null,
                false,
                true,
                null);

        assertThrows(DuplicateResourceException.class, () -> couponService.createCoupon(request));
    }

    @Test
    void createCouponRejectsPercentageGreaterThanHundred() {
        when(couponRepository.existsByCodeIgnoreCase("BAD120")).thenReturn(false);

        CreateCouponRequest request = new CreateCouponRequest(
                "BAD120",
                CouponType.PERCENTAGE,
                new BigDecimal("120"),
                new BigDecimal("500"),
                false,
                true,
                null);

        assertThrows(IllegalArgumentException.class, () -> couponService.createCoupon(request));
    }

    @Test
    void createCouponRejectsNegativeMinCartValue() {
        when(couponRepository.existsByCodeIgnoreCase("NEG")).thenReturn(false);

        CouponConditions invalidConditions = new CouponConditions(
                Map.of("min_cart_value", -50),
                Map.of(),
                Map.of());

        CreateCouponRequest request = new CreateCouponRequest(
                "NEG",
                CouponType.FLAT,
                new BigDecimal("50"),
                null,
                false,
                true,
                invalidConditions);

        assertThrows(IllegalArgumentException.class, () -> couponService.createCoupon(request));
    }
}
