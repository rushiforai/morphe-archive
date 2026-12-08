package dev.jason.gboardpatches.extension.suggestionslots;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Called by the suggestion strip's constructor with the slot count its layout asks for. The
 * phone strip asks for 3; other strips (tablet, Morse, accessory) keep their own count. The
 * strip is built once per keyboard view, so a new count shows after the keyboard reloads.
 */
public final class GboardSuggestionSlotsRuntime {
    private static final String TAG = "GboardSuggestionSlots";
    public static final String PREF_COUNT = "pref_suggestion_slots_count";
    public static final int STOCK = 3;
    public static final int MAX = 5;
    public static final int DEFAULT = STOCK;

    private GboardSuggestionSlotsRuntime() { }

    public static int count(Context context, int stock) {
        try {
            if (stock != STOCK) return stock;
            return read(GboardPatchesSettings.preferencesOrNull(context));
        } catch (Throwable error) {
            Log.w(TAG, "Suggestion slot count unavailable", error);
            return stock;
        }
    }

    /**
     * 3 or 5 only: with an even count Gboard throws unless the middle word's width share is at
     * most half, and that share comes from the theme.
     */
    public static int read(SharedPreferences preferences) {
        int value = preferences == null ? STOCK : preferences.getInt(PREF_COUNT, DEFAULT);
        return value >= MAX ? MAX : STOCK;
    }
}
