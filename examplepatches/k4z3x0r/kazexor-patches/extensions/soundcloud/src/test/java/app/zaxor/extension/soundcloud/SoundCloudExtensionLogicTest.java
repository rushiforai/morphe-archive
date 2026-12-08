// extensions/soundcloud/src/test/java/app/zaxor/extension/soundcloud/SoundCloudExtensionLogicTest.java
// Java / Pure JVM JUnit 4 / Comprehensive logic & DSP unit tests for Zaxor SoundCloud extension

package app.zaxor.extension.soundcloud;

import org.junit.Before;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.extension.soundcloud.audio.SoundCloudAbLoop;
import app.zaxor.extension.soundcloud.audio.SoundCloudAudioStudio;
import app.zaxor.extension.soundcloud.audio.SoundCloudCrossfade;
import app.zaxor.extension.soundcloud.audio.SoundCloudForegroundGuard;
import app.zaxor.extension.soundcloud.audio.SoundCloudListeningStats;
import app.zaxor.extension.soundcloud.audio.SoundCloudLyrics;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlayMode;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlayNext;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlaybackSpeed;
import app.zaxor.extension.soundcloud.audio.SoundCloudPreviewSkipper;
import app.zaxor.extension.soundcloud.audio.SoundCloudShakeDetector;
import app.zaxor.extension.soundcloud.audio.SoundCloudSilenceSkipper;
import app.zaxor.extension.soundcloud.audio.SoundCloudStreamCache;
import app.zaxor.extension.soundcloud.auto.HomeMapper;
import app.zaxor.extension.soundcloud.dsp.EffectParams;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerController;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerMath;
import app.zaxor.extension.soundcloud.ui.SoundCloudDuplicateFilter;
import app.zaxor.extension.soundcloud.ui.SoundCloudLikesWidgetFix;
import app.zaxor.extension.soundcloud.ui.SoundCloudStreamReposts;
import app.zaxor.extension.soundcloud.ui.SoundCloudStreamingQualityInfo;
import app.zaxor.extension.soundcloud.ui.SoundCloudWidgetHeart;
import app.zaxor.extension.soundcloud.ui.VietnameseLabels;

import static org.junit.Assert.*;

public class SoundCloudExtensionLogicTest {

    @Before
    public void setUp() {
        SoundCloudSettings.resetForTesting();
        SoundCloudCrossfade.resetForTesting();
        SoundCloudListeningStats.clearAll();
        SoundCloudLogger.clear();
    }

    @Test
    public void settingsMasterPauseDefaultsResetAndJsonBackupRoundTrip() {
        SoundCloudSettings.markApplied("software_equalizer");
        SoundCloudSettings.markApplied("clean_tracking_urls");
        assertTrue(SoundCloudSettings.isActive("software_equalizer"));
        assertTrue(SoundCloudSettings.isActive("clean_tracking_urls"));

        SoundCloudSettings.setMasterPaused(true);
        assertFalse(SoundCloudSettings.isActive("software_equalizer"));
        assertFalse(SoundCloudSettings.isActive("clean_tracking_urls"));
        SoundCloudSettings.setMasterPaused(false);
        assertTrue(SoundCloudSettings.isActive("software_equalizer"));

        SoundCloudSettings.setSpeedPercent(125);
        SoundCloudSettings.setStereoBalancePercent(-40);
        SoundCloudSettings.setMonoDownmixEnabled(true);
        SoundCloudSettings.setStereoWidthPercent(135);
        SoundCloudSettings.setSafeCeilingDb(-6);
        SoundCloudSettings.setNightDimmerPercent(15);
        SoundCloudSettings.setInboxPollSeconds(240);
        SoundCloudSettings.setWaveformAccentColor(0xFF00D2FF);

        String json = SoundCloudSettings.exportBackupJson();
        assertTrue(json.contains("zaxor-soundcloud-settings"));

        SoundCloudSettings.resetAllToDefaults();
        assertEquals(100, SoundCloudSettings.getSpeedPercent());
        assertEquals(0, SoundCloudSettings.getStereoBalancePercent());
        assertFalse(SoundCloudSettings.isMonoDownmixEnabled());

        int restored = SoundCloudSettings.importBackupJson(json);
        assertTrue("Expected restored keys > 5, got " + restored, restored > 5);
        assertEquals(125, SoundCloudSettings.getSpeedPercent());
        assertEquals(-40, SoundCloudSettings.getStereoBalancePercent());
        assertTrue(SoundCloudSettings.isMonoDownmixEnabled());
        assertEquals(135, SoundCloudSettings.getStereoWidthPercent());
        assertEquals(-6f, SoundCloudSettings.getSafeCeilingDb(), 0.01f);
        assertEquals(15, SoundCloudSettings.getNightDimmerPercent());
        assertEquals(240, SoundCloudSettings.getInboxPollSeconds());
        assertEquals(0xFF00D2FF, SoundCloudSettings.getWaveformAccentColor());

        assertEquals(-1, SoundCloudSettings.importBackupJson("{\"format\":\"wrong\"}"));
    }

    @Test
    public void urlCleanerStripsTrackingParamsAndPreservesValidLinks() {
        String dirty = "https://soundcloud.com/artist/track-name?si=abc123&utm_source=clipboard&utm_medium=text&ref=clipboard&fbclid=xyz&in=artist/sets/album";
        String cleaned = SoundCloudUrlCleaner.cleanUrl(dirty);
        assertEquals("https://soundcloud.com/artist/track-name?in=artist/sets/album", cleaned);

        String pure = "https://soundcloud.com/artist/track-name?si=12345&utm_campaign=share";
        assertEquals("https://soundcloud.com/artist/track-name", SoundCloudUrlCleaner.cleanUrl(pure));

        String text = "Check this track https://soundcloud.com/dj/mix?si=999&utm_source=app right now!";
        assertEquals("Check this track https://soundcloud.com/dj/mix right now!", SoundCloudUrlCleaner.cleanText(text));
    }

