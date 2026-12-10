package com.ecommerce.coupon.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request payload for creating a shopping cart with product items.
 */
public record CreateCartRequest(
        @NotEmpty(message = "cart must contain at least one item")
        @Valid
        @JsonProperty("cart")
        List<CartItemRequest> cart
) {

    /**
     * Individual item entry in a cart creation request.
     */
    public record CartItemRequest(
            @NotNull(message = "product_id is required")
            @JsonProperty("product_id")
            Long productId,

            @Min(value = 1, message = "quantity must be at least 1")
            @JsonProperty("quantity")
            Integer quantity
    ) {
        public int resolvedQuantity() {
            return quantity != null ? quantity : 1;
        }
    }
}
