package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Adjusts Locket's resolved device camera settings ({@code DeviceCameraSettings}
 * in 2.2.0) before the camera pipeline consumes them.
 *
 * <p>The settings object is an R8-flattened data class with thirteen fields
 * (a..m). This helper reads them reflectively, applies the Extra switches
 * that map onto individual fields, and constructs a replacement instance.
 * When nothing changes, the original instance is returned untouched.
 *
 * <p>Field map (2.2.0): a=videoResolution, b=videoAspect, c=previewWidth,
 * d=previewHeight, e=videoOutputSize, f=recordingBitrate, g=photoResolution,
 * h=photoPriority (SPEED/BALANCED/QUALITY), i=preferStill, j=videoExposure,
 * k=shutterSound (REGIONAL/ON/OFF), l=standaloneUltrawide, m=overrideLabel.
 */
@SuppressWarnings("unused")
public final class LocketCameraSettings {

    private LocketCameraSettings() {
    }

    /** Returns the settings to use, possibly a modified copy. */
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

            // Force-silent shutter: f = OFF (ordinal 2), k field index 10.
            if (!paused && LocketSettings.isSilentShutterPatchApplied() && values[10] != null) {
                Object off = enumConstant(values[10], 2);
                if (off != null && off != values[10]) {
                    values[10] = off;
                    changed = true;
                }
            }

            // Faster camera shutter: preferStill (index 8) off when the fast
            // snapshot path is selected.
            if (!paused
                    && LocketSettings.isFastCameraPatchApplied()
                    && LocketSettings.isFastCamera()
                    && Boolean.TRUE.equals(values[8])) {
                values[8] = Boolean.FALSE;
                changed = true;
            }

            // Faster photo fallback: speed prioritization (ordinal 0).
            if (!paused
                    && LocketSettings.isPhotoQualityPatchApplied()
                    && LocketSettings.isPhotoQualityOverridden()
                    && values[7] != null) {
                Object speed = enumConstant(values[7], 0);
                if (speed != null && speed != values[7]) {
                    values[7] = speed;
                    changed = true;
                }
            }

            // Cap camera photo resolution at 1440x1920 (1920x1440 landscape).
            if (!paused && LocketSettings.isPhotoResolutionPatchApplied() && values[6] != null) {
                Object capped = capResolution(values[6]);
                if (capped != null && capped != values[6]) {
                    values[6] = capped;
                    changed = true;
                }
            }

            // Record video bitrate slider, when the config carries a bitrate.
            if (!paused
                    && LocketSettings.isRecordVideoPatchApplied()
                    && LocketSettings.isRecordVideoActive()
                    && values[5] instanceof Integer) {
                int bitrate = LocketSettings.getVideoBitrateKbps() * 1000;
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

    /**
     * Returns the 1920x1440 resolution constant when the given resolution
     * exceeds the cap, the original value when within it, or null on failure.
     */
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
