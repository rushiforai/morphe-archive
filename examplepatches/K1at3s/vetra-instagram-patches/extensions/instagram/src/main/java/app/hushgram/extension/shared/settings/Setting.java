/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.hushgram.extension.shared.Utils;
import app.morphe.extension.crimera.constants.ExtensionStrings;

/**
 * One of the ported features' settings, kept in Vetra's own preferences file, where Vetra's settings
 * page writes the ones it has a row for under the same key.
 */
public abstract class Setting<T> {
    public static final String PREFERENCES_NAME = ExtensionStrings.PIKO_SETTINGS;

    private static volatile SharedPreferences preferences;

    public final String key;
    public final T defaultValue;

    protected Setting(String key, T defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
    }

    /** The saved value, or the default when nothing is saved or what's saved can't be read. */
    public final T get() {
        SharedPreferences saved = preferences();
        if (saved == null || !saved.contains(key)) return defaultValue;
        try {
            return read(saved);
        } catch (RuntimeException unreadable) {
            return defaultValue;
        }
    }

    /** HushGram greys out a setting whose parent is off. Vetra's rows do that on the page. */
    public final boolean isAvailable() {
        return true;
    }

    public final void save(T value) {
        SharedPreferences saved = preferences();
        if (saved == null) return;
        SharedPreferences.Editor editor = saved.edit();
        write(editor, value);
        editor.apply();
    }

    protected abstract T read(SharedPreferences saved);

    protected abstract void write(SharedPreferences.Editor editor, T value);

    private static SharedPreferences preferences() {
        SharedPreferences known = preferences;
        if (known != null) return known;
        Context context = Utils.getContext();
        if (context == null) return null;
        return preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
