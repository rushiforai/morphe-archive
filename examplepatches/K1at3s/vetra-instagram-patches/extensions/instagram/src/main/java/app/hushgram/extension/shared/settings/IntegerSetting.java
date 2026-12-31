/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

import android.content.SharedPreferences;

/** A whole number, saved as text the way Vetra's text and list rows save it. */
public final class IntegerSetting extends Setting<Integer> {
    private int minimum = Integer.MIN_VALUE;
    private int maximum = Integer.MAX_VALUE;

    public IntegerSetting(String key, int defaultValue) {
        super(key, defaultValue);
    }

    public IntegerSetting withRange(int minimum, int maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
        return this;
    }

    @Override
    protected Integer read(SharedPreferences saved) {
        int value = Integer.parseInt(saved.getString(key, String.valueOf(defaultValue)).trim());
        return Math.max(minimum, Math.min(maximum, value));
    }

    @Override
    protected void write(SharedPreferences.Editor editor, Integer value) {
        editor.putString(key, String.valueOf(value));
    }
}
