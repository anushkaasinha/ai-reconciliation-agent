package com.anushka.reconagent.ingestion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class NormalizationServiceTest {

    private NormalizationService normalizationService;

    @BeforeEach
    void setUp() {
        normalizationService = new NormalizationService();
    }

    @Test
    void testNormalizeId() {
        assertEquals("SET_4521", normalizationService.normalizeId("  SET_4521  "));
        assertNull(normalizationService.normalizeId(null));
    }

    @Test
    void testParseAmount() {
        assertEquals(new BigDecimal("9998.0000"), normalizationService.parseAmount("₹9,998.00"));
        assertEquals(new BigDecimal("5000.5000"), normalizationService.parseAmount("  5000.50 "));
        assertEquals(BigDecimal.ZERO.setScale(4), normalizationService.parseAmount(""));
    }

    @Test
    void testParseDate() {
        assertEquals(LocalDate.of(2026, 8, 10), normalizationService.parseDate("2026-08-10"));
        assertEquals(LocalDate.of(2026, 8, 10), normalizationService.parseDate("2026-08-10 14:30:00"));
        assertEquals(LocalDate.of(2026, 8, 10), normalizationService.parseDate("10/08/2026"));
    }
}
