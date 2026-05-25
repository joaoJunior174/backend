package com.hackerrank.challenge.model.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemTypeTest {

    @Test
    void priorityOrderMatchesSpecification() {
        assertThat(ProblemType.PAYMENT_ISSUE.getPriority()).isLessThan(ProblemType.WRONG_ITEM.getPriority());
        assertThat(ProblemType.OTHER.getPriority()).isEqualTo(6);
    }
}
