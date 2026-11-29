package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;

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

    private GboardSwiftKeyTypingStats() {}

    public static void onKeystroke(Context c) { increment(c, KEY_KEYSTROKES); }
    public static void onWordTyped(Context c) { increment(c, KEY_WORDS); }
    public static void onAutocorrection(Context c) { increment(c, KEY_AUTOCORRECTS); }
    public static void onSuggestionAccepted(Context c) { increment(c, KEY_SUGGESTIONS); }

    public static Snapshot read(Context c) {
        SharedPreferences p = GboardRamblerKeyboardPrefs.preferencesOrNull(c);
        if (p == null) return new Snapshot(0, 0, 0, 0);
        try {
            return new Snapshot(p.getInt(KEY_WORDS, 0), p.getInt(KEY_KEYSTROKES, 0),
                    p.getInt(KEY_AUTOCORRECTS, 0), p.getInt(KEY_SUGGESTIONS, 0));
        } catch (Throwable t) {
            return new Snapshot(0, 0, 0, 0);
        }
    }

    public static void reset(Context c) {
        SharedPreferences p = GboardRamblerKeyboardPrefs.preferencesOrNull(c);
        if (p == null) return;
        try {
            p.edit().remove(KEY_WORDS).remove(KEY_KEYSTROKES)
                    .remove(KEY_AUTOCORRECTS).remove(KEY_SUGGESTIONS).apply();
        } catch (Throwable ignored) {}
    }

    private static void increment(Context c, String key) {
        SharedPreferences p = GboardRamblerKeyboardPrefs.preferencesOrNull(c);
        if (p == null) return;
        try {
            int current = p.getInt(key, 0);
            if (current >= Integer.MAX_VALUE - 1) current = 0;
            p.edit().putInt(key, current + 1).apply();
        } catch (Throwable ignored) {}
    }
}
