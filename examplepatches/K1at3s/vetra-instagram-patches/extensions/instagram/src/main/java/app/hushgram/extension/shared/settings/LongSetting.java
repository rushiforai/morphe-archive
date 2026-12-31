/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

import android.content.SharedPreferences;

/** A long, saved as text. */
public final class LongSetting extends Setting<Long> {
    public LongSetting(String key, long defaultValue) {
        super(key, defaultValue);
    }

    @Override
    protected Long read(SharedPreferences saved) {
        return Long.parseLong(saved.getString(key, String.valueOf(defaultValue)).trim());
    }

    @Override
    protected void write(SharedPreferences.Editor editor, Long value) {
        editor.putString(key, String.valueOf(value));
    }
}
