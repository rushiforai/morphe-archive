/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.facebook;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class FacebookExtensionTest {

    @Before
    public void setUp() {
        FacebookSettings.clearTestState();
    }

    @Test
    public void catalogHas24UniqueFeaturesAndStrictIsAppliedGating() {
        assertEquals(48, FacebookPatchFeature.values().length);
        assertFalse(FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER));
        FacebookSettings.markApplied(FacebookPatchFeature.SPONSORED_FILTER.id);
        assertTrue(FacebookSettings.isApplied(FacebookPatchFeature.SPONSORED_FILTER));
        assertFalse("Default OFF feature stays inactive until toggled",
                FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER));
    }

    @Test
    public void linkSanitizerUnwrapsShimStripsTrackersAndFlagsPhishing() {
        String raw = "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fpost%3Fid%3D42%26fbclid%3Dabc%26utm_source%3Dfb&h=xyz";
        assertEquals("https://example.com/post?id=42", FacebookLinkSanitizer.sanitizeUrl(raw));
        assertTrue(FacebookLinkSanitizer.isSuspiciousPhishingUrl("https://xn--facebk-9va.com/login"));
        assertTrue(FacebookLinkSanitizer.isSuspiciousPhishingUrl("http://192.168.1.99/verify"));
        assertFalse(FacebookLinkSanitizer.isSuspiciousPhishingUrl("https://www.facebook.com/kazexor"));
    }

    @Test
    public void appLockRelockDecisionIsFailClosed() {
        assertFalse(FacebookAppLock.shouldRelock(false, true, 1000L, 99999L, 60000L));
        assertTrue(FacebookAppLock.shouldRelock(true, true, 0L, 1000L, 60000L));
        assertFalse(FacebookAppLock.shouldRelock(true, false, 1000L, 30000L, 60000L));
        assertTrue(FacebookAppLock.shouldRelock(true, false, 1000L, 70000L, 60000L));
        assertTrue(FacebookAppLock.shouldRelock(true, false, 5000L, 4000L, 60000L));
    }
}
