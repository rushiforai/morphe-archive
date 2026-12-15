/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/test/java/app/zaxor/extension/reddit/RedditExtensionTest.java

package app.zaxor.extension.reddit;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RedditExtensionTest {

    @Before
    public void setUp() {
        RedditSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(RedditSettings.isFloatingPillEnabled());
        assertFalse(RedditSettings.isApplied(RedditPatchFeature.TELEMETRY_SHIELD));
        assertFalse(RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD));
        RedditSettings.markApplied(RedditPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(RedditSettings.isApplied(RedditPatchFeature.TELEMETRY_SHIELD));
        assertTrue(RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = RedditLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(RedditLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(RedditLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
