package com.ecommerce.coupon.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.coupon.dto.CreateCartResponse;
import com.ecommerce.coupon.dto.CreateCartResponse.CartItemSummary;
import com.ecommerce.coupon.dto.CreateCartResponse.CartSummary;
import com.ecommerce.coupon.dto.ResponseStatus;
import com.ecommerce.coupon.exception.GlobalExceptionHandler;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.service.CartService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CartController.class)
@Import(GlobalExceptionHandler.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @Test
    void createCartReturnsCreatedSuccessResponse() throws Exception {
        CreateCartResponse response = new CreateCartResponse(
                ResponseStatus.SUCCESS,
                "Cart created successfully",
                new CartSummary(
                        1L,
                        10L,
                        List.of(
                                new CartItemSummary(1L, "Amul Milk", new BigDecimal("60.00"), 1, new BigDecimal("60.00")),
                                new CartItemSummary(2L, "Amul Butter", new BigDecimal("250.00"), 3, new BigDecimal("750.00"))
                        ),
                        new BigDecimal("810.00")
                ),
                null
        );

        when(cartService.createCart(eq(10L), any())).thenReturn(response);

        String payload = """
                {
                  "cart": [
                    { "product_id": 1 },
                    { "product_id": 2, "quantity": 3 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/users/10/v1/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Cart created successfully"))
                .andExpect(jsonPath("$.cart.cart_id").value(1))
                .andExpect(jsonPath("$.cart.user_id").value(10))
                .andExpect(jsonPath("$.cart.items[0].product_id").value(1))
                .andExpect(jsonPath("$.cart.items[0].quantity").value(1))
                .andExpect(jsonPath("$.cart.items[1].quantity").value(3))
                .andExpect(jsonPath("$.cart.total_value").value(810.00))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void createCartReturnsNotFoundFailureResponseWhenResourceMissing() throws Exception {
        when(cartService.createCart(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("User not found with id: 99"));

        String payload = """
                {
                  "cart": [
                    { "product_id": 1 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/users/99/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Resource not found"))
                .andExpect(jsonPath("$.errors[0]").value("User not found with id: 99"))
                .andExpect(jsonPath("$.cart").doesNotExist());
    }

    @Test
    void createCartReturnsBadRequestFailureResponseOnInvalidQuantity() throws Exception {
        String payload = """
                {
                  "cart": [
                    { "product_id": 1, "quantity": 0 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/users/10/v1/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILURE"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0]").exists());
    }
}
