package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The user-chosen name shown on the Nezumi's Settings entry in Zalo's settings screen and as the
 * title of the page it opens. Stored under {@link NezumiPrefs#SETTINGS_LABEL}; absent means {@link #DEFAULT}.
 */
public final class SettingsLabel {
    private SettingsLabel() { }

    public static final String DEFAULT = "Nezumi's Settings";

    /** Suggested names, the same in every Zalo language; the first one is the default. */
    static final List<String> PRESETS = Collections.unmodifiableList(
        Arrays.asList(DEFAULT, "Tiện ích mở rộng", "Cài đặt nâng cao"));

    /** Longest name, in characters (code points, so an emoji counts as one). */
    static final int MAX_LENGTH = 30;

    /** The name to show now; the default without a context or a usable stored value. */
    public static String current(Context context) {
        if (context == null) return DEFAULT;
        try {
            return orDefault(NezumiPrefs.of(context).getString(NezumiPrefs.SETTINGS_LABEL, null));
        } catch (ClassCastException wrongType) {
            return DEFAULT;
        }
    }

    /** Stores {@code name}; the default (or a blank name) removes the key instead. */
    static void save(Context context, String name) {
        String value = normalize(name);
        SharedPreferences.Editor editor = NezumiPrefs.of(context).edit();
        if (value == null || value.equals(DEFAULT)) editor.remove(NezumiPrefs.SETTINGS_LABEL);
        else editor.putString(NezumiPrefs.SETTINGS_LABEL, value);
        editor.apply();
    }

    /** {@code raw} as a name: one line, outer spaces trimmed, at most {@link #MAX_LENGTH} characters; null when blank. */
    static String normalize(String raw) {
        if (raw == null) return null;
        String line = raw.replaceAll("[\\r\\n]+", " ").trim();
        if (line.isEmpty()) return null;
        return truncate(line, MAX_LENGTH).trim();
    }

    static String orDefault(String raw) {
        String value = normalize(raw);
        return value == null ? DEFAULT : value;
    }

    /** Index of the preset {@code name} matches (outer spaces ignored, case-sensitive), or -1 for a custom name. */
    static int presetIndex(String name) {
        return name == null ? -1 : PRESETS.indexOf(name.trim());
    }

    /** Length in code points. */
    static int length(CharSequence text) {
        return Character.codePointCount(text, 0, text.length());
    }

    /** The first {@code max} code points of {@code text}, never splitting a surrogate pair. */
    static String truncate(String text, int max) {
        if (length(text) <= max) return text;
        return text.substring(0, text.offsetByCodePoints(0, max));
    }
}
