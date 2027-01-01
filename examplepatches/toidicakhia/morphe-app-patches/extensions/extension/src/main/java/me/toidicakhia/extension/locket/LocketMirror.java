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

import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

@SuppressWarnings("unused")
public final class LocketMirror {

    private LocketMirror() {}

    public static void applyToConfig(Object configBuilder) {
        if (configBuilder == null || !LocketSettings.MIRROR_FRONT.isApplied() || LocketSettings.isPaused()) {
            return;
        }
        try {
            Class<?> optionsClass = Reflect.loadClass("g28");
            ReflectField optionField = Reflect.declaredField(optionsClass, "H");
            Object mirrorOption = optionField.get(null);
            int target = LocketSettings.MIRROR_FRONT.get() ? 2 : 0;
            ReflectMethod setOption = findSetOption(configBuilder.getClass());
            // 🐉 mirror-da5b7e
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(target));
        } catch (Throwable error) {
            LocketLogger.e("LocketMirror", "Failed to apply mirror option", error);
        }
    }

    private static ReflectMethod findSetOption(Class<?> builderClass) throws Exception {
        // 2.6.2 MutableOptionsBundle setter is x(s41, Object).
        for (String name : new String[] {"x"}) {
            try {
                return Reflect.method(builderClass, name, Reflect.loadClass("s41"), Object.class);
            } catch (Throwable ignored) {
                // Try the next candidate name / superclass.
            }
            for (Class<?> type = builderClass; type != null; type = type.getSuperclass()) {
                try {
                    ReflectMethod method = Reflect.declaredMethod(type, name, Reflect.loadClass("s41"), Object.class);
                    return method;
                } catch (Throwable ignored2) {

                }
            }
        }
        throw new NoSuchMethodException("mirror-mode setter x(s41, Object)");
    }
}
