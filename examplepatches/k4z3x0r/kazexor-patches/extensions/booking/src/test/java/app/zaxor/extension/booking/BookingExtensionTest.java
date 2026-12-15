/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/test/java/app/zaxor/extension/booking/BookingExtensionTest.java

package app.zaxor.extension.booking;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BookingExtensionTest {

    @Before
    public void setUp() {
        BookingSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(BookingSettings.isFloatingPillEnabled());
        assertFalse(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertFalse(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
        BookingSettings.markApplied(BookingPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertTrue(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = BookingLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
