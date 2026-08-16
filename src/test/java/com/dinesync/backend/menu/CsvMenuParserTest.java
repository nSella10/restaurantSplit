package com.dinesync.backend.menu;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvMenuParserTest {

    private final CsvMenuParser parser = new CsvMenuParser();

    @Test
    void parsesCategoryNameDescriptionAndPriceColumns() {
        String csv = """
                category,name,description,price
                Starters,Fries,Crispy fries,12.50
                Starters,Salad,Fresh salad,18
                Mains,Burger,Beef burger,45.90
                """;

        List<CsvMenuParser.ParsedRow> rows = parser.parse(toStream(csv));

        assertThat(rows).hasSize(3);
        assertThat(rows.get(0).category()).isEqualTo("Starters");
        assertThat(rows.get(0).name()).isEqualTo("Fries");
        assertThat(rows.get(0).price()).isEqualByComparingTo("12.50");
        assertThat(rows.get(2).category()).isEqualTo("Mains");
    }

    @Test
    void descriptionColumnIsOptional() {
        String csv = """
                category,name,price
                Starters,Fries,12.50
                """;

        List<CsvMenuParser.ParsedRow> rows = parser.parse(toStream(csv));

        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).description()).isEmpty();
    }

    @Test
    void missingRequiredColumnThrows() {
        String csv = """
                category,name
                Starters,Fries
                """;

        assertThatThrownBy(() -> parser.parse(toStream(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("price");
    }

    @Test
    void invalidPriceThrows() {
        String csv = """
                category,name,price
                Starters,Fries,not-a-number
                """;

        assertThatThrownBy(() -> parser.parse(toStream(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid price");
    }

    @Test
    void emptyCsvThrows() {
        String csv = "category,name,price\n";

        assertThatThrownBy(() -> parser.parse(toStream(csv)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private InputStream toStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}
