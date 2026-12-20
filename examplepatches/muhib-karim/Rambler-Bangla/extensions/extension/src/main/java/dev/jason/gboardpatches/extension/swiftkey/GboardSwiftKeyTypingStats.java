package dev.jason.gboardpatches.extension.swiftkey;

import android.content.*;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardSwiftKeyTypingStats {
    static final String KEY_WORDS = "pref_swiftkey_stats_words", KEY_KEYSTROKES = "pref_swiftkey_stats_keystrokes";
    static final String KEY_AUTOCORRECTS = "pref_swiftkey_stats_autocorrects", KEY_SUGGESTIONS = "pref_swiftkey_stats_suggestions";

    public static final class Snapshot {
        public final int words, keystrokes, autocorrects, suggestions;
        Snapshot(int w, int k, int a, int s) { words = w; keystrokes = k; autocorrects = a; suggestions = s; }
        public int keystrokesSaved() { return (autocorrects + suggestions) * 3; }
        public int efficiencyPercent() { int total = keystrokes + keystrokesSaved(); return total <= 0 ? 0 : Math.min(100, Math.round(keystrokesSaved() * 100f / total)); }
        public boolean isEmpty() { return words == 0 && keystrokes == 0 && autocorrects == 0 && suggestions == 0; }
    }

    private static final long FLUSH_INTERVAL_MS = 5_000L;
    private static final Object LOCK = new Object();
    private static SharedPreferences pendingPrefs;
    private static int pendingKeystrokes, pendingWords, pendingAutocorrects, pendingSuggestions;
    private static long lastFlushAtMs;

    private GboardSwiftKeyTypingStats() {}
    public static void onKeystroke(Context c) { record(c, 1, 0, 0, 0, false); }
    public static void onWordTyped(Context c) { record(c, 0, 1, 0, 0, false); }
    public static void onAutocorrection(Context c) { record(c, 0, 0, 1, 0, false); }
    public static void onSuggestionAccepted(Context c) { record(c, 0, 0, 0, 1, true); }

    public static Snapshot read(Context c) {
        SharedPreferences p = preferencesCredentialOnlyOrNull(c); if (p == null) return new Snapshot(0, 0, 0, 0);
        synchronized (LOCK) { if (pendingPrefs != null) flushLocked(p == pendingPrefs ? p : pendingPrefs, System.currentTimeMillis()); }
        try { return new Snapshot(p.getInt(KEY_WORDS, 0), p.getInt(KEY_KEYSTROKES, 0), p.getInt(KEY_AUTOCORRECTS, 0), p.getInt(KEY_SUGGESTIONS, 0)); }
        catch (Throwable t) { return new Snapshot(0, 0, 0, 0); }
    }

    public static void reset(Context c) {
        synchronized (LOCK) { clearPendingLocked(); }
        SharedPreferences p = preferencesCredentialOnlyOrNull(c); if (p == null) return;
        try { p.edit().remove(KEY_WORDS).remove(KEY_KEYSTROKES).remove(KEY_AUTOCORRECTS).remove(KEY_SUGGESTIONS).apply(); } catch (Throwable ignored) {}
    }

    public static void flushPending() { synchronized (LOCK) { if (pendingPrefs != null) flushLocked(pendingPrefs, System.currentTimeMillis()); } }
    static SharedPreferences preferencesCredentialOnlyOrNull(Context c) {
        return GboardPatchesSettings.credentialOnlyPreferencesOrNull(c, GboardRamblerKeyboardPrefs.PREF_FILE);
    }

    private static void record(Context c, int dKeys, int dWords, int dAuto, int dSug, boolean flushNow) {
        SharedPreferences p = preferencesCredentialOnlyOrNull(c); if (p == null) return;
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            if (pendingPrefs != null && pendingPrefs != p) flushLocked(pendingPrefs, now);
            if (pendingPrefs == null) { pendingPrefs = p; lastFlushAtMs = now; }
            pendingKeystrokes += dKeys; pendingWords += dWords; pendingAutocorrects += dAuto; pendingSuggestions += dSug;
            if (flushNow || now - lastFlushAtMs >= FLUSH_INTERVAL_MS) flushLocked(p, now);
        }
    }

    private static void flushLocked(SharedPreferences p, long nowMs) {
        if (p == null || (pendingKeystrokes == 0 && pendingWords == 0 && pendingAutocorrects == 0 && pendingSuggestions == 0)) { lastFlushAtMs = nowMs; return; }
        try {
            SharedPreferences.Editor ed = p.edit();
            if (addMetric(p, ed, KEY_WORDS, pendingWords) | addMetric(p, ed, KEY_KEYSTROKES, pendingKeystrokes)
                    | addMetric(p, ed, KEY_AUTOCORRECTS, pendingAutocorrects) | addMetric(p, ed, KEY_SUGGESTIONS, pendingSuggestions)) ed.apply();
        } catch (Throwable ignored) {}
        clearPendingLocked(); lastFlushAtMs = nowMs;
    }

    private static boolean addMetric(SharedPreferences p, SharedPreferences.Editor ed, String key, int delta) {
        if (delta <= 0) return false;
        long sum = (long) p.getInt(key, 0) + delta; ed.putInt(key, sum >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(0L, sum)); return true;
    }

    private static void clearPendingLocked() { pendingKeystrokes = pendingWords = pendingAutocorrects = pendingSuggestions = 0; pendingPrefs = null; }
}
