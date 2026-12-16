package app.aqua.extension.locket.camera;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Adjusts Locket's resolved CameraX settings object (Lva4) for silent shutter,
 * high quality captures, and video bitrate.
 */
@SuppressWarnings("unused")
public final class LocketCameraSettings {

    private LocketCameraSettings() { }

    public static Object adjust(Object settings) {
        if (settings == null || !LocketSettings.cameraPatchRegistered()) {
            return settings;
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
            Collections.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
            if (fields.size() != 13) {
                return settings;
            }

            Object[] values = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                values[i] = fields.get(i).get(settings);
            }

            boolean changed = false;

            if (LocketSettings.isSilentShutterEnabled() && values[10] != null) {
                Object off = enumConstant(values[10], 2);
                if (off != null && off != values[10]) {
                    values[10] = off;
                    changed = true;
                }
            }

            if (LocketSettings.isHighQualityMediaEnabled() && values[5] instanceof Integer) {
                int targetBitrate = 4_000_000;
                if (((Integer) values[5]) < targetBitrate) {
                    values[5] = targetBitrate;
                    changed = true;
                }
            }

            if (!changed) {
                return settings;
            }

            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            Constructor<?> constructor = type.getConstructor(paramTypes);
            return constructor.newInstance(values);
        } catch (Throwable ignored) {
            return settings;
        }
    }

    private static Object enumConstant(Object current, int ordinal) {
        if (current == null || !current.getClass().isEnum()) {
            return null;
        }
        Object[] constants = current.getClass().getEnumConstants();
        if (constants == null || ordinal < 0 || ordinal >= constants.length) {
            return null;
        }
        return constants[ordinal];
    }
}
