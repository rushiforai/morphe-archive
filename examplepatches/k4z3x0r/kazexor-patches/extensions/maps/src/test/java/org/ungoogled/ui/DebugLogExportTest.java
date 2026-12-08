package org.ungoogled.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DebugLogExportTest {
    @Test
    public void formatUtcProducesIso8601Millis() {
        assertEquals("1970-01-01T00:00:00.000Z", DebugLogExport.formatUtc(0L));
        assertEquals("2026-04-01T12:34:56.789Z", DebugLogExport.formatUtc(1775046896789L));
    }

    @Test
    public void isWithinWindowFiltersTimestampsHeadersAndContinuations() {
        double first = 1700000000.0;
        double last = 1700000060.0;

        assertFalse(DebugLogExport.isWithinWindow(null, first, last, true));
        assertFalse(DebugLogExport.isWithinWindow("--------- beginning of main", first, last, true));
        assertFalse(DebugLogExport.isWithinWindow("1699999999.999000  1234  5678 I Maps: too early", first, last, true));
        assertTrue(DebugLogExport.isWithinWindow("1700000000.000000  1234  5678 D Maps: exact start", first, last, false));
        assertTrue(DebugLogExport.isWithinWindow("1700000030.500123  1234  5678 W Maps: middle", first, last, false));
        assertTrue(DebugLogExport.isWithinWindow("  at com.google.maps.Foo.bar(Foo.java:42)", first, last, true));
        assertFalse(DebugLogExport.isWithinWindow("  at com.google.maps.Foo.bar(Foo.java:42)", first, last, false));
        assertTrue(DebugLogExport.isWithinWindow("1700000060.000000  1234  5678 E Maps: exact end", first, last, false));
        assertFalse(DebugLogExport.isWithinWindow("1700000060.000001  1234  5678 E Maps: too late", first, last, true));
    }

    @Test
    public void redactSensitiveLineMasksTokensKeysEmailsAndCoordinates() {
        String raw = "Authorization: Bearer ya29.a0AfH6SM_secret_token_999 key=AIzaSyD1234567890abcdefghij12345 "
                + "access_token=tok_abc123 user=alice.test@example.com loc=10.776889, 106.700806";
        String redacted = DebugLogExport.redactSensitiveLine(raw);
        assertFalse(redacted.contains("ya29.a0AfH6SM"));
        assertFalse(redacted.contains("AIzaSyD1234567890"));
        assertFalse(redacted.contains("tok_abc123"));
        assertFalse(redacted.contains("alice.test@example.com"));
        assertFalse(redacted.contains("10.776889"));
        assertTrue(redacted.contains("Bearer [REDACTED]"));
        assertTrue(redacted.contains("[REDACTED_API_KEY]"));
        assertTrue(redacted.contains("[REDACTED_EMAIL]"));
        assertTrue(redacted.contains("[REDACTED_COORDS]"));
    }
}
