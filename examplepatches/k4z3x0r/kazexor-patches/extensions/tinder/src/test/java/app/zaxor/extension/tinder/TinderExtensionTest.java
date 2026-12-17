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
        assertEquals(
                "Check out https://tinder.com/@alex",
                TinderLinkSanitizer.sanitizeTextContainingUrls("Check out https://tinder.com/@alex?utm_source=share&_branch_match_id=999&$deep_link=true")
        );
        assertTrue(TinderLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(TinderLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }

    @Test
    public void dualUnitDistanceConverterFormatsMilesAndKmIdempotently() {
        assertEquals("5 mi (8.0 km) away", TinderRuntime.formatDualUnitDistanceText("5 miles away"));
        assertEquals("1 mi (1.6 km) away", TinderRuntime.formatDualUnitDistanceText("1 mile away"));
        assertEquals("< 1 mi (< 1.6 km) away", TinderRuntime.formatDualUnitDistanceText("Less than a mile away"));
        assertEquals("8 km (5.0 mi) away", TinderRuntime.formatDualUnitDistanceText("8 km away"));
        // Idempotent when scanned repeatedly on the same TextView
        assertEquals("5 mi (8.0 km) away", TinderRuntime.formatDualUnitDistanceText("5 mi (8.0 km) away"));
    }

    @Test
    public void superLikeUpsellFilterHonorsAppliedDeclutterGate() {
        assertEquals(Boolean.TRUE, TinderHooks.filterSuperLikeUpsellFlag(Boolean.TRUE));
        TinderSettings.markApplied(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER.id);
        assertEquals(Boolean.FALSE, TinderHooks.filterSuperLikeUpsellFlag(Boolean.TRUE));
        assertEquals(Boolean.FALSE, TinderHooks.filterSuperLikeUpsellFlag(Boolean.FALSE));
    }

    @Test
    public void newCleanRoomHooksHonorIsAppliedGating() {
        assertFalse(TinderHooks.resolveRewindEnabled(false));
        assertFalse(TinderHooks.shouldBlockRewardedVideoModal());
        assertFalse(TinderHooks.shouldDisableWebViewPreconnect());

        TinderSettings.markApplied(TinderPatchFeature.UNLIMITED_REWIND_UNLOCKER.id);
        TinderSettings.markApplied(TinderPatchFeature.REWARDED_VIDEO_BOUNCER_SILENCER.id);
        TinderSettings.markApplied(TinderPatchFeature.WEBVIEW_PRECONNECT_BLOCKER.id);

        assertTrue(TinderHooks.resolveRewindEnabled(false));
        assertTrue(TinderHooks.shouldBlockRewardedVideoModal());
        assertTrue(TinderHooks.shouldDisableWebViewPreconnect());
    }
}
