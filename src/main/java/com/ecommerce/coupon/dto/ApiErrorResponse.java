package com.ecommerce.coupon.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Uniform JSON error response payload for failed API requests.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        @JsonProperty("status") ResponseStatus status,
        @JsonProperty("message") String message,
        @JsonProperty("errors") List<String> errors
) {

    public static ApiErrorResponse failure(String message, List<String> errors) {
        return new ApiErrorResponse(
                ResponseStatus.FAILURE,
                message,
                errors == null || errors.isEmpty() ? List.of(message) : List.copyOf(errors)
        );
    }
}
