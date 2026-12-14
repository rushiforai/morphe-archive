/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveZTest.java
// Java / Pure JVM JUnit 4 / Comprehensive unit tests for Netflix Wave Z (2026 Play Store Feedback Killers)

package app.zaxor.extension.netflix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public final class NetflixWaveZTest {

    private static final class FakeCue {
        @SuppressWarnings("unused")
        public CharSequence text;

        FakeCue(CharSequence text) {
            this.text = text;
        }
    }

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixHomeFeedGuard.resetDedupeWindow();
        NetflixSubtitleCleaner.resetForTest();
        NetflixSettings.markApplied(NetflixPatchFeature.DECLUTTER_HOME_FEED.id);
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PREFERRED_LANGUAGE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.BACKGROUND_PLAYBACK.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PLAYER_SWIPE_GESTURES.id);
        NetflixSettings.markApplied(NetflixPatchFeature.HIDDEN_CATEGORIES.id);
        NetflixSettings.markApplied(NetflixPatchFeature.STORAGE_ARTWORK_CLEANER.id);
    }

    @After
    public void tearDown() {
        NetflixHomeFeedGuard.resetDedupeWindow();
        NetflixSubtitleCleaner.resetForTest();
        NetflixSettings.clearTestState();
    }

    // ---- 1. Home Feed 2026 Guard: Podcasts, Vertical Clips, Blacklist & Deduplication ----

    @Test
    public void homeFeedGuard_detectsPodcastsClipsBlacklistAndDeduplicatesWindow() {
        assertTrue(NetflixHomeFeedGuard.isPodcastRowText("pinotcuratedpodcastepisodicentitytreatment"));
        assertTrue(NetflixHomeFeedGuard.isPodcastRowText("podcast_series"));
        assertFalse(NetflixHomeFeedGuard.isPodcastRowText("standard action movies"));

        assertTrue(NetflixHomeFeedGuard.isExpandedClipsRowText("pinotverticalclipgallerysectiontreatment"));
        assertTrue(NetflixHomeFeedGuard.isExpandedClipsRowText("fastlaughsrow"));
        assertTrue(NetflixHomeFeedGuard.isExpandedClipsRowText("verticalclipsinglemodule"));

        assertEquals("kinh di, reality tv",
                NetflixHomeFeedGuard.normalizeBlacklistCsv("  Kinh Dị , Reality TV , a , kinh di "));
        assertTrue(NetflixHomeFeedGuard.matchesBlacklist("Phim Kinh Dị Đêm Khuya", "kinh di, reality"));
        assertFalse(NetflixHomeFeedGuard.matchesBlacklist("Action Thriller 2026", "kinh di, reality"));

        assertEquals("80192098", NetflixHomeFeedGuard.extractVideoEntityKey("PinotEntity(unifiedEntityId=80192098, title=Test)"));
        assertEquals("70143836", NetflixHomeFeedGuard.extractVideoEntityKey("RowItem(videoId=70143836)"));

        // Sliding 12s dedupe window
        assertFalse(NetflixHomeFeedGuard.checkAndRecordSeenEntity("80192098", 1_000L));
        assertTrue(NetflixHomeFeedGuard.checkAndRecordSeenEntity("80192098", 4_000L));
        assertFalse(NetflixHomeFeedGuard.checkAndRecordSeenEntity("70143836", 5_000L));
        // After >12s window expires, same entity is allowed again
        assertFalse(NetflixHomeFeedGuard.checkAndRecordSeenEntity("80192098", 20_000L));
    }

    // ---- 2. Native Subtitle CC/SDH Noise Filter & Cue Reflection Pipeline ----

    @Test
    public void subtitleCleaner_stripsSdhNoisePreservesYearsAndFiltersReflectionCues() {
        assertEquals("", NetflixSubtitleCleaner.stripSdhNoise("[dramatic music playing]"));
        assertEquals("", NetflixSubtitleCleaner.stripSdhNoise("♪ Singing in the rain ♪"));
        assertEquals("Hello there!", NetflixSubtitleCleaner.stripSdhNoise("[door creaks]\nMAN: Hello there! (sighs heavily)"));
        assertEquals("Back in (1999) we met.", NetflixSubtitleCleaner.stripSdhNoise("Back in (1999) we met."));
        assertEquals("- We have to go.\n- Right now!",
                NetflixSubtitleCleaner.stripSdhNoise("- GUARD 1: We have to go. [footsteps]\n- WOMAN: Right now!"));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setStripSdhSubtitles(true);
        NetflixSubtitleCleaner.configureCueTextField("text");

        FakeCue noiseOnly = new FakeCue("[thunder rumbles]");
        FakeCue mixed = new FakeCue("DETECTIVE: Freeze! (gun clicks)");
        List<?> result = NetflixSubtitleCleaner.filterNativeCues(null, Arrays.asList(noiseOnly, mixed));
        assertEquals(1, result.size());
        assertEquals("Freeze!", ((FakeCue) result.get(0)).text.toString());
    }

    // ---- 3. OLED HDR Soft Gray & Warm Cream Foreground Color Override ----

    @Test
    public void subtitleStyle_overridesForegroundColorForHdrSoftGrayAndWarmCream() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setSubtitleColor("dim_gray");
        assertEquals(0xFFB8B8B8, NetflixRuntime.overrideSubtitleForegroundColor(0xFFFFFFFF));

        NetflixSettings.setSubtitleColor("cream");
        assertEquals(0xFFEAE0C8, NetflixRuntime.overrideSubtitleForegroundColor(0xFFFFFFFF));

        NetflixSettings.setSubtitleColor("white");
        assertEquals(0xFFFFFFFF, NetflixRuntime.overrideSubtitleForegroundColor(0xFFFFFFFF));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, false);
        NetflixSettings.setSubtitleColor("dim_gray");
        assertEquals(0xFFFFFFFF, NetflixRuntime.overrideSubtitleForegroundColor(0xFFFFFFFF));
    }

    // ---- 4. Anti-Spoiler Episode Guard & Auto-Title Plausibility Filter ----

    @Test
    public void spoilerGuard_masksOnlyUnwatchedNonCurrentEpisodesAndFiltersPlausibleTitles() {
        assertFalse(NetflixSpoilerGuard.shouldMaskEpisode(false, 0, false, 3));
        assertFalse(NetflixSpoilerGuard.shouldMaskEpisode(true, 0, true, 3));
        assertFalse(NetflixSpoilerGuard.shouldMaskEpisode(true, 45, false, 3));
        assertTrue(NetflixSpoilerGuard.shouldMaskEpisode(true, 0, false, 3));

        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("Play"));
        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("My List"));
        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("2026"));
        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("1h 45m"));
        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("T18+"));
        assertFalse(NetflixSpoilerGuard.isPlausibleMovieTitle("⭐ IMDb · SRT"));
        assertTrue(NetflixSpoilerGuard.isPlausibleMovieTitle("Stranger Things"));
        assertTrue(NetflixSpoilerGuard.isPlausibleMovieTitle("Dáng Hình Âm Thanh"));
    }

    // ---- 5. Pause on Screen Off Guard ----

    @Test
    public void screenOffGuard_pausesOnlyWhenEnabledAndNotBackgroundOrBlackout() {
        assertTrue(NetflixScreenOffGuard.shouldPauseOnScreenOff(true, false, false));
        assertFalse(NetflixScreenOffGuard.shouldPauseOnScreenOff(false, false, false));
        assertFalse(NetflixScreenOffGuard.shouldPauseOnScreenOff(true, true, false));
        assertFalse(NetflixScreenOffGuard.shouldPauseOnScreenOff(true, false, true));
    }

    // ---- 6. Accidental Tap-to-Seek Guard ----

    @Test
    public void playerGestures_tapSeekGuardBlocksStationarySeekbarTapButAllowsDragsAndCorners() {
        // Stationary short tap in central lower seekbar strip -> blocked
        assertTrue(NetflixPlayerGestures.isAccidentalSeekbarTap(500f, 880f, 504f, 882f, 1000, 1000, 16f, 110L));
        // Intentional horizontal drag on seekbar -> allowed
        assertFalse(NetflixPlayerGestures.isAccidentalSeekbarTap(500f, 880f, 620f, 880f, 1000, 1000, 16f, 180L));
        // Long press (>260ms) -> allowed
        assertFalse(NetflixPlayerGestures.isAccidentalSeekbarTap(500f, 880f, 500f, 880f, 1000, 1000, 16f, 400L));
        // Center screen tap (toggle controls) -> allowed
        assertFalse(NetflixPlayerGestures.isAccidentalSeekbarTap(500f, 500f, 500f, 500f, 1000, 1000, 16f, 80L));
        // Corner button tap (left 4% X) -> allowed
        assertFalse(NetflixPlayerGestures.isAccidentalSeekbarTap(40f, 880f, 40f, 880f, 1000, 1000, 16f, 80L));
    }

    // ---- 7. 1-Tap Soft Reload Cache Guard Protects Auth / DRM / Offline Downloads ----

    @Test
    public void waveRStudio_softReloadCacheFilterProtectsAuthDrmDownloads() throws Exception {
        File tmp = Files.createTempDirectory("nf_wavez_cache_test").toFile();
        try {
            File graphql = new File(tmp, "graphql_cache");
            File exo = new File(tmp, "exo_player_cache");
            File offline = new File(tmp, "offline_downloads");
            File drm = new File(tmp, "widevine_drm");
            File auth = new File(tmp, "account_auth");
            assertTrue(graphql.mkdir());
            assertTrue(exo.mkdir());
            assertTrue(offline.mkdir());
            assertTrue(drm.mkdir());
            assertTrue(auth.mkdir());

            assertTrue(NetflixWaveRStudio.isStuckMetadataDir(graphql));
            assertTrue(NetflixWaveRStudio.isStuckMetadataDir(exo));
            assertFalse(NetflixWaveRStudio.isStuckMetadataDir(offline));
            assertFalse(NetflixWaveRStudio.isStuckMetadataDir(drm));
            assertFalse(NetflixWaveRStudio.isStuckMetadataDir(auth));
        } finally {
            File[] kids = tmp.listFiles();
            if (kids != null) {
                for (File k : kids) {
                    //noinspection ResultOfMethodCallIgnored
                    k.delete();
                }
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    // ---- 8. Wave Z Typed JSON Backup Round-Trip ----

    @Test
    public void waveZSettings_surviveTypedJsonBackupRoundTrip() {
        NetflixSettings.setHidePodcasts(false);
        NetflixSettings.setDedupeHomeFeed(true);
        NetflixSettings.setHomeBlacklistKeywords("reality, horror");
        NetflixSettings.setAntiSpoilerEpisodes(true);
        NetflixSettings.setDetailsLookupChipEnabled(false);
        NetflixSettings.setStripSdhSubtitles(true);
        NetflixSettings.setPreferNonSdh(false);
        NetflixSettings.setSubtitleCharOpacity("SEMI_TRANSPARENT");
        NetflixSettings.setFixSubtitleHyperOsDim(false);
        NetflixSettings.setPauseOnScreenOff(true);
        NetflixSettings.setPreventTapSeek(true);

        String exported = NetflixSettings.exportJson();
        NetflixSettings.resetAllToDefaults();
        assertTrue(NetflixSettings.isHidePodcasts());
        assertFalse(NetflixSettings.isDedupeHomeFeed());
        assertEquals("", NetflixSettings.getHomeBlacklistKeywords());
        assertFalse(NetflixSettings.isAntiSpoilerEpisodes());
        assertTrue(NetflixSettings.isDetailsLookupChipEnabled());
        assertFalse(NetflixSettings.isStripSdhSubtitles());
        assertTrue(NetflixSettings.isPreferNonSdh());
        assertEquals("OPAQUE", NetflixSettings.getSubtitleCharOpacity());
        assertTrue(NetflixSettings.isFixSubtitleHyperOsDim());
        assertFalse(NetflixSettings.isPauseOnScreenOff());
        assertFalse(NetflixSettings.isPreventTapSeek());

        int restored = NetflixSettings.importJson(exported);
        assertTrue("Expected >= 11 restored Wave Z keys, got " + restored, restored >= 11);
        assertFalse(NetflixSettings.isHidePodcasts());
        assertTrue(NetflixSettings.isDedupeHomeFeed());
        assertEquals("reality, horror", NetflixSettings.getHomeBlacklistKeywords());
        assertTrue(NetflixSettings.isAntiSpoilerEpisodes());
        assertFalse(NetflixSettings.isDetailsLookupChipEnabled());
        assertTrue(NetflixSettings.isStripSdhSubtitles());
        assertFalse(NetflixSettings.isPreferNonSdh());
        assertEquals("SEMI_TRANSPARENT", NetflixSettings.getSubtitleCharOpacity());
        assertFalse(NetflixSettings.isFixSubtitleHyperOsDim());
        assertTrue(NetflixSettings.isPauseOnScreenOff());
        assertTrue(NetflixSettings.isPreventTapSeek());
    }

    // ---- 9. Clean-Room CLCS & UMA Household/Travel Prompt Guard ----

    @Test
    public void householdPromptGuard_suppressesOnlyHouseholdTravelAndMisdetectionScreens() {
        NetflixRuntime.markApplied("household_prompt_guard");
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD, true);

        assertTrue(NetflixRuntime.shouldSuppressClcsScreen(
                "Screen(serverState=UpdatePrimaryHome.Screen, loggingViewName=Multihousehold.General.Modal)"));
        assertTrue(NetflixRuntime.shouldSuppressClcsScreen(
                "Screen(navigationMarker=VerifyTravel.Screen, componentTree=mhuVerifyTravel)"));
        assertTrue(NetflixRuntime.shouldSuppressClcsScreen(
                "Screen(serverState=MisdetectionResolutionScreen.Screen)"));
        assertFalse(NetflixRuntime.shouldSuppressClcsScreen(
                "Screen(serverState=PlanSelection, loggingViewName=CLCSOpenWebView)"));
        assertTrue(NetflixRuntime.shouldSuppressMultihouseholdNudge(new Object()));
        assertFalse(NetflixRuntime.shouldAllowUmaAlert(true, "UmaAlert(title=UpdatePrimaryHome, blocking=true)"));
        assertTrue(NetflixRuntime.shouldAllowUmaAlert(true, "UmaAlert(title=BillingAlert, blocking=true)"));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD, false);
        assertFalse(NetflixRuntime.shouldSuppressClcsScreen(
                "Screen(serverState=UpdatePrimaryHome.Screen)"));
        assertFalse(NetflixRuntime.shouldSuppressMultihouseholdNudge(new Object()));
    }

    // ---- 10. Consolidated 50-Patch Wave Features (Aspect Zoom, Study Pause, Trakt) ----

    @Test
    public void wave50Features_aspectScaleAndStudyPauseWorkCleanly() {
        assertEquals(1.0f, NetflixAiSubTranslator.resolveAspectScale("Fit"), 0.001f);
        assertEquals(1.18f, NetflixAiSubTranslator.resolveAspectScale("21:9"), 0.001f);
        assertEquals(1.35f, NetflixAiSubTranslator.resolveAspectScale("135%"), 0.001f);
        assertEquals("Trakt.tv: Token not set", NetflixTraktScrobbler.buildStatusSummary());
        assertFalse(NetflixTraktScrobbler.isVerified());

        // Real-duration progress math (120-min movie at 30 min = 25.0%, NOT hardcoded 60-min 50.0%)
        assertEquals(25.0, NetflixPlayerToolbox.computeScrobbleProgressPercent(30 * 60_000L, 120 * 60_000L), 0.01);
        assertEquals(-1.0, NetflixPlayerToolbox.computeScrobbleProgressPercent(30 * 60_000L, 0L), 0.01);

        // Unverified token must NOT report Connected
        NetflixSettings.putString("nf_trakt_client_id", "cid_test");
        NetflixSettings.putString("nf_trakt_access_token", "tok_test");
        assertTrue(NetflixTraktScrobbler.isConfigured());
        assertFalse(NetflixTraktScrobbler.isVerified());
        assertTrue(NetflixTraktScrobbler.buildStatusSummary().contains("unverified"));

        // AI Sub Translator bounded retry backoff (does not permanently poison cache on first transient failure)
        NetflixAiSubTranslator.resetCachesForTest();
        assertTrue(NetflixAiSubTranslator.shouldAllowRetryForTest("vi:Hello", 1_000L));
        NetflixAiSubTranslator.recordFailureForTest("vi:Hello", 1_000L);
        assertFalse(NetflixAiSubTranslator.shouldAllowRetryForTest("vi:Hello", 5_000L));
        assertTrue(NetflixAiSubTranslator.shouldAllowRetryForTest("vi:Hello", 15_000L));
        NetflixAiSubTranslator.recordFailureForTest("vi:Hello", 15_000L);
        // After max retries (2), stops hammering endpoint for this cue
        assertFalse(NetflixAiSubTranslator.shouldAllowRetryForTest("vi:Hello", 999_999L));

        NetflixAiSubTranslator.recordActiveCue("Hello world");
        assertEquals("Hello world", NetflixAiSubTranslator.getLastActiveCue());
        NetflixAiSubTranslator.recordActiveCue("");
        assertEquals("", NetflixAiSubTranslator.getLastActiveCue());
    }
}
