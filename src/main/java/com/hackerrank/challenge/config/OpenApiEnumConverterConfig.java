package com.hackerrank.challenge.config;

import com.hackerrank.challenge.model.OrderState;
import com.hackerrank.challenge.model.OrderStatus;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class OpenApiEnumConverterConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new OrderStatusQueryConverter());
        registry.addConverter(new OrderStateQueryConverter());
    }

    private static final class OrderStatusQueryConverter implements Converter<String, OrderStatus> {
        @Override
        public OrderStatus convert(String source) {
            if (source == null || source.isBlank()) {
                return null;
            }
            return OrderStatus.fromValue(source.trim());
        }
    }

    private static final class OrderStateQueryConverter implements Converter<String, OrderState> {
        @Override
        public OrderState convert(String source) {
            if (source == null || source.isBlank()) {
                return null;
            }
            return OrderState.fromValue(source.trim());
        }
    }
}
