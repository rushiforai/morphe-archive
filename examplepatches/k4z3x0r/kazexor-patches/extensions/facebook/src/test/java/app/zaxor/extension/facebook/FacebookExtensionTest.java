/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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
    public void catalogHas52UniqueFeaturesAndStrictIsAppliedGating() {
        assertEquals(52, FacebookPatchFeature.values().length);
        assertFalse(FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER));
        FacebookSettings.markApplied(FacebookPatchFeature.SPONSORED_FILTER.id);
        assertTrue(FacebookSettings.isApplied(FacebookPatchFeature.SPONSORED_FILTER));
        assertFalse("Default OFF feature stays inactive until toggled",
                FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER));
    }

    @Test
    public void linkSanitizerUnwrapsShimStripsTrackersAndCleansInlineText() {
        String raw = "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fpost%3Fid%3D42%26fbclid%3Dabc%26utm_source%3Dfb&h=xyz";
        assertEquals("https://example.com/post?id=42", FacebookLinkSanitizer.sanitizeUrl(raw));
        assertEquals("example.com", FacebookLinkSanitizer.extractTargetDomain(raw));
        String prose = "Check this: https://www.facebook.com/reel/123?mibextid=Zl0s&fbclid=xyz999 now";
        assertEquals("Check this: https://www.facebook.com/reel/123 now",
                FacebookLinkSanitizer.sanitizeTextWithLinks(prose));
        assertTrue(FacebookLinkSanitizer.isSuspiciousPhishingUrl("https://xn--facebk-9va.com/login"));
        assertTrue(FacebookLinkSanitizer.isSuspiciousPhishingUrl("http://192.168.1.99/verify"));
        assertFalse(FacebookLinkSanitizer.isSuspiciousPhishingUrl("https://www.facebook.com/kazexor"));
    }

    @Test
    public void vivoBadgeSyncAndTigonFiltersRespectIsAppliedGating() {
        assertEquals(7, FacebookHooks.filterLauncherBadgeCount(7));
        FacebookSettings.markApplied(FacebookPatchFeature.VIVO_LAUNCHER_BADGE_SYNC.id);
        FacebookSettings.setFeatureEnabled(FacebookPatchFeature.VIVO_LAUNCHER_BADGE_SYNC, true);
        assertEquals(0, FacebookHooks.filterLauncherBadgeCount(7));
        assertTrue(FacebookHooks.shouldSilenceLauncherBadges());

        FacebookSettings.markApplied(FacebookPatchFeature.STEALTH_TYPING_STORY_SEEN.id);
        FacebookSettings.setFeatureEnabled(FacebookPatchFeature.STEALTH_TYPING_STORY_SEEN, true);
        assertEquals("https://127.0.0.1:9/x0r-blocked",
                FacebookHooks.filterTigonUrl("https://graph.facebook.com/graphql?doc=story_seen_mutation"));
        assertEquals("https://graph.facebook.com/live_video/stream",
                FacebookHooks.filterTigonUrl("https://graph.facebook.com/live_video/stream"));

        // Issue #322: clicking a searched profile fires register_recent_search; must not be blocked
        FacebookSettings.markApplied(FacebookPatchFeature.SEARCH_SUGGEST_CLEANER.id);
        FacebookSettings.setFeatureEnabled(FacebookPatchFeature.SEARCH_SUGGEST_CLEANER, true);
        String regUrl = "https://graph.facebook.com/graphql?doc=register_recent_search";
        assertEquals(regUrl, FacebookHooks.filterTigonUrl(regUrl));
        assertEquals("https://127.0.0.1:9/x0r-blocked",
                FacebookHooks.filterTigonUrl("https://graph.facebook.com/graphql?doc=recent_searches_query"));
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
