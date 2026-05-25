package com.sellerdashboard.specification;

import com.sellerdashboard.model.SalesOrder;
import com.sellerdashboard.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderSpecificationTest {

    @Test
    void buildsSpecificationForSellerAndStatus() {
        Specification<SalesOrder> spec = OrderSpecification.withFilter(
                1001L,
                List.of(OrderStatus.PROCESSING),
                List.of(),
                null,
                null,
                null,
                null);
        assertThat(spec).isNotNull();
    }
}
