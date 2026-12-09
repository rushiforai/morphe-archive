package dev.jason.gboardpatches.extension.clipboardcontentlimit;

import android.content.Context;
import android.content.SharedPreferences;

public final class GboardClipboardContentLimitSettings {
    public static final String PREF_FILE = "gboard_clipboard_content_limit";
    public static final String PREF_KEY_MAX_CHARACTERS =
            "pref_clipboard_text_char_limit";
    public static final String PREF_KEY_UNLIMITED =
            "pref_clipboard_text_char_limit_unlimited";
    public static final int DEFAULT_MAX_CHARACTERS = 20_000;
    public static final int LARGE_PRESET_CHARACTERS = 100_000;
    public static final int UNLIMITED_EFFECTIVE_CHARACTERS = Integer.MAX_VALUE;
    public static final boolean DEFAULT_UNLIMITED = false;

    private GboardClipboardContentLimitSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void ensureDefault(SharedPreferences preferences) {
        if (preferences == null || preferences.contains(PREF_KEY_MAX_CHARACTERS)) {
            return;
        }
        preferences.edit()
                .putInt(PREF_KEY_MAX_CHARACTERS, DEFAULT_MAX_CHARACTERS)
                .apply();
    }

    public static int readMaxCharacters(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_MAX_CHARACTERS;
        }
        Object rawValue = preferences.getAll().get(PREF_KEY_MAX_CHARACTERS);
        int value = DEFAULT_MAX_CHARACTERS;
        if (rawValue instanceof Number number) {
            value = number.intValue();
        } else if (rawValue instanceof String stringValue) {
            try {
                value = Integer.parseInt(stringValue);
            } catch (NumberFormatException ignored) {
                value = DEFAULT_MAX_CHARACTERS;
            }
        }
        return value > 0 ? value : DEFAULT_MAX_CHARACTERS;
    }

    public static boolean writeMaxCharacters(Context context, int value) {
        if (context == null || value <= 0) {
            return false;
        }
        return preferences(context).edit()
                .putBoolean(PREF_KEY_UNLIMITED, false)
                .putInt(PREF_KEY_MAX_CHARACTERS, value)
                .commit();
    }

    public static boolean readUnlimited(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_UNLIMITED;
        }
        Object rawValue = preferences.getAll().get(PREF_KEY_UNLIMITED);
        if (rawValue instanceof Boolean flag) {
            return flag.booleanValue();
        }
        if (rawValue instanceof String str) {
            return Boolean.parseBoolean(str);
        }
        return DEFAULT_UNLIMITED;
    }

    public static boolean writeUnlimited(Context context, boolean unlimited) {
        if (context == null) {
            return false;
        }
        return preferences(context).edit()
                .putBoolean(PREF_KEY_UNLIMITED, unlimited)
                .commit();
    }

    public static int resolveEffectiveMaxCharacters(SharedPreferences preferences) {
        if (readUnlimited(preferences)) {
            return UNLIMITED_EFFECTIVE_CHARACTERS;
        }
        return readMaxCharacters(preferences);
    }
}
