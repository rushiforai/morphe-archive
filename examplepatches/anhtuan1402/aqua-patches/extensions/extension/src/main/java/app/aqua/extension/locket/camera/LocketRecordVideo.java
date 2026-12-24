package app.aqua.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Enables video recording feature gates, safe RECORD_AUDIO handling,
 * and extends recording durations up to 60s.
 */
@SuppressWarnings("unused")
public final class LocketRecordVideo {

    private static final int REQ_RECORD_AUDIO = 0x5245;

    private LocketRecordVideo() { }

    public static void requestAudioPermissionIfNeeded(Activity activity) {
        if (activity == null || !LocketSettings.cameraPatchRegistered()) return;
        if (!LocketSettings.isRecordMicAudioEnabled()) return;
        if (LocketSettings.getLongerVideoSec() <= 5) return;
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO}, REQ_RECORD_AUDIO);
            }
        });
    }

    public static boolean isAudioRecordingAllowed() {
        if (!LocketSettings.isRecordMicAudioEnabled()) {
            return false;
        }
        Context ctx = LocketSettings.getAppContext();
        return ctx == null || ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED;
    }

    public static long effectiveRecordingDurationMs(long stockMs) {
        if (!LocketSettings.cameraPatchRegistered()) {
            return stockMs;
        }
        int sec = LocketSettings.getLongerVideoSec();
        return Math.max(5, Math.min(60, sec)) * 1000L;
    }

    public static Object enableVideoGates(Object gatesMap) {
        if (!(gatesMap instanceof Map) || !LocketSettings.cameraPatchRegistered()) {
            return gatesMap;
        }
        if (LocketSettings.getLongerVideoSec() <= 5) {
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
        if (goldAccess == null || !LocketSettings.cameraPatchRegistered()) {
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
            Collections.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
            if (fields.size() < 6
                    || !(fields.get(4).getType() == long.class || fields.get(4).getType() == Long.class)
                    || !(fields.get(5).getType() == long.class || fields.get(5).getType() == Long.class)) {
                return goldAccess;
            }
            long durationMs = effectiveRecordingDurationMs(60_000L);
            fields.get(4).setLong(goldAccess, durationMs);
            fields.get(5).setLong(goldAccess, durationMs);
        } catch (Throwable ignored) {
        }
        return goldAccess;
    }
}
