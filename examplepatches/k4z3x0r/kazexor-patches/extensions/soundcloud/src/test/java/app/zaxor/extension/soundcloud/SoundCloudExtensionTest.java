/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/test/java/app/zaxor/extension/soundcloud/SoundCloudExtensionTest.java

package app.zaxor.extension.soundcloud;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SoundCloudExtensionTest {

    @Before
    public void setUp() {
        SoundCloudSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(SoundCloudSettings.isFloatingPillEnabled());
        assertFalse(SoundCloudSettings.isApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        assertFalse(SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        SoundCloudSettings.markApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(SoundCloudSettings.isApplied(SoundCloudPatchFeature.TELEMETRY_SHIELD));
        assertTrue(SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = SoundCloudLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(SoundCloudLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(SoundCloudLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
