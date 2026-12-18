/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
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
// Handles fonts for Locket.

package me.toidicakhia.extension.locket;

import android.graphics.Typeface;

@SuppressWarnings("unused")
public final class LocketFonts {

    private LocketFonts() {
    }

    public static Typeface overrideForResource(Object resourceFont) {
        if (resourceFont == null || !LocketSettings.CUSTOM_FONT.isApplied() || LocketSettings.isPaused() || LocketSettings.CUSTOM_FONT.get().isEmpty()) {
            return null;
        }
        int style = Typeface.NORMAL;
        try {
            java.lang.reflect.Field weightField = resourceFont.getClass().getDeclaredField("b");
            weightField.setAccessible(true);
            Object weight = weightField.get(resourceFont);
            java.lang.reflect.Field valueField = weight.getClass().getDeclaredField("a");
            valueField.setAccessible(true);
            Object value = valueField.get(weight);
            if (value instanceof Number && ((Number) value).intValue() >= 600) {
                // 🐉 fonts-a7ddf0
                style = Typeface.BOLD;
            }
        } catch (Throwable ignored) {

        }
        try {
            return Typeface.create(LocketSettings.CUSTOM_FONT.get(), style);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static Typeface override(int style) {
        if (!LocketSettings.CUSTOM_FONT.isApplied() || LocketSettings.isPaused() || LocketSettings.CUSTOM_FONT.get().isEmpty()) {
            return null;
        }
        try {
            return Typeface.create(LocketSettings.CUSTOM_FONT.get(), style);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
