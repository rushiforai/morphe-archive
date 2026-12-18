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
 * Boolean preference with a fixed default. Non-final so app-specific
 * flavours (e.g. a setting bound to a patch-applied feature) can extend it.
 */
public class BoolSetting extends SettingValue<Boolean> {

    public BoolSetting(String key, boolean defaultValue) {
        super(key, defaultValue);
    }

    public BoolSetting(String key, boolean defaultValue, PrefsProvider provider) {
        super(key, defaultValue, provider);
    }

    @Override
    protected Boolean read(SharedPreferences preferences) {
        return preferences.getBoolean(key(), defaultValue());
    }

    @Override
    protected void write(SharedPreferences preferences, Boolean value) {
        preferences.edit().putBoolean(key(), value).apply();
    }
}
