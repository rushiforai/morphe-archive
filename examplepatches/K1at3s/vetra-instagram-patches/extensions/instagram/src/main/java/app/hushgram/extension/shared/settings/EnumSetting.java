/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

import android.content.SharedPreferences;

/** One constant of an enum, saved by its name. */
public final class EnumSetting<T extends Enum<T>> extends Setting<T> {
    public EnumSetting(String key, T defaultValue) {
        super(key, defaultValue);
    }

    @Override
    protected T read(SharedPreferences saved) {
        return Enum.valueOf(defaultValue.getDeclaringClass(), saved.getString(key, defaultValue.name()));
    }

    @Override
    protected void write(SharedPreferences.Editor editor, T value) {
        editor.putString(key, value.name());
    }
}
