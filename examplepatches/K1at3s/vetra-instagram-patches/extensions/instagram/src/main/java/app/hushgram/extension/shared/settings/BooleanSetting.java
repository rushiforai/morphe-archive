/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

import android.content.SharedPreferences;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String key, boolean defaultValue) {
        super(key, defaultValue);
    }

    @Override
    protected Boolean read(SharedPreferences saved) {
        return saved.getBoolean(key, defaultValue);
    }

    @Override
    protected void write(SharedPreferences.Editor editor, Boolean value) {
        editor.putBoolean(key, value);
    }
}
