// extensions/soundcloud/src/test/java/app/zaxor/extension/soundcloud/SoundCloudWaveVTest.java
// Java / Pure JVM JUnit 4 / ON & OFF behavioral unit tests for all 5 SoundCloud Wave V patches

package app.zaxor.extension.soundcloud;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerEngine;

import static org.junit.Assert.*;

public final class SoundCloudWaveVTest {

    @Before
    public void setUp() {
        SoundCloudSettings.resetForTesting();
        SoundCloudWaveVController.resetForTesting();
        SoundCloudSettings.markApplied("sc_sleep_timer_fadeout");
        SoundCloudSettings.markApplied("sc_metered_artwork_guard");
        SoundCloudSettings.markApplied("sc_local_queue_snapshot");
        SoundCloudSettings.markApplied("sc_high_contrast_waveform");
        SoundCloudSettings.markApplied("sc_bt_auto_resume_guard");
    }

    @Test
    public void sleepTimerCosineFadeout_curvesSmoothlyOnAndReturnsFullGainOff() {
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_SLEEP_TIMER_FADEOUT, true);
        assertEquals(1.0f, SoundCloudWaveVController.computeCosineFadeGain(30_000L, 30_000L), 0.001f);
        assertEquals(0.5f, SoundCloudWaveVController.computeCosineFadeGain(15_000L, 30_000L), 0.01f);
        assertEquals(0.0f, SoundCloudWaveVController.computeCosineFadeGain(0L, 30_000L), 0.001f);

