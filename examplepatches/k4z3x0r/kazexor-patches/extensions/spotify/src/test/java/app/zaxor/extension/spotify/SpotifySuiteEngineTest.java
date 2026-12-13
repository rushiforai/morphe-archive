/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/test/java/app/zaxor/extension/spotify/SpotifySuiteEngineTest.java

package app.zaxor.extension.spotify;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SpotifySuiteEngineTest {

    @Before
    public void setUp() {
        SpotifySettings.resetForTests();
    }

    @Test
    public void zeroDeadControlsAndMasterPause() {
        assertFalse(SpotifySettings.isApplied(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));
        assertFalse(SpotifySettings.isFeatureActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));

        SpotifySettings.markApplied(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS.id);
        assertTrue(SpotifySettings.isApplied(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));
        // Default off in X0R Hub (Smart Recommended Default)
        assertFalse(SpotifySettings.isFeatureActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));

        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS, true);
        assertTrue(SpotifySettings.isFeatureActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));

        SpotifySettings.setMasterPaused(true);
        assertFalse(SpotifySettings.isFeatureActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));

        SpotifySettings.setMasterPaused(false);
        assertTrue(SpotifySettings.isFeatureActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS));
    }

    @Test
    public void homeAndBrowseProtoFiltersRespectLiveSwitches() {
        SpotifySettings.markApplied(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS.id);
        SpotifySettings.markApplied(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES.id);

        SpotifyHooks.configureSectionCaseMap("home_ads=20,21,12");
        SpotifyHooks.configureSectionCaseMap("home_watch=11,25");
        SpotifyHooks.configureSectionCaseMap("browse_ads=6,3");

        // Ads/promos default ON; watch feed defaults OFF
        assertTrue(SpotifyHooks.shouldHideHomeSection(21));
        assertFalse(SpotifyHooks.shouldHideHomeSection(11));
        assertFalse(SpotifyHooks.shouldHideHomeSection(2)); // Shortcuts never hidden
        assertTrue(SpotifyHooks.shouldHideBrowseSection(6));

        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES, true);
        assertTrue(SpotifyHooks.shouldHideHomeSection(11));

        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS, false);
        assertFalse(SpotifyHooks.shouldHideHomeSection(21));
        assertFalse(SpotifyHooks.shouldHideBrowseSection(6));
    }

    @Test
    public void adIdAndCapturePolicyHooksRespectToggles() {
        SpotifySettings.markApplied(SpotifyPatchFeature.ZERO_AD_ID_PRIVACY.id);
        SpotifySettings.markApplied(SpotifyPatchFeature.FORCE_AUDIO_CAPTURE.id);

        assertEquals(SpotifyHooks.ZERO_AD_ID, SpotifyHooks.filterAdId("1234-real-id"));
        assertTrue(SpotifyHooks.filterLimitAdTracking(false));
        assertEquals(SpotifyHooks.ALLOW_CAPTURE_BY_ALL, SpotifyHooks.resolveCapturePolicy(3));

        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.ZERO_AD_ID_PRIVACY, false);
        assertEquals("1234-real-id", SpotifyHooks.filterAdId("1234-real-id"));
        assertFalse(SpotifyHooks.filterLimitAdTracking(false));

        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.FORCE_AUDIO_CAPTURE, false);
        assertEquals(3, SpotifyHooks.resolveCapturePolicy(3));
    }

    @Test
    public void earHealthCeilingAndEqPresets() {
        assertEquals(11, SpotifyAudioGuard.computeSafeVolumeIndex(15, 15, 75));
        assertEquals(5, SpotifyAudioGuard.computeSafeVolumeIndex(5, 15, 75));
        assertEquals(0, SpotifyAudioGuard.computeSafeVolumeIndex(0, 15, 75));

        short[] bass = SpotifyAudioGuard.presetCurveMb("BASS_BOOST");
        assertEquals(5, bass.length);
        assertTrue(bass[0] > 0);
        short[] flat = SpotifyAudioGuard.presetCurveMb("FLAT");
        assertEquals(0, flat[0]);
    }

    @Test
    public void pbkdf2PinHashVerifyAndClear() {
        assertFalse(SpotifyAppLock.hasPinConfigured());
        SpotifyAppLock.setPin("2468");
        assertTrue(SpotifyAppLock.hasPinConfigured());
        assertTrue(SpotifyAppLock.verifyPin("2468"));
        assertFalse(SpotifyAppLock.verifyPin("0000"));
        assertFalse(SpotifyAppLock.verifyPin("24680"));

        SpotifyAppLock.clearPin();
        assertFalse(SpotifyAppLock.hasPinConfigured());
        assertFalse(SpotifyAppLock.verifyPin("2468"));
    }

    @Test
    public void proxyValidationRejectsBadConfigs() {
        assertTrue(SpotifyProxyRouter.isValidProxyConfig("HTTP", "127.0.0.1", 8080));
        assertTrue(SpotifyProxyRouter.isValidProxyConfig("SOCKS5", "proxy.local", 1080));
        assertFalse(SpotifyProxyRouter.isValidProxyConfig("FTP", "127.0.0.1", 21));
        assertFalse(SpotifyProxyRouter.isValidProxyConfig("HTTP", "", 8080));
        assertFalse(SpotifyProxyRouter.isValidProxyConfig("HTTP", "127.0.0.1", 0));
        assertFalse(SpotifyProxyRouter.isValidProxyConfig("HTTP", "127.0.0.1", 70000));
    }

    @Test
    public void vaultNotesAndQuickPinsNormalizeUrls() {
        assertEquals("spotify:playlist:37i9dQZF1DXcBWIGoYBM5M",
                SpotifyVaultAndPins.normalizeSpotifyUri(
                        "https://open.spotify.com/intl-vi/playlist/37i9dQZF1DXcBWIGoYBM5M?si=abc123&utm_source=copy"));
        assertEquals("spotify:track:4cOdK2wGLETKBW3PvgPWqT",
                SpotifyVaultAndPins.normalizeSpotifyUri("spotify:track:4cOdK2wGLETKBW3PvgPWqT"));

        SpotifyVaultAndPins.addNote("Bohemian Rhapsody", "03:05", "Epic", "Operatic section");
        List<SpotifyVaultAndPins.NoteEntry> notes = SpotifyVaultAndPins.loadNotes();
        assertEquals(1, notes.size());
        assertEquals("03:05", notes.get(0).timestamp);
        assertTrue(SpotifyVaultAndPins.exportNotesJson().contains("Operatic section"));
        SpotifyVaultAndPins.deleteNoteAt(0);
        assertEquals(0, SpotifyVaultAndPins.loadNotes().size());

        SpotifyVaultAndPins.addQuickPin("Chill", "https://open.spotify.com/album/12345?si=xyz");
        List<SpotifyVaultAndPins.QuickPin> pins = SpotifyVaultAndPins.loadQuickPins();
        assertEquals("Chill", pins.get(0).label);
        assertEquals("spotify:album:12345", pins.get(0).uri);
    }

    @Test
    public void offlineListeningStatsAccumulate() {
        assertEquals(0L, SpotifyAudioGuard.getTodayListeningSeconds());
        SpotifyAudioGuard.recordListeningDeltaSeconds(30L);
        SpotifyAudioGuard.recordListeningDeltaSeconds(45L);
        assertEquals(75L, SpotifyAudioGuard.getTodayListeningSeconds());
        assertEquals(75L, SpotifyAudioGuard.getTotalListeningSeconds());
    }
}
