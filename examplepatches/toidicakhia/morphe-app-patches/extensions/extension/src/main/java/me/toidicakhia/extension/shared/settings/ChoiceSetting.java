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

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Preference restricted to a fixed set of choices (stored as int or string
 * depending on {@code T}). Any stored or written value outside the choices
 * falls back to the default, on both read and write.
 */
public class ChoiceSetting<T> extends SettingValue<T> {

    private final Set<T> choices;

    public ChoiceSetting(String key, T defaultValue, Collection<T> choices) {
        this(key, defaultValue, null, choices);
    }

    public ChoiceSetting(String key, T defaultValue, PrefsProvider provider, Collection<T> choices) {
        super(key, defaultValue, provider);
        this.choices = Collections.unmodifiableSet(new LinkedHashSet<>(choices));
    }

    @SafeVarargs
    public ChoiceSetting(String key, T defaultValue, T... choices) {
        this(key, defaultValue, null, Arrays.asList(choices));
    }

    @SafeVarargs
    public ChoiceSetting(String key, T defaultValue, PrefsProvider provider, T... choices) {
        this(key, defaultValue, provider, Arrays.asList(choices));
    }

    public Set<T> choices() {
        return choices;
    }

    @Override
    protected T validate(T value) {
        return value != null && choices.contains(value) ? value : defaultValue();
    }

    @Override
    @SuppressWarnings("unchecked")
    protected T read(SharedPreferences preferences) {
        Object stored = defaultValue() instanceof Integer
                ? preferences.getInt(key(), (Integer) defaultValue())
                : preferences.getString(key(), (String) defaultValue());
        return (T) stored;
    }

    @Override
    protected void write(SharedPreferences preferences, T value) {
        if (value instanceof Integer) {
            preferences.edit().putInt(key(), (Integer) value).apply();
        } else {
            preferences.edit().putString(key(), (String) value).apply();
        }
    }
}
