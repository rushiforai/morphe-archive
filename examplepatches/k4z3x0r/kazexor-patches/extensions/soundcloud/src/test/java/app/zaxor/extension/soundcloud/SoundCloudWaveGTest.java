// extensions/soundcloud/src/test/java/app/zaxor/extension/soundcloud/SoundCloudWaveGTest.java
package app.zaxor.extension.soundcloud;

import org.junit.Before;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

import app.zaxor.extension.soundcloud.audio.SoundCloudAbLoop;
import app.zaxor.extension.soundcloud.audio.SoundCloudBookmarks;
import app.zaxor.extension.soundcloud.audio.SoundCloudFocusTimer;
import app.zaxor.extension.soundcloud.audio.SoundCloudListeningStats;
import app.zaxor.extension.soundcloud.audio.SoundCloudMixResume;
import app.zaxor.extension.soundcloud.audio.SoundCloudSilenceSkipper;
import app.zaxor.extension.soundcloud.audio.SoundCloudTrashBin;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerEngine;
import app.zaxor.extension.soundcloud.ui.SoundCloudPlayerExtras;

import static org.junit.Assert.*;

public class SoundCloudWaveGTest {

    @Before
    public void setUp() {
        SoundCloudSettings.resetForTesting();
        SoundCloudBookmarks.resetForTesting();
        SoundCloudTrashBin.resetForTesting();
        SoundCloudMixResume.resetForTesting();
        SoundCloudListeningStats.clearAll();
        SoundCloudAbLoop.clear();
        SoundCloudFocusTimer.resetForTesting();
        SoundCloudRuntime.resetBackExitForTesting();
    }

    @Test
    public void bookmarksSanitizeBoundsFilterAndRemove() {
        assertNull(SoundCloudBookmarks.add("", "No URN", 1000L, "x"));
        assertNull(SoundCloudBookmarks.add("soundcloud:tracks:1", "Neg", -1L, "x"));

        SoundCloudBookmarks.Bookmark b1 = SoundCloudBookmarks.add(
                "soundcloud:tracks:10", "Boiler Room", 125_000L, "  Drop\u0007\n#1\u202E ");
        assertNotNull(b1);
        assertEquals("Drop#1", b1.label);
        assertEquals("02:05", SoundCloudBookmarks.formatMs(b1.positionMs));

        SoundCloudBookmarks.Bookmark b2 = SoundCloudBookmarks.add(
                "soundcloud:tracks:10", "Boiler Room", 3_661_000L, "  ");
        assertNotNull(b2);
        assertEquals("Mark @ 1:01:01", b2.label);

        SoundCloudBookmarks.add("soundcloud:tracks:20", "Other Set", 30_000L, "Intro");
        assertEquals(2, SoundCloudBookmarks.listForTrack("soundcloud:tracks:10").size());
        assertEquals(3, SoundCloudBookmarks.count());

        assertTrue(SoundCloudBookmarks.remove(b1.id));
        assertEquals(1, SoundCloudBookmarks.listForTrack("soundcloud:tracks:10").size());

        SoundCloudBookmarks.clearTrack("soundcloud:tracks:10");
        assertEquals(0, SoundCloudBookmarks.listForTrack("soundcloud:tracks:10").size());
        assertEquals(1, SoundCloudBookmarks.count());
    }

