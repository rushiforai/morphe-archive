package dev.jason.gboardpatches.extension.clipboardcontentlimit;

import android.content.Context;
import android.content.SharedPreferences;

public final class GboardClipboardContentLimitSettings {
    public static final String PREF_FILE = "gboard_clipboard_content_limit";
    public static final String PREF_KEY_MAX_CHARACTERS = "pref_clipboard_text_char_limit";
    public static final String PREF_KEY_UNLIMITED = "pref_clipboard_text_char_limit_unlimited";
    public static final int DEFAULT_MAX_CHARACTERS = 20_000;
    public static final int LARGE_PRESET_CHARACTERS = 100_000;
    public static final int UNLIMITED_EFFECTIVE_CHARACTERS = Integer.MAX_VALUE;
    public static final boolean DEFAULT_UNLIMITED = false;

    private GboardClipboardContentLimitSettings() {}

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void ensureDefault(SharedPreferences preferences) {
        if (preferences != null && !preferences.contains(PREF_KEY_MAX_CHARACTERS)) {
            preferences.edit().putInt(PREF_KEY_MAX_CHARACTERS, DEFAULT_MAX_CHARACTERS).apply();
        }
    }

    public static int readMaxCharacters(SharedPreferences preferences) {
        if (preferences == null) return DEFAULT_MAX_CHARACTERS;
        int value = DEFAULT_MAX_CHARACTERS;
        try {
            value = preferences.getInt(PREF_KEY_MAX_CHARACTERS, DEFAULT_MAX_CHARACTERS);
        } catch (ClassCastException wrongType) {
            try {
                String raw = preferences.getString(PREF_KEY_MAX_CHARACTERS, null);
                if (raw != null) value = Integer.parseInt(raw);
            } catch (RuntimeException ignored) {
                Object raw = preferences.getAll().get(PREF_KEY_MAX_CHARACTERS);
                if (raw instanceof Number n) value = n.intValue();
            }
        }
        return value > 0 ? value : DEFAULT_MAX_CHARACTERS;
    }

    public static boolean writeMaxCharacters(Context context, int value) {
        return context != null && value > 0 && preferences(context).edit()
                .putBoolean(PREF_KEY_UNLIMITED, false).putInt(PREF_KEY_MAX_CHARACTERS, value).commit();
    }

    public static boolean readUnlimited(SharedPreferences preferences) {
        if (preferences == null) return DEFAULT_UNLIMITED;
        try {
            return preferences.getBoolean(PREF_KEY_UNLIMITED, DEFAULT_UNLIMITED);
        } catch (ClassCastException wrongType) {
            try {
                String raw = preferences.getString(PREF_KEY_UNLIMITED, null);
                return raw != null ? Boolean.parseBoolean(raw) : DEFAULT_UNLIMITED;
            } catch (RuntimeException ignored) {
                return DEFAULT_UNLIMITED;
            }
        }
    }

    public static boolean writeUnlimited(Context context, boolean unlimited) {
        return context != null && preferences(context).edit().putBoolean(PREF_KEY_UNLIMITED, unlimited).commit();
    }

    public static int resolveEffectiveMaxCharacters(SharedPreferences preferences) {
        return readUnlimited(preferences) ? UNLIMITED_EFFECTIVE_CHARACTERS : readMaxCharacters(preferences);
    }
}
