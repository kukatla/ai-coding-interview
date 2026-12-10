package com.ecommerce.coupon.dto;

import com.ecommerce.coupon.entity.Cart;
import com.ecommerce.coupon.entity.CartItem;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * JSON response payload for cart creation operations, representing either success or failure.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateCartResponse(
        @JsonProperty("status") ResponseStatus status,
        @JsonProperty("message") String message,
        @JsonProperty("cart") CartSummary cart,
        @JsonProperty("errors") List<String> errors
) {

    public static CreateCartResponse success(Cart savedCart) {
        Objects.requireNonNull(savedCart, "Saved cart must not be null");
        return new CreateCartResponse(
                ResponseStatus.SUCCESS,
                "Cart created successfully",
                CartSummary.from(savedCart),
                null
        );
    }

    public static CreateCartResponse failure(String message, List<String> errors) {
        return new CreateCartResponse(
                ResponseStatus.FAILURE,
                message,
                null,
                errors == null || errors.isEmpty() ? List.of(message) : List.copyOf(errors)
        );
    }

    /**
     * Summary of a created cart and its line items.
     */
    public record CartSummary(
            @JsonProperty("cart_id") Long cartId,
            @JsonProperty("user_id") Long userId,
            @JsonProperty("items") List<CartItemSummary> items,
            @JsonProperty("total_value") BigDecimal totalValue
    ) {
        public static CartSummary from(Cart cart) {
            List<CartItemSummary> itemSummaries = cart.getItems().stream()
                    .map(CartItemSummary::from)
                    .toList();
            return new CartSummary(
                    cart.getId(),
                    cart.getUser().getId(),
                    itemSummaries,
                    cart.getTotalValue()
            );
        }
    }

    /**
     * Summary of an individual line item inside a created cart.
     */
    public record CartItemSummary(
            @JsonProperty("product_id") Long productId,
            @JsonProperty("product_name") String productName,
            @JsonProperty("unit_price") BigDecimal unitPrice,
            @JsonProperty("quantity") int quantity,
            @JsonProperty("line_total") BigDecimal lineTotal
    ) {
        public static CartItemSummary from(CartItem item) {
            return new CartItemSummary(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getQuantity(),
                    item.getLineTotal()
            );
        }
    }
}