    @Test
    public void trashBinBlocksTracksArtistsAndEnforcesLoopBreaker() {
        SoundCloudSettings.markApplied("trash_bin");
        assertTrue(SoundCloudTrashBin.blockTrack("soundcloud:tracks:99", "Bad Song"));
        assertTrue(SoundCloudTrashBin.blockArtist("  Spam DJ  "));

        assertTrue(SoundCloudTrashBin.isTrashed("soundcloud:tracks:99", "Anyone"));
        assertTrue(SoundCloudTrashBin.isTrashed("soundcloud:tracks:100", "spam dj"));
        assertFalse(SoundCloudTrashBin.isTrashed("soundcloud:tracks:101", "Good DJ"));
        assertEquals(2, SoundCloudTrashBin.totalCount());

        // Loop breaker allows exactly MAX_CONSECUTIVE_SKIPS = 5 within 12s window
        long t = 10_000L;
        for (int i = 0; i < SoundCloudTrashBin.MAX_CONSECUTIVE_SKIPS; i++) {
            assertTrue("Skip #" + i, SoundCloudTrashBin.shouldAutoSkipNow("soundcloud:tracks:99", null, t + i * 500L));
        }
        assertFalse("6th consecutive skip must trip loop breaker",
                SoundCloudTrashBin.shouldAutoSkipNow("soundcloud:tracks:99", null, t + 3_000L));

        // Clean track resets consecutive counter
        assertFalse(SoundCloudTrashBin.shouldAutoSkipNow("soundcloud:tracks:101", "Good DJ", t + 3_500L));
        assertTrue(SoundCloudTrashBin.shouldAutoSkipNow("soundcloud:tracks:99", null, t + 4_000L));

        assertTrue(SoundCloudTrashBin.unblockArtist("SPAM DJ"));
        assertFalse(SoundCloudTrashBin.isTrashed("soundcloud:tracks:100", "Spam DJ"));
    }

    @Test
    public void mixResumeReadsLegacyV1AndPersistsNamedV2() {
        SoundCloudSettings.putString(SoundCloudSettings.KEY_MIX_RESUME_STORE,
                "{\"soundcloud:tracks:1\": 180000}");
        List<SoundCloudMixResume.SavedMix> legacy = SoundCloudMixResume.listSavedMixes();
        assertEquals(1, legacy.size());
        assertEquals(180_000L, legacy.get(0).positionMs);

        SoundCloudMixResume.onTrackMetadata("soundcloud:tracks:1", "Techno Live", "DJ Kaze");
        List<SoundCloudMixResume.SavedMix> named = SoundCloudMixResume.listSavedMixes();
        assertEquals("Techno Live — DJ Kaze", named.get(0).title);
        assertTrue(SoundCloudMixResume.remove("soundcloud:tracks:1"));
        assertEquals(0, SoundCloudMixResume.getSavedMixCount());
    }

    @Test
    public void silenceSkipperConfigurableDbfsAndSavedCounter() {
        SoundCloudSilenceSkipper skipper = new SoundCloudSilenceSkipper();
        assertTrue(SoundCloudSilenceSkipper.dbfsToLinear(-25) > SoundCloudSilenceSkipper.dbfsToLinear(-55));

        int sampleRate = 1000; // 1 frame = 1 ms for deterministic test
        ByteBuffer silentBuf = ByteBuffer.allocate(600 * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < 600; i++) silentBuf.putShort((short) 0);
        silentBuf.flip();

        assertTrue(skipper.shouldSkipInternal(silentBuf, sampleRate, 1, SoftEffects.ENCODING_PCM_16BIT, 0.01f, 300L));
        skipper.reset();
        assertTrue(SoundCloudSilenceSkipper.getTotalSilenceSavedMs() >= 600L);
    }

    @Test
    public void listeningStatsTracksTopArtistsAndPeakHour() {
        SoundCloudSettings.markApplied("listening_stats");
        SoundCloudListeningStats.onPlaybackItemAt("soundcloud:tracks:555", "Midnight — Kaze", 10_000L);
        SoundCloudListeningStats.onPlayerStateAt(false, 4, 45_000L); // 35s -> counts as 1 play

        List<SoundCloudListeningStats.ArtistStat> artists = SoundCloudListeningStats.getTopArtists(5);
        assertEquals(1, artists.size());
        assertEquals("Kaze", artists.get(0).artist);
        assertEquals(1, artists.get(0).plays);
        assertEquals(35_000L, artists.get(0).listenedMs);
        assertTrue(SoundCloudListeningStats.getPeakHour() >= 0 && SoundCloudListeningStats.getPeakHour() <= 23);
    }

