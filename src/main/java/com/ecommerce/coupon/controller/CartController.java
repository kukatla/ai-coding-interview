package com.ecommerce.coupon.controller;

import com.ecommerce.coupon.dto.CreateCartRequest;
import com.ecommerce.coupon.dto.CreateCartResponse;
import com.ecommerce.coupon.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing shopping cart endpoints.
 */
@RestController
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Creates a cart for a user with the requested product IDs and optional quantities.
     */
    @PostMapping({"/api/users/{userId}/v1/cart", "/api/v1/users/{userId}/cart"})
    public ResponseEntity<CreateCartResponse> createCart(
            @PathVariable Long userId,
            @Valid @RequestBody CreateCartRequest request) {
        CreateCartResponse response = cartService.createCart(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