        // SleepTimerEngine last-15s cosine fade integration
        assertEquals(1.0f, SleepTimerEngine.resolveFadeVolume(20_000L), 0.001f);
        assertEquals(0.5f, SleepTimerEngine.resolveFadeVolume(7_500L), 0.02f);
        assertEquals(0.02f, SleepTimerEngine.resolveFadeVolume(100L), 0.02f);

        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_SLEEP_TIMER_FADEOUT, false);
        SoundCloudSettings.setSleepFadeOutEnabled(false);
        assertEquals(1.0f, SoundCloudWaveVController.computeCosineFadeGain(5_000L, 30_000L), 0.001f);
        assertEquals(1.0f, SleepTimerEngine.resolveFadeVolume(5_000L), 0.001f);
    }

    @Test
    public void meteredArtworkGuard_downscalesOnMeteredAndPreservesOnWifiOrOff() {
        String hd = "https://i1.sndcdn.com/artworks-abc123-t500x500.jpg";
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_METERED_ARTWORK_GUARD, true);
        assertEquals("https://i1.sndcdn.com/artworks-abc123-large.jpg",
                SoundCloudWaveVController.rewriteArtworkUrlForNetwork(hd, true));
        assertEquals(hd, SoundCloudWaveVController.rewriteArtworkUrlForNetwork(hd, false));
        assertTrue(SoundCloudWaveVController.shouldDeferWaveformPrefetch(true));
        assertFalse(SoundCloudWaveVController.shouldDeferWaveformPrefetch(false));
        assertTrue(SoundCloudWaveVController.shouldDeferRequestUrl("https://wave.sndcdn.com/abc_m.json", true));
        assertFalse(SoundCloudWaveVController.shouldDeferRequestUrl("https://wave.sndcdn.com/abc_m.json", false));
        assertFalse(SoundCloudWaveVController.shouldDeferRequestUrl("https://api-v2.soundcloud.com/tracks/1", true));

        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_METERED_ARTWORK_GUARD, false);
        assertEquals(hd, SoundCloudWaveVController.rewriteArtworkUrlForNetwork(hd, true));
        assertFalse(SoundCloudWaveVController.shouldDeferWaveformPrefetch(true));
        assertFalse(SoundCloudWaveVController.shouldDeferRequestUrl("https://wave.sndcdn.com/abc_m.json", true));
    }

    @Test
    public void localQueueSnapshot_exportsAndParsesJsonWhenOnAndEmptyWhenOff() {
        List<SoundCloudWaveVController.TrackSnapshot> queue = Arrays.asList(
                new SoundCloudWaveVController.TrackSnapshot("soundcloud:tracks:1", "Midnight Rain", "Kaze", 215_000L),
                new SoundCloudWaveVController.TrackSnapshot("soundcloud:tracks:2", "Neon Drift", "LoFi Lab", 180_000L)
        );
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_LOCAL_QUEUE_SNAPSHOT, true);
        String json = SoundCloudWaveVController.exportQueueSnapshotJson(queue, 1700000000L);
        assertTrue(json.contains("zaxor-sc-queue-v1"));
        List<SoundCloudWaveVController.TrackSnapshot> parsed = SoundCloudWaveVController.parseQueueSnapshotJson(json);
        assertEquals(2, parsed.size());
        assertEquals("Midnight Rain", parsed.get(0).title);
        assertEquals(180_000L, parsed.get(1).durationMs);

        // Live queue recording, backup & JSON restore round-trip
        SoundCloudWaveVController.recordTrackInLiveQueue("soundcloud:tracks:99", "Starlight", "Zaxor", 240_000L);
        assertEquals(1, SoundCloudWaveVController.getLiveQueueSnapshots().size());
        String savedJson = SoundCloudWaveVController.saveQueueSnapshot(queue, 1700000100L);
        assertTrue(savedJson.contains("Neon Drift"));
        assertEquals(2, SoundCloudWaveVController.loadSavedQueueSnapshot().size());
        assertEquals(2, SoundCloudWaveVController.restoreQueueSnapshotFromJson(savedJson));
        assertEquals(2, SoundCloudWaveVController.getLiveQueueSnapshots().size());
        assertEquals(-1, SoundCloudWaveVController.restoreQueueSnapshotFromJson("{bad"));

        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_LOCAL_QUEUE_SNAPSHOT, false);
        assertEquals("", SoundCloudWaveVController.exportQueueSnapshotJson(queue, 1700000000L));
        assertEquals(-1, SoundCloudWaveVController.restoreQueueSnapshotFromJson(savedJson));
    }

    @Test
    public void highContrastWaveform_appliesOkabeItoWcagPaletteOnAndRestoresOff() {
        double ratio = SoundCloudWaveVController.computeContrastRatio(
                SoundCloudWaveVController.HC_WAVEFORM_PLAYED_ARGB,
                SoundCloudWaveVController.HC_WAVEFORM_BG_REFERENCE_ARGB);
        assertTrue("Expected WCAG AAA contrast >= 7.0, got " + ratio, ratio >= 7.0);

        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_HIGH_CONTRAST_WAVEFORM, true);
        assertTrue(SoundCloudWaveVController.isHighContrastWaveformActive());
        assertEquals(SoundCloudWaveVController.HC_WAVEFORM_PLAYED_ARGB,
                SoundCloudWaveVController.resolvePlayedWaveformColor(0xFFFF5500));
        assertEquals(SoundCloudWaveVController.HC_WAVEFORM_REFLECTION_ARGB,
                SoundCloudWaveVController.resolveReflectionWaveformColor(0xFFFFBF99));

        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_HIGH_CONTRAST_WAVEFORM, false);
        assertFalse(SoundCloudWaveVController.isHighContrastWaveformActive());
        assertEquals(0xFFFF5500, SoundCloudWaveVController.resolvePlayedWaveformColor(0xFFFF5500));
    }

    @Test
    public void btAutoResumeGuard_suppressesSpuriousReconnectPlayWhenPausedAndRespectsOff() {
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_BT_AUTO_RESUME_GUARD, true);
        // Paused before BT connect, spurious play 1.2s later -> suppress
        assertTrue(SoundCloudWaveVController.shouldSuppressAutoResumePlay(11_200L, 10_000L, false));
        // Already playing before BT connect -> never suppress
        assertFalse(SoundCloudWaveVController.shouldSuppressAutoResumePlay(11_200L, 10_000L, true));
        // After 4.5s suppression window -> manual play allowed
        assertFalse(SoundCloudWaveVController.shouldSuppressAutoResumePlay(16_000L, 10_000L, false));

        // OFF state never suppresses
        SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.SC_BT_AUTO_RESUME_GUARD, false);
        assertFalse(SoundCloudWaveVController.shouldSuppressAutoResumePlay(11_200L, 10_000L, false));
    }
}
