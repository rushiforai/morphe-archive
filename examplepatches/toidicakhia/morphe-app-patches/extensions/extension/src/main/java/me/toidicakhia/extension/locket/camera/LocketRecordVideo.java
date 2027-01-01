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

import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;

@SuppressWarnings("unused")
public final class LocketRecordVideo {

    private static final long VIDEO_DURATION_MS = 60_000L;

    private LocketRecordVideo() {}

    public static boolean shouldHideModePill() {
        return LocketSettings.HIDE_CAMERA_MODE_PILL.isActive();
    }

    public static void onModePillHidden(boolean selectedVideo, boolean enabled, Function1<Boolean, ?> callback) {
        LocketHoldShutter.bindSelector(selectedVideo, enabled, callback);
        if (selectedVideo && enabled && callback != null && !LocketHoldShutter.isHoldingForVideo()) {
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!LocketHoldShutter.isHoldingForVideo()) {
                    callback.invoke(Boolean.FALSE);
                }
            });
        }
    }

    public static Object enableVideoGates(Object gatesMap) {
        if (!(gatesMap instanceof Map)) {
            return gatesMap;
        }
        if (!LocketSettings.RECORD_VIDEO.isApplied()
                || LocketSettings.isPaused()
                || !LocketSettings.RECORD_VIDEO.get()) {
            return gatesMap;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) gatesMap;
            Object enabled = null;
            for (Object value : map.values()) {
                if (value != null && value.getClass().isEnum()) {
                    Object[] constants = Reflect.enumConstants(value.getClass());
                    if (constants != null && constants.length > 0) {
                        enabled = constants[0];
                    }
                    break;
                }
            }
            if (enabled == null) {
                return gatesMap;
            }
            boolean needsCopy = false;
            for (Map.Entry<Object, Object> entry : map.entrySet()) {
                String name = String.valueOf(entry.getKey());
                if ("VIDEO".equals(name) || "LONGER_VIDEO".equals(name)) {
                    if (entry.getValue() != enabled) {
                        try {
                            entry.setValue(enabled);
                        } catch (UnsupportedOperationException unsupported) {
                            needsCopy = true;
                            break;
                        }
                    }
                }
            }
            if (needsCopy) {
                Map<Object, Object> copy = new LinkedHashMap<>(map);
                for (Map.Entry<Object, Object> entry : copy.entrySet()) {
                    String name = String.valueOf(entry.getKey());
                    if ("VIDEO".equals(name) || "LONGER_VIDEO".equals(name)) {
                        entry.setValue(enabled);
                    }
                }
                return copy;
            }
        } catch (Throwable ignored) {

        }
        return gatesMap;
    }

    public static Object extendDurations(Object goldAccess) {
        me.toidicakhia.extension.locket.debug.LocketLogger.d("LocketRecordVideo",
                "extendDurations called, active=" + (!LocketSettings.isPaused() && LocketSettings.RECORD_VIDEO.get()));
        // 🐉 record-video-05b25f
        if (goldAccess == null) {
            return null;
        }
        if (!LocketSettings.RECORD_VIDEO.isApplied()
                || LocketSettings.isPaused()
                || !LocketSettings.RECORD_VIDEO.get()) {
            return goldAccess;
        }
        try {
            Class<?> type = goldAccess.getClass();
            List<ReflectField> fields = new ArrayList<>();
            for (ReflectField field : Reflect.declaredFields(type)) {
                if (!field.isSynthetic() && !field.isStatic()) {
                    fields.add(field);
                }
            }
            fields.sort(Comparator.comparing(ReflectField::getName));
            // 2.5.1 GoldAccess has 10 fields (a..j); older builds had 9.
            // In both layouts the duration longs sort to indexes 4 and 5.
            if (fields.size() < 6
                    || !(fields.get(4).getType() == long.class || fields.get(4).getType() == Long.class)
                    || !(fields.get(5).getType() == long.class || fields.get(5).getType() == Long.class)) {
                me.toidicakhia.extension.locket.debug.LocketLogger.w("LocketRecordVideo",
                        "Unexpected GoldAccess layout: " + fields.size() + " fields");
                return goldAccess;
            }
            long durationMs = LocketSettings.effectiveRecordingDurationMs(VIDEO_DURATION_MS);
            Object raw4 = fields.get(4).get(goldAccess);
            Object raw5 = fields.get(5).get(goldAccess);
            long before4 = raw4 instanceof Number ? ((Number) raw4).longValue() : -1L;
            long before5 = raw5 instanceof Number ? ((Number) raw5).longValue() : -1L;
            if (before4 == durationMs && before5 == durationMs) {
                me.toidicakhia.extension.locket.debug.LocketLogger.d("LocketRecordVideo",
                        "GoldAccess durations already " + durationMs + "ms");
                return goldAccess;
            }
            // Prefer in-place mutation: avoids constructor-copy shape
            // mismatches across versions and preserves object identity
            // for equals/hashCode consumers.
            try {
                setLongField(fields.get(4), goldAccess, durationMs);
                setLongField(fields.get(5), goldAccess, durationMs);
                me.toidicakhia.extension.locket.debug.LocketLogger.i(
                        "LocketRecordVideo",
                        "GoldAccess durations extended in place " + before4 + "/" + before5 + " -> " + durationMs
                                + "ms");
                return goldAccess;
            } catch (Throwable setError) {
                me.toidicakhia.extension.locket.debug.LocketLogger.w("LocketRecordVideo",
                        "In-place duration set failed, trying copy", setError);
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
            ReflectConstructor constructor = Reflect.constructor(type, paramTypes);
            Object copy = constructor.newInstance(values);
            me.toidicakhia.extension.locket.debug.LocketLogger.i("LocketRecordVideo",
                    "GoldAccess copy created with durations " + durationMs + "ms");
            return copy;
        } catch (Throwable error) {
            me.toidicakhia.extension.locket.debug.LocketLogger.w("LocketRecordVideo", "extendDurations failed", error);
            return goldAccess;
        }
    }

    private static void setLongField(ReflectField field, Object target, long value) throws IllegalAccessException {
        if (field.getType() == long.class) {
            field.setLong(target, value);
        } else {
            field.set(target, Long.valueOf(value));
        }
    }
}
