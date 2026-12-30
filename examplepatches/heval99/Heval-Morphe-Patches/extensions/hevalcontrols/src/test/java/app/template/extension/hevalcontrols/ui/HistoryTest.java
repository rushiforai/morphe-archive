package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class HistoryTest {
    /** An in-memory SharedPreferences: strings only, which is all History stores. */
    private static final class FakePreferences implements SharedPreferences, SharedPreferences.Editor {
        final Map<String, Object> values = new HashMap<>();
        private final Map<String, Object> pending = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(values); }
        @Override public String getString(String key, String missing) {
            return values.containsKey(key) ? (String) values.get(key) : missing;
        }
        @Override public Editor edit() { pending.clear(); return this; }
        @Override public Editor putString(String key, String value) { pending.put(key, value); return this; }
        @Override public Editor remove(String key) { pending.put(key, null); return this; }
        @Override public boolean commit() { apply(); return true; }
        @Override public void apply() {
            for (Map.Entry<String, Object> entry : pending.entrySet()) {
                if (entry.getValue() == null) values.remove(entry.getKey());
                else values.put(entry.getKey(), entry.getValue());
            }
        }
        @Override public java.util.Set<String> getStringSet(String key, java.util.Set<String> missing) { throw new UnsupportedOperationException(); }
        @Override public int getInt(String key, int missing) { throw new UnsupportedOperationException(); }
        @Override public long getLong(String key, long missing) { throw new UnsupportedOperationException(); }
        @Override public float getFloat(String key, float missing) { throw new UnsupportedOperationException(); }
        @Override public boolean getBoolean(String key, boolean missing) { throw new UnsupportedOperationException(); }
        @Override public boolean contains(String key) { return values.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }
        @Override public Editor putStringSet(String key, java.util.Set<String> value) { throw new UnsupportedOperationException(); }
        @Override public Editor putInt(String key, int value) { throw new UnsupportedOperationException(); }
        @Override public Editor putLong(String key, long value) { throw new UnsupportedOperationException(); }
        @Override public Editor putFloat(String key, float value) { throw new UnsupportedOperationException(); }
        @Override public Editor putBoolean(String key, boolean value) { throw new UnsupportedOperationException(); }
        @Override public Editor clear() { throw new UnsupportedOperationException(); }
    }

    @Test
    public void recordedChangesAndTheStateBeforeEachRoundAreReadBack() {
        FakePreferences stored = new FakePreferences();
        History history = new History(stored);
        long hour = History.ROUND_MS;
        assertTrue(history.recent().isEmpty());
        assertTrue(history.backups().isEmpty());

        history.record(Collections.singletonList("a"), "before a", hour);
        history.record(Collections.singletonList("b"), "between", hour + 5);
        history.record(Collections.<String>emptyList(), "nothing changed", 9 * hour);
        assertEquals("one round, one backup", Collections.singletonList(hour), history.backups());
        assertEquals("before a", history.backup(hour));

        for (int i = 2; i <= 7; i++) history.record(Collections.singletonList("c"), "round " + i, i * hour);
        // A new instance, as after a restart of the app.
        History later = new History(stored);
        assertEquals(Arrays.asList("c", "b", "a"), later.recent());
        assertEquals(Arrays.asList(7 * hour, 6 * hour, 5 * hour, 4 * hour, 3 * hour), later.backups());
        assertEquals("round 3", later.backup(3 * hour));
        assertEquals("dropped as the sixth", null, later.backup(2 * hour));
    }

    @Test
    public void whatAResetReplacesIsKeptInTheMiddleOfARound() {
        History history = new History(new FakePreferences());
        history.record(Collections.singletonList("a"), "defaults", 1000);
        history.keep("set up", 2000);
        history.record(Collections.singletonList("a"), "set up", 2001);
        assertEquals(Arrays.asList(2000L, 1000L), history.backups());
        assertEquals("set up", history.backup(2000));
        history.keep("set up", 3000);
        history.keep("defaults", 3001);
        history.keep(null, 3002);
        assertEquals("a state is kept once", Arrays.asList(2000L, 1000L), history.backups());
    }

    @Test
    public void changedNamesSwitchesAndListsButNotThePause() {
        Map<String, Object> before = new HashMap<>();
        before.put("f.app.same", true);
        before.put("f.app.flipped", true);
        before.put("l.app.list", new HashSet<>(Arrays.asList("1", "2")));
        before.put("f.app.reset", false);
        Map<String, Object> after = new HashMap<>();
        after.put("f.app.same", true);
        after.put("f.app.flipped", false);
        after.put("l.app.list", new HashSet<>(Collections.singletonList("1")));
        after.put("f.app.added", true);
        after.put("_paused", true);
        assertEquals(Arrays.asList("app.added", "app.flipped", "app.list", "app.reset"), History.changed(before, after));
        assertTrue(History.changed(after, new HashMap<>(after)).isEmpty());
        assertTrue("choices that could not be read are no change", History.changed(null, after).isEmpty());
    }

    @Test
    public void newestChangeComesFirstAndOnlyOnce() {
        assertEquals(Arrays.asList("b", "a", "c"), History.merged(Arrays.asList("a", "b", "c"), Collections.singletonList("b")));
        List<String> many = new ArrayList<>();
        for (int i = 0; i < History.MAX_RECENT; i++) many.add("old" + i);
        List<String> merged = History.merged(many, Collections.singletonList("new"));
        assertEquals(History.MAX_RECENT, merged.size());
        assertEquals("new", merged.get(0));
        assertFalse(merged.contains("old" + (History.MAX_RECENT - 1)));
        assertTrue(History.split("").isEmpty());
        assertEquals(Arrays.asList("a", "b"), History.split("a\nb"));
    }

    @Test
    public void oneBackupPerRoundOfChanges() {
        long now = 10 * History.ROUND_MS;
        assertTrue(History.startsRound(Collections.<Long>emptyList(), now));
        assertFalse(History.startsRound(Collections.singletonList(now - 1), now));
        assertTrue(History.startsRound(Collections.singletonList(now - History.ROUND_MS), now));
        assertTrue("the clock was set back", History.startsRound(Collections.singletonList(now + 1), now));
        assertFalse("and this round has its backup", History.startsRound(Arrays.asList(now + 1, now - 1), now));
    }

    @Test
    public void onlyTheNewestBackupsAreKept() {
        assertEquals(Arrays.asList(30L, 20L, 3L), History.times(new HashSet<>(Arrays.asList("b.3", "b.30", "recent", "b.20", "b.x"))));
        assertTrue(History.tooOld(Arrays.asList(5L, 4L, 3L, 2L, 1L), 5).isEmpty());
        long hour = History.ROUND_MS;
        assertEquals(Collections.singletonList(hour), History.tooOld(Arrays.asList(6 * hour, 5 * hour, 4 * hour, 3 * hour, 2 * hour, hour), 6 * hour));
        // Several resets in a row: the state before the first one and the days before stay.
        assertEquals(Collections.singletonList(9 * hour + 2), History.tooOld(
                Arrays.asList(9 * hour + 4, 9 * hour + 3, 9 * hour + 2, 9 * hour + 1, 2 * hour, hour), 9 * hour + 4));
        // After the clock was set back, the backups "from the future" go before the ones made since.
        assertEquals(Collections.singletonList(60L), History.tooOld(Arrays.asList(6L, 100L, 90L, 80L, 70L, 60L), 6));
        assertEquals(Collections.singletonList(80L), History.tooOld(Arrays.asList(6L, 100L, 90L, 80L, 5L, 4L), 6));
    }

    @Test
    public void aListAndItsKeptPicksAreOneChange() {
        java.util.Map<String, Object> before = new java.util.HashMap<>(), after = new java.util.HashMap<>();
        before.put("l.app.countries", java.util.Collections.singleton("ES"));
        after.put("x.app.countries", java.util.Collections.singleton("ES"));
        after.put("f.app.countries_only", true);
        org.junit.Assert.assertEquals(java.util.Arrays.asList("app.countries", "app.countries_only"), History.changed(before, after));
        before.clear();
        after.remove("f.app.countries_only");
        org.junit.Assert.assertEquals(java.util.Collections.singletonList("app.countries"), History.changed(before, after));
    }
}
