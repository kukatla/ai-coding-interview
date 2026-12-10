package com.ecommerce.coupon.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.coupon.dto.CheckCouponEligibilityResponse;
import com.ecommerce.coupon.exception.GlobalExceptionHandler;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.service.CouponEligibilityService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CouponEligibilityController.class)
@Import(GlobalExceptionHandler.class)
class CouponEligibilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CouponEligibilityService couponEligibilityService;

    @Test
    void checkEligibilityOnSpecPathReturnsEligibleResponse() throws Exception {
        CheckCouponEligibilityResponse response = CheckCouponEligibilityResponse.eligible(
                "FLAT10",
                1L,
                10L,
                new BigDecimal("1200.00"),
                new BigDecimal("100.00"),
                new BigDecimal("1100.00"));

        when(couponEligibilityService.checkEligibility(eq(10L), eq(1L), any())).thenReturn(response);

        String payload = """
                {
                  "coupon": "FLAT10",
                  "cart_id": 1
                }
                """;

        mockMvc.perform(post("/api/v1/users/10/cart/1/checkCouponElibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.coupon_code").value("FLAT10"))
                .andExpect(jsonPath("$.cart_id").value(1))
                .andExpect(jsonPath("$.user_id").value(10))
                .andExpect(jsonPath("$.cart_total").value(1200.00))
                .andExpect(jsonPath("$.discount_amount").value(100.00))
                .andExpect(jsonPath("$.final_amount").value(1100.00));
    }

    @Test
    void checkEligibilityReturnsIneligibleResponseWhenConditionsNotMet() throws Exception {
        CheckCouponEligibilityResponse response = CheckCouponEligibilityResponse.ineligible(
                "FLAT10",
                1L,
                10L,
                new BigDecimal("430.00"),
                "Cart total value 430.00 is below minimum required cart value 1000");

        when(couponEligibilityService.checkEligibility(eq(10L), eq(1L), any())).thenReturn(response);

        String payload = """
                {
                  "coupon": "FLAT10",
                  "cart_id": 1
                }
                """;

        mockMvc.perform(post("/api/v1/users/10/cart/1/checkCouponEligibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.discount_amount").value(0.00))
                .andExpect(jsonPath("$.final_amount").value(430.00));
    }

    @Test
    void checkEligibilityReturnsNotFoundWhenCouponMissing() throws Exception {
        when(couponEligibilityService.checkEligibility(eq(10L), eq(1L), any()))
                .thenThrow(new ResourceNotFoundException("Coupon not found with code: UNKNOWN"));

        String payload = """
                {
                  "coupon": "UNKNOWN",
                  "cart_id": 1
                }
                """;

        mockMvc.perform(post("/api/v1/users/10/cart/1/checkCouponElibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Resource not found"))
                .andExpect(jsonPath("$.errors[0]").value("Coupon not found with code: UNKNOWN"));
    }

    @Test
    void checkEligibilityReturnsBadRequestWhenCouponBlank() throws Exception {
        String payload = """
                {
                  "coupon": "",
                  "cart_id": 1
                }
                """;

        mockMvc.perform(post("/api/v1/users/10/cart/1/checkCouponElibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
