package com.hackerrank.challenge.util;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CsvParserTest {

    @Test
    void parsesHeadersAndRows() throws Exception {
        String csv = """
                name,status
                Cat A,ENABLED
                Cat B,DISABLED
                """;
        List<Map<String, String>> rows = CsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0)).containsEntry("name", "Cat A").containsEntry("status", "ENABLED");
        assertThat(rows.get(1).get("status")).isEqualTo("DISABLED");
    }

    @Test
    void parsesQuotedCommas() throws Exception {
        String csv = """
                sku,name,price
                SKU-1,"Produto, especial",10.5
                """;
        List<Map<String, String>> rows = CsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).get("name")).isEqualTo("Produto, especial");
    }
}
