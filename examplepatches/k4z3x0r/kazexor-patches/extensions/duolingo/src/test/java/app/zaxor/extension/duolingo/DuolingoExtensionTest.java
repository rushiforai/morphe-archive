/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/test/java/app/zaxor/extension/duolingo/DuolingoExtensionTest.java

package app.zaxor.extension.duolingo;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DuolingoExtensionTest {

    @Before
    public void setUp() {
        DuolingoSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(DuolingoSettings.isFloatingPillEnabled());
        assertFalse(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertFalse(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
        DuolingoSettings.markApplied(DuolingoPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertTrue(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = DuolingoLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
