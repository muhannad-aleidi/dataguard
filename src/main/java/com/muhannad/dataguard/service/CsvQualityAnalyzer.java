package com.muhannad.dataguard.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Measures the quality of a CSV file across three dimensions:
 * <ul>
 *   <li><b>Completeness</b>: share of cells that are not empty.</li>
 *   <li><b>Uniqueness</b>: share of rows that are not exact duplicates of an earlier row.</li>
 *   <li><b>Validity</b>: share of non-empty values that match the column's dominant data type.</li>
 * </ul>
 * All scores are percentages (0-100) rounded to two decimals.
 * This class has no framework dependencies so it can be unit tested in isolation.
 */
public class CsvQualityAnalyzer {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?$");

    public record ColumnResult(String name, String detectedType, double completeness, double validity, long distinctValues) {
    }

    public record Result(int totalRows, int totalColumns, double completeness, double uniqueness,
                         double validity, double overallScore, List<ColumnResult> columns) {
    }

    public Result analyze(Reader input) throws IOException {
        List<List<String>> rows = parse(input);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("The file is empty");
        }

        List<String> header = rows.get(0);
        List<List<String>> data = rows.subList(1, rows.size());
        int columnCount = header.size();
        if (data.isEmpty()) {
            throw new IllegalArgumentException("The file has a header but no data rows");
        }

        // Uniqueness: count rows that appeared before.
        Set<List<String>> seen = new HashSet<>();
        long duplicates = 0;
        for (List<String> row : data) {
            if (!seen.add(row)) {
                duplicates++;
            }
        }

        long totalCells = (long) data.size() * columnCount;
        long filledCells = 0;
        long totalNonEmpty = 0;
        long totalValid = 0;
        List<ColumnResult> columnResults = new ArrayList<>();

        for (int c = 0; c < columnCount; c++) {
            List<String> values = new ArrayList<>();
            for (List<String> row : data) {
                String value = c < row.size() ? row.get(c).trim() : "";
                if (!value.isEmpty()) {
                    values.add(value);
                }
            }

            String type = detectType(values);
            long valid = values.stream().filter(v -> matches(type, v)).count();

            filledCells += values.size();
            totalNonEmpty += values.size();
            totalValid += valid;

            columnResults.add(new ColumnResult(
                    header.get(c).trim(),
                    type,
                    percent(values.size(), data.size()),
                    percent(valid, values.size()),
                    new HashSet<>(values).size()));
        }

        double completeness = percent(filledCells, totalCells);
        double uniqueness = percent(data.size() - duplicates, data.size());
        double validity = percent(totalValid, totalNonEmpty);
        double overall = round((completeness + uniqueness + validity) / 3.0);

        return new Result(data.size(), columnCount, completeness, uniqueness, validity, overall, columnResults);
    }

    /**
     * Picks the type that most non-empty values in the column match.
     * Order matters: a more specific type wins when counts are equal.
     */
    String detectType(List<String> values) {
        if (values.isEmpty()) {
            return "EMPTY";
        }
        String best = "TEXT";
        long bestCount = 0;
        for (String type : List.of("NUMBER", "DATE", "EMAIL")) {
            long count = values.stream().filter(v -> matches(type, v)).count();
            if (count > bestCount) {
                best = type;
                bestCount = count;
            }
        }
        // A type is only "dominant" if at least half of the values match it.
        return bestCount * 2 >= values.size() ? best : "TEXT";
    }

    boolean matches(String type, String value) {
        return switch (type) {
            case "NUMBER" -> NUMBER.matcher(value).matches();
            case "EMAIL" -> EMAIL.matcher(value).matches();
            case "DATE" -> isIsoDate(value);
            default -> true;
        };
    }

    private boolean isIsoDate(String value) {
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Minimal CSV parser supporting quoted fields, escaped quotes ("") and commas inside quotes.
     */
    List<List<String>> parse(Reader input) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        BufferedReader reader = new BufferedReader(input);
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            List<String> fields = new ArrayList<>();
            StringBuilder current = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (inQuotes) {
                    if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else if (ch == '"') {
                        inQuotes = false;
                    } else {
                        current.append(ch);
                    }
                } else if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
            fields.add(current.toString());
            rows.add(fields);
        }
        // Strip a UTF-8 BOM from the first header cell if present (common in Excel exports).
        if (!rows.isEmpty() && !rows.get(0).isEmpty() && rows.get(0).get(0).startsWith("﻿")) {
            rows.get(0).set(0, rows.get(0).get(0).substring(1));
        }
        return rows;
    }

    private static double percent(long part, long total) {
        return total == 0 ? 0.0 : round(part * 100.0 / total);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
