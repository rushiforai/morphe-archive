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

    @Test public void studyCardsAreSeparatedFromPrivateNotesAndQuotedForCsv() {
        SpotifyVaultAndPins.addNote("private", "00:11", "", "not a flashcard");
        assertFalse(SpotifyVaultAndPins.addStudyCard("", "missing", ""));
        assertTrue(SpotifyVaultAndPins.addStudyCard("hello, there", "xin chào", "=1+2"));
        assertEquals("\"hello, there\",\"xin chào\",\"'=1+2\"\n", SpotifyVaultAndPins.studyCardsCsv());
        assertFalse(SpotifyVaultAndPins.studyCardsCsv().contains("private"));
    }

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

    @Test
    public void signatureTrustCertMatchesOfficialSpotifySha256() throws Exception {
        byte[] cert = SpotifySignatureTrust.getSpotifyCertBytes();
        assertEquals(891, cert.length);
        byte[] sha256 = java.security.MessageDigest.getInstance("SHA-256").digest(cert);
        StringBuilder hex = new StringBuilder();
        for (byte b : sha256) hex.append(String.format("%02x", b));
        assertEquals("6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd", hex.toString());
        assertTrue(SpotifySignatureTrust.isSelfPackage("com.spotify.music"));
        assertFalse(SpotifySignatureTrust.isSelfPackage("com.android.vending"));
    }

    @Test
    public void smartAudioAdAutoMuteDetectsAdMetadataOnly() {
        assertTrue(SpotifyAudioGuard.isAdTrackMetadata("spotify:ad:abc123", "Some Brand", "Sponsor"));
        assertTrue(SpotifyAudioGuard.isAdTrackMetadata("spotify:track:xyz", "Advertisement", ""));
        assertFalse(SpotifyAudioGuard.isAdTrackMetadata("spotify:track:4cOdK2wGLETKBW3PvgPWqT", "Never Gonna Give You Up", "Rick Astley"));
        assertFalse(SpotifyAudioGuard.isAdTrackMetadata("spotify:episode:123", "Podcast Ep 1", "Host"));
    }

    @Test
    public void proEcosystemSuiteFisherYatesVinylAccentLanAndAuto() {
        List<String> src = java.util.Arrays.asList("a", "b", "c", "d", "e", "f");
        List<String> shuf = SpotifyProAudioSuite.shuffleFisherYates(src, new java.util.Random(42L));
        assertEquals(src.size(), shuf.size());
        assertTrue(shuf.containsAll(src));

        assertEquals(0.82f, SpotifyProAudioSuite.resolveVinylSpeedMultiplier("SLOWED_REVERB"), 0.001f);
        assertEquals(1.25f, SpotifyProAudioSuite.resolveVinylSpeedMultiplier("NIGHTCORE"), 0.001f);
        assertEquals(0xFF00E5FF, SpotifyProAudioSuite.resolveAccentColor("CYBER_CYAN"));
        assertEquals(0xFFFF6600, SpotifyProAudioSuite.resolveAccentColor("#FF6600"));
        assertTrue(SpotifyProAudioSuite.isValidLanStreamUrl("http://192.168.1.10:4533/rest/stream?id=1"));
        assertFalse(SpotifyProAudioSuite.isValidLanStreamUrl("ftp://bad.host/file.mp3"));

        SpotifySettings.markApplied(SpotifyPatchFeature.ANDROID_AUTO_CAR_BRIDGE.id);
        assertTrue(SpotifyHooks.isAndroidAutoCallerAllowed("com.google.android.apps.auto.dhu"));
        assertTrue(SpotifyHooks.isAndroidAutoCallerAllowed("gb.xxy.hr"));
        assertFalse(SpotifyHooks.isAndroidAutoCallerAllowed("com.unknown.random.app"));
    }

    @Test
    public void exclusiveWeaponsBalanceSonglinkAndSnapshotJson() {
        float[] mono = SpotifyExclusiveWeapons.computeLeftRightGains(-50, true);
        assertEquals(1.0f, mono[0], 0.001f);
        assertEquals(1.0f, mono[1], 0.001f);

        float[] leftBias = SpotifyExclusiveWeapons.computeLeftRightGains(-40, false);
        assertEquals(1.0f, leftBias[0], 0.001f);
        assertEquals(0.6f, leftBias[1], 0.001f);

        assertEquals("https://song.link/s/4cOdK2wGLETKBW3PvgPWqT",
                SpotifyExclusiveWeapons.toSonglinkUrl("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=abc"));
        assertEquals("https://song.link/s/4cOdK2wGLETKBW3PvgPWqT",
                SpotifyExclusiveWeapons.toSonglinkUrl("spotify:track:4cOdK2wGLETKBW3PvgPWqT"));
        assertTrue(SpotifyExclusiveWeapons.toYouTubeMusicSearchUrl("Blinding Lights", "The Weeknd").contains("music.youtube.com"));

        String json = SpotifyExclusiveWeapons.buildTrackMetadataJson("spotify:track:4cOdK2wGLETKBW3PvgPWqT", "Track", "Artist", "Album");
        assertTrue(json.contains("\"songlink\":\"https://song.link/s/4cOdK2wGLETKBW3PvgPWqT\""));
    }

    @Test
    public void audiophileApexSuiteSkipperLoopAnkiLrclibAndDayNight() {
        assertTrue(SpotifyAudiophileApexSuite.shouldAutoSkipTrack("Song (Sped Up)", "Artist", "sped up, remix"));
        assertFalse(SpotifyAudiophileApexSuite.shouldAutoSkipTrack("Original Song", "Artist", "sped up, remix"));

        SpotifyAudiophileApexSuite.clearLoopPoints();
        assertFalse(SpotifyAudiophileApexSuite.isLoopConfigured());
        SpotifyAudiophileApexSuite.markLoopPointA(10_000L);
        SpotifyAudiophileApexSuite.markLoopPointB(25_000L);
        assertTrue(SpotifyAudiophileApexSuite.isLoopConfigured());
        assertEquals(15_000L, SpotifyAudiophileApexSuite.getLoopDurationMs());
        SpotifyAudiophileApexSuite.clearLoopPoints();

        assertTrue(SpotifyAudiophileApexSuite.isNightWindowHour(23));
        assertTrue(SpotifyAudiophileApexSuite.isNightWindowHour(3));
        assertFalse(SpotifyAudiophileApexSuite.isNightWindowHour(14));

        assertEquals("\"hello\",\"xin chao\",\"Track\"\n",
                SpotifyAudiophileApexSuite.formatAnkiCsvLine("hello", "xin chao", "Track"));
        assertTrue(SpotifyAudiophileApexSuite.buildLrclibApiUrl("The Weeknd", "Blinding Lights").contains("lrclib.net/api/get"));
    }

    @Test
    public void signatureTrustSurvivesSafeModeAndHasSigningCertificate() {
        SpotifySettings.markApplied(SpotifyPatchFeature.SPOOF_APK_SIGNATURE.id);
        SpotifySettings.setMasterPaused(true);
        try {
            assertTrue(SpotifySignatureTrust.isSpoofEnabled());
            byte[] cert = SpotifySignatureTrust.getSpotifyCertBytes();
            assertTrue(SpotifySignatureTrust.spoofHasSigningCertificate(false, "com.spotify.music", cert, 0));
            assertFalse(SpotifySignatureTrust.spoofHasSigningCertificate(false, "com.other.app", cert, 0));
            assertFalse(SpotifySignatureTrust.spoofHasSigningCertificate(false, "com.spotify.music", new byte[]{1, 2, 3}, 0));
        } finally {
            SpotifySettings.setMasterPaused(false);
        }
        assertEquals(0xFF1DB954, SpotifyProAudioSuite.resolveMaterialYouAccentColor(null));
    }

    @Test
    public void accentColorRemapperRecolorsSpotifyGreenAndPreservesAlpha() {
        SpotifySettings.markApplied(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO.id);
        SpotifySettings.putString(SpotifySettings.KEY_ACCENT_PRESET, "SAKURA_ROSE");
        SpotifySettings.putString(SpotifySettings.KEY_ACCENT_CUSTOM_HEX, "");
        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO, true);
        try {
            assertEquals(0xFFFF4D8D, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFF1DB954));
            assertEquals(0xFFFF4D8D, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFF1ED760));
            assertEquals(0x80FF4D8D, SpotifyProAudioSuite.remapSpotifyAccentColor(0x801DB954));
            assertEquals(0xFFFFFFFF, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFFFFFFFF));
            assertEquals(0xFF000000, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFF000000));
            assertEquals(0xFFFF3B5C, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFFFF3B5C));
        } finally {
            SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO, false);
        }
        assertEquals(0xFF1DB954, SpotifyProAudioSuite.remapSpotifyAccentColor(0xFF1DB954));
    }

    @Test
    public void signatureTrustDiagnosticSummaryAndStagedReceiverWorkInSafeMode() {
        SpotifySettings.markApplied(SpotifyPatchFeature.SPOOF_APK_SIGNATURE.id);
        SpotifySettings.setMasterPaused(true);
        try {
            SpotifySignatureTrust.stageReceiverObject(null);
            SpotifySignatureTrust.spoofSignersStaged(null);
            String diag = SpotifySignatureTrust.formatDiagnosticSummary();
            assertTrue(diag.contains("sig_pkg="));
            assertTrue(diag.contains("sig_info="));
            assertTrue(diag.contains("sig_cert="));
            assertTrue(diag.contains("sig_inst="));
        } finally {
            SpotifySettings.setMasterPaused(false);
        }
    }

    @Test
    public void masterPauseSuppressesAllRuntimeHooksAndSeparatesDiagnostics() {
        SpotifyHooks.clearHitCountersForTests();
        SpotifySettings.markApplied(SpotifyPatchFeature.HIDE_PREMIUM_TAB.id);
        SpotifySettings.markApplied(SpotifyPatchFeature.BLOCK_PLAYLIST_ADS_TRACKERS.id);
        SpotifySettings.markApplied(SpotifyPatchFeature.ZERO_AD_ID_PRIVACY.id);
        SpotifySettings.markApplied(SpotifyPatchFeature.ENABLE_THIRD_PARTY_WIDGETS.id);

        assertTrue(SpotifyHooks.isHidePremiumTabEnabled());
        assertTrue(SpotifyHooks.isBlockPlaylistAdsTrackersEnabled());
        assertTrue(SpotifyHooks.formatHitSummary().contains("hide_premium=1"));

        SpotifySettings.setMasterPaused(true);
        try {
            assertFalse(SpotifyHooks.isHidePremiumTabEnabled());
            assertFalse(SpotifyHooks.isBlockPlaylistAdsTrackersEnabled());
            assertFalse(SpotifyHooks.isZeroAdIdEnabled());
            assertFalse(SpotifyHooks.isEnableThirdPartyWidgetsEnabled());
            assertFalse(SpotifyHooks.isHideConcertsMerchEnabled());
            assertFalse(SpotifyHooks.isDisableCanvasEnabled());
            assertFalse(SpotifyHooks.isLabDjMixingAiPlaylistEnabled());
            String summary = SpotifyHooks.formatHitSummary();
            assertTrue(summary.startsWith("none"));
            assertTrue(summary.contains("suppressed_while_paused=["));
            assertTrue(summary.contains("hide_premium=1"));
            assertTrue(summary.contains("playlist_ads=1"));
            assertTrue(summary.contains("concerts_merch=1"));
            assertTrue(summary.contains("disable_canvas=1"));
            assertTrue(summary.contains("lab_dj_mix=1"));
        } finally {
            SpotifySettings.setMasterPaused(false);
            SpotifyHooks.clearHitCountersForTests();
        }
    }
}
