/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/test/java/app/zaxor/extension/fblite/FbLiteExtensionTest.java
// Java / JUnit 4 / Unit tests for Facebook Lite LinkSanitizer, Settings isApplied gating, and Profile JSON

package app.zaxor.extension.fblite;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FbLiteExtensionTest {

    @Before
    public void setUp() {
        FbLiteSettings.resetForTests();
    }

    @Test
    public void floatingPillStrictlyDefaultsOff() {
        assertFalse(FbLiteSettings.isFloatingPillEnabled());
        FbLiteSettings.setFloatingPillEnabled(true);
        assertTrue(FbLiteSettings.isFloatingPillEnabled());
    }

    @Test
    public void strictIsAppliedGatingAndMasterPause() {
        assertFalse(FbLiteSettings.isApplied(FbLitePatchFeature.OLED_BLACK));
        assertFalse(FbLiteSettings.isFeatureActive(FbLitePatchFeature.OLED_BLACK));

        FbLiteSettings.markApplied(FbLitePatchFeature.OLED_BLACK.id);
        assertTrue(FbLiteSettings.isApplied(FbLitePatchFeature.OLED_BLACK));
        // Default toggle is false for live-toggleable appearance patches
        assertFalse(FbLiteSettings.isFeatureActive(FbLitePatchFeature.OLED_BLACK));

        FbLiteSettings.setFeatureEnabled(FbLitePatchFeature.OLED_BLACK, true);
        assertTrue(FbLiteSettings.isFeatureActive(FbLitePatchFeature.OLED_BLACK));

        FbLiteSettings.setMasterPaused(true);
        assertFalse(FbLiteSettings.isFeatureActive(FbLitePatchFeature.OLED_BLACK));
    }

    @Test
    public void linkSanitizerUnwrapsRedirectAndStripsTrackingParams() {
        String wrapped = "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fpost%3Fid%3D42%26fbclid%3DIwAR123%26utm_source%3Dfb&h=AT0xyz";
        assertEquals("https://example.com/post?id=42", FbLiteLinkSanitizer.sanitizeUrl(wrapped));

        String direct = "https://www.facebook.com/story.php?story_fbid=99&__cft__[0]=abc&__tn__=R&fbclid=xyz#top";
        assertEquals("https://www.facebook.com/story.php?story_fbid=99#top", FbLiteLinkSanitizer.sanitizeUrl(direct));
    }

    @Test
    public void profileJsonRoundTripPreservesState() {
        FbLiteSettings.setFloatingPillEnabled(true);
        FbLiteSettings.setFontScalePercent(115);
        FbLiteSettings.setEarCeilingPercent(65);
        FbLiteSettings.setFilterKeywords("crypto, giveaway");
        FbLiteSettings.setFeatureEnabled(FbLitePatchFeature.OLED_BLACK, true);

        String exported = FbLiteSettings.exportProfileJson();
        FbLiteSettings.resetForTests();
        assertTrue(FbLiteSettings.importProfileJson(exported));
        assertTrue(FbLiteSettings.isFloatingPillEnabled());
        assertEquals(115, FbLiteSettings.getFontScalePercent());
        assertEquals(65, FbLiteSettings.getEarCeilingPercent());
        assertEquals("crypto, giveaway", FbLiteSettings.getFilterKeywords());
        assertTrue(FbLiteSettings.isFeatureEnabled(FbLitePatchFeature.OLED_BLACK));
    }

    @Test
    public void keywordParserNormalizesAndFiltersShortTokens() {
        List<String> parsed = FbLiteSurfaceEngine.parseKeywords("  Sponsored , a, Bet88 ,  CRYPTO ");
        assertEquals(3, parsed.size());
        assertEquals("sponsored", parsed.get(0));
        assertEquals("bet88", parsed.get(1));
        assertEquals("crypto", parsed.get(2));
    }

    @Test
    public void wave2SeekStepAutoNextAndFocusLimitClampProperly() {
        assertEquals(10, FbLiteSettings.getSeekStepSeconds());
        FbLiteSettings.setSeekStepSeconds(15);
        assertEquals(15, FbLiteSettings.getSeekStepSeconds());
        FbLiteSettings.setSeekStepSeconds(99);
        assertEquals(30, FbLiteSettings.getSeekStepSeconds());

        assertFalse(FbLiteSettings.isAutoNextReelEnabled());
        FbLiteSettings.setAutoNextReelEnabled(true);
        assertTrue(FbLiteSettings.isAutoNextReelEnabled());

        assertEquals(30, FbLiteSettings.getFocusLimitMinutes());
        FbLiteSettings.setFocusLimitMinutes(2);
        assertEquals(5, FbLiteSettings.getFocusLimitMinutes());

        FbLiteReelsAndFontEngine.recordCandidateMediaUrl("https://video.fbcdn.net/v/test.mp4");
        assertEquals("https://video.fbcdn.net/v/test.mp4", FbLiteReelsAndFontEngine.getLastObservedMediaUrl());

        assertEquals(150, FbLiteSettings.getCacheLimitMb());
        FbLiteSettings.setCacheLimitMb(10);
        assertEquals(30, FbLiteSettings.getCacheLimitMb());
        assertEquals("marketplace,reels,video", FbLiteSettings.getHiddenTabsCsv());
        FbLiteSettings.setHiddenTabsCsv("reels,video");
        assertEquals("reels,video", FbLiteSettings.getHiddenTabsCsv());
    }

    @Test
    public void tier2SecondaryDexPatcherIsReversibleAndRecomputesChecksums() throws Exception {
        byte[] header = new byte[]{'d', 'e', 'x', '\n', '0', '3', '5', 0};
        byte[] payload = "___msg.action.msyslite.MarkThreadAsRead___msg.action.msyslite.SendTypingIndication___msg.action.msyslite.GlobalMessageDelete___".getBytes("UTF-8");
        byte[] dex = new byte[128 + payload.length];
        System.arraycopy(header, 0, dex, 0, header.length);
        System.arraycopy(payload, 0, dex, 64, payload.length);

        FbLiteSettings.markApplied(FbLitePatchFeature.TIER2_GHOST_SEEN.id);
        FbLiteSettings.setFeatureEnabled(FbLitePatchFeature.TIER2_GHOST_SEEN, true);

        assertTrue(FbLiteSecondaryDexPatcher.applyRulesInMemory(dex));
        FbLiteSecondaryDexPatcher.recomputeDexChecksums(dex);
        String afterPatch = new String(dex, 64, payload.length, "UTF-8");
        assertTrue(afterPatch.contains("MarkThreadAsRea_"));
        assertTrue(afterPatch.contains("SendTypingIndicatio_"));
        assertTrue(afterPatch.contains("GlobalMessageDelete")); // still stock because RECALLED_MESSAGE_VAULT not enabled

        // Disabling restores stock bytes cleanly
        FbLiteSettings.setFeatureEnabled(FbLitePatchFeature.TIER2_GHOST_SEEN, false);
        assertTrue(FbLiteSecondaryDexPatcher.applyRulesInMemory(dex));
        String afterRestore = new String(dex, 64, payload.length, "UTF-8");
        assertTrue(afterRestore.contains("MarkThreadAsRead"));
        assertTrue(afterRestore.contains("SendTypingIndication"));
    }

    @Test
    public void antiPhishingDetectsPunycodeAndLookalikeDomains() {
        assertTrue(FbLiteApexVaultAndGuardEngine.analyzeUrlRisk("https://xn--facebok-9za.com/login") != null);
        assertTrue(FbLiteApexVaultAndGuardEngine.analyzeUrlRisk("https://faceb00k-security.net/verify") != null);
        assertEquals(null, FbLiteApexVaultAndGuardEngine.analyzeUrlRisk("https://www.facebook.com/groups/123"));
    }

    @Test
    public void sponsoredSurfaceMatcherDetectsObfuscatedAndLocalizedAds() {
        assertTrue(FbLiteSurfaceEngine.isSponsoredSurfaceText("Sponsored"));
        assertTrue(FbLiteSurfaceEngine.isSponsoredSurfaceText("S\u200Bp\u200Bo\u200Bn\u200Bs\u200Bo\u200Br\u200Be\u200Bd"));
        assertTrue(FbLiteSurfaceEngine.isSponsoredSurfaceText("Bersponsor"));
        assertTrue(FbLiteSurfaceEngine.isSponsoredSurfaceText("Được tài trợ"));
        assertTrue(FbLiteSurfaceEngine.isSponsoredSurfaceText("Paid partnership"));
        assertFalse(FbLiteSurfaceEngine.isSponsoredSurfaceText("Movie Clips · Follow"));
        assertFalse(FbLiteSurfaceEngine.isSponsoredSurfaceText("The legendary soundtrack of Pacific Rim explained"));
    }

    @Test
    public void telemetryAndBackExitHooksRespectAppliedAndMasterPause() {
        assertEquals(50, FbLitePatchFeature.values().length);
        assertFalse(FbLiteHooks.shouldBlockTelemetry());
        assertFalse(FbLiteHooks.shouldInterceptBackPress());

        FbLiteSettings.markApplied(FbLitePatchFeature.TELEMETRY_OXYGEN_SHIELD.id);
        assertTrue(FbLiteHooks.shouldBlockTelemetry());

        FbLiteSettings.markApplied(FbLitePatchFeature.DOUBLE_BACK_EXIT.id);
        assertFalse(FbLiteHooks.shouldInterceptBackPress());
        FbLiteSettings.setFeatureEnabled(FbLitePatchFeature.DOUBLE_BACK_EXIT, true);
        assertTrue(FbLiteHooks.shouldInterceptBackPress());

        FbLiteSettings.setMasterPaused(true);
        assertFalse(FbLiteHooks.shouldBlockTelemetry());
        assertFalse(FbLiteHooks.shouldInterceptBackPress());
    }
}
