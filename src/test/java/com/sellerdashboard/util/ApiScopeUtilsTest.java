package com.sellerdashboard.util;

import com.sellerdashboard.model.enums.ApiScope;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ApiScopeUtilsTest {

    @Test
    void toCsvAndFromCsvRoundTrip() {
        String csv = ApiScopeUtils.toCsv(List.of(ApiScope.BUYER_MESSAGING));
        assertThat(csv).isEqualTo("BUYER_MESSAGING");
        assertThat(ApiScopeUtils.fromCsv(csv)).containsExactly(ApiScope.BUYER_MESSAGING);
    }

    @Test
    void fromCsvBlankReturnsEmpty() {
        assertThat(ApiScopeUtils.fromCsv(null)).isEmpty();
        assertThat(ApiScopeUtils.fromCsv("  ")).isEmpty();
    }
}