    @Test
    public void displayStudioDuskScheduleAndDockBadge() {
        assertTrue(SoundCloudRuntime.isDuskToDawnHour(22));
        assertTrue(SoundCloudRuntime.isDuskToDawnHour(2));
        assertFalse(SoundCloudRuntime.isDuskToDawnHour(14));
        assertFalse(SoundCloudRuntime.shouldConsumeBackExit(null));
        assertFalse(SoundCloudRuntime.onDispatchKeyEvent(null, null));
        assertEquals("X0R", SoundCloudPlayerExtras.buildDockBadgeText());
    }

    @Test
    public void waveJCrashLogRedactsPiiAndPersistsFsyncFile() throws Exception {
        RuntimeException sensitive = new RuntimeException("Bearer secret_token_12345 https://cf-media.sndcdn.com/signed");
        String safe = SoundCloudLogger.formatSafeStack(sensitive);
        assertTrue(safe.contains("java.lang.RuntimeException"));
        assertFalse("Free-form message must be stripped to avoid token leaks", safe.contains("secret_token_12345"));

        NullPointerException viewErr = new NullPointerException("Missing required view with ID: com.soundcloud.android:id/play_btn");
        String viewSafe = SoundCloudLogger.formatSafeStack(viewErr);
        assertTrue("Safe view ID message must be preserved", viewSafe.contains("Missing required view with ID:"));

        java.io.File tmp = java.io.File.createTempFile("zaxor_sc_crash_", ".txt");
        try {
            SoundCloudLogger.writeCrashToFile(tmp, "main", sensitive);
            assertTrue(tmp.length() > 0L);
            assertEquals("CRASH_NATIVE", SoundCloudLogger.exitReasonName(5));
            assertEquals("ANR", SoundCloudLogger.exitReasonName(6));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    @Test
    public void waveJFocusPomodoroCyclesAndTracksStreakAndGlassDefault() {
        assertEquals("Liquid Glass transparency default tuned to 55%", 55, SoundCloudSettings.getGlassTransparency());

        SoundCloudSettings.markApplied("focus_pomodoro_timer");
        SoundCloudFocusTimer.startAt(25, 5, 1_000L, false);
        assertEquals(SoundCloudFocusTimer.Phase.FOCUS, SoundCloudFocusTimer.getPhase());
        assertEquals("25:00", SoundCloudFocusTimer.formatCountdown(SoundCloudFocusTimer.getRemainingMsAt(1_000L)));
        assertNull(SoundCloudFocusTimer.evaluateTickAt(1_000L + 10 * 60_000L));

        // Complete focus block -> increments streak and transitions to BREAK
        assertEquals(SoundCloudFocusTimer.Phase.BREAK, SoundCloudFocusTimer.evaluateTickAt(1_000L + 25 * 60_000L));
        assertEquals(1, SoundCloudSettings.getPomodoroCompletedCount());
        assertEquals("05:00", SoundCloudFocusTimer.formatCountdown(
                SoundCloudFocusTimer.getRemainingMsAt(1_000L + 25 * 60_000L)));

        // Complete break block -> transitions back to FOCUS
        assertEquals(SoundCloudFocusTimer.Phase.FOCUS, SoundCloudFocusTimer.evaluateTickAt(1_000L + 30 * 60_000L));

        // Disabling feature toggle mid-session stops timer without incrementing streak
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.FOCUS_POMODORO_TIMER, false);
        assertNull(SoundCloudFocusTimer.evaluateTickAt(1_000L + 55 * 60_000L));
        assertEquals(SoundCloudFocusTimer.Phase.IDLE, SoundCloudFocusTimer.getPhase());
        assertEquals(1, SoundCloudSettings.getPomodoroCompletedCount());
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.FOCUS_POMODORO_TIMER, true);
    }
}
