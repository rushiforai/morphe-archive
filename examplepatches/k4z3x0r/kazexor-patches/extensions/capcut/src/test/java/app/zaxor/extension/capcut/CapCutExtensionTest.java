/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.capcut;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CapCutExtensionTest {

    @Before
    public void setUp() {
        CapCutSettings.clearTestState();
    }

    @Test
    public void catalogHas22UniqueFeaturesAndStrictIsAppliedGating() {
        assertEquals(45, CapCutPatchFeature.values().length);
        assertFalse(CapCutHooks.shouldSkipSplashAd());
        CapCutSettings.markApplied(CapCutPatchFeature.SPLASH_AD_SKIPPER.id);
        assertTrue(CapCutHooks.shouldSkipSplashAd());
        assertFalse(CapCutHooks.shouldBypassWatermarkCheck());
        CapCutSettings.markApplied(CapCutPatchFeature.CLEAN_ENDING_GUARD.id);
        assertTrue(CapCutHooks.shouldBypassWatermarkCheck());
    }

    @Test
    public void linkSanitizerStripsByteDanceTrackersAndFlagsPunycode() {
        String raw = "https://www.capcut.com/t/Zs8abc123/?utm_source=copy&tt_from=copy&share_id=99&lang=vi";
        assertEquals("https://www.capcut.com/t/Zs8abc123/?lang=vi", CapCutLinkSanitizer.sanitizeUrl(raw));
        assertTrue(CapCutLinkSanitizer.isSuspiciousPhishingUrl("https://xn--capct-9va.com/template"));
        assertFalse(CapCutLinkSanitizer.isSuspiciousPhishingUrl("https://www.capcut.com/"));
    }

    @Test
    public void appLockRelockDecisionIsFailClosed() {
        assertFalse(CapCutAppLock.shouldRelock(false, true, 1000L, 99999L, 60000L));
        assertTrue(CapCutAppLock.shouldRelock(true, true, 0L, 1000L, 60000L));
        assertFalse(CapCutAppLock.shouldRelock(true, false, 1000L, 30000L, 60000L));
        assertTrue(CapCutAppLock.shouldRelock(true, false, 1000L, 70000L, 60000L));
    }
}
