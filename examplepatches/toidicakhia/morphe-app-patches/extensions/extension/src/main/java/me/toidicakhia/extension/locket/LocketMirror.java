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
// Handles mirror for Locket.

package me.toidicakhia.extension.locket;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketMirror {

    private LocketMirror() {
    }

    public static void applyToConfig(Object configBuilder) {
        if (configBuilder == null || !LocketSettings.MIRROR_FRONT.isApplied()
                || LocketSettings.isPaused()) {
            return;
        }
        try {
            Class<?> optionsClass = Class.forName("g28");
            Field optionField = optionsClass.getDeclaredField("H");
            optionField.setAccessible(true);
            Object mirrorOption = optionField.get(null);
            int target = LocketSettings.MIRROR_FRONT.get() ? 2 : 0;
            Method setOption = findSetOption(configBuilder.getClass());
            // 🐉 mirror-da5b7e
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(target));
        } catch (Throwable error) {
            LocketLogger.e("LocketMirror", "Failed to apply mirror option", error);
        }
    }

    private static Method findSetOption(Class<?> builderClass) throws Exception {
        // 2.6.2 MutableOptionsBundle setter is x(s41, Object).
        for (String name : new String[]{"x"}) {
            try {
                return builderClass.getMethod(name, Class.forName("s41"), Object.class);
            } catch (NoSuchMethodException ignored) {
                // Try the next candidate name / superclass.
            }
            for (Class<?> type = builderClass; type != null; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(
                            name, Class.forName("s41"), Object.class);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored2) {

                }
            }
        }
        throw new NoSuchMethodException("mirror-mode setter x(s41, Object)");
    }
}
