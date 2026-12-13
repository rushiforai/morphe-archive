package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Native hooks for the Record video patch in Locket 2.2.3.
 *
 * <p>The feature-gate map and the GoldAccess value are R8-flattened data
 * carriers. Both helpers stay reflective (and fail open to the stock object)
 * so a future rename only loses the override, not the app.
 */
@SuppressWarnings("unused")
public final class LocketRecordVideo {

    /**
     * Recording limit used when Extra is paused (60 seconds). While the
     * Record video switch is on, the actual limit is the maximum recording
     * time chosen in Locket Extra (see LocketSettings).
     */
    private static final long VIDEO_DURATION_MS = 60_000L;

    private LocketRecordVideo() {
    }

    /**
     * Marks the `video` and `longer_video` feature gates as enabled (the
     * gate enum's first constant) while the Extra switch is on. The map is
     * mutated in place and returned.
     */
    public static Object enableVideoGates(Object gatesMap) {
        if (!(gatesMap instanceof Map)) {
            return gatesMap;
        }
        if (!LocketSettings.isRecordVideoPatchApplied() || !LocketSettings.isRecordVideoActive()) {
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
            // Keep the stock gate map.
        }
        return gatesMap;
    }

    /**
     * Raises both video duration limits in the GoldAccess value to the
     * maximum recording time chosen in Locket Extra (60 seconds by
     * default) while the Extra switch is on. Returns a modified copy, or
     * the original instance when nothing changes.
     */
    public static Object extendDurations(Object goldAccess) {
        me.toidicakhia.extension.locket.debug.LocketLogger.i(
                "LocketRecordVideo", "extendDurations called, active="
                        + LocketSettings.isRecordVideoActive());
        if (goldAccess == null) {
            return null;
        }
        if (!LocketSettings.isRecordVideoPatchApplied() || !LocketSettings.isRecordVideoActive()) {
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
            if (fields.size() != 9) {
                me.toidicakhia.extension.locket.debug.LocketLogger.w(
                        "LocketRecordVideo", "Unexpected GoldAccess field count: " + fields.size());
                return goldAccess;
            }
            Object[] values = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                values[i] = fields.get(i).get(goldAccess);
            }
            // Fields e (standardVideoMillis) and f (goldVideoMillis).
            long durationMs = LocketSettings.effectiveRecordingDurationMs(VIDEO_DURATION_MS);
            boolean changed = false;
            for (int index : new int[]{4, 5}) {
                if (values[index] instanceof Number
                        && ((Number) values[index]).longValue() != durationMs) {
                    values[index] = Long.valueOf(durationMs);
                    changed = true;
                }
            }
            if (!changed) {
                return goldAccess;
            }
            me.toidicakhia.extension.locket.debug.LocketLogger.i(
                    "LocketRecordVideo", "Video duration limits set to " + durationMs + "ms");
            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            Constructor<?> constructor = type.getConstructor(paramTypes);
            constructor.setAccessible(true);
            Object copy = constructor.newInstance(values);
            me.toidicakhia.extension.locket.debug.LocketLogger.i(
                    "LocketRecordVideo", "GoldAccess copy created");
            return copy;
        } catch (Throwable ignored) {
            return goldAccess;
        }
    }
}
