package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MusicVideoTypeTest {
    private static final String KEY = "pref_key_dont_play_video";

    @Test
    public void onlyAnOfficialVideoCounts() {
        assertFalse(MusicVideoType.musicVideo("vid00000001"));
        MusicVideoType.note("vid00000001", "MUSIC_VIDEO_TYPE_OMV");
        assertTrue(MusicVideoType.musicVideo("vid00000001"));
        MusicVideoType.note("vid00000002", "MUSIC_VIDEO_TYPE_ATV");
        assertFalse(MusicVideoType.musicVideo("vid00000002"));
        MusicVideoType.note("vid00000003", "");
        assertFalse(MusicVideoType.musicVideo("vid00000003"));
    }

    @Test
    public void aFailedLookupIsTriedAgainAfterAMinute() {
        assertFalse(MusicVideoType.held(null, 5_000));
        assertTrue(MusicVideoType.held(5_000L, 5_000 + 59_000));
        assertFalse(MusicVideoType.held(5_000L, 5_000 + 61_000));
    }

    @Test
    public void anAccountThatNeverSetItGetsItOnOnce() {
        Prefs ours = new Prefs(new HashMap<>());
        Map<String, Object> yt = new HashMap<>();
        AccountPrefs account = new AccountPrefs(yt, "acc1");
        assertTrue(MusicVideoType.applyNoVideoDefault(ours, account, "acc1"));
        assertEquals(Boolean.TRUE, yt.get("acc1_" + KEY));
        assertTrue(ours.getBoolean("ayham_noVideoDefault_acc1", false));
        // the user turns it off in YT: never written again
        yt.put("acc1_" + KEY, false);
        assertFalse(MusicVideoType.applyNoVideoDefault(ours, account, "acc1"));
        assertEquals(Boolean.FALSE, yt.get("acc1_" + KEY));
        // the marker holds even if the key goes away
        yt.remove("acc1_" + KEY);
        assertFalse(MusicVideoType.applyNoVideoDefault(ours, account, "acc1"));
        assertNull(yt.get("acc1_" + KEY));
    }

    @Test
    public void aValueTheUserSetIsLeftAlone() {
        Prefs ours = new Prefs(new HashMap<>());
        Map<String, Object> yt = new HashMap<>();
        yt.put("acc1_" + KEY, false);
        assertFalse(MusicVideoType.applyNoVideoDefault(ours, new AccountPrefs(yt, "acc1"), "acc1"));
        assertEquals(Boolean.FALSE, yt.get("acc1_" + KEY));
        assertTrue(ours.getBoolean("ayham_noVideoDefault_acc1", false));
    }

    @Test
    public void eachAccountAndSignedOutAreTheirOwn() throws Exception {
        Prefs ours = new Prefs(new HashMap<>());
        Map<String, Object> yt = new HashMap<>();
        AccountPrefs account = new AccountPrefs(yt, "acc1");
        assertEquals("acc1", MusicVideoType.accountId(account));
        assertTrue(MusicVideoType.applyNoVideoDefault(ours, account, "acc1"));
        account.id = "acc2"; // an account switch
        assertEquals("acc2", MusicVideoType.accountId(account));
        assertTrue(MusicVideoType.applyNoVideoDefault(ours, account, "acc2"));
        account.id = ""; // signed out
        assertEquals("", MusicVideoType.accountId(account));
        assertTrue(MusicVideoType.applyNoVideoDefault(ours, account, ""));
        assertEquals(Boolean.TRUE, yt.get("acc1_" + KEY));
        assertEquals(Boolean.TRUE, yt.get("acc2_" + KEY));
        assertEquals(Boolean.TRUE, yt.get("_" + KEY));
        assertTrue(ours.getBoolean("ayham_noVideoDefault_signedOut", false));
        assertFalse(MusicVideoType.applyNoVideoDefault(ours, account, ""));
    }

    /** Like YT's account wrapper: every key prefixed "<id>_" by its one String-to-String method. */
    private static final class AccountPrefs extends Prefs {
        String id;

        AccountPrefs(Map<String, Object> raw, String id) {
            super(raw);
            this.id = id;
        }

        @Override
        String raw(String key) {
            return id + "_" + key;
        }
    }

    private static class Prefs implements SharedPreferences {
        final Map<String, Object> map;

        Prefs(Map<String, Object> map) {
            this.map = map;
        }

        String raw(String key) {
            return key;
        }

        private Object value(String key, Object def) {
            Object v = map.get(raw(key));
            return v == null ? def : v;
        }

        @Override public Map<String, ?> getAll() { return map; }
        @Override public String getString(String k, String d) { return (String) value(k, d); }
        @Override public Set<String> getStringSet(String k, Set<String> d) { return d; }
        @Override public int getInt(String k, int d) { return (Integer) value(k, d); }
        @Override public long getLong(String k, long d) { return (Long) value(k, d); }
        @Override public float getFloat(String k, float d) { return (Float) value(k, d); }
        @Override public boolean getBoolean(String k, boolean d) { return (Boolean) value(k, d); }
        @Override public boolean contains(String k) { return map.containsKey(raw(k)); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }

        @Override
        public Editor edit() {
            return new Editor() {
                private Editor put(String k, Object v) {
                    map.put(raw(k), v);
                    return this;
                }

                @Override public Editor putString(String k, String v) { return put(k, v); }
                @Override public Editor putStringSet(String k, Set<String> v) { return put(k, v); }
                @Override public Editor putInt(String k, int v) { return put(k, v); }
                @Override public Editor putLong(String k, long v) { return put(k, v); }
                @Override public Editor putFloat(String k, float v) { return put(k, v); }
                @Override public Editor putBoolean(String k, boolean v) { return put(k, v); }
                @Override public Editor remove(String k) { map.remove(raw(k)); return this; }
                @Override public Editor clear() { map.clear(); return this; }
                @Override public boolean commit() { return true; }
                @Override public void apply() { }
            };
        }
    }
}
