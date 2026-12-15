/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/test/java/app/zaxor/extension/warp1111/Warp1111ExtensionTest.java

package app.zaxor.extension.warp1111;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Warp1111ExtensionTest {

    @Before
    public void setUp() {
        Warp1111Settings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(Warp1111Settings.isFloatingPillEnabled());
        assertFalse(Warp1111Settings.isApplied(Warp1111PatchFeature.TELEMETRY_SHIELD));
        assertFalse(Warp1111Settings.isActive(Warp1111PatchFeature.TELEMETRY_SHIELD));
        Warp1111Settings.markApplied(Warp1111PatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(Warp1111Settings.isApplied(Warp1111PatchFeature.TELEMETRY_SHIELD));
        assertTrue(Warp1111Settings.isActive(Warp1111PatchFeature.TELEMETRY_SHIELD));
        assertFalse(Warp1111Hooks.shouldBypassSslPinning());
        assertFalse(Warp1111Hooks.shouldUseUnlimitedUi());
        assertEquals(18, Warp1111PatchFeature.values().length);
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = Warp1111LinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(Warp1111LinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(Warp1111LinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
