package com.hackerrank.challenge.model.converter;

import com.hackerrank.challenge.model.enums.OrderState;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;

@Converter(autoApply = true)
public class OrderStateConverter implements AttributeConverter<OrderState, String> {

    @Override
    public String convertToDatabaseColumn(OrderState attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public OrderState convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return Arrays.stream(OrderState.values())
                .filter(s -> s.getCode().equalsIgnoreCase(dbData))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown order state: " + dbData));
    }
}
