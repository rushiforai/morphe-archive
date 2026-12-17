package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** On-device SwiftKey Mode typing statistics; never leaves the device. */
public final class GboardSwiftKeyTypingStats {
    static final String KEY_WORDS = "pref_swiftkey_stats_words";
    static final String KEY_KEYSTROKES = "pref_swiftkey_stats_keystrokes";
    static final String KEY_AUTOCORRECTS = "pref_swiftkey_stats_autocorrects";
    static final String KEY_SUGGESTIONS = "pref_swiftkey_stats_suggestions";

    public static final class Snapshot {
        public final int words;
        public final int keystrokes;
        public final int autocorrects;
        public final int suggestions;

        Snapshot(int words, int keystrokes, int autocorrects, int suggestions) {
            this.words = words;
            this.keystrokes = keystrokes;
            this.autocorrects = autocorrects;
            this.suggestions = suggestions;
        }

        public int keystrokesSaved() {
            return (autocorrects + suggestions) * 3;
        }

        public int efficiencyPercent() {
            int total = keystrokes + keystrokesSaved();
            if (total <= 0) return 0;
            return Math.min(100, Math.round(keystrokesSaved() * 100f / total));
        }

        public boolean isEmpty() {
            return words == 0 && keystrokes == 0 && autocorrects == 0 && suggestions == 0;
        }
    }

    private static final long FLUSH_INTERVAL_MS = 5_000L;
    private static final Object LOCK = new Object();
    private static SharedPreferences pendingPrefs;
    private static int pendingKeystrokes;
    private static int pendingWords;
    private static int pendingAutocorrects;
    private static int pendingSuggestions;
    private static long lastFlushAtMs;

    private GboardSwiftKeyTypingStats() {}

    public static void onKeystroke(Context c) { record(c, 1, 0, 0, 0, false); }
    public static void onWordTyped(Context c) { record(c, 0, 1, 0, 0, false); }
    public static void onAutocorrection(Context c) { record(c, 0, 0, 1, 0, false); }
    public static void onSuggestionAccepted(Context c) { record(c, 0, 0, 0, 1, true); }

    public static Snapshot read(Context c) {
        SharedPreferences p = preferencesCredentialOnlyOrNull(c);
        if (p == null) return new Snapshot(0, 0, 0, 0);
        synchronized (LOCK) {
            if (p == pendingPrefs) {
                flushLocked(p, System.currentTimeMillis());
            } else if (pendingPrefs != null) {
                flushLocked(pendingPrefs, System.currentTimeMillis());
            }
        }
        try {
            return new Snapshot(p.getInt(KEY_WORDS, 0), p.getInt(KEY_KEYSTROKES, 0),
                    p.getInt(KEY_AUTOCORRECTS, 0), p.getInt(KEY_SUGGESTIONS, 0));
        } catch (Throwable t) {
            return new Snapshot(0, 0, 0, 0);
        }
    }

    public static void reset(Context c) {
        synchronized (LOCK) {
            clearPendingLocked();
        }
        SharedPreferences p = preferencesCredentialOnlyOrNull(c);
        if (p == null) return;
        try {
            p.edit().remove(KEY_WORDS).remove(KEY_KEYSTROKES)
                    .remove(KEY_AUTOCORRECTS).remove(KEY_SUGGESTIONS).apply();
        } catch (Throwable ignored) {}
    }

    /** Flushes any buffered on-device stats immediately (called when keyboard session hides). */
    public static void flushPending() {
        synchronized (LOCK) {
            if (pendingPrefs != null) {
                flushLocked(pendingPrefs, System.currentTimeMillis());
            }
        }
    }

    /**
     * Opens credential-encrypted (CE) {@link SharedPreferences} only, never falling back to
     * device-protected (DE) storage while the device is locked in Direct Boot.
     */
    static SharedPreferences preferencesCredentialOnlyOrNull(Context context) {
        return GboardPatchesSettings.credentialOnlyPreferencesOrNull(
                context, GboardRamblerKeyboardPrefs.PREF_FILE);
    }

    private static void record(
            Context c, int dKeys, int dWords, int dAutocorrects, int dSuggestions, boolean flushNow) {
        SharedPreferences p = preferencesCredentialOnlyOrNull(c);
        if (p == null) return;
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            if (pendingPrefs != null && pendingPrefs != p) {
                flushLocked(pendingPrefs, now);
            }
            if (pendingPrefs == null) {
                pendingPrefs = p;
                lastFlushAtMs = now;
            }
            pendingKeystrokes += dKeys;
            pendingWords += dWords;
            pendingAutocorrects += dAutocorrects;
            pendingSuggestions += dSuggestions;
            if (flushNow || (now - lastFlushAtMs) >= FLUSH_INTERVAL_MS) {
                flushLocked(p, now);
            }
        }
    }

    private static void flushLocked(SharedPreferences p, long nowMs) {
        if (p == null || (pendingKeystrokes == 0 && pendingWords == 0
                && pendingAutocorrects == 0 && pendingSuggestions == 0)) {
            lastFlushAtMs = nowMs;
            return;
        }
        try {
            SharedPreferences.Editor ed = p.edit();
            boolean changed = false;
            if (pendingWords > 0) {
                ed.putInt(KEY_WORDS, addSat(p.getInt(KEY_WORDS, 0), pendingWords));
                changed = true;
            }
            if (pendingKeystrokes > 0) {
                ed.putInt(KEY_KEYSTROKES, addSat(p.getInt(KEY_KEYSTROKES, 0), pendingKeystrokes));
                changed = true;
            }
            if (pendingAutocorrects > 0) {
                ed.putInt(KEY_AUTOCORRECTS, addSat(p.getInt(KEY_AUTOCORRECTS, 0), pendingAutocorrects));
                changed = true;
            }
            if (pendingSuggestions > 0) {
                ed.putInt(KEY_SUGGESTIONS, addSat(p.getInt(KEY_SUGGESTIONS, 0), pendingSuggestions));
                changed = true;
            }
            if (changed) {
                ed.apply();
            }
        } catch (Throwable ignored) {
        }
        clearPendingLocked();
        lastFlushAtMs = nowMs;
    }

    private static void clearPendingLocked() {
        pendingKeystrokes = 0;
        pendingWords = 0;
        pendingAutocorrects = 0;
        pendingSuggestions = 0;
        pendingPrefs = null;
    }

    private static int addSat(int current, int delta) {
        long sum = (long) current + (long) delta;
        if (sum >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
        return (int) Math.max(0L, sum);
    }
}
