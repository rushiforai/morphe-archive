/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.instagram;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InstagramSuiteTest {

    @Before
    public void setUp() {
        InstagramSettings.clearTestState();
        InstagramVaultAndFocus.clearTestState();
        InstagramProxyRouter.clearProxyProperties();
    }

    @Test
    public void sanitizeShareUrlStripsTrackingParametersCleanly() {
        String dirty = "https://www.instagram.com/reel/C8x123AbC/?igsh=MzRlODBiNWFlZA==&utm_source=ig_web_copy_link&fbclid=IwAR123";
        assertEquals("https://www.instagram.com/reel/C8x123AbC/", InstagramHooks.stripTrackingParams(dirty));

        String withLegitParam = "https://www.instagram.com/p/C8x123/?img_index=2&igsh=abc123&utm_medium=share";
        assertEquals("https://www.instagram.com/p/C8x123/?img_index=2", InstagramHooks.stripTrackingParams(withLegitParam));

        String nonInstagram = "https://example.com/?igsh=keep&utm_source=keep";
        assertEquals(nonInstagram, InstagramHooks.stripTrackingParams(nonInstagram));
    }

    @Test
    public void requestPathGuardRespectsLiveSafetyAndIsAppliedGating() {
        // Unapplied -> never blocks
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v2/media/seen/"));

        InstagramSettings.markApplied(InstagramPatchFeature.GHOST_STORY_VIEWER.id);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_STORY_VIEWER, true);
        assertTrue(InstagramHooks.shouldBlockRequestPath("/api/v2/media/seen/"));

        // Live broadcast invariant: NEVER block live/broadcast endpoints
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v1/live/12345/heartbeat_and_get_viewer_count/"));
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v1/broadcast/media/seen/"));

        // Master Pause disables all hooks immediately
        InstagramSettings.setMasterPaused(true);
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v2/media/seen/"));
    }

    @Test
    public void curfewWindowAndProfileExportImportWork() {
        assertTrue(InstagramVaultAndFocus.isWithinCurfewHour(23, 23, 6));
        assertTrue(InstagramVaultAndFocus.isWithinCurfewHour(2, 23, 6));
        assertFalse(InstagramVaultAndFocus.isWithinCurfewHour(14, 23, 6));

        InstagramSettings.setFontScalePercent(115);
        InstagramSettings.setDoomscrollLimitMinutes(45);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_DM_READ_RECEIPT, true);
        String json = InstagramSettings.exportProfileJson();

        InstagramSettings.clearTestState();
        assertTrue(InstagramSettings.importProfileJson(json) > 10);
        assertEquals(115, InstagramSettings.getFontScalePercent());
        assertEquals(45, InstagramSettings.getDoomscrollLimitMinutes());
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_DM_READ_RECEIPT));
    }

    @Test
    public void proxyRouterParsesHttpAndSocks5Specs() {
        assertTrue(InstagramProxyRouter.applySpec("socks5://127.0.0.1:1080"));
        assertEquals("127.0.0.1", System.getProperty("socksProxyHost"));
        assertEquals("1080", System.getProperty("socksProxyPort"));

        assertTrue(InstagramProxyRouter.applySpec("http://10.0.0.2:8080"));
        assertEquals("10.0.0.2", System.getProperty("http.proxyHost"));
        assertEquals("8080", System.getProperty("http.proxyPort"));

        assertFalse(InstagramProxyRouter.applySpec("not-a-valid-port:99999"));
        InstagramProxyRouter.clearProxyProperties();
    }

    @Test
    public void pbkdf2PinDerivationIsDeterministic() throws Exception {
        byte[] salt = new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
        byte[] d1 = InstagramAppLock.derive("2468", salt);
        byte[] d2 = InstagramAppLock.derive("2468", salt);
        byte[] d3 = InstagramAppLock.derive("1357", salt);
        assertEquals(32, d1.length);
        assertTrue(java.util.Arrays.equals(d1, d2));
        assertFalse(java.util.Arrays.equals(d1, d3));
    }

    @Test
    public void unwiredSettingsCannotBeActivatedByRegistration() {
        InstagramPatchFeature pending = InstagramPatchFeature.AUTOSCROLL_HOME_FEED;
        InstagramSettings.markApplied(pending.id);
        InstagramSettings.setFeatureEnabled(pending, true);
        assertFalse(InstagramSettings.isApplied(pending));
        assertFalse(InstagramSettings.isFeatureActive(pending));
        assertEquals(0, InstagramSettings.appliedCount());
        assertFalse(InstagramSettings.exportProfileJson().contains(pending.id));
        assertEquals(0, InstagramSettings.importProfileJson("{\"features\":{\"" + pending.id + "\":true}}"));
    }

    @Test
    public void customFontValidationWeightAndResetWorkSafely() {
        assertTrue(InstagramFontManager.isValidFontHeader(new byte[]{0x00, 0x01, 0x00, 0x00, 0, 0, 0, 0, 0, 0, 0, 0}));
        assertTrue(InstagramFontManager.isValidFontHeader(new byte[]{'O', 'T', 'T', 'O', 0, 0, 0, 0, 0, 0, 0, 0}));
        assertTrue(InstagramFontManager.isValidFontHeader(new byte[]{'t', 't', 'c', 'f', 0, 0, 0, 0, 0, 0, 0, 0}));
        assertFalse(InstagramFontManager.isValidFontHeader(new byte[]{'P', 'K', 0x03, 0x04, 0, 0, 0, 0, 0, 0, 0, 0}));
        assertFalse(InstagramFontManager.isValidFontHeader(new byte[]{1, 2, 3}));
        assertFalse(InstagramFontManager.isValidFontHeader(null));

        assertEquals(InstagramFontManager.WEIGHT_DEFAULT, InstagramFontManager.clampWeight(0));
        assertEquals(InstagramFontManager.WEIGHT_REGULAR, InstagramFontManager.clampWeight(400));
        assertEquals(InstagramFontManager.WEIGHT_MEDIUM, InstagramFontManager.clampWeight(500));
        assertEquals(InstagramFontManager.WEIGHT_SEMIBOLD, InstagramFontManager.clampWeight(600));
        assertEquals(InstagramFontManager.WEIGHT_BOLD, InstagramFontManager.clampWeight(800));

        InstagramSettings.markApplied(InstagramPatchFeature.CUSTOM_FONT_SCALE.id);
        InstagramSettings.markApplied(InstagramPatchFeature.CUSTOM_FONT_APPLE_EMOJI.id);
        assertTrue(InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_FONT_SCALE));
        assertTrue(InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_FONT_APPLE_EMOJI));

        InstagramFontManager.setBuiltInPreset("SERIF");
        InstagramFontManager.setFontWeight(InstagramFontManager.WEIGHT_MEDIUM);
        assertEquals("System Serif", InstagramFontManager.getActiveFontLabel());
        assertEquals(500, InstagramFontManager.getFontWeight());

        InstagramFontManager.resetToDefault(null);
        assertEquals("Default", InstagramFontManager.getActiveFontLabel());
        assertEquals(0, InstagramFontManager.getFontWeight());
        assertEquals(100, InstagramSettings.getFontScalePercent());
    }
}
