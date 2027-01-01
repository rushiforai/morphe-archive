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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;

@SuppressWarnings("unused")
public final class LocketCameraSettings {

    private LocketCameraSettings() {}

    public static Object adjust(Object settings) {
        if (settings == null) {
            return null;
        }
        try {
            Class<?> type = settings.getClass();
            List<ReflectField> fields = new ArrayList<>();
            for (ReflectField field : Reflect.declaredFields(type)) {
                if (!field.isSynthetic() && !field.isStatic()) {
                    fields.add(field);
                }
            }
            fields.sort(Comparator.comparing(ReflectField::getName));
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

            // photoResolution is null unless the camera config sets one, and stock then uses the full sensor.
            if (!paused && LocketSettings.PHOTO_RESOLUTION.isApplied() && values[6] == null) {
                Object capped = findResolution(fields.get(6).getType(), 1920, 1440);
                if (capped != null) {
                    values[6] = capped;
                    changed = true;
                    // 🐉 camera-settings-3d82ca
                }
            }

            if (!paused
                    && LocketSettings.RECORD_VIDEO.isApplied()
                    && LocketSettings.RECORD_VIDEO.get()) {
                if (values[5] instanceof Integer) {
                    int bitrate = LocketSettings.VIDEO_BITRATE.get() * 1000;
                    if (((Integer) values[5]).intValue() != bitrate) {
                        values[5] = Integer.valueOf(bitrate);
                        changed = true;
                    }
                }
                // Stock defaults to HD_16_9 (1280x720) for both video recording and video-mode
                // preview, which looks soft compared to photo mode's 1600x1200 preview.
                if (values[0] != null && resolutionWidth(values[0]) < 1920) {
                    Object fhd = findResolution(fields.get(0).getType(), 1920, 1080);
                    if (fhd != null && fhd != values[0]) {
                        values[0] = fhd;
                        changed = true;
                    }
                }
                if (values[2] instanceof Integer && values[3] instanceof Integer) {
                    int previewW = ((Integer) values[2]).intValue();
                    int previewH = ((Integer) values[3]).intValue();
                    if (previewW < 1920 || previewH < 1080) {
                        values[2] = Integer.valueOf(Math.max(previewW, 1920));
                        values[3] = Integer.valueOf(Math.max(previewH, 1080));
                        changed = true;
                    }
                }
                if (values[4] instanceof Integer && LocketSettings.VIDEO_NO_CROP.isApplied()) {
                    int targetSize = LocketSettings.VIDEO_SIZE.get();
                    if (targetSize > 0 && ((Integer) values[4]).intValue() != targetSize) {
                        values[4] = Integer.valueOf(targetSize);
                        changed = true;
                    }
                }
            }

            if (!changed) {
                return settings;
            }
            me.toidicakhia.extension.locket.debug.LocketLogger.d("LocketCameraSettings",
                    "Adjusted resolved camera settings");

            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            ReflectConstructor constructor = Reflect.constructor(type, paramTypes);
            return constructor.newInstance(values);
        } catch (Throwable ignored) {
            return settings;
        }
    }

    private static Object enumConstant(Object current, int ordinal) {
        try {
            Object[] constants = Reflect.enumConstants(current.getClass());
            if (constants == null || ordinal < 0 || ordinal >= constants.length) {
                return null;
            }
            return constants[ordinal];
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int resolutionWidth(Object resolution) {
        try {
            ReflectField a = Reflect.declaredField(resolution.getClass(), "a");
            return a.getInt(resolution);
        } catch (Throwable ignored) {
            return Integer.MAX_VALUE;
        }
    }

    private static Object findResolution(Class<?> type, int width, int height) {
        try {
            Object[] constants = Reflect.enumConstants(type);
            if (constants == null) {
                return null;
            }
            ReflectField a = Reflect.declaredField(type, "a");
            ReflectField b = Reflect.declaredField(type, "b");
            for (Object candidate : constants) {
                // l62 stores the sides as char and short; getInt widens both.
                if (a.getInt(candidate) == width && b.getInt(candidate) == height) {
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
