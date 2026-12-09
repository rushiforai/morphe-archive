// extensions/youtubeunplugged/src/test/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedExtensionLogicTest.java
package app.zaxor.extension.youtubeunplugged;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class YouTubeUnpluggedExtensionLogicTest {

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String d) { return data.containsKey(k) ? (String) data.get(k) : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { return data.containsKey(k) ? (Set<String>) data.get(k) : d; }
        @Override public int getInt(String k, int d) { return data.containsKey(k) ? (Integer) data.get(k) : d; }
        @Override public long getLong(String k, long d) { return data.containsKey(k) ? (Long) data.get(k) : d; }
        @Override public float getFloat(String k, float d) { return data.containsKey(k) ? (Float) data.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return data.containsKey(k) ? (Boolean) data.get(k) : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { data.remove(k); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() { data.putAll(staged); return true; }
                @Override public void apply() { commit(); }
            };
        }
    }

    @Before public void setUp() {
        YouTubeUnpluggedCore.clearForTests();
        YouTubeUnpluggedWaveVHelpers.clearForTests();
        YouTubeUnpluggedCore.initForTests(new InMemoryPrefs());
        YouTubeUnpluggedWaveVHelpers.initForTests(new InMemoryPrefs());
    }
    @After public void tearDown() { YouTubeUnpluggedWaveVHelpers.clearForTests(); YouTubeUnpluggedCore.clearForTests(); }

    @Test
    public void featuresNumericClampingAndJsonRoundTrip() {
        assertEquals(21, YouTubeUnpluggedCore.Feature.values().length);
        YouTubeUnpluggedCore.markApplied(YouTubeUnpluggedCore.Feature.SKIP_ADS.featureId);
        assertTrue(YouTubeUnpluggedCore.isSkipAdsActive());
        YouTubeUnpluggedCore.setSkipIntervalSeconds(99);
        assertEquals(60, YouTubeUnpluggedCore.getSkipIntervalSeconds());
        YouTubeUnpluggedCore.setPlaybackSpeed(1.5f);
        assertEquals(1.5f, YouTubeUnpluggedCore.getPlaybackSpeed(), 0.01f);
        YouTubeUnpluggedCore.setHoldSpeed(2.0f);
        assertEquals(2.0f, YouTubeUnpluggedCore.getHoldSpeed(), 0.01f);

        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.SKIP_ADS, false);
        String exported = YouTubeUnpluggedCore.exportJson();
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.SKIP_ADS, true);
        assertTrue(YouTubeUnpluggedCore.importJson(exported));
        assertFalse(YouTubeUnpluggedCore.isToggledOn(YouTubeUnpluggedCore.Feature.SKIP_ADS));
    }

    @Test
    public void waveVFeaturesToggleOnAndOffCleanly() {
        for (YouTubeUnpluggedCore.Feature f : YouTubeUnpluggedCore.Feature.values()) {
            YouTubeUnpluggedCore.markApplied(f.featureId);
        }

        // 1. Metered cellular bitrate guard ON / OFF
        YouTubeUnpluggedWaveVHelpers.setCellularBitrateCapKbps(2200);
        assertEquals(2200, YouTubeUnpluggedWaveVHelpers.resolveMaxBitrateKbps(6000, true));
        assertEquals(6000, YouTubeUnpluggedWaveVHelpers.resolveMaxBitrateKbps(6000, false));
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.METERED_CELLULAR_BITRATE_GUARD, false);
        assertEquals(6000, YouTubeUnpluggedWaveVHelpers.resolveMaxBitrateKbps(6000, true));

        // 2. High-contrast live captions ON / OFF
        assertEquals(0xFFFFFFFF, YouTubeUnpluggedWaveVHelpers.resolveLiveCaptionTextColor(0xFF999999));
        assertEquals(0xEB000000, YouTubeUnpluggedWaveVHelpers.resolveLiveCaptionBgColor(0x00000000));
        assertEquals(1.15f, YouTubeUnpluggedWaveVHelpers.resolveLiveCaptionScale(1.0f), 0.01f);
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS, false);
        assertEquals(0xFF999999, YouTubeUnpluggedWaveVHelpers.resolveLiveCaptionTextColor(0xFF999999));

        // 3. Sleep timer live TV ON / OFF
        YouTubeUnpluggedWaveVHelpers.armSleepTimerMinutes(30, 10_000L);
        assertEquals(1800L, YouTubeUnpluggedWaveVHelpers.getSleepRemainingSeconds(10_000L));
        assertTrue(YouTubeUnpluggedWaveVHelpers.isSleepTimerExpired(10_000L + 30 * 60_000L));
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.SLEEP_TIMER_LIVE_TV, false);
        assertFalse(YouTubeUnpluggedWaveVHelpers.isSleepTimerExpired(10_000L + 30 * 60_000L));

        // 4. Volume key fine step ON / OFF
        YouTubeUnpluggedWaveVHelpers.setVolumeStepPercent(3);
        assertEquals(53, YouTubeUnpluggedWaveVHelpers.computeNextVolumePercent(50, true));
        assertEquals(47, YouTubeUnpluggedWaveVHelpers.computeNextVolumePercent(50, false));
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.VOLUME_KEY_FINE_STEP, false);
        assertEquals(57, YouTubeUnpluggedWaveVHelpers.computeNextVolumePercent(50, true));

        // 5. Thermal stream governor ON / OFF
        assertEquals(480, YouTubeUnpluggedWaveVHelpers.computeThermalMaxHeightPx(3, 80));
        assertEquals(720, YouTubeUnpluggedWaveVHelpers.computeThermalMaxHeightPx(2, 80));
        assertEquals(1080, YouTubeUnpluggedWaveVHelpers.computeThermalMaxHeightPx(0, 80));
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR, false);
        assertEquals(2160, YouTubeUnpluggedWaveVHelpers.computeThermalMaxHeightPx(3, 5));

        // 6. Local channel favorites & notes ON / OFF
        assertTrue(YouTubeUnpluggedWaveVHelpers.addChannelNote("ESPN", "NBA Finals 8pm"));
        assertEquals("NBA Finals 8pm", YouTubeUnpluggedWaveVHelpers.getChannelNotes().get("ESPN"));
        String json = YouTubeUnpluggedWaveVHelpers.exportNotesJson();
        assertTrue(json.contains("zaxor-youtubeunplugged-notes-v1"));
        assertTrue(YouTubeUnpluggedWaveVHelpers.removeChannelNote("ESPN"));
        assertTrue(YouTubeUnpluggedWaveVHelpers.importNotesJson(json));
        assertEquals("NBA Finals 8pm", YouTubeUnpluggedWaveVHelpers.getChannelNotes().get("ESPN"));
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.LOCAL_CHANNEL_FAVORITES_NOTES, false);
        assertFalse(YouTubeUnpluggedWaveVHelpers.addChannelNote("NBC", "News"));
        assertEquals("{}", YouTubeUnpluggedWaveVHelpers.exportNotesJson());
    }

    @Test
    public void waveVEndToEndWiringHelpersAndReversibleStateWork() {
        for (YouTubeUnpluggedCore.Feature f : YouTubeUnpluggedCore.Feature.values()) {
            YouTubeUnpluggedCore.markApplied(f.featureId);
        }

        // 1. Metered cellular guard badge & null-safe live helper
        assertTrue(YouTubeUnpluggedWaveVHelpers.formatMeteredGuardBadgeText(2500).contains("2500k"));
        assertEquals(6000, YouTubeUnpluggedWaveVHelpers.getLiveEffectiveBitrateCapKbps(null, 6000));
        YouTubeUnpluggedWaveVHelpers.applyMeteredCellularBitrateGuard(null);

        // 2. Reversible live caption candidate matching & scaling
        assertTrue(YouTubeUnpluggedWaveVHelpers.isLiveCaptionViewCandidate("com.google.android.exoplayer2.ui.CaptionView", ""));
        assertTrue(YouTubeUnpluggedWaveVHelpers.isLiveCaptionViewCandidate("android.widget.TextView", "live_subtitle_text"));
        assertFalse(YouTubeUnpluggedWaveVHelpers.isLiveCaptionViewCandidate("android.widget.TextView", "channel_name"));
        assertEquals(23.0f, YouTubeUnpluggedWaveVHelpers.computeScaledLiveCaptionSizePx(20.0f), 0.01f);
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.HIGH_CONTRAST_LIVE_CAPTIONS, false);
        assertEquals(20.0f, YouTubeUnpluggedWaveVHelpers.computeScaledLiveCaptionSizePx(20.0f), 0.01f);
        YouTubeUnpluggedWaveVHelpers.applyHighContrastLiveCaptions(null);

        // 3. Sleep timer tick expiry & cancellation
        YouTubeUnpluggedWaveVHelpers.armSleepTimerMinutes(20, 100_000L);
        assertTrue(YouTubeUnpluggedWaveVHelpers.isSleepTimerArmed());
        assertFalse(YouTubeUnpluggedWaveVHelpers.onSleepTimerTick(500_000L));
        assertTrue(YouTubeUnpluggedWaveVHelpers.onSleepTimerTick(100_000L + 20 * 60_000L));
        assertFalse(YouTubeUnpluggedWaveVHelpers.isSleepTimerArmed());
        YouTubeUnpluggedWaveVHelpers.armSleepTimerMinutes(30, 100_000L);
        YouTubeUnpluggedWaveVHelpers.cancelSleepTimer();
        assertFalse(YouTubeUnpluggedWaveVHelpers.isSleepTimerArmed());

        // 4. Fine volume step stream index accumulation
        YouTubeUnpluggedWaveVHelpers.setVolumeStepPercent(3);
        int step1 = YouTubeUnpluggedWaveVHelpers.computeFineVolumeStreamIndex(50, 100, true);
        int step2 = YouTubeUnpluggedWaveVHelpers.computeFineVolumeStreamIndex(step1, 100, true);
        assertEquals(53, step1);
        assertEquals(56, step2);
        assertFalse(YouTubeUnpluggedWaveVHelpers.handleVolumeKeyEvent(null, null));

        // 5. API 29 thermal helper & refresh cap reversibility
        assertEquals(0, YouTubeUnpluggedWaveVHelpers.readDeviceThermalStatus(null));
        assertEquals(60.0f, YouTubeUnpluggedWaveVHelpers.computeThermalRefreshCapHz(720), 0.01f);
        assertEquals(0.0f, YouTubeUnpluggedWaveVHelpers.computeThermalRefreshCapHz(1080), 0.01f);
        YouTubeUnpluggedCore.setEnabled(YouTubeUnpluggedCore.Feature.THERMAL_STREAM_GOVERNOR, false);
        assertEquals(0.0f, YouTubeUnpluggedWaveVHelpers.computeThermalRefreshCapHz(480), 0.01f);

        // 6. Channel favorites notes validation & schema guard
        assertFalse(YouTubeUnpluggedWaveVHelpers.importNotesJson("{\"schema\":\"invalid\"}"));
        assertTrue(YouTubeUnpluggedWaveVHelpers.addChannelNote("CBS", "60 Minutes Sunday"));
        assertEquals("60 Minutes Sunday", YouTubeUnpluggedWaveVHelpers.getChannelNotes().get("CBS"));
    }
}
