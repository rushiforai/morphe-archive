// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveVTest.java
// Java / Pure JVM JUnit 4 / ON & OFF behavioral unit tests for all 5 Netflix Wave V patches

package app.zaxor.extension.netflix;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public final class NetflixWaveVTest {

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixWaveVController.resetForTesting();
        NetflixSettings.markApplied(NetflixPatchFeature.NF_NIGHT_DIALOGUE_LEVELER.id);
        NetflixSettings.markApplied(NetflixPatchFeature.NF_BINGE_SESSION_BREAK_GUARD.id);
        NetflixSettings.markApplied(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX.id);
        NetflixSettings.markApplied(NetflixPatchFeature.NF_THERMAL_PLAYBACK_GOVERNOR.id);
        NetflixSettings.markApplied(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT.id);
    }

    @After
    public void tearDown() {
        NetflixWaveVController.resetForTesting();
        NetflixSettings.clearTestState();
    }

    @Test
    public void nightDialogueLeveler_activatesNightDrcWhenOnAndYieldsWhenOff() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_NIGHT_DIALOGUE_LEVELER, false);
        assertEquals(NetflixAudioDsp.PRESET_OFF, NetflixWaveVController.resolveNightDialoguePreset(NetflixAudioDsp.PRESET_OFF));
        assertEquals(NetflixAudioDsp.PRESET_OFF, NetflixAudioDsp.getEffectiveDspPreset());

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_NIGHT_DIALOGUE_LEVELER, true);
        assertEquals(NetflixAudioDsp.PRESET_NIGHT_DRC, NetflixWaveVController.resolveNightDialoguePreset(NetflixAudioDsp.PRESET_OFF));
        assertEquals(NetflixAudioDsp.PRESET_NIGHT_DRC, NetflixAudioDsp.getEffectiveDspPreset());
    }

    @Test
    public void bingeSessionBreakGuard_triggersAtLimitWithCooldownAndOffSuppresses() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_BINGE_SESSION_BREAK_GUARD, false);
        assertFalse(NetflixWaveVController.isEyeBreakDue(60 * 60_000L, 45, 5_000_000L, 0L));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_BINGE_SESSION_BREAK_GUARD, true);
        assertFalse(NetflixWaveVController.isEyeBreakDue(44 * 60_000L, 45, 5_000_000L, 0L));
        assertTrue(NetflixWaveVController.isEyeBreakDue(45 * 60_000L, 45, 5_000_000L, 0L));
        assertFalse(NetflixWaveVController.isEyeBreakDue(50 * 60_000L, 45, 5_100_000L, 5_000_000L));
        assertTrue(NetflixWaveVController.isEyeBreakDue(65 * 60_000L, 45, 6_000_000L, 5_000_000L));
    }

    @Test
    public void highContrastSubtitleBox_wcagRatioAndOnOffToggle() {
        double ratio = NetflixWaveVController.computeContrastRatio(
                NetflixWaveVController.SUBTITLE_HC_TEXT_ARGB,
                NetflixWaveVController.SUBTITLE_HC_BG_ARGB);
        assertTrue("Expected WCAG AAA contrast >= 10.0, got " + ratio, ratio >= 10.0);
        assertTrue(NetflixWaveVController.isSubtitleViewCandidate("com.netflix.SubtitleView", ""));
        assertFalse(NetflixWaveVController.isSubtitleViewCandidate("android.widget.Button", "play_btn"));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX, false);
        assertEquals(0, NetflixWaveVController.resolveSubtitleBackdropColor());

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX, true);
        assertEquals(NetflixWaveVController.SUBTITLE_HC_BG_ARGB, NetflixWaveVController.resolveSubtitleBackdropColor());
    }

    @Test
    public void thermalPlaybackGovernor_capsPlayerUnderModerateThermalAndRestoresWhenOffOrCool() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_THERMAL_PLAYBACK_GOVERNOR, true);
        assertTrue(NetflixWaveVController.shouldCapRefreshTo60Hz(true, 2));
        assertTrue(NetflixWaveVController.shouldCapRefreshTo60Hz(true, 3));
        assertFalse(NetflixWaveVController.shouldCapRefreshTo60Hz(true, 0));
        assertFalse(NetflixWaveVController.shouldCapRefreshTo60Hz(false, 3));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_THERMAL_PLAYBACK_GOVERNOR, false);
        assertFalse(NetflixWaveVController.shouldCapRefreshTo60Hz(true, 3));
    }

    @Test
    public void localWatchNotesVault_formatsTimecodesRoundTripsJsonAndRespectsOff() {
        assertEquals("05:12", NetflixWaveVController.formatTimecode(312_000L));
        assertEquals("01:02:05", NetflixWaveVController.formatTimecode(3_725_000L));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, false);
        assertTrue(NetflixWaveVController.addWatchNote(Collections.emptyList(), "Dark", "S1E1", 60_000L, "Clue", 1000L).isEmpty());
        assertEquals("", NetflixWaveVController.exportWatchNotesJson(Collections.emptyList()));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, true);
        List<NetflixWaveVController.WatchTimecodeNote> notes = NetflixWaveVController.addWatchNote(
                Collections.emptyList(), "Dark\u202E", "S1E1", 312_000L, "Cave\u0007 map clue", 1000L);
        assertEquals(1, notes.size());
        assertEquals("Dark", notes.get(0).showTitle);
        assertEquals("Cave map clue", notes.get(0).noteText);

        String json = NetflixWaveVController.exportWatchNotesJson(notes);
        assertTrue(json.contains("zaxor-nf-watch-notes-v1"));
        List<NetflixWaveVController.WatchTimecodeNote> reparsed = NetflixWaveVController.parseWatchNotesJson(json);
        assertEquals(1, reparsed.size());
        assertEquals(312_000L, reparsed.get(0).timecodeMs);
    }

    @Test
    public void localWatchNotesVault_persistsInSharedPreferencesParsesTimecodesAndIsolatesFromSettingsExport() {
        assertEquals(312_000L, NetflixWaveVController.parseTimecodeMs("05:12"));
        assertEquals(3_725_000L, NetflixWaveVController.parseTimecodeMs("01:02:05"));
        assertEquals(45_000L, NetflixWaveVController.parseTimecodeMs("45"));
        assertEquals(0L, NetflixWaveVController.parseTimecodeMs("invalid"));

        InMemoryPrefs vaultPrefs = new InMemoryPrefs();
        NetflixWaveVController.initWatchNotesPrefsForTesting(vaultPrefs);

        // OFF blocks save/load/import cleanly
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, false);
        assertTrue(NetflixWaveVController.saveWatchNote("Dark", "S1E1", 60_000L, "Blocked while OFF").isEmpty());
        assertTrue(NetflixWaveVController.loadWatchNotes().isEmpty());
        assertEquals(-1, NetflixWaveVController.importWatchNotesJson("{\"schema\":\"zaxor-nf-watch-notes-v1\",\"notes\":[]}"));

        // ON persists to SharedPreferences and survives reload
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, true);
        List<NetflixWaveVController.WatchTimecodeNote> saved = NetflixWaveVController.saveWatchNote(
                "Severance", "S2E1", 754_000L, "Hallway scene detail");
        assertEquals(1, saved.size());
        assertTrue(vaultPrefs.contains(NetflixWaveVController.KEY_WATCH_NOTES_JSON));

        List<NetflixWaveVController.WatchTimecodeNote> reloaded = NetflixWaveVController.loadWatchNotes();
        assertEquals(1, reloaded.size());
        assertEquals("Severance", reloaded.get(0).showTitle);
        assertEquals("S2E1", reloaded.get(0).episodeLabel);
        assertEquals(754_000L, reloaded.get(0).timecodeMs);
        assertEquals("Hallway scene detail", reloaded.get(0).noteText);

        // Private watch notes never leak into NetflixSettings JSON export
        assertFalse(NetflixSettings.exportJson().contains("Hallway scene detail"));

        // Export, delete, re-import round-trip
        String exported = NetflixWaveVController.exportWatchNotesJson(reloaded);
        assertTrue(NetflixWaveVController.removeWatchNote(reloaded.get(0).id));
        assertTrue(NetflixWaveVController.loadWatchNotes().isEmpty());
        assertEquals(1, NetflixWaveVController.importWatchNotesJson(exported));
        assertEquals(1, NetflixWaveVController.loadWatchNotes().size());

        // Toggle OFF hides persisted notes without deleting them
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, false);
        assertTrue(NetflixWaveVController.loadWatchNotes().isEmpty());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT, true);
        assertEquals(1, NetflixWaveVController.loadWatchNotes().size());
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String d) { Object v = data.get(k); return v instanceof String ? (String) v : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { Object v = data.get(k); return v instanceof Set ? new HashSet<>((Set<String>) v) : d; }
        @Override public int getInt(String k, int d) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = data.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = data.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public Editor edit() { return new MemEditor(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        private final class MemEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();
            private final Set<String> removals = new HashSet<>();
            private boolean clearAll;
            @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
            @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); return this; }
            @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
            @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
            @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
            @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
            @Override public Editor remove(String k) { removals.add(k); return this; }
            @Override public Editor clear() { clearAll = true; return this; }
            @Override public boolean commit() { apply(); return true; }
            @Override public void apply() {
                if (clearAll) data.clear();
                for (String r : removals) data.remove(r);
                for (Map.Entry<String, Object> e : pending.entrySet()) {
                    if (e.getValue() == null) data.remove(e.getKey());
                    else data.put(e.getKey(), e.getValue());
                }
            }
        }
    }
}
