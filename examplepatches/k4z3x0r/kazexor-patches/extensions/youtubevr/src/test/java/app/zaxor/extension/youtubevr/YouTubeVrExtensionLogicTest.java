// extensions/youtubevr/src/test/java/app/zaxor/extension/youtubevr/YouTubeVrExtensionLogicTest.java
package app.zaxor.extension.youtubevr;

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

public final class YouTubeVrExtensionLogicTest {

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
        YouTubeVrCore.clearForTests();
        YouTubeVrWaveVHelpers.clearForTests();
        YouTubeVrCore.initForTests(new InMemoryPrefs());
        YouTubeVrWaveVHelpers.initForTests(new InMemoryPrefs());
    }
    @After public void tearDown() { YouTubeVrWaveVHelpers.clearForTests(); YouTubeVrCore.clearForTests(); }

    @Test
    public void featuresQuicQualityAndJsonRoundTrip() {
        assertEquals(16, YouTubeVrCore.Feature.values().length);
        YouTubeVrCore.markApplied(YouTubeVrCore.Feature.HIDE_ADS.featureId);
        assertTrue(YouTubeVrCore.isHideAdsActive("adBreakRenderer"));
        assertTrue(YouTubeVrCore.isQuicEnabled());
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.QUIC_HTTP3, false);
        assertFalse(YouTubeVrCore.isQuicEnabled());

        YouTubeVrCore.setPreferredQualityHeight(4320);
        assertEquals(4320, YouTubeVrCore.getPreferredQualityHeight());

        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.HIDE_ADS, false);
        String exported = YouTubeVrCore.exportJson();
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.HIDE_ADS, true);
        assertTrue(YouTubeVrCore.importJson(exported));
        assertFalse(YouTubeVrCore.isToggledOn(YouTubeVrCore.Feature.HIDE_ADS));
    }

    @Test
    public void waveVFeaturesToggleOnAndOffCleanly() {
        for (YouTubeVrCore.Feature f : YouTubeVrCore.Feature.values()) {
            YouTubeVrCore.markApplied(f.featureId);
        }

        // 1. Comfort vignette motion guard ON / OFF
        assertEquals(0.0f, YouTubeVrWaveVHelpers.computeVignetteOpacity(20.0f), 0.001f);
        assertTrue(YouTubeVrWaveVHelpers.computeVignetteOpacity(120.0f) > 0.25f);
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD, false);
        assertEquals(0.0f, YouTubeVrWaveVHelpers.computeVignetteOpacity(150.0f), 0.001f);

        // 2. Thermal frame pacing guard ON / OFF
        assertEquals(1440, YouTubeVrWaveVHelpers.computeThermalQualityCapHeight(4320, 3));
        assertEquals(2160, YouTubeVrWaveVHelpers.computeThermalQualityCapHeight(4320, 2));
        assertEquals(60, YouTubeVrWaveVHelpers.computeTargetVrRefreshHz(3));
        assertEquals(72, YouTubeVrWaveVHelpers.computeTargetVrRefreshHz(2));
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD, false);
        assertEquals(4320, YouTubeVrWaveVHelpers.computeThermalQualityCapHeight(4320, 3));
        assertEquals(90, YouTubeVrWaveVHelpers.computeTargetVrRefreshHz(3));

        // 3. High contrast VR subtitles ON / OFF
        assertEquals(0xFFF5F3EA, YouTubeVrWaveVHelpers.resolveVrSubtitleTextColor(0xFFAAAAAA));
        assertEquals(0xD9000000, YouTubeVrWaveVHelpers.resolveVrSubtitleBgColor(0x00000000));
        assertEquals(1.15f, YouTubeVrWaveVHelpers.resolveVrSubtitleScale(1.0f), 0.01f);
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES, false);
        assertEquals(0xFFAAAAAA, YouTubeVrWaveVHelpers.resolveVrSubtitleTextColor(0xFFAAAAAA));

        // 4. Spatial audio volume ceiling ON / OFF
        YouTubeVrWaveVHelpers.setAudioCeilingPercent(70);
        assertEquals(14, YouTubeVrWaveVHelpers.computeSafeHeadsetVolumeIndex(20, 20));
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.SPATIAL_AUDIO_VOLUME_CEILING, false);
        assertEquals(20, YouTubeVrWaveVHelpers.computeSafeHeadsetVolumeIndex(20, 20));

        // 5. Session eye break reminder ON / OFF
        YouTubeVrWaveVHelpers.setEyeBreakIntervalMinutes(30);
        YouTubeVrWaveVHelpers.startVrSessionAt(5_000L);
        assertFalse(YouTubeVrWaveVHelpers.isEyeBreakDue(5_000L + 15 * 60_000L));
        assertTrue(YouTubeVrWaveVHelpers.isEyeBreakDue(5_000L + 31 * 60_000L));
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.SESSION_EYE_BREAK_REMINDER, false);
        assertFalse(YouTubeVrWaveVHelpers.isEyeBreakDue(5_000L + 90 * 60_000L));

        // 6. Local VR bookmark notes ON / OFF
        assertTrue(YouTubeVrWaveVHelpers.addBookmark("vr8k_demo", 142, "Northern lights 360 peak"));
        assertEquals("Northern lights 360 peak", YouTubeVrWaveVHelpers.getBookmarks().get("vr8k_demo@142s"));
        String json = YouTubeVrWaveVHelpers.exportBookmarksJson();
        assertTrue(json.contains("zaxor-youtubevr-bookmarks-v1"));
        assertTrue(YouTubeVrWaveVHelpers.removeBookmark("vr8k_demo@142s"));
        assertTrue(YouTubeVrWaveVHelpers.importBookmarksJson(json));
        assertEquals("Northern lights 360 peak", YouTubeVrWaveVHelpers.getBookmarks().get("vr8k_demo@142s"));
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.LOCAL_VR_BOOKMARK_NOTES, false);
        assertFalse(YouTubeVrWaveVHelpers.addBookmark("vr8k_demo", 200, "Ignored"));
        assertEquals("{}", YouTubeVrWaveVHelpers.exportBookmarksJson());
    }

    @Test
    public void waveVEndToEndWiringVignetteThermalSubtitlesAndBookmarksWork() {
        for (YouTubeVrCore.Feature f : YouTubeVrCore.Feature.values()) {
            YouTubeVrCore.markApplied(f.featureId);
        }

        // 1. Comfort vignette overlay alpha curve & reversibility
        assertTrue(YouTubeVrWaveVHelpers.computeComfortVignetteAlpha(0.0f) >= 0.08f);
        assertTrue(YouTubeVrWaveVHelpers.computeComfortVignetteAlpha(160.0f) > YouTubeVrWaveVHelpers.computeComfortVignetteAlpha(0.0f));
        YouTubeVrWaveVHelpers.applyComfortVignetteOverlay(null, 90.0f);
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.COMFORT_VIGNETTE_MOTION_GUARD, false);
        assertEquals(0.0f, YouTubeVrWaveVHelpers.computeComfortVignetteAlpha(160.0f), 0.001f);

        // 2. API 29 thermal helper & effective VR quality height pacing
        assertEquals(0, YouTubeVrWaveVHelpers.readHeadsetThermalStatus(null));
        YouTubeVrCore.setPreferredQualityHeight(4320);
        YouTubeVrWaveVHelpers.setLastThermalStatusForTests(3);
        assertEquals(1440, YouTubeVrCore.getEffectivePreferredQualityHeight());
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.THERMAL_FRAME_PACING_GUARD, false);
        assertEquals(4320, YouTubeVrCore.getEffectivePreferredQualityHeight());
        YouTubeVrWaveVHelpers.applyThermalFramePacing(null);

        // 3. Reversible high-contrast VR subtitles candidate & scaling
        assertTrue(YouTubeVrWaveVHelpers.isVrSubtitleViewCandidate("com.google.vr.SubtitleTextView", ""));
        assertTrue(YouTubeVrWaveVHelpers.isVrSubtitleViewCandidate("android.widget.TextView", "vr_caption_overlay"));
        assertFalse(YouTubeVrWaveVHelpers.isVrSubtitleViewCandidate("android.widget.TextView", "menu_header"));
        assertEquals(23.0f, YouTubeVrWaveVHelpers.computeScaledVrSubtitleSizePx(20.0f), 0.01f);
        YouTubeVrCore.setEnabled(YouTubeVrCore.Feature.HIGH_CONTRAST_VR_SUBTITLES, false);
        assertEquals(20.0f, YouTubeVrWaveVHelpers.computeScaledVrSubtitleSizePx(20.0f), 0.01f);
        YouTubeVrWaveVHelpers.applyHighContrastVrSubtitles(null);

        // 4. Local VR bookmark notes schema validation & persistence
        assertFalse(YouTubeVrWaveVHelpers.importBookmarksJson("{\"schema\":\"bad\"}"));
        assertTrue(YouTubeVrWaveVHelpers.addBookmark("quest_360", 75, "Dolomites sunrise"));
        assertEquals("Dolomites sunrise", YouTubeVrWaveVHelpers.getBookmarks().get("quest_360@75s"));
    }
}