    @Test
    public void dspSoftEffectsNeutralPassthroughEqMonoBalanceAndSafeCeiling() {
        SoftEffects fx = new SoftEffects();
        fx.configure(48_000, 2, SoftEffects.ENCODING_PCM_FLOAT);
        fx.setParams(EffectParams.NONE);

        ByteBuffer in = ByteBuffer.allocate(4 * 2 * 64).order(ByteOrder.nativeOrder());
        ByteBuffer out = ByteBuffer.allocate(4 * 2 * 64).order(ByteOrder.nativeOrder());
        for (int i = 0; i < 64; i++) {
            in.putFloat(0.6f); // L
            in.putFloat(0.2f); // R
        }
        in.flip();
        assertFalse("Neutral params must bypass cleanly", fx.process(in, out));

        // Mono downmix: L=0.6, R=0.2 -> both become ~0.4
        EffectParams mono = new EffectParams(new float[10], 0f, 0f, 0, false, 0f, true, 1.0f, 0f);
        fx.configure(48_000, 2, SoftEffects.ENCODING_PCM_FLOAT);
        fx.setParams(mono);
        in.rewind();
        out.clear();
        assertTrue(fx.process(in, out));
        out.flip();
        float l = out.getFloat();
        float r = out.getFloat();
        assertEquals(l, r, 0.005f);
        assertEquals(0.4f, l, 0.02f);

        // Full left balance: R attenuated to 0, L stays ~0.6
        EffectParams leftOnly = new EffectParams(new float[10], 0f, 0f, 0, false, -1.0f, false, 1.0f, 0f);
        fx.configure(48_000, 2, SoftEffects.ENCODING_PCM_FLOAT);
        fx.setParams(leftOnly);
        in.rewind();
        out.clear();
        assertTrue(fx.process(in, out));
        out.flip();
        float l2 = out.getFloat();
        float r2 = out.getFloat();
        assertTrue("Left channel should remain active", Math.abs(l2) > 0.5f);
        assertEquals("Right channel should be attenuated", 0f, r2, 0.01f);

        // Safe ear-protection ceiling (-12 dB -> ~0.243 linear max)
        EffectParams safeCeil = new EffectParams(new float[10], 6f, 0f, 0, false, 0f, false, 1.0f, -12f);
        fx.configure(48_000, 2, SoftEffects.ENCODING_PCM_FLOAT);
        fx.setParams(safeCeil);
        ByteBuffer loud = ByteBuffer.allocate(4 * 2 * 128).order(ByteOrder.nativeOrder());
        ByteBuffer limited = ByteBuffer.allocate(4 * 2 * 128).order(ByteOrder.nativeOrder());
        for (int i = 0; i < 128; i++) {
            loud.putFloat(0.95f);
            loud.putFloat(-0.95f);
        }
        loud.flip();
        fx.process(loud, limited);
        limited.flip();
        double maxAbs = 0;
        while (limited.hasRemaining()) {
            maxAbs = Math.max(maxAbs, Math.abs(limited.getFloat()));
        }
        assertTrue("Safe ceiling -12 dB must clamp peak <= 0.26, got " + maxAbs, maxAbs <= 0.26);
        assertEquals(14, SoundCloudAudioStudio.PRESETS.size());
    }

    @Test
    public void playbackSpeedRetimedDetectorAndCrossfadeCurve() {
        assertTrue(SoundCloudPlaybackSpeed.isRetimedTitle("Midnight City (Slowed + Reverb)"));
        assertTrue(SoundCloudPlaybackSpeed.isRetimedTitle("Dreamscape [Nightcore]"));
        assertTrue(SoundCloudPlaybackSpeed.isRetimedTitle("Hit Song sped-up version"));
        assertFalse(SoundCloudPlaybackSpeed.isRetimedTitle("Original Studio Mix"));

        assertEquals(1f, SoundCloudCrossfade.computeFadeGain(15_000, 180_000, 4_000, true), 0.001f);
        float fadeInMid = SoundCloudCrossfade.computeFadeGain(2_000, 180_000, 4_000, true);
        assertEquals(0.5f, fadeInMid, 0.02f);
        float fadeOutEnd = SoundCloudCrossfade.computeFadeGain(178_000, 180_000, 4_000, false);
        assertEquals(0.5f, fadeOutEnd, 0.02f);
        assertEquals(1f, SoundCloudCrossfade.computeFadeGain(5_000, 10_000, 4_000, true), 0.001f);
    }

    @Test
    public void foregroundGuardDetectsDemotedMediaServiceOnApi29Plus() {
        assertFalse(SoundCloudForegroundGuard.isActuallyInForeground(false, 35, 2));
        assertTrue(SoundCloudForegroundGuard.isActuallyInForeground(true, 28, 0));
        assertFalse(SoundCloudForegroundGuard.isActuallyInForeground(true, 35, 0));
        assertTrue(SoundCloudForegroundGuard.isActuallyInForeground(true, 35, 2)); // FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK = 2
    }

    @Test
    public void localListeningStatsTracksDurationPlaysAndTopTracks() {
        SoundCloudSettings.markApplied("listening_stats");
        SoundCloudListeningStats.onPlaybackItemAt("soundcloud:tracks:101", "Sunset Tape", 1_000L);
        SoundCloudListeningStats.onPlayerStateAt(true, 3, 1_000L);
        // Listen for 25 seconds (>= 20s threshold -> 1 play)
        SoundCloudListeningStats.onPlayerStateAt(false, 4, 26_000L);

        assertEquals(1, SoundCloudListeningStats.getTotalPlays());
        assertEquals(25_000L, SoundCloudListeningStats.getTotalListenedMs());
        List<SoundCloudListeningStats.TrackStat> top = SoundCloudListeningStats.getTopTracks(5);
        assertEquals(1, top.size());
        assertEquals("Sunset Tape", top.get(0).title);
        assertEquals("25s", SoundCloudListeningStats.formatDuration(25_000L));
        assertEquals("1h 05m", SoundCloudListeningStats.formatDuration(3900_000L));

        SoundCloudListeningStats.clearAll();
        assertEquals(0, SoundCloudListeningStats.getTotalPlays());
        assertTrue(SoundCloudListeningStats.getTopTracks(5).isEmpty());
    }

