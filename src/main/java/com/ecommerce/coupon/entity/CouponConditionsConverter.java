package com.ecommerce.coupon.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA AttributeConverter serializing {@link CouponConditions} to and from JSON text.
 */
@Converter
public class CouponConditionsConverter implements AttributeConverter<CouponConditions, String> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(CouponConditions attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(attribute);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize CouponConditions to JSON", ex);
        }
    }

    @Override
    public CouponConditions convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new CouponConditions();
        }
        try {
            return OBJECT_MAPPER.readValue(dbData, CouponConditions.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to deserialize CouponConditions from JSON", ex);
        }
    }
}
