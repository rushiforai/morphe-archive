/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * The user-chosen name shown on the Zaxor Settings entry in Zalo's settings screen and as the
 * title of the page it opens. Stored under {@link ZaxorPrefs#SETTINGS_LABEL}; absent means the
 * language-matched default ({@link #DEFAULT} in Vietnamese, {@link #DEFAULT_EN} in English).
 */
public final class SettingsLabel {
    private SettingsLabel() { }

    public static final String DEFAULT = "Cài đặt Zalo Aurora";

    static final String DEFAULT_EN = "Zalo Aurora Settings";

    /** Suggested Vietnamese names; the first one is the default. */
    static final List<String> PRESETS = Collections.unmodifiableList(
        Arrays.asList(DEFAULT, "Tiện ích mở rộng", "Cài đặt nâng cao"));

    /** Suggested English names; the first one is the default when Zalo is in English. */
    static final List<String> PRESETS_EN = Collections.unmodifiableList(
        Arrays.asList(DEFAULT_EN, "Extensions", "Advanced settings"));

    /** Longest name, in characters (code points, so an emoji counts as one). */
    static final int MAX_LENGTH = 30;

    static List<String> presets(boolean vietnamese) {
        return vietnamese ? PRESETS : PRESETS_EN;
    }

    static String defaultLabel(boolean vietnamese) {
        return vietnamese ? DEFAULT : DEFAULT_EN;
    }

    /** The name to show now; the language-matched default without a usable stored value. */
    public static String current(Context context) {
        if (context == null) return DEFAULT;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        try {
            String stored = normalize(ZaxorPrefs.of(context).getString(ZaxorPrefs.SETTINGS_LABEL, null));
            return stored != null ? stored : defaultLabel(vietnamese);
        } catch (ClassCastException wrongType) {
            return defaultLabel(vietnamese);
        }
    }

    /** Stores {@code name}; either default (or a blank name) removes the key instead. */
    static void save(Context context, String name) {
        String value = normalize(name);
        SharedPreferences.Editor editor = ZaxorPrefs.of(context).edit();
        if (value == null || value.equals(DEFAULT) || value.equals(DEFAULT_EN)) {
            editor.remove(ZaxorPrefs.SETTINGS_LABEL);
        } else {
            editor.putString(ZaxorPrefs.SETTINGS_LABEL, value);
        }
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
        return presetIndex(name, true);
    }

    static int presetIndex(String name, boolean vietnamese) {
        return name == null ? -1 : presets(vietnamese).indexOf(name.trim());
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
