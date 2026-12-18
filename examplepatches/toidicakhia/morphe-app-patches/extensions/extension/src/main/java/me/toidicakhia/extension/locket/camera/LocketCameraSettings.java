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
// Handles camera settings for Locket.

package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketCameraSettings {

    private LocketCameraSettings() {
    }

    public static Object adjust(Object settings) {
        if (settings == null) {
            return null;
        }
        try {
            Class<?> type = settings.getClass();
            List<Field> fields = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                if (!field.isSynthetic() && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            fields.sort(Comparator.comparing(Field::getName));
            if (fields.size() != 13) {
                return settings;
            }

            Object[] values = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                values[i] = fields.get(i).get(settings);
            }

            boolean changed = false;
            boolean paused = LocketSettings.isPaused();

            if (!paused && LocketSettings.SILENT_SHUTTER.isApplied() && values[10] != null) {
                Object off = enumConstant(values[10], 2);
                if (off != null && off != values[10]) {
                    values[10] = off;
                    changed = true;
                }
            }

            if (!paused
                    && LocketSettings.FAST_CAMERA.isApplied()
                    && LocketSettings.FAST_CAMERA.get()
                    && Boolean.TRUE.equals(values[8])) {
                values[8] = Boolean.FALSE;
                changed = true;
            }

            if (!paused
                    && LocketSettings.PHOTO_QUALITY.isApplied()
                    && LocketPreferences.get() != null
                    && LocketPreferences.get().contains(LocketSettings.PHOTO_QUALITY.key())
                    && values[7] != null) {
                Object speed = enumConstant(values[7], 0);
                if (speed != null && speed != values[7]) {
                    values[7] = speed;
                    changed = true;
                }
            }

            if (!paused && LocketSettings.PHOTO_RESOLUTION.isApplied() && values[6] != null) {
                Object capped = capResolution(values[6]);
                if (capped != null && capped != values[6]) {
                    values[6] = capped;
                    changed = true;
                    // 🐉 camera-settings-3d82ca
                }
            }

            if (!paused
                    && LocketSettings.RECORD_VIDEO.isApplied()
                    && LocketSettings.RECORD_VIDEO.get()
                    && values[5] instanceof Integer) {
                int bitrate = LocketSettings.VIDEO_BITRATE.get() * 1000;
                if (((Integer) values[5]).intValue() != bitrate) {
                    values[5] = Integer.valueOf(bitrate);
                    changed = true;
                }
            }

            if (!changed) {
                return settings;
            }
            me.toidicakhia.extension.locket.debug.LocketLogger.i(
                    "LocketCameraSettings", "Adjusted resolved camera settings");

            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            Constructor<?> constructor = type.getConstructor(paramTypes);
            constructor.setAccessible(true);
            return constructor.newInstance(values);
        } catch (Throwable ignored) {
            return settings;
        }
    }

    private static Object enumConstant(Object current, int ordinal) {
        try {
            Object[] constants = current.getClass().getEnumConstants();
            if (constants == null || ordinal < 0 || ordinal >= constants.length) {
                return null;
            }
            return constants[ordinal];
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object capResolution(Object resolution) {
        try {
            Class<?> type = resolution.getClass();
            int width = dimension(type, resolution, "a");
            int height = dimension(type, resolution, "b");
            if (width <= 0 || height <= 0 || Math.max(width, height) <= 1920) {
                return resolution;
            }
            Object[] constants = type.getEnumConstants();
            if (constants == null) {
                return resolution;
            }
            for (Object candidate : constants) {
                if (dimension(type, candidate, "a") == 1920
                        && dimension(type, candidate, "b") == 1440) {
                    return candidate;
                }
            }
            return resolution;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dimension(Class<?> type, Object instance, String fieldName) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        return ((Number) field.get(instance)).intValue();
    }
}
