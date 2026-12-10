/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraProController.java
// Java / Android API 26+ / Hardware EV exposure bias, Tap-to-Focus reticle & Dual-Lens filter sync

package app.zaxor.extension.locket;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Native runtime controller hooked into VisionCamera Nitro's concrete
 * {@code HybridCameraControllerSpec} implementation (`<init>` and `focusTo`).
 *
 * <p>Provides three live non-root Pro Camera capabilities without hardcoding any obfuscated names:
 * <ol>
 *   <li><b>Hardware Exposure Compensation (EV -2.0 .. +2.0)</b> via public
 *       {@code HybridCameraControllerSpec.setExposureBias(double)} clamped to the active lens's
 *       {@code HybridCameraDeviceSpec.getMinExposureBias()/getMaxExposureBias()}.</li>
 *   <li><b>Animated iOS Gold Tap-to-Focus Reticle</b> triggered whenever {@code focusTo(point, opts)}
 *       fires, reading normalized {@code [0..1]} tap coordinates from {@code HybridMeteringPointSpec}.</li>
 *   <li><b>Dual-Lens Filter Auto-Switch</b> detecting {@code CameraPosition.FRONT} vs {@code BACK}
 *       from {@code getDevice().getPosition()} so selfie and rear cameras can each keep their own
 *       filter preset automatically!</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketCameraProController {

    private static final int[] EV_CYCLE_TENTHS = {0, 5, 10, 15, -5, -10};

    private static volatile WeakReference<Object> activeControllerRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activePreviewViewRef = new WeakReference<>(null);
    private static final ThreadLocal<Boolean> INTERNAL_FOCUS_LOCK = new ThreadLocal<>();
    private static volatile boolean currentLensIsFront;
    private static volatile double cachedMinEv = -2.0d;
    private static volatile double cachedMaxEv = 2.0d;
    private static volatile boolean cachedSupportsEv = true;

    private static volatile Method mGetDevice;
    private static volatile Method mSetExposureBias;
    private static volatile Method mGetPosition;
    private static volatile Method mGetSupportsEv;
    private static volatile Method mGetMinEv;
    private static volatile Method mGetMaxEv;
    private static volatile Method mGetRelativeX;
    private static volatile Method mGetRelativeY;
    private static volatile Method mGetNormalizedX;
    private static volatile Method mGetNormalizedY;

    private LocketCameraProController() {
    }

    /** Returns the active VisionCamera 5 Nitro controller instance, or {@code null} when closed. */
    public static Object getActiveController() {
        return activeControllerRef.get();
    }

    /** Captures the live {@code HybridPreviewViewSpec} for Android AE/AF metering-point creation. */
    public static void onPreviewViewCreated(Object hybridPreviewView) {
        if (hybridPreviewView != null) {
            activePreviewViewRef = new WeakReference<>(hybridPreviewView);
        }
    }

    /** Returns the active VisionCamera 5 {@code HybridPreviewViewSpec}, or {@code null}. */
    public static Object getActivePreviewView() {
        return activePreviewViewRef.get();
    }

    static void setInternalFocusLockInFlight(boolean active) {
        if (active) {
            INTERNAL_FOCUS_LOCK.set(Boolean.TRUE);
        } else {
            INTERNAL_FOCUS_LOCK.remove();
        }
    }

    /** Returns {@code true} when the active camera lens is reported as FRONT (selfie). */
    public static boolean isFrontCameraActive() {
        return currentLensIsFront;
    }

    /** Returns {@code true} if Pro Exposure / Focus / Dual-Lens feature is applied and active. */
    public static boolean isProCameraActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS);
    }

    /**
     * Hooked right before {@code return-void} in Nitro Camera's {@code HybridCameraControllerSpec}
     * constructor. Captures a weak handle, detects Front/Back lens, syncs dual-lens filter, and
     * applies any saved hardware EV exposure bias.
     */
    public static void onControllerCreated(Object controller) {
        if (controller == null) {
            return;
        }
        activeControllerRef = new WeakReference<>(controller);
        inspectDeviceCapabilities(controller);

        if (isProCameraActive()) {
            int evTenths = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS);
            if (evTenths != 0) {
                applyExposureBiasToController(controller, evTenths / 10.0d);
            }
        }
        LocketCameraHardwarePro.onControllerReady(controller);
        // Trigger viewfinder live-filter & PreviewView mode re-sync immediately in case Front/Back preset differs.
        LocketPhotoProcessor.syncPreviewImplementationMode();
        LocketGridDrawable.refreshAll();
    }

    /**
     * Hooked at instruction 0 of {@code HybridCameraControllerSpec.focusTo(point, options)}.
     * Triggers the animated golden focus reticle at the tapped normalized coordinates.
     */
    public static void onFocusTriggered(Object controller, Object meteringPoint) {
        if (controller != null) {
            activeControllerRef = new WeakReference<>(controller);
        }
        if (Boolean.TRUE.equals(INTERNAL_FOCUS_LOCK.get())) {
            return;
        }
        if (!isProCameraActive() || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.FOCUS_RING_HUD)) {
            return;
        }
        if (meteringPoint == null) {
            return;
        }
        try {
            float[] pt = extractFocusCoordinates(meteringPoint);
            if (pt != null) {
                LocketGridDrawable.showFocusReticle(pt[0], pt[1], pt[2] > 0.5f);
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraPro", "Focus point read skipped: " + t.getMessage());
        }
    }

    /**
     * Reads tap coordinates from VisionCamera Nitro's {@code HybridMeteringPointSpec}:
     * {@code getRelativeX/Y} holds exact {@code PreviewView}-local pixels (from {@code MotionEvent}
     * or {@code dp * density} in {@code createMeteringPoint}) or normalized {@code [0..1]} from
     * {@code createNormalizedMeteringPoint}. Returns {@code [x, y, isPixelsFlag]}.
     */
    static float[] extractFocusCoordinates(Object meteringPoint) {
        if (meteringPoint == null) {
            return null;
        }
        Class<?> cls = meteringPoint.getClass();
        try {
            Method rx = mGetRelativeX;
            Method ry = mGetRelativeY;
            if (rx == null || ry == null || rx.getDeclaringClass() != cls) {
                rx = cls.getMethod("getRelativeX");
                ry = cls.getMethod("getRelativeY");
                mGetRelativeX = rx;
                mGetRelativeY = ry;
            }
            Object vx = rx.invoke(meteringPoint);
            Object vy = ry.invoke(meteringPoint);
            if (vx instanceof Number && vy instanceof Number) {
                float x = (float) ((Number) vx).doubleValue();
                float y = (float) ((Number) vy).doubleValue();
                if (!Float.isNaN(x) && !Float.isNaN(y) && x >= 0f && y >= 0f) {
                    boolean isPixels = x > 1.0f || y > 1.0f;
                    return new float[]{
                            isPixels ? x : clamp01(x),
                            isPixels ? y : clamp01(y),
                            isPixels ? 1f : 0f
                    };
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method gx = mGetNormalizedX;
            Method gy = mGetNormalizedY;
            if (gx == null || gy == null || gx.getDeclaringClass() != cls) {
                gx = cls.getMethod("getNormalizedX");
                gy = cls.getMethod("getNormalizedY");
                mGetNormalizedX = gx;
                mGetNormalizedY = gy;
            }
            Object rx = gx.invoke(meteringPoint);
            Object ry = gy.invoke(meteringPoint);
            if (rx instanceof Number && ry instanceof Number) {
                return new float[]{
                        clamp01((float) ((Number) rx).doubleValue()),
                        clamp01((float) ((Number) ry).doubleValue()),
                        0f
                };
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Applies the current Settings EV option live to the active camera controller. */
    public static boolean applyCurrentExposureBiasLive() {
        Object controller = activeControllerRef.get();
        if (controller == null) {
            return false;
        }
        double ev = isProCameraActive()
                ? (LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) / 10.0d)
                : 0.0d;
        return applyExposureBiasToController(controller, ev);
    }

    /** Cycles the live EV exposure step from the viewfinder drawer (`0 -> +0.5 -> +1.0 -> +1.5 -> -0.5 -> -1.0 -> 0`). */
    public static int cycleNextExposureTenths(int currentTenths) {
        for (int i = 0; i < EV_CYCLE_TENTHS.length; i++) {
            if (EV_CYCLE_TENTHS[i] == currentTenths) {
                return EV_CYCLE_TENTHS[(i + 1) % EV_CYCLE_TENTHS.length];
            }
        }
        return 5;
    }

    /** Formats exposure tenths (e.g. {@code 5 -> "+0.5 EV"}, {@code -10 -> "-1.0 EV"}, {@code 0 -> "0.0 EV"}). */
    public static String formatEvLabel(int evTenths) {
        if (evTenths == 0) {
            return "0.0 EV";
        }
        double ev = evTenths / 10.0d;
        return String.format(Locale.US, "%+.1f EV", ev);
    }

    /** Compact badge text for the viewfinder drawer button (e.g. {@code "+1.0"}, {@code "-0.5"}). */
    public static String formatEvCompact(int evTenths) {
        if (evTenths == 0) {
            return "EV";
        }
        double ev = evTenths / 10.0d;
        return String.format(Locale.US, "%+.1f", ev);
    }

    /** Clamps a desired EV value safely inside hardware bounds. */
    public static double clampExposureEv(double desiredEv, double minEv, double maxEv) {
        double lo = Math.min(minEv, maxEv);
        double hi = Math.max(minEv, maxEv);
        if (desiredEv < lo) return lo;
        if (desiredEv > hi) return hi;
        return desiredEv;
    }

    private static void inspectDeviceCapabilities(Object controller) {
        try {
            Method getDevice = mGetDevice;
            if (getDevice == null) {
                getDevice = controller.getClass().getMethod("getDevice");
                mGetDevice = getDevice;
            }
            Object device = getDevice.invoke(controller);
            if (device == null) {
                return;
            }
            Class<?> devClass = device.getClass();
            Method getPos = mGetPosition;
            if (getPos == null) {
                getPos = devClass.getMethod("getPosition");
                mGetPosition = getPos;
            }
            Object pos = getPos.invoke(device);
            boolean isFront = pos != null && "FRONT".equalsIgnoreCase(pos.toString());
            currentLensIsFront = isFront;

            Method getSup = mGetSupportsEv;
            Method getMin = mGetMinEv;
            Method getMax = mGetMaxEv;
            if (getSup == null || getMin == null || getMax == null) {
                getSup = devClass.getMethod("getSupportsExposureBias");
                getMin = devClass.getMethod("getMinExposureBias");
                getMax = devClass.getMethod("getMaxExposureBias");
                mGetSupportsEv = getSup;
                mGetMinEv = getMin;
                mGetMaxEv = getMax;
            }
            Object supVal = getSup.invoke(device);
            Object minVal = getMin.invoke(device);
            Object maxVal = getMax.invoke(device);
            cachedSupportsEv = supVal instanceof Boolean && ((Boolean) supVal).booleanValue();
            if (minVal instanceof Number) cachedMinEv = ((Number) minVal).doubleValue();
            if (maxVal instanceof Number) cachedMaxEv = ((Number) maxVal).doubleValue();

            LocketPatchesLogger.debug("CameraPro", String.format(
                    Locale.US,
                    "Camera ready: lens=%s supportsEV=%b range=[%.1f..%.1f]",
                    isFront ? "FRONT" : "BACK",
                    cachedSupportsEv,
                    cachedMinEv,
                    cachedMaxEv
            ));
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraPro", "Device capability probe skipped: " + t.getMessage());
        }
    }

    private static boolean applyExposureBiasToController(Object controller, double desiredEv) {
        if (controller == null || !cachedSupportsEv) {
            return false;
        }
        try {
            Method setEv = mSetExposureBias;
            if (setEv == null) {
                setEv = controller.getClass().getMethod("setExposureBias", double.class);
                mSetExposureBias = setEv;
            }
            double clamped = clampExposureEv(desiredEv, cachedMinEv, cachedMaxEv);
            setEv.invoke(controller, Double.valueOf(clamped));
            LocketPatchesLogger.info("CameraPro", String.format(Locale.US, "Applied hardware exposure bias: %+.1f EV", clamped));
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("CameraPro", "setExposureBias failed: " + t.getMessage());
            return false;
        }
    }

    private static float clamp01(float v) {
        if (v < 0f) return 0f;
        if (v > 1f) return 1f;
        return v;
    }

    /** Test helper to control simulated front/back lens state in JVM unit tests. */
    static void setFrontCameraForTesting(boolean isFront) {
        currentLensIsFront = isFront;
    }
}