    @Test
    public void widgetHeartContrastFitDistinguishesVibrantAndMonochromeCovers() {
        assertEquals("Monochrome grey returns 0", 0, SoundCloudWidgetHeart.fitAccentRgb(120, 120, 120, true));
        assertEquals("Near-black returns 0", 0, SoundCloudWidgetHeart.fitAccentRgb(10, 12, 14, false));

        int darkCardAccent = SoundCloudWidgetHeart.fitAccentRgb(255, 85, 0, true);
        int lightCardAccent = SoundCloudWidgetHeart.fitAccentRgb(255, 85, 0, false);
        assertNotEquals(0, darkCardAccent);
        assertNotEquals(0, lightCardAccent);
        assertNotEquals("Night and day luminance fittings should differ", darkCardAccent, lightCardAccent);
    }

    @Test
    public void streamCachePlayNextSleepTimerI18nAndVietnameseLabels() {
        long cap = SoundCloudStreamCache.limitBySpace(5L * 1024 * 1024 * 1024, 0L);
        assertEquals(4L * 1024 * 1024 * 1024, cap);
        long lowSpace = SoundCloudStreamCache.limitBySpace(500L * 1024 * 1024, 0L);
        assertEquals(120L * 1024 * 1024, lowSpace);

        // PlayNext FIFO: playing=0 with [PUT_NEXT, PUT_NEXT, QUEUE] inserts at index 3
        assertEquals(1, SoundCloudPlayNext.computeInsertPosition(0, Collections.singletonList(SoundCloudPlayNext.Kind.QUEUE)));
        assertEquals(3, SoundCloudPlayNext.computeInsertPosition(0, Arrays.asList(
                SoundCloudPlayNext.Kind.PUT_NEXT, SoundCloudPlayNext.Kind.PUT_NEXT, SoundCloudPlayNext.Kind.QUEUE)));

        // SleepTimerMath & Controller
        assertEquals("1 h 30 min", SleepTimerMath.formatMinutes(90, false));
        assertEquals("1 giờ 30 phút", SleepTimerMath.formatMinutes(90, true));
        List<Integer> favs = SleepTimerMath.parseFavorites("15,30,45");
        assertTrue(SleepTimerMath.addFavorite(favs, 20));
        assertFalse(SleepTimerMath.addFavorite(favs, 30));
        assertEquals(Arrays.asList(15, 20, 30, 45), favs);

        final int[] started = {0};
        final boolean[] running = {false};
        SleepTimerController ctrl = new SleepTimerController(new SleepTimerController.Backend() {
            @Override public boolean isRunning() { return running[0]; }
            @Override public void start(int m) { started[0] = m; running[0] = true; }
            @Override public void stop() { running[0] = false; }
            @Override public void extend(int m) { started[0] += m; }
        });
        ctrl.onPreset(25);
        assertTrue(running[0]);
        assertEquals(25, started[0]);
        assertTrue(ctrl.onAddTime());
        assertEquals(30, started[0]);

        // Vietnamese search folding & SDUI labels
        assertEquals("hen gio tat nhac", SoundCloudI18n.foldForSearch("Hẹn giờ tắt nhạc"));
        SoundCloudSettings.markApplied("vietnamese_language");
        SoundCloudSettings.setLanguage("vi");
        assertEquals("Gợi ý cho bạn", VietnameseLabels.translate("Recommended for you"));
        assertEquals("Thêm nhạc bạn yêu thích", VietnameseLabels.translate("More of what you like"));

        // Android Auto HomeMapper handles empty/null safely
        assertTrue(HomeMapper.map(new Object(), null).isEmpty());

        // Stream reposts filter drops matching items while preserving originals
        List<String> filtered = SoundCloudStreamReposts.filterList(
                Arrays.asList("orig1", "repost1", "orig2"),
                s -> s.startsWith("repost")
        );
        assertEquals(Arrays.asList("orig1", "orig2"), filtered);
    }

    @Test
    public void soundCloudGoFlagsUpsellsAndAdsRespectTogglesAndMasterPause() {
        SoundCloudSettings.markApplied("soundcloud_go");
        assertTrue(SoundCloudGo.isEnabled());
        assertEquals(1, SoundCloudGo.filterFeatureOverride("offline_sync"));
        assertEquals(1, SoundCloudGo.filterFeatureOverride("no_audio_ads"));
        assertEquals(1, SoundCloudGo.filterFeatureOverride("hq_audio"));
        assertEquals(-1, SoundCloudGo.filterFeatureOverride("other_flag"));
        assertTrue(SoundCloudGo.filterFeatureEnabled("offline_sync", false));
        assertFalse(SoundCloudGo.filterFeatureEnabled("other_flag", false));
        assertEquals("high_tier", SoundCloudGo.resolvePlanTierString("free"));
        assertEquals("go-plus", SoundCloudGo.resolvePlanCode("free"));
        assertEquals("SoundCloud Go+", SoundCloudGo.resolvePlanTitle("Free"));
        assertFalse(SoundCloudGo.shouldShowUpsell(true));
        assertTrue(SoundCloudGo.shouldHideUpsells());
        assertFalse(SoundCloudGo.shouldRequestAds(true));

        // Individual toggles can disable specific flags while keeping others active
        SoundCloudSettings.setGoOfflineSyncEnabled(false);
        assertEquals(0, SoundCloudGo.filterFeatureOverride("offline_sync"));
        assertFalse(SoundCloudGo.isOfflineSyncEnabled(true));
        assertTrue(SoundCloudGo.isHqAudioEnabled(false));

        // Master pause restores stock behaviour across all hooks
        SoundCloudSettings.setMasterPaused(true);
        assertFalse(SoundCloudGo.isEnabled());
        assertEquals(-1, SoundCloudGo.filterFeatureOverride("hq_audio"));
        assertEquals("free", SoundCloudGo.resolvePlanTierString("free"));
        assertEquals("free", SoundCloudGo.resolvePlanCode("free"));
        assertEquals("Free", SoundCloudGo.resolvePlanTitle("Free"));
        assertFalse(SoundCloudGo.filterFeatureEnabled("offline_sync", false));
        assertTrue(SoundCloudGo.shouldShowUpsell(true));
        assertTrue(SoundCloudGo.shouldRequestAds(true));
    }

