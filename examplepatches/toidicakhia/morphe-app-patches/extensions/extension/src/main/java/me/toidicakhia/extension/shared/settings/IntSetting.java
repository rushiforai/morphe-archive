/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shared.settings;

import android.content.SharedPreferences;

/**
 * Integer preference, optionally clamped into {@code [min, max]} on every
 * read and write. The two-argument constructor creates an unbounded setting.
 */
public class IntSetting extends SettingValue<Integer> {

    private final int min;
    private final int max;
    private final boolean clamped;

    public IntSetting(String key, int defaultValue) {
        this(key, defaultValue, (PrefsProvider) null);
    }

    public IntSetting(String key, int defaultValue, PrefsProvider provider) {
        super(key, defaultValue, provider);
        this.min = 0;
        this.max = 0;
        this.clamped = false;
    }

    public IntSetting(String key, int defaultValue, int min, int max) {
        this(key, defaultValue, min, max, null);
    }

    public IntSetting(String key, int defaultValue, int min, int max, PrefsProvider provider) {
        super(key, defaultValue, provider);
        this.min = min;
        this.max = max;
        this.clamped = true;
    }

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    /**
     * Clamps {@code value} into range; identity for unbounded settings.
     */
    public int clamp(int value) {
        return clamped ? Math.max(min, Math.min(max, value)) : value;
    }

    @Override
    protected Integer validate(Integer value) {
        return value == null ? defaultValue() : clamp(value);
    }

    @Override
    protected Integer read(SharedPreferences preferences) {
        return preferences.getInt(key(), defaultValue());
    }

    @Override
    protected void write(SharedPreferences preferences, Integer value) {
        preferences.edit().putInt(key(), value).apply();
    }
}
