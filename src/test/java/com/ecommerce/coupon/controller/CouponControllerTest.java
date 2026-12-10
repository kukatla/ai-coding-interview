package com.ecommerce.coupon.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.coupon.dto.CreateCouponResponse;
import com.ecommerce.coupon.dto.CreateCouponResponse.CouponSummary;
import com.ecommerce.coupon.dto.ResponseStatus;
import com.ecommerce.coupon.entity.CouponConditions;
import com.ecommerce.coupon.entity.CouponType;
import com.ecommerce.coupon.exception.DuplicateResourceException;
import com.ecommerce.coupon.exception.GlobalExceptionHandler;
import com.ecommerce.coupon.service.CouponService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CouponController.class)
@Import(GlobalExceptionHandler.class)
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CouponService couponService;

    @Test
    void createCouponReturnsCreatedSuccessResponse() throws Exception {
        CouponConditions conditions = new CouponConditions(
                Map.of("min_cart_value", 1000),
                Map.of("vendor", "amul"),
                Map.of("region", "Bangalore"));

        CreateCouponResponse response = new CreateCouponResponse(
                ResponseStatus.SUCCESS,
                "Coupon created successfully",
                new CouponSummary(
                        1L,
                        "FLAT10",
                        CouponType.FLAT,
                        new BigDecimal("10"),
                        new BigDecimal("500"),
                        true,
                        true,
                        conditions),
                null);

        when(couponService.createCoupon(any())).thenReturn(response);

        String payload = """
                {
                  "code": "FLAT10",
                  "type": "flat",
                  "discount_value": 10,
                  "max_discount_value": 500,
                  "single_use": true,
                  "conditions": {
                    "cart_attributes": {
                      "min_cart_value": 1000
                    },
                    "product_attributes": {
                      "vendor": "amul"
                    },
                    "user_attributes": {
                      "region": "Bangalore"
                    }
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Coupon created successfully"))
                .andExpect(jsonPath("$.coupon.coupon_id").value(1))
                .andExpect(jsonPath("$.coupon.code").value("FLAT10"))
                .andExpect(jsonPath("$.coupon.type").value("flat"))
                .andExpect(jsonPath("$.coupon.discount_value").value(10))
                .andExpect(jsonPath("$.coupon.max_discount_value").value(500))
                .andExpect(jsonPath("$.coupon.single_use").value(true))
                .andExpect(jsonPath("$.coupon.conditions.cart_attributes.min_cart_value").value(1000))
                .andExpect(jsonPath("$.coupon.conditions.product_attributes.vendor").value("amul"))
                .andExpect(jsonPath("$.coupon.conditions.user_attributes.region").value("Bangalore"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void createCouponReturnsConflictOnDuplicateCode() throws Exception {
        when(couponService.createCoupon(any()))
                .thenThrow(new DuplicateResourceException("Coupon already exists with code: FLAT10"));

        String payload = """
                {
                  "code": "FLAT10",
                  "type": "flat",
                  "discount_value": 100
                }
                """;

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Duplicate resource"))
                .andExpect(jsonPath("$.errors[0]").value("Coupon already exists with code: FLAT10"))
                .andExpect(jsonPath("$.coupon").doesNotExist());
    }

    @Test
    void createCouponReturnsBadRequestOnValidationFailure() throws Exception {
        String payload = """
                {
                  "code": "",
                  "type": "flat",
                  "discount_value": 0
                }
                """;

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0]").exists());
    }

    @Test
    void createCouponReturnsBadRequestOnUnsupportedCouponType() throws Exception {
        String payload = """
                {
                  "code": "BADTYPE",
                  "type": "bogo",
                  "discount_value": 10
                }
                """;

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.errors[0]").value("Unsupported coupon type: bogo"));
    }
}
