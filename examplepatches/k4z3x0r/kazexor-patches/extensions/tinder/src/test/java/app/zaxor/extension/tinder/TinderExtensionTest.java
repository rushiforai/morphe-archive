/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/test/java/app/zaxor/extension/tinder/TinderExtensionTest.java

package app.zaxor.extension.tinder;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TinderExtensionTest {

    @Before
    public void setUp() {
        TinderSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(TinderSettings.isFloatingPillEnabled());
        assertFalse(TinderSettings.isApplied(TinderPatchFeature.TELEMETRY_SHIELD));
        assertFalse(TinderSettings.isActive(TinderPatchFeature.TELEMETRY_SHIELD));
        TinderSettings.markApplied(TinderPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(TinderSettings.isApplied(TinderPatchFeature.TELEMETRY_SHIELD));
        assertTrue(TinderSettings.isActive(TinderPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = TinderLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(TinderLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(TinderLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
