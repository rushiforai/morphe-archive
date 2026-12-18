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
// Handles record video for Locket.

package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;

@SuppressWarnings("unused")
public final class LocketRecordVideo {

    private static final long VIDEO_DURATION_MS = 60_000L;

    private LocketRecordVideo() {
    }

    public static Object enableVideoGates(Object gatesMap) {
        if (!(gatesMap instanceof Map)) {
            return gatesMap;
        }
        if (!LocketSettings.RECORD_VIDEO.isApplied() || LocketSettings.isPaused() || !LocketSettings.RECORD_VIDEO.get()) {
            return gatesMap;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) gatesMap;
            Object enabled = null;
            for (Object value : map.values()) {
                if (value != null && value.getClass().isEnum()) {
                    Object[] constants = value.getClass().getEnumConstants();
                    if (constants != null && constants.length > 0) {
                        enabled = constants[0];
                    }
                    break;
                }
            }
            if (enabled == null) {
                return gatesMap;
            }
            for (Map.Entry<Object, Object> entry : map.entrySet()) {
                String name = String.valueOf(entry.getKey());
                if ("VIDEO".equals(name) || "LONGER_VIDEO".equals(name)) {
                    entry.setValue(enabled);
                }
            }
        } catch (Throwable ignored) {

        }
        return gatesMap;
    }

    public static Object extendDurations(Object goldAccess) {
        me.toidicakhia.extension.locket.debug.LocketLogger.i(
                "LocketRecordVideo", "extendDurations called, active="
                        + (!LocketSettings.isPaused() && LocketSettings.RECORD_VIDEO.get()));
        // 🐉 record-video-05b25f
        if (goldAccess == null) {
            return null;
        }
        if (!LocketSettings.RECORD_VIDEO.isApplied() || LocketSettings.isPaused() || !LocketSettings.RECORD_VIDEO.get()) {
            return goldAccess;
        }
        try {
            Class<?> type = goldAccess.getClass();
            List<Field> fields = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                if (!field.isSynthetic() && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            fields.sort(Comparator.comparing(Field::getName));
            // 2.5.1 GoldAccess has 10 fields (a..j); older builds had 9.
            // In both layouts the duration longs sort to indexes 4 and 5.
            if (fields.size() < 6
                    || !(fields.get(4).getType() == long.class
                    || fields.get(4).getType() == Long.class)
                    || !(fields.get(5).getType() == long.class
                    || fields.get(5).getType() == Long.class)) {
                me.toidicakhia.extension.locket.debug.LocketLogger.w(
                        "LocketRecordVideo", "Unexpected GoldAccess layout: " + fields.size()
                                + " fields");
                return goldAccess;
            }
            long durationMs = LocketSettings.effectiveRecordingDurationMs(VIDEO_DURATION_MS);
            long before4 = ((Number) fields.get(4).get(goldAccess)).longValue();
            long before5 = ((Number) fields.get(5).get(goldAccess)).longValue();
            if (before4 == durationMs && before5 == durationMs) {
                me.toidicakhia.extension.locket.debug.LocketLogger.i(
                        "LocketRecordVideo", "GoldAccess durations already " + durationMs + "ms");
                return goldAccess;
            }
            // Prefer in-place mutation: avoids constructor-copy shape
            // mismatches across versions and preserves object identity
            // for equals/hashCode consumers.
            try {
                fields.get(4).setLong(goldAccess, durationMs);
                fields.get(5).setLong(goldAccess, durationMs);
                me.toidicakhia.extension.locket.debug.LocketLogger.i(
                        "LocketRecordVideo", "GoldAccess durations extended in place "
                                + before4 + "/" + before5 + " -> " + durationMs + "ms");
                return goldAccess;
            } catch (Throwable setError) {
                me.toidicakhia.extension.locket.debug.LocketLogger.w(
                        "LocketRecordVideo", "In-place duration set failed, trying copy", setError);
            }
            Object[] values = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                values[i] = fields.get(i).get(goldAccess);
            }
            values[4] = Long.valueOf(durationMs);
            values[5] = Long.valueOf(durationMs);
            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            Constructor<?> constructor = type.getConstructor(paramTypes);
            constructor.setAccessible(true);
            Object copy = constructor.newInstance(values);
            me.toidicakhia.extension.locket.debug.LocketLogger.i(
                    "LocketRecordVideo", "GoldAccess copy created with durations " + durationMs + "ms");
            return copy;
        } catch (Throwable error) {
            me.toidicakhia.extension.locket.debug.LocketLogger.w(
                    "LocketRecordVideo", "extendDurations failed", error);
            return goldAccess;
        }
    }
}