    @Test
    public void abLoopPreviewSkipperSilenceSkipperShakeAndPromotedFilterWork() {
        // A-B Loop
        SoundCloudAbLoop.resetForTesting();
        SoundCloudSettings.markApplied("ab_loop");
        SoundCloudAbLoop.setLoopRangeForTesting("track:1", 10_000L, 25_000L);
        assertFalse(SoundCloudAbLoop.shouldSeekOnProgress(24_000L));
        assertTrue(SoundCloudAbLoop.shouldSeekOnProgress(25_500L));
        SoundCloudAbLoop.onTrackChanged("track:2");
        assertEquals(-1L, SoundCloudAbLoop.getPointAMs());

        // 30s Preview duration detector
        assertTrue(SoundCloudPreviewSkipper.isPreviewDuration(30_000L));
        assertFalse(SoundCloudPreviewSkipper.isPreviewDuration(20_000L)); // 20s skit must NOT be falsely skipped
        assertFalse(SoundCloudPreviewSkipper.isPreviewDuration(180_000L));

        // Silence Skipper drops extended silent PCM float buffer
        SoundCloudSettings.markApplied("silence_skipper");
        SoundCloudSettings.putBoolean("sc_silence_skipper", true);
        SoundCloudSilenceSkipper skipper = new SoundCloudSilenceSkipper();
        ByteBuffer silent = ByteBuffer.allocate(4 * 2 * 24_000).order(ByteOrder.nativeOrder());
        assertTrue(skipper.shouldSkip(silent, 48_000, 2, SoftEffects.ENCODING_PCM_FLOAT));
        assertEquals(0, silent.remaining());

        // Shake Detector threshold & debounce
        assertTrue(SoundCloudShakeDetector.shouldTrigger(2.5f, 2.35f, 5_000L, 1_000L));
        assertFalse(SoundCloudShakeDetector.shouldTrigger(2.5f, 2.35f, 1_500L, 1_000L));
        assertFalse(SoundCloudShakeDetector.shouldTrigger(1.2f, 2.35f, 5_000L, 1_000L));

        // Obfuscated PlaybackItem URN extraction (e.g. AudioPlaybackItem.h() -> TrackUrn)
        assertEquals("soundcloud:tracks:987654", SoundCloudPlaybackSpeed.extractUrn(new ObfuscatedPlaybackItem()));
    }

