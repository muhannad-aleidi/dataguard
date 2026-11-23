package com.muhannad.dataguard.service;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvQualityAnalyzerTest {

    private final CsvQualityAnalyzer analyzer = new CsvQualityAnalyzer();

    @Test
    void perfectFileScores100() throws Exception {
        String csv = """
                id,email,joined
                1,a@x.com,2024-01-01
                2,b@x.com,2024-02-01
                """;
        var result = analyzer.analyze(new StringReader(csv));

        assertEquals(2, result.totalRows());
        assertEquals(3, result.totalColumns());
        assertEquals(100.0, result.completeness());
        assertEquals(100.0, result.uniqueness());
        assertEquals(100.0, result.validity());
        assertEquals(100.0, result.overallScore());
    }

    @Test
    void emptyCellsReduceCompleteness() throws Exception {
        String csv = """
                id,name
                1,Ali
                2,
                """;
        var result = analyzer.analyze(new StringReader(csv));

        assertEquals(75.0, result.completeness()); // 3 of 4 cells filled
        assertEquals(50.0, result.columns().get(1).completeness());
    }

    @Test
    void duplicateRowsReduceUniqueness() throws Exception {
        String csv = """
                id,name
                1,Ali
                1,Ali
                2,Sara
                3,Omar
                """;
        var result = analyzer.analyze(new StringReader(csv));

        assertEquals(75.0, result.uniqueness()); // 1 of 4 rows is a duplicate
    }

    @Test
    void valuesNotMatchingDominantTypeReduceValidity() throws Exception {
        String csv = """
                email
                a@x.com
                b@x.com
                c@x.com
                not-an-email
                """;
        var result = analyzer.analyze(new StringReader(csv));

        assertEquals("EMAIL", result.columns().get(0).detectedType());
        assertEquals(75.0, result.validity());
    }

    @Test
    void quotedFieldsWithCommasAreParsedCorrectly() throws Exception {
        var rows = analyzer.parse(new StringReader("name,city\n\"Aleidi, Muhannad\",Riyadh\n"));

        assertEquals(List.of("Aleidi, Muhannad", "Riyadh"), rows.get(1));
    }

    @Test
    void headerOnlyFileIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(new StringReader("id,name\n")));
    }
}
