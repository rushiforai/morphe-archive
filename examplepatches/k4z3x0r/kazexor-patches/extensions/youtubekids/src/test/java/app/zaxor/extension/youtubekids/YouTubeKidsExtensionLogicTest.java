// extensions/youtubekids/src/test/java/app/zaxor/extension/youtubekids/YouTubeKidsExtensionLogicTest.java
package app.zaxor.extension.youtubekids;

import android.content.SharedPreferences;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class YouTubeKidsExtensionLogicTest {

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
                private final Set<String> removed = new HashSet<>();
                private boolean clearAll;
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { clearAll = true; return this; }
                @Override public boolean commit() {
                    if (clearAll) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                    return true;
                }
                @Override public void apply() { commit(); }
            };
        }
    }

    @Before
    public void setUp() {
        YouTubeKidsCore.clearForTests();
        YouTubeKidsWaveVHelpers.clearForTests();
        YouTubeKidsCore.initForTests(new InMemoryPrefs());
        YouTubeKidsWaveVHelpers.initForTests(new InMemoryPrefs());
    }

    @After
    public void tearDown() {
        YouTubeKidsWaveVHelpers.clearForTests();
        YouTubeKidsCore.clearForTests();
    }

    @Test
    public void featureCountAndUniqueKeys() {
        assertEquals(17, YouTubeKidsCore.Feature.values().length);
        Set<String> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        for (YouTubeKidsCore.Feature f : YouTubeKidsCore.Feature.values()) {
            assertTrue("Duplicate id: " + f.featureId, ids.add(f.featureId));
            assertTrue("Duplicate key: " + f.prefKey, keys.add(f.prefKey));
        }
    }

    @Test
    public void videoAdsAndMasterPauseToggleCleanly() {
        assertFalse(YouTubeKidsCore.isHideVideoAdsActive());
        YouTubeKidsCore.markApplied(YouTubeKidsCore.Feature.HIDE_VIDEO_ADS.featureId);
        assertTrue(YouTubeKidsCore.isHideVideoAdsActive());

        YouTubeKidsCore.setMasterPaused(true);
        assertFalse(YouTubeKidsCore.isHideVideoAdsActive());
        YouTubeKidsCore.setMasterPaused(false);

        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIDE_VIDEO_ADS, false);
        assertFalse(YouTubeKidsCore.isHideVideoAdsActive());
    }

    @Test
    public void reviewPromptAndSignInTabAndDroppingListWork() {
        YouTubeKidsCore.markApplied(YouTubeKidsCore.Feature.HIDE_REVIEW_PROMPT.featureId);
        assertTrue(YouTubeKidsCore.overrideAppRated(false));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIDE_REVIEW_PROMPT, false);
        assertFalse(YouTubeKidsCore.overrideAppRated(false));
        assertTrue(YouTubeKidsCore.overrideAppRated(true));

        YouTubeKidsCore.markApplied(YouTubeKidsCore.Feature.HIDE_SIGNIN_TAB.featureId);
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIDE_SIGNIN_TAB, true);
        List<Object> tabs = new ArrayList<>();
        YouTubeKidsCore.markSignedOut();
        assertFalse(YouTubeKidsCore.addSignInTab(tabs, "signin"));
        assertTrue(tabs.isEmpty());
        YouTubeKidsCore.markSignedIn();
        assertTrue(YouTubeKidsCore.addSignInTab(tabs, "profile"));
        assertEquals(1, tabs.size());

        YouTubeKidsCore.DroppingList drop = new YouTubeKidsCore.DroppingList();
        assertTrue(drop.add("event1"));
        assertEquals(0, drop.size());
    }

    @Test
    public void allowListDimmerAndJsonRoundTrip() {
        assertTrue(YouTubeKidsCore.addAllowedChannel("Numberblocks"));
        assertEquals(1, YouTubeKidsCore.getAllowedChannels().size());
        assertEquals("Numberblocks", YouTubeKidsCore.getAllowedChannels().get(0));

        YouTubeKidsCore.setDimmerLevel(90);
        assertEquals(65, YouTubeKidsCore.getDimmerLevel());
        YouTubeKidsCore.setDimmerLevel(-5);
        assertEquals(0, YouTubeKidsCore.getDimmerLevel());

        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIDE_VIDEO_ADS, false);
        String exported = YouTubeKidsCore.exportJson();
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIDE_VIDEO_ADS, true);
        assertTrue(YouTubeKidsCore.importJson(exported));
        assertFalse(YouTubeKidsCore.isToggledOn(YouTubeKidsCore.Feature.HIDE_VIDEO_ADS));
        assertFalse(YouTubeKidsCore.importJson("{\"schema\":\"wrong\"}"));
    }

    @Test
    public void pingFilterHandlesNullUriAndQoeTag() {
        YouTubeKidsCore.markApplied(YouTubeKidsCore.Feature.BLOCK_TRACKING.featureId);
        assertTrue(YouTubeKidsCore.shouldBlockPing((Uri) null, "qoe"));
        assertFalse(YouTubeKidsCore.shouldBlockPing((Uri) null, "watchtime"));
    }

    @Test
    public void waveVFeaturesToggleOnAndOffCleanly() {
        for (YouTubeKidsCore.Feature f : YouTubeKidsCore.Feature.values()) {
            YouTubeKidsCore.markApplied(f.featureId);
        }

        // 1. Bedtime gentle dimmer ON / OFF
        assertEquals(25, YouTubeKidsWaveVHelpers.computeBedtimeDimmerLevel(20, 0));
        assertEquals(52, YouTubeKidsWaveVHelpers.computeBedtimeDimmerLevel(23, 10));
        assertEquals(10, YouTubeKidsWaveVHelpers.computeBedtimeDimmerLevel(14, 10));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.BEDTIME_GENTLE_DIMMER, false);
        assertEquals(10, YouTubeKidsWaveVHelpers.computeBedtimeDimmerLevel(23, 10));

        // 2. Session break reminder ON / OFF
        YouTubeKidsWaveVHelpers.setBreakIntervalMinutes(20);
        YouTubeKidsWaveVHelpers.startSessionAt(1_000L);
        assertFalse(YouTubeKidsWaveVHelpers.isBreakReminderDue(1_000L + 10 * 60_000L));
        assertTrue(YouTubeKidsWaveVHelpers.isBreakReminderDue(1_000L + 21 * 60_000L));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.SESSION_BREAK_REMINDER, false);
        assertFalse(YouTubeKidsWaveVHelpers.isBreakReminderDue(1_000L + 99 * 60_000L));

        // 3. Safe volume ceiling ON / OFF
        YouTubeKidsWaveVHelpers.setSafeVolumePercent(60);
        assertEquals(9, YouTubeKidsWaveVHelpers.computeSafeVolumeIndex(15, 15));
        assertEquals(5, YouTubeKidsWaveVHelpers.computeSafeVolumeIndex(5, 15));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.SAFE_VOLUME_CEILING, false);
        assertEquals(15, YouTubeKidsWaveVHelpers.computeSafeVolumeIndex(15, 15));

        // 4. High contrast captions ON / OFF
        assertEquals(0xFFFFFFFF, YouTubeKidsWaveVHelpers.resolveCaptionForegroundColor(0xFF888888));
        assertEquals(0xE6000000, YouTubeKidsWaveVHelpers.resolveCaptionBackgroundColor(0x00000000));
        assertEquals(1.15f, YouTubeKidsWaveVHelpers.resolveCaptionFontScale(1.0f), 0.01f);
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS, false);
        assertEquals(0xFF888888, YouTubeKidsWaveVHelpers.resolveCaptionForegroundColor(0xFF888888));
        assertEquals(1.0f, YouTubeKidsWaveVHelpers.resolveCaptionFontScale(1.0f), 0.01f);

        // 5. Accidental back lock ON / OFF
        assertTrue(YouTubeKidsWaveVHelpers.shouldInterceptBackPress(10_000L));
        assertFalse(YouTubeKidsWaveVHelpers.shouldInterceptBackPress(11_000L));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.ACCIDENTAL_BACK_LOCK, false);
        assertFalse(YouTubeKidsWaveVHelpers.shouldInterceptBackPress(20_000L));

        // 6. Local watch time summary ON / OFF
        assertTrue(YouTubeKidsWaveVHelpers.recordWatchSessionSeconds("2026-12-08", 900));
        assertEquals(15, YouTubeKidsWaveVHelpers.getDailyWatchMinutes("2026-12-08"));
        assertTrue(YouTubeKidsWaveVHelpers.exportWatchSummaryJson().contains("zaxor-ytkids-watchtime-v1"));
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.LOCAL_WATCH_TIME_SUMMARY, false);
        assertFalse(YouTubeKidsWaveVHelpers.recordWatchSessionSeconds("2026-12-08", 600));
        assertEquals("{}", YouTubeKidsWaveVHelpers.exportWatchSummaryJson());
    }

    @Test
    public void captionCandidateScalingAndWatchTimeReportWork() {
        for (YouTubeKidsCore.Feature f : YouTubeKidsCore.Feature.values()) {
            YouTubeKidsCore.markApplied(f.featureId);
        }

        // Caption view matching & reversible scaling
        assertTrue(YouTubeKidsWaveVHelpers.isCaptionViewCandidate("com.google.android.libraries.youtube.CaptionTextView", ""));
        assertTrue(YouTubeKidsWaveVHelpers.isCaptionViewCandidate("android.widget.TextView", "player_subtitle_text"));
        assertFalse(YouTubeKidsWaveVHelpers.isCaptionViewCandidate("android.widget.TextView", "channel_title"));
        assertEquals(23.0f, YouTubeKidsWaveVHelpers.computeScaledCaptionSizePx(20.0f), 0.01f);
        YouTubeKidsCore.setEnabled(YouTubeKidsCore.Feature.HIGH_CONTRAST_CAPTIONS, false);
        assertEquals(20.0f, YouTubeKidsWaveVHelpers.computeScaledCaptionSizePx(20.0f), 0.01f);
        YouTubeKidsWaveVHelpers.applyHighContrastCaptionsToDecor(null);

        // Watch time summary report formatting & multi-day totals
        assertTrue(YouTubeKidsWaveVHelpers.recordWatchSessionSeconds("2026-12-08", 1200));
        assertTrue(YouTubeKidsWaveVHelpers.recordWatchSessionSeconds("2026-12-09", 1800));
        String report = YouTubeKidsWaveVHelpers.formatWatchSummaryReport("2026-12-09");
        assertTrue(report.contains("2026-12-09"));
        assertTrue(report.contains("30"));
        assertTrue(report.contains("50"));
        assertTrue(report.contains("2026-12-08"));
        assertEquals(30, YouTubeKidsWaveVHelpers.getDailyWatchMinutes("2026-12-09"));
        assertTrue(YouTubeKidsWaveVHelpers.exportWatchSummaryJson().contains("1800"));
    }
}