    @Test
    public void telemetryDedupLyricsPlayModeWidgetAndExpandedGoAdsWork() {
        // 1. Smart telemetry preserves PlaybackSessionEvent, blocks AdPlaybackSessionEvent & generic UI events
        SoundCloudTelemetry.resetForTesting();
        SoundCloudSettings.markApplied("disable_telemetry");
        assertTrue(SoundCloudTelemetry.shouldTrackEvent(new FakePlaybackSessionEvent()));
        assertFalse(SoundCloudTelemetry.shouldTrackEvent(new FakeAdPlaybackSessionEvent()));
        assertFalse(SoundCloudTelemetry.shouldTrackEvent(new Object()));
        assertFalse(SoundCloudTelemetry.shouldTrackTelemetry());
        assertEquals(3, SoundCloudTelemetry.getBlockedCount());
        SoundCloudSettings.setMasterPaused(true);
        assertTrue(SoundCloudTelemetry.shouldTrackEvent(new Object()));
        SoundCloudSettings.setMasterPaused(false);

        // 2. Consent popup bypass respects setting & master pause
        SoundCloudSettings.markApplied("disable_consent_popup");
        assertFalse(SoundCloudRuntime.shouldUseRealConsent(true));
        SoundCloudSettings.setMasterPaused(true);
        assertTrue(SoundCloudRuntime.shouldUseRealConsent(true));
        SoundCloudSettings.setMasterPaused(false);

        // 3. Duplicate recommendation filter & promoted/ad/upsell section filtering
        SoundCloudSettings.markApplied("hide_duplicate_recommendations");
        assertEquals("midnight city|m83", SoundCloudDuplicateFilter.normalizeTrackKey("Midnight City!!", "M83"));
        assertTrue(SoundCloudDuplicateFilter.shouldDropSectionClass("com.sc.Section$PromotedTrack", true, false, false));
        assertTrue(SoundCloudDuplicateFilter.shouldDropSectionClass("com.sc.Section$BannerAdPlaceholder", false, true, false));
        assertTrue(SoundCloudDuplicateFilter.shouldDropSectionClass("com.sc.Section$UpsellPlaceholder", false, false, true));
        assertTrue(SoundCloudDuplicateFilter.shouldDropSectionClass("com.sc.Section$PromoCampaign", false, false, true));
        assertFalse(SoundCloudDuplicateFilter.shouldDropSectionClass("com.sc.Section$TrackSection", true, true, true));

        List<?> deduped = SoundCloudDuplicateFilter.filterSectionEntities(Arrays.asList(
                new FakeTrackItem("Midnight City", "M83"),
                new FakeTrackItem("midnight city!", "m83"),
                new FakeTrackItem("Outro", "M83")
        ));
        assertEquals(2, deduped.size());

        // 4. Synced lyrics LRC parser, timeline active index & title cleanup
        assertEquals("Midnight City", SoundCloudLyrics.cleanQueryTitle("Midnight City [Official Audio] (Slowed + Reverb)"));
        List<SoundCloudLyrics.Line> lrc = SoundCloudLyrics.parseLrc(
                "[00:05.5]First line\n[00:12.34]Second line\n[01:02.500]Third line\n[invalid]skip\n");
        assertEquals(3, lrc.size());
        assertEquals(5_500L, lrc.get(0).timeMs);
        assertEquals(12_340L, lrc.get(1).timeMs);
        assertEquals(62_500L, lrc.get(2).timeMs);
        assertEquals(-1, SoundCloudLyrics.findActiveLineIndex(lrc, 1_000L));
        assertEquals(0, SoundCloudLyrics.findActiveLineIndex(lrc, 5_600L));
        assertEquals(1, SoundCloudLyrics.findActiveLineIndex(lrc, 20_000L));
        assertEquals(2, SoundCloudLyrics.findActiveLineIndex(lrc, 90_000L));

        // 5. Play Mode 5-state machine: Order(0) -> RepeatAll(1) -> RepeatOne(2) -> Shuffle(3) -> Shuffle+Repeat(4) -> 0
        assertEquals(1, SoundCloudPlayMode.nextPlayModeIndex(false, "REPEAT_NONE"));
        assertEquals(2, SoundCloudPlayMode.nextPlayModeIndex(false, "REPEAT_ALL"));
        assertEquals(3, SoundCloudPlayMode.nextPlayModeIndex(false, "REPEAT_ONE"));
        assertEquals(4, SoundCloudPlayMode.nextPlayModeIndex(true, "REPEAT_NONE"));
        assertEquals(0, SoundCloudPlayMode.nextPlayModeIndex(true, "REPEAT_ALL"));
        SoundCloudSettings.setLanguage("en");
        assertEquals("Shuffle + Repeat", SoundCloudPlayMode.modeLabel(4));
        SoundCloudSettings.setLanguage("vi");
        assertEquals("Trộn + Lặp", SoundCloudPlayMode.modeLabel(4));

        // 6. Legacy edge-to-edge guard applies only to API < 30 & decorFitsSystemWindows=false
        assertTrue(SoundCloudLikesWidgetFix.shouldSkipEdgeToEdgeForSdk(29, false));
        assertFalse(SoundCloudLikesWidgetFix.shouldSkipEdgeToEdgeForSdk(29, true));
        assertFalse(SoundCloudLikesWidgetFix.shouldSkipEdgeToEdgeForSdk(30, false));
        assertFalse(SoundCloudLikesWidgetFix.shouldSkipEdgeToEdgeForSdk(35, false));

        // 7. Expanded Go+ & In-App Promo ad guards
        SoundCloudSettings.markApplied("soundcloud_go");
        SoundCloudSettings.markApplied("block_in_app_promos");
        assertTrue(SoundCloudGo.isAdsBlocked());
        assertFalse(SoundCloudGo.filterDisplayPlacementEnabled(true));
        assertFalse(SoundCloudGo.filterInlineUpsellBanner(true));
        Object dummyTrack = new Object();
        List<Object> cleanQueue = SoundCloudGo.trackWithoutAds(dummyTrack);
        assertNotNull(cleanQueue);
        assertEquals(1, cleanQueue.size());
        assertSame(dummyTrack, cleanQueue.get(0));

        // 8. Real track metadata capture updates ListeningStats title instead of Track #<id>
        SoundCloudListeningStats.clearAll();
        SoundCloudSettings.markApplied("listening_stats");
        SoundCloudListeningStats.onPlaybackItemAt("soundcloud:tracks:555", null, 1_000L);
        SoundCloudListeningStats.updateActiveTrackMetadata("Neon Lights", "Kaze");
        SoundCloudListeningStats.onPlayerStateAt(false, 4, 26_000L);
        List<SoundCloudListeningStats.TrackStat> stats = SoundCloudListeningStats.getTopTracks(5);
        assertEquals(1, stats.size());
        assertEquals("Neon Lights — Kaze", stats.get(0).title);
    }

    @Test
    public void lyricsSqlWideningAccountVaultAndQualityInfoWork() {
        // 1. Search Liked Tracks by Lyrics widens SQL safely and rejects unsafe URNs
        SoundCloudLyrics.clearIndexForTesting();
        SoundCloudSettings.markApplied("search_likes_by_lyrics");
        SoundCloudLyrics.indexLyricsForTesting("soundcloud:tracks:777123", "Waiting in the neon rain tonight");
        SoundCloudLyrics.indexLyricsForTesting("soundcloud:tracks:1' OR 1=1 --", "neon rain");

        String baseSql = "SELECT Tracks.* FROM Tracks WHERE (Tracks.title LIKE '%' || ? || '%') AND likes.removedAt IS NULL ORDER BY id";
        String widened = SoundCloudLyrics.widenLikesSql(baseSql, "neon rain");
        assertTrue("Expected safe URN injected into SQL", widened.contains("OR Tracks.urn IN ('soundcloud:tracks:777123')"));
        assertFalse("Must reject unsafe URN", widened.contains("1=1"));
        assertEquals("Unmatched phrase leaves SQL unchanged", baseSql, SoundCloudLyrics.widenLikesSql(baseSql, "unmatched_xyz"));

        SoundCloudSettings.setMasterPaused(true);
        assertEquals(baseSql, SoundCloudLyrics.widenLikesSql(baseSql, "neon rain"));
        SoundCloudSettings.setMasterPaused(false);
        SoundCloudLyrics.clearIndexForTesting();

        // 2. Account Switcher JSON round-trip & wasAdded check
        assertFalse(SoundCloudAccountSwitch.wasAdded(null));
        assertTrue(SoundCloudAccountSwitch.wasAdded(new Object()));
        List<SoundCloudAccountSwitch.SavedAccount> saved = Arrays.asList(
                new SoundCloudAccountSwitch.SavedAccount("kaze_main", "com.soundcloud.android.account", "pw1", "tok1", "101"),
                new SoundCloudAccountSwitch.SavedAccount("kaze_alt", "com.soundcloud.android.account", "", "tok2", "202")
        );
        String serialized = SoundCloudAccountSwitch.serializeSavedJson(saved);
        List<SoundCloudAccountSwitch.SavedAccount> parsed = SoundCloudAccountSwitch.parseSavedJson(serialized);
        assertEquals(2, parsed.size());
        assertEquals("kaze_main", parsed.get(0).name);
        assertEquals("tok2", parsed.get(1).authToken);

        // 3. Streaming Quality info banner respects language & Go+ HQ toggle
        SoundCloudSettings.markApplied("soundcloud_go");
        SoundCloudSettings.setLanguage("vi");
        assertTrue(SoundCloudStreamingQualityInfo.buildInfoText().contains("Go+ HQ"));
        SoundCloudSettings.setLanguage("en");
        assertTrue(SoundCloudStreamingQualityInfo.buildInfoText().contains("256 kbps"));

        // 4. PlayMode custom action ignores unrelated SoundCloud actions
        SoundCloudSettings.markApplied("play_mode_notification");
        assertFalse(SoundCloudPlayMode.onCustomAction("com.soundcloud.android.playback.action.ACTION_LIKE_TRACK"));
    }

