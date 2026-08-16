package com.dinesync.backend.menu;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvMenuParser {

    public record ParsedRow(String category, String name, String description, BigDecimal price) {
    }

    /**
     * Expects a header row with columns: category, name, description (optional), price.
     * Column matching is case-insensitive.
     */
    public List<ParsedRow> parse(InputStream inputStream) {
        List<ParsedRow> rows = new ArrayList<>();
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .build();

        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {

            for (CSVRecord record : parser) {
                String category = requireColumn(record, "category");
                String name = requireColumn(record, "name");
                String description = record.isMapped("description") ? record.get("description") : "";
                String priceRaw = requireColumn(record, "price");

                BigDecimal price;
                try {
                    price = new BigDecimal(priceRaw.trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Invalid price '" + priceRaw + "' on CSV row " + record.getRecordNumber());
                }

                rows.add(new ParsedRow(category, name, description, price));
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read the uploaded CSV file.", e);
        }

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("The uploaded menu CSV contained no rows.");
        }
        return rows;
    }

    private String requireColumn(CSVRecord record, String column) {
        if (!record.isMapped(column) || record.get(column) == null || record.get(column).isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required column '" + column + "' on CSV row " + record.getRecordNumber());
        }
        return record.get(column);
    }
}
