/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNativeCameraXBridge.java
// Java / Android API 26+ / Clean-room structural CameraX hardware zoom bridge for Native 2.5.1+

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Clean-room runtime bridge wired structurally (zero hardcoded obfuscation) to CameraX's
 * {@code CameraControl} implementation on Native Kotlin/Compose Locket 2.5.1+ builds.
 *
 * <p>Allows the iOS-style viewfinder {@code 1× | 2×} glass pill, Volume-Key Zoom, and Hardware
 * Pro Dialog to drive real Camera2 {@code CONTROL_ZOOM_RATIO} via CameraX without synthetic
 * pinch events or touch-dispatch interference.
 */
@SuppressWarnings("unused")
public final class LocketNativeCameraXBridge {

    private static final CopyOnWriteArrayList<WeakReference<Object>> LIVE_CONTROLS =
            new CopyOnWriteArrayList<>();

    private static volatile String setZoomMethodName;
    private static volatile String zoomFieldName;
    private static volatile String minZoomFieldName;
    private static volatile String maxZoomFieldName;
    private static volatile float lastAppliedZoom = 1.0f;

    private LocketNativeCameraXBridge() {
    }

    /**
     * Configured once at app startup from patch-time structural DEX discovery:
     * {@code "setZoomMethodName|zoomFieldName|minFieldName|maxFieldName"}.
     */
    public static void configure(String spec) {
        if (spec == null || spec.isEmpty()) {
            return;
        }
        String[] parts = spec.split("\\|", -1);
        if (parts.length >= 1 && !parts[0].isEmpty()) {
            setZoomMethodName = parts[0];
        }
        if (parts.length >= 2 && !parts[1].isEmpty()) {
            zoomFieldName = parts[1];
        }
        if (parts.length >= 3 && !parts[2].isEmpty()) {
            minZoomFieldName = parts[2];
        }
        if (parts.length >= 4 && !parts[3].isEmpty()) {
            maxZoomFieldName = parts[3];
        }
        LocketPatchesLogger.info("NativeCameraX", "Configured structural zoom hook (" + parts.length + " tokens)");
    }

    /** Called right before CameraX CameraControl's constructor returns. */
    public static void onCameraControlCreated(Object control) {
        if (control == null) {
            return;
        }
        for (WeakReference<Object> ref : LIVE_CONTROLS) {
            Object existing = ref.get();
            if (existing == null) {
                LIVE_CONTROLS.remove(ref);
            } else if (existing == control) {
                return;
            }
        }
        LIVE_CONTROLS.add(new WeakReference<>(control));
        LocketPatchesLogger.info("NativeCameraX", "Registered live CameraControl (count=" + LIVE_CONTROLS.size() + ")");
    }

    /** Returns {@code true} if at least one live CameraX CameraControl instance is bound. */
    public static boolean hasLiveControl() {
        for (WeakReference<Object> ref : LIVE_CONTROLS) {
            if (ref.get() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Drives real CameraX hardware {@code setZoomRatio(float)} across all bound camera controls,
     * clamping safely into each lens's {@code [minZoomRatio, maxZoomRatio]} range so inactive
     * lenses or lower-max-zoom front cameras never throw.
     */
    public static boolean setZoomRatio(float targetZoom) {
        if (Float.isNaN(targetZoom) || Float.isInfinite(targetZoom)) {
            return false;
        }
        String methodName = setZoomMethodName;
        if (methodName == null || methodName.isEmpty()) {
            return false;
        }
        boolean invokedAny = false;
        for (int i = LIVE_CONTROLS.size() - 1; i >= 0; i--) {
            WeakReference<Object> ref = LIVE_CONTROLS.get(i);
            Object control = ref != null ? ref.get() : null;
            if (control == null) {
                LIVE_CONTROLS.remove(ref);
                continue;
            }
            try {
                Method m = AuroraReflectCache.findMethod(control.getClass(), methodName, float.class);
                if (m == null) {
                    continue;
                }
                float[] bounds = readBoundsForControl(control);
                float clamped = Math.max(bounds[0], Math.min(bounds[1], targetZoom));
                m.invoke(control, clamped);
                invokedAny = true;
                lastAppliedZoom = clamped;
            } catch (Throwable ex) {
                LocketPatchesLogger.debug("NativeCameraX", "setZoomRatio skipped on control: " + ex.getMessage());
            }
        }
        if (invokedAny) {
            LocketPatchesLogger.info("NativeCameraX", "Applied CameraX hardware zoom -> " + targetZoom + "x");
        }
        return invokedAny;
    }

    /** Reads the lowest live lens minimum zoom ratio (e.g. {@code 0.5f} or {@code 1.0f}). */
    public static float getLiveMinZoom() {
        float min = 1.0f;
        for (WeakReference<Object> ref : LIVE_CONTROLS) {
            Object control = ref.get();
            if (control == null) {
                continue;
            }
            float[] bounds = readBoundsForControl(control);
            if (bounds[0] > 0.1f && bounds[0] < min) {
                min = bounds[0];
            }
        }
        return min;
    }

    /** Reads the highest live lens maximum zoom ratio (e.g. {@code 8.0f} or {@code 10.0f}). */
    public static float getLiveMaxZoom() {
        float max = 8.0f;
        for (WeakReference<Object> ref : LIVE_CONTROLS) {
            Object control = ref.get();
            if (control == null) {
                continue;
            }
            float[] bounds = readBoundsForControl(control);
            if (bounds[1] > max) {
                max = bounds[1];
            }
        }
        return max;
    }

    public static float getLastAppliedZoom() {
        return lastAppliedZoom;
    }

    static void resetForTests() {
        LIVE_CONTROLS.clear();
        setZoomMethodName = null;
        zoomFieldName = null;
        minZoomFieldName = null;
        maxZoomFieldName = null;
        lastAppliedZoom = 1.0f;
    }

    private static float[] readBoundsForControl(Object control) {
        float[] fallback = {1.0f, 8.0f};
        String zfName = zoomFieldName;
        String minName = minZoomFieldName;
        String maxName = maxZoomFieldName;
        if (zfName == null || minName == null || maxName == null) {
            return fallback;
        }
        try {
            Field zf = AuroraReflectCache.findField(control.getClass(), zfName);
            if (zf == null) {
                return fallback;
            }
            Object zoomCtrl = zf.get(control);
            if (zoomCtrl == null) {
                return fallback;
            }
            Field fMin = AuroraReflectCache.findField(zoomCtrl.getClass(), minName);
            Field fMax = AuroraReflectCache.findField(zoomCtrl.getClass(), maxName);
            if (fMin == null || fMax == null) {
                return fallback;
            }
            float minZ = fMin.getFloat(zoomCtrl);
            float maxZ = fMax.getFloat(zoomCtrl);
            if (!Float.isNaN(minZ) && !Float.isNaN(maxZ) && minZ > 0.1f && maxZ >= minZ) {
                return new float[]{minZ, maxZ};
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