    private static final class FakePlaybackSessionEvent {
    }

    private static final class FakeAdPlaybackSessionEvent {
    }

    private static final class FakeTrackItem {
        private final String title;
        private final String creator;

        FakeTrackItem(String title, String creator) {
            this.title = title;
            this.creator = creator;
        }

        @SuppressWarnings("unused")
        public String getTitle() {
            return title;
        }

        @SuppressWarnings("unused")
        public String getCreatorName() {
            return creator;
        }
    }

    private static final class FakeTrackUrn {
        @SuppressWarnings("unused")
        public String getContent() {
            return "soundcloud:tracks:987654";
        }
    }

    @Test
    public void waveB_mixResume_deviceAudioProfile_appLock_and_lyricsOffset() {
        SoundCloudSettings.resetForTesting();
        // 1. MixResume eligibility: >= 15 min & 10s..96%
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudMixResume.shouldSavePosition(30_000L, 180_000L, 15));
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudMixResume.shouldSavePosition(5_000L, 1_800_000L, 15));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudMixResume.shouldSavePosition(120_000L, 1_800_000L, 15));
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudMixResume.shouldSavePosition(1_760_000L, 1_800_000L, 15));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudMixResume.isCompleted(1_760_000L, 1_800_000L));

        // 2. Output device audio route priority (Bluetooth > Wired > Speaker)
        assertEquals("bluetooth", app.zaxor.extension.soundcloud.audio.SoundCloudDeviceAudioProfile.classifyRoute(true, true));
        assertEquals("wired", app.zaxor.extension.soundcloud.audio.SoundCloudDeviceAudioProfile.classifyRoute(false, true));
        assertEquals("speaker", app.zaxor.extension.soundcloud.audio.SoundCloudDeviceAudioProfile.classifyRoute(false, false));

        // 3. App Lock timeout logic
        assertTrue(SoundCloudAppLock.shouldRequireUnlock(false, 0L, 1000L, 30));
        assertFalse(SoundCloudAppLock.shouldRequireUnlock(true, 1000L, 15_000L, 30));
        assertTrue(SoundCloudAppLock.shouldRequireUnlock(true, 1000L, 32_000L, 30));
        assertTrue(SoundCloudAppLock.shouldRequireUnlock(true, 1000L, 1100L, 0));

        // 4. Settings clamping (Lyrics offset, Double-tap seek, Mix Resume threshold, Output EQ presets)
        SoundCloudSettings.setLyricsOffsetMs(99_999);
        assertEquals(5000, SoundCloudSettings.getLyricsOffsetMs());
        SoundCloudSettings.setLyricsOffsetMs(-99_999);
        assertEquals(-5000, SoundCloudSettings.getLyricsOffsetMs());
        SoundCloudSettings.setDoubleTapSeekSeconds(15);
        assertEquals(15, SoundCloudSettings.getDoubleTapSeekSeconds());
        SoundCloudSettings.setOutputRoutePreset("bluetooth", "headphone_ref");
        assertEquals("headphone_ref", SoundCloudSettings.getOutputRoutePreset("bluetooth"));
    }

    @Test
    public void waveE5_backupExcludesAppLockAndPauseAndEnforcesSizeCap() {
        SoundCloudSettings.resetForTesting();
        SoundCloudSettings.markApplied("app_lock");
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.APP_LOCK, true);
        SoundCloudSettings.setAppLockTimeoutSeconds(30);
        SoundCloudSettings.setMasterPaused(true);

        assertTrue("App Lock stays active despite Master Pause", SoundCloudSettings.isAppLockActiveIgnorePause());
        assertFalse(SoundCloudSettings.isPortableBackupKey(SoundCloudPatchFeature.APP_LOCK.prefKey));
        assertFalse(SoundCloudSettings.isPortableBackupKey(SoundCloudSettings.KEY_APP_LOCK_TIMEOUT_SEC));
        assertFalse(SoundCloudSettings.isPortableBackupKey(SoundCloudSettings.KEY_PAUSED));
        assertTrue(SoundCloudSettings.isPortableBackupKey(SoundCloudSettings.KEY_EQ_PRESET));

        String exported = SoundCloudSettings.exportBackupJson();
        assertFalse(exported.contains(SoundCloudPatchFeature.APP_LOCK.prefKey));
        assertFalse(exported.contains(SoundCloudSettings.KEY_APP_LOCK_TIMEOUT_SEC));
        assertFalse(exported.contains(SoundCloudSettings.KEY_PAUSED));

        String poison = "{\"format\":\"zaxor-soundcloud-settings\",\"version\":2,\"values\":{\""
                + SoundCloudPatchFeature.APP_LOCK.prefKey + "\":false,\""
                + SoundCloudSettings.KEY_APP_LOCK_TIMEOUT_SEC + "\":3600,\""
                + SoundCloudSettings.KEY_PAUSED + "\":false,\"sc_eq_preset\":\"bass\"}}";
        assertEquals(1, SoundCloudSettings.importBackupJson(poison));
        assertTrue(SoundCloudSettings.isAppLockActiveIgnorePause());
        assertEquals(30, SoundCloudSettings.getAppLockTimeoutSeconds());
        assertEquals("bass", SoundCloudSettings.getEqPreset());

        StringBuilder huge = new StringBuilder(70_000);
        huge.append("{\"format\":\"zaxor-soundcloud-settings\",\"values\":{\"sc_eq_preset\":\"");
        for (int i = 0; i < 66_000; i++) huge.append('x');
        huge.append("\"}}");
        assertEquals(-1, SoundCloudSettings.importBackupJson(huge.toString()));

        // Wave G: mismatched JSON types must be rejected, and resetAllToDefaults preserves App Lock
        String badTypes = "{\"format\":\"zaxor-soundcloud-settings\",\"version\":2,\"values\":{\"sc_speed_percent\":\"evil\",\"sc_eq_preset\":123,\"sc_eq_enabled\":\"yes\",\"sc_speed_percent_unknown\":1}}";
        assertEquals(0, SoundCloudSettings.importBackupJson(badTypes));
        SoundCloudSettings.resetAllToDefaults();
        assertTrue("resetAllToDefaults must preserve App Lock", SoundCloudSettings.isAppLockActiveIgnorePause());
        assertEquals(30, SoundCloudSettings.getAppLockTimeoutSeconds());
    }

    @Test
    public void waveC_earHealth_coverArtCdn_doubleBack_volumeSkip_and_blocklistLoopGuard() {
        SoundCloudSettings.resetForTesting();
        app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.resetExposure();
        app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.resetForTesting();
        app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.reset();
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.resetForTesting();

        // 1. Ear Health Guard: exposure accumulation, rising-edge guard, 5m pause reset & alert cooldown
        SoundCloudSettings.markApplied("ear_health_guard");
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.EAR_HEALTH_GUARD, true);
        SoundCloudSettings.setEarHealthLimitMinutes(15);
        long t = 1_000_000L;
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        // 14 minutes of loud headphone listening (7 * 2m) -> not yet alerted
        for (int i = 0; i < 7; i++) {
            t += 120_000L;
            assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        }
        assertEquals(14, app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.getContinuousHighVolMinutes());
        // 15th minute crosses limit -> triggers alert
        t += 60_000L;
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        assertEquals(1, app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.getSessionWarnings());
        // Immediate next tick within 10m cooldown -> suppressed
        t += 60_000L;
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        // Pause then resume 6 minutes later with no intermediate ticks -> exposure resets cleanly
        t += 1_000L;
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(false, true, 0.85f, t));
        t += 6 * 60_000L;
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        assertEquals(0, app.zaxor.extension.soundcloud.audio.SoundCloudEarHealthGuard.getContinuousHighVolMinutes());

        // 2. HD Cover Art CDN SSRF allowlist, upgradeToHdUrl & magic-byte validation
        assertTrue(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("https://i1.sndcdn.com/artworks-abc123-large.jpg"));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("http://i1.sndcdn.com/artworks-abc123-large.jpg"));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("https://i1.sndcdn.com.evil.com/x.jpg"));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("https://user@i1.sndcdn.com/x.jpg"));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("https://i1.sndcdn.com:8443/x.jpg"));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.isAllowedCoverArtUrl("https://127.0.0.1/x.jpg"));
        assertEquals(
                "https://i1.sndcdn.com/artworks-abc123-t500x500.jpg",
                app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.upgradeToHdUrl("https://i1.sndcdn.com/artworks-abc123-large.jpg"));
        assertEquals("image/jpeg", app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.detectImageMimeType(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
        assertEquals("image/png", app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.detectImageMimeType(
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0}));
        assertNull(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.detectImageMimeType("<html>bad</html>".getBytes()));
        assertTrue(app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.sanitizeFilename("../evil/track?", "png").startsWith("SoundCloudX0R_"));

        // 3. Double-Back Exit state machine
        SoundCloudSettings.markApplied("double_back_exit");
        assertTrue(app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.shouldBlockAt(10_000L, true, false));
        assertFalse(app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.shouldBlockAt(11_200L, true, false));
        assertTrue(app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.shouldBlockAt(15_000L, true, false));
        assertFalse("In-app back stack must pop on single press",
                app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.shouldBlockAt(15_500L, true, true));
        assertFalse("Non-task-root must never be blocked",
                app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit.shouldBlockAt(16_000L, false, false));

        // 4. Volume-Key Track Skip mapping & threshold
        assertEquals(app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.ACTION_NEXT,
                app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.resolveDirectionForKey(android.view.KeyEvent.KEYCODE_VOLUME_UP));
        assertEquals(app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.ACTION_PREV,
                app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.resolveDirectionForKey(android.view.KeyEvent.KEYCODE_VOLUME_DOWN));
        assertEquals(app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.ACTION_NONE,
                app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.resolveDirectionForKey(android.view.KeyEvent.KEYCODE_BACK));
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.isLongPressDuration(449L));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip.isLongPressDuration(450L));

        // 5. Artist & Track Blocklist + 5-skip infinite-loop guard + JSON backup portability
        SoundCloudSettings.markApplied("artist_track_blocklist");
        assertFalse(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.blockTrackUrn("invalid:urn"));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.blockTrackUrn("soundcloud:tracks:1001"));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.blockArtist("  Spam   DJ  "));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.isBlocked("soundcloud:tracks:1001", null));
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.isBlocked(null, "spam dj"));
        long bt = 50_000L;
        for (int i = 1; i <= 5; i++) {
            assertEquals("Skip #" + i + " should fire", 1,
                    app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:" + (2000 + i), "Spam DJ", bt));
            bt += 1_000L;
        }
        assertEquals("6th consecutive blocked track must trip loop guard (-1)", -1,
                app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:2006", "Spam DJ", bt));
        assertEquals("During 30s cooldown must return 0", 0,
                app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:2007", "Spam DJ", bt + 5_000L));
        assertEquals("After 30s cooldown auto-skip resumes", 1,
                app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:2008", "Spam DJ", bt + 31_000L));

        String exported = SoundCloudSettings.exportBackupJson();
        assertTrue(exported.contains("sc_blocklist_tracks"));
        assertTrue(exported.contains("sc_blocklist_artists"));
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.clearAll();
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.getBlockedArtists().isEmpty());
        assertTrue(SoundCloudSettings.importBackupJson(exported) > 0);
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.isBlocked(null, "spam dj"));

        // 6. Regression: onTrackStarted(urn) followed 100ms later by onTrackMetadata(urn, title, artist) must NOT double-skip
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.resetForTesting();
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.blockTrackUrn("soundcloud:tracks:7777");
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.blockArtist("Double Skip DJ");
        assertEquals(1, app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:7777", null, 200_000L));
        assertEquals("Metadata arriving 100ms later for same URN must debounce cleanly", 0,
                app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.evaluateAutoSkipAt("soundcloud:tracks:7777", "Double Skip DJ", 200_100L));
        // Stale artist must be cleared when switching to a new track URN
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.onTrackMetadata("soundcloud:tracks:7777", "Song A", "Old Artist");
        assertEquals("Old Artist", app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.getCurrentArtistForTesting());
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.onTrackStarted("soundcloud:tracks:8888", "Song B");
        assertEquals("", app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.getCurrentArtistForTesting());
        // Control & BiDi characters stripped from artist names
        assertEquals("clean dj", app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.normalizeArtist("\u202EClean\u0007  DJ\u200B"));

        // 7. Regression: Hostile type-confused JSON backup must reject bad types, unknown sc_* keys & clamp integers
        String hostile = "{\"format\":\"zaxor-soundcloud-settings\",\"version\":2,\"values\":{"
                + "\"sc_double_back_exit\":1,"
                + "\"sc_ear_health_limit_min\":2147483648,"
                + "\"sc_ear_health_auto_lower\":\"true\","
                + "\"sc_blocklist_tracks\":true,"
                + "\"sc_blocklist_artists\":\"[\\\"Valid Artist\\\", 123, \\\"\\\"]\","
                + "\"sc_evil_unknown_key\":\"injected\""
                + "}}";
        int imported = SoundCloudSettings.importBackupJson(hostile);
        assertEquals("Only clamped ear_health_limit_min + sanitized blocklist_artists should import", 2, imported);
        assertEquals(120, SoundCloudSettings.getEarHealthLimitMinutes());
        assertFalse(SoundCloudSettings.isEarHealthAutoLowerEnabled());
        assertTrue(app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.isBlocked(null, "valid artist"));
        assertFalse(SoundCloudSettings.isPortableBackupKey("sc_evil_unknown_key"));

        // 8. Regression: CoverArtStudio track change clears stale artwork URL and respects disabled gate
        SoundCloudSettings.markApplied("hd_cover_art_saver");
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.HD_COVER_ART_SAVER, true);
        app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.onMetadataUpdate("Track 1", "Artist 1", "https://i1.sndcdn.com/artworks-1-large.jpg", null);
        assertEquals("https://i1.sndcdn.com/artworks-1-large.jpg", app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.getLastArtworkUrlForTesting());
        app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.onMetadataUpdate("Track 2", "Artist 2", null, null);
        assertNull("Track change without URL must clear previous track's artwork URL",
                app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.getLastArtworkUrlForTesting());
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.HD_COVER_ART_SAVER, false);
        app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.onMetadataUpdate("Track 3", "Artist 3", "https://i1.sndcdn.com/artworks-3-large.jpg", null);
        assertNull("Disabled hd_cover_art_saver must ignore metadata updates",
                app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio.getLastArtworkUrlForTesting());
    }

    private static final class ObfuscatedPlaybackItem {
        @SuppressWarnings("unused")
        public FakeTrackUrn h() {
            return new FakeTrackUrn();
        }
    }

    private static final class FakeSduiUrn {
        private final String content;
        FakeSduiUrn(String c) { this.content = c; }
        @SuppressWarnings("unused") public String getContent() { return content; }
    }

    private static final class FakeSduiSection {
        private final FakeSduiUrn urn;
        FakeSduiSection(String c) { this.urn = new FakeSduiUrn(c); }
        @SuppressWarnings("unused") public FakeSduiUrn getUrn() { return urn; }
    }

    @Test
    public void waveMHomeSectionFilterAndUploadBellVisibilityWork() {
        SoundCloudSettings.resetForTesting();
        SoundCloudSettings.markApplied("filter_home_sections");
        SoundCloudSettings.markApplied("hide_upload_and_bell_icons");

        List<FakeSduiSection> sections = Arrays.asList(
                new FakeSduiSection("soundcloud:sections:home-get-back"),
                new FakeSduiSection("soundcloud:sections:home-upsell"),
                new FakeSduiSection("soundcloud:sections:home-buzzing"),
                new FakeSduiSection("soundcloud:sections:home-made-for-you")
        );

        // Disabled by default -> passes all untouched
        assertEquals(4, SoundCloudRuntime.filterHomeSections(sections).size());
        assertTrue(SoundCloudRuntime.filterUploadAndBellMenuVisible(true));

        // Enabled -> removes upsell & buzzing while keeping personal shelves
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.FILTER_HOME_SECTIONS, true);
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.HIDE_UPLOAD_AND_BELL_ICONS, true);
        List<?> filtered = SoundCloudRuntime.filterHomeSections(sections);
        assertEquals(2, filtered.size());
        assertFalse(SoundCloudRuntime.filterUploadAndBellMenuVisible(true));
    }
}
