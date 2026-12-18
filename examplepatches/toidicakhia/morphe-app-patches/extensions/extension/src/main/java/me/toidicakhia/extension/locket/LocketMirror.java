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

@SuppressWarnings("unused")
public final class LocketMirror {

    private LocketMirror() {
    }

    public static void applyToConfig(Object configBuilder) {
        if (configBuilder == null
                || !LocketSettings.MIRROR_FRONT.isApplied()
                || LocketSettings.isPaused()
                || LocketSettings.MIRROR_FRONT.isActive()) {
            return;
        }
        try {
            Class<?> optionsClass = Class.forName("m18");
            Field optionField = optionsClass.getDeclaredField("H");
            optionField.setAccessible(true);
            Object mirrorOption = optionField.get(null);
            Method setOption = findSetOption(configBuilder.getClass());
            // 🐉 mirror-da5b7e
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(0));
        } catch (Throwable ignored) {

        }
    }

    private static Method findSetOption(Class<?> builderClass) throws Exception {
        // 2.5.1+ renamed the MutableOptionsBundle setter from n to w.
        for (String name : new String[]{"w", "n"}) {
            try {
                return builderClass.getMethod(name, Class.forName("c41"), Object.class);
            } catch (NoSuchMethodException ignored) {
                // Try the next candidate name / superclass.
            }
            for (Class<?> type = builderClass; type != null; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(
                            name, Class.forName("c41"), Object.class);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored2) {

                }
            }
        }
        throw new NoSuchMethodException("mirror-mode setter w/n(c41, Object)");
    }
}
