// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCameraProController.java
// Java / Android API 26+ / Hardware EV exposure bias & Tap-to-Focus reticle controller

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.util.Rational;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Native runtime controller hooked into VisionCamera Nitro's concrete
 * {@code HybridCameraControllerSpec} implementation ({@code <init>} and {@code focusTo}).
 *
 * <p>Provides two live non-root Pro Camera capabilities without hardcoding any obfuscated names:
 * <ol>
 *   <li><b>Hardware Exposure Compensation (EV -2.0 .. +2.0)</b> via public
 *       {@code HybridCameraControllerSpec.setExposureBias(double)} clamped to the active lens's
 *       {@code HybridCameraDeviceSpec.getMinExposureBias()/getMaxExposureBias()}.</li>
 *   <li><b>Animated iOS Gold Tap-to-Focus Reticle</b> triggered whenever {@code focusTo(point, opts)}
 *       fires, reading normalized {@code [0..1]} or DP tap coordinates from
 *       {@code HybridMeteringPointSpec}.</li>
 * </ol>
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCameraProController {

    private static final int[] EV_CYCLE_TENTHS = {0, 5, 10, 15, -5, -10};

    private static volatile WeakReference<Object> activeControllerRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> inspectedControllerRef = new WeakReference<>(null);
    private static volatile boolean currentLensIsFront;
    private static volatile double cachedMinEv = -2.0d;
    private static volatile double cachedMaxEv = 2.0d;
    private static volatile double cachedEvStep = 1.0d;
    private static volatile boolean cachedSupportsEv = true;

    private static volatile Method mGetDevice;
    private static volatile Method mSetExposureBias;
    private static volatile Method mGetPosition;
    private static volatile Method mGetId;
    private static volatile Method mGetSupportsEv;
    private static volatile Method mGetMinEv;
    private static volatile Method mGetMaxEv;
    private static volatile Method mGetRelativeX;
    private static volatile Method mGetRelativeY;
    private static volatile Method mGetNormalizedX;
    private static volatile Method mGetNormalizedY;

    private LocketCameraProController() {
    }

    /** Returns {@code true} when the active camera lens is reported as FRONT (selfie). */
    public static boolean isFrontCameraActive() {
        return currentLensIsFront;
    }

    /** Returns {@code true} if Pro Exposure / Focus feature is applied and active. */
    public static boolean isProCameraActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS);
    }

    /**
     * Hooked right before {@code return-void} in Nitro Camera's {@code HybridCameraControllerSpec}
     * constructor. Captures a weak handle, inspects lens capabilities, and applies any saved
     * hardware EV exposure bias.
     */
    public static void onControllerCreated(Object controller) {
        if (controller == null) {
            return;
        }
        activeControllerRef = new WeakReference<>(controller);
        // Always probe lens metadata (including currentLensIsFront & EV range) even when the Pro
        // Camera feature is toggled off so mirror/live-enable toggles never read stale lens state.
        inspectDeviceCapabilities(controller);
        if (!isProCameraActive()) {
            return;
        }

        int evTenths = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS);
        if (evTenths != 0) {
            applyExposureBiasToController(controller, evTenths / 10.0d);
        }
        applyOpticalControlsToController(controller);
        LocketGridDrawable.refreshAll();
    }

    /** Re-applies VisionCamera 5 optical controls (Low-Light Boost, Smooth AF, Distortion Correction, Torch Strength) live, or resets them to stock defaults when disabled. */
    public static void applyOpticalControls() {
        Object controller = activeControllerRef.get();
        if (controller == null) {
            return;
        }
        if (isProCameraActive()) {
            applyOpticalControlsToController(controller);
        } else {
            resetOpticalControlsOnController(controller);
        }
    }

    private static void resetOpticalControlsOnController(Object controller) {
        if (controller == null) {
            return;
        }
        try {
            Method configureMethod = null;
            for (Method m : controller.getClass().getMethods()) {
                if ("configure".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    configureMethod = m;
                    break;
                }
            }
            if (configureMethod != null) {
                Class<?> cfgCls = configureMethod.getParameterTypes()[0];
                Object cfgObj = buildOpticalConfigObject(cfgCls, false, false, false);
                if (cfgObj != null) {
                    configureMethod.invoke(controller, cfgObj);
                    LocketPatchesLogger.debug("CameraPro", "Reset optical config to stock defaults");
                }
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraPro", "Optical reset skipped: " + t.getMessage());
        }
        try {
            Method getTorchMode = controller.getClass().getMethod("getTorchMode");
            Object mode = getTorchMode.invoke(controller);
            if (mode != null && "ON".equalsIgnoreCase(String.valueOf(mode))) {
                Method setStrength = controller.getClass().getMethod("enableTorchWithStrength", double.class);
                setStrength.invoke(controller, Double.valueOf(1.0d));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyOpticalControlsToController(Object controller) {
        if (controller == null) {
            return;
        }
        boolean lowLight = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAMERA_LOW_LIGHT_BOOST);
        boolean smoothAf = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAMERA_SMOOTH_AUTO_FOCUS);
        boolean distortion = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAMERA_DISTORTION_CORRECTION);
        try {
            Method configureMethod = null;
            for (Method m : controller.getClass().getMethods()) {
                if ("configure".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    configureMethod = m;
                    break;
                }
            }
            if (configureMethod != null) {
                Class<?> cfgCls = configureMethod.getParameterTypes()[0];
                Object cfgObj = buildOpticalConfigObject(cfgCls, lowLight, smoothAf, distortion);
                if (cfgObj != null) {
                    configureMethod.invoke(controller, cfgObj);
                    LocketPatchesLogger.debug("CameraPro", "Applied optical config (lowLight=" + lowLight
                            + ", smoothAf=" + smoothAf + ", distortion=" + distortion + ")");
                }
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraPro", "Optical configure skipped: " + t.getMessage());
        }

        int torchPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_TORCH_STRENGTH_PCT);
        if (shouldApplyTorchStrengthPct(torchPct)) {
            try {
                Method getTorchMode = controller.getClass().getMethod("getTorchMode");
                Object mode = getTorchMode.invoke(controller);
                if (mode != null && "ON".equalsIgnoreCase(String.valueOf(mode))) {
                    Method setStrength = controller.getClass().getMethod("enableTorchWithStrength", double.class);
                    setStrength.invoke(controller, Double.valueOf(torchPct / 100.0d));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    static boolean shouldApplyTorchStrengthPct(int torchPct) {
        return torchPct >= 10 && torchPct <= 100;
    }

    private static Object buildOpticalConfigObject(
            Class<?> cfgCls,
            boolean lowLight,
            boolean smoothAf,
            boolean distortion
    ) {
        try {
            // Try 3-arg (Boolean, Boolean, Boolean) constructor matching CameraControllerConfiguration.
            for (java.lang.reflect.Constructor<?> ctor : cfgCls.getConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 3
                        && params[0] == Boolean.class
                        && params[1] == Boolean.class
                        && params[2] == Boolean.class) {
                    return ctor.newInstance(
                            Boolean.valueOf(lowLight),
                            Boolean.valueOf(smoothAf),
                            Boolean.valueOf(distortion)
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Hooked at instruction 0 of {@code HybridCameraControllerSpec.focusTo(point, options)}.
     * Triggers the animated golden focus reticle at the tapped viewfinder coordinates.
     */
    public static void onFocusTriggered(Object controller, Object meteringPoint) {
        if (controller != null) {
            activeControllerRef = new WeakReference<>(controller);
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
     * {@code getRelativeX/Y} holds React Native DP coordinates from {@code createMeteringPoint}
     * (values {@code > 1.0}) or normalized {@code [0..1]} view coords, whereas
     * {@code getNormalizedX/Y} reflects rotated camera-sensor space.
     *
     * @return {@code [x, y, isDpFlag]} where {@code isDpFlag == 1.0f} means React Native DP.
     */
    static float[] extractFocusCoordinates(Object meteringPoint) {
        if (meteringPoint == null) {
            return null;
        }
        try {
            Method rx = resolveMethod(mGetRelativeX, meteringPoint, "getRelativeX");
            Method ry = resolveMethod(mGetRelativeY, meteringPoint, "getRelativeY");
            mGetRelativeX = rx;
            mGetRelativeY = ry;
            Object vx = rx.invoke(meteringPoint);
            Object vy = ry.invoke(meteringPoint);
            if (vx instanceof Number && vy instanceof Number) {
                float x = (float) ((Number) vx).doubleValue();
                float y = (float) ((Number) vy).doubleValue();
                if (!Float.isNaN(x) && !Float.isNaN(y) && !Float.isInfinite(x) && !Float.isInfinite(y)
                        && x >= 0f && y >= 0f) {
                    boolean isDp = x > 1.0f || y > 1.0f;
                    return new float[]{
                            isDp ? x : clamp01(x),
                            isDp ? y : clamp01(y),
                            isDp ? 1f : 0f
                    };
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method gx = resolveMethod(mGetNormalizedX, meteringPoint, "getNormalizedX");
            Method gy = resolveMethod(mGetNormalizedY, meteringPoint, "getNormalizedY");
            mGetNormalizedX = gx;
            mGetNormalizedY = gy;
            Object nxObj = gx.invoke(meteringPoint);
            Object nyObj = gy.invoke(meteringPoint);
            if (nxObj instanceof Number && nyObj instanceof Number) {
                return new float[]{
                        clamp01((float) ((Number) nxObj).doubleValue()),
                        clamp01((float) ((Number) nyObj).doubleValue()),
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
        boolean active = isProCameraActive();
        if (active && inspectedControllerRef.get() != controller) {
            inspectDeviceCapabilities(controller);
        }
        double ev = active
                ? (LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) / 10.0d)
                : 0.0d;
        return applyExposureBiasToController(controller, ev);
    }

    /** Alias for {@link #applyCurrentExposureBiasLive()} invoked by Settings live-refresh wiring. */
    public static boolean applyCurrentEv() {
        return applyCurrentExposureBiasLive();
    }

    /** Cycles the live EV exposure step from the viewfinder drawer ({@code 0 -> +0.5 -> +1.0 -> +1.5 -> -0.5 -> -1.0 -> 0}). */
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
        if (desiredEv < lo) {
            return lo;
        }
        if (desiredEv > hi) {
            return hi;
        }
        return desiredEv;
    }

    /**
     * Converts desired exposure stops (e.g. {@code +0.5}, {@code -1.0}) into a rounded integer
     * CameraX exposure compensation step index clamped within {@code [minIndex..maxIndex]} so
     * Nitro Camera's {@code (int)} cast in {@code setExposureBias(double)} preserves fractional EVs.
     */
    public static double evStopsToCompensationIndex(
            double desiredEv,
            double evStep,
            double minIndex,
            double maxIndex
    ) {
        double safeStep = (evStep > 0.01d && !Double.isNaN(evStep) && !Double.isInfinite(evStep))
                ? evStep
                : 1.0d;
        double rounded = Math.rint(desiredEv / safeStep) + 0.0d;
        return clampExposureEv(rounded, minIndex, maxIndex) + 0.0d;
    }

    private static Method resolveMethod(
            Method cached,
            Object target,
            String name,
            Class<?>... paramTypes
    ) throws NoSuchMethodException {
        if (cached != null && cached.getDeclaringClass().isInstance(target)) {
            return cached;
        }
        return target.getClass().getMethod(name, paramTypes);
    }

    private static void inspectDeviceCapabilities(Object controller) {
        inspectedControllerRef = new WeakReference<>(controller);
        try {
            Method getDevice = resolveMethod(mGetDevice, controller, "getDevice");
            mGetDevice = getDevice;
            Object device = getDevice.invoke(controller);
            if (device == null) {
                return;
            }
            Method getPos = resolveMethod(mGetPosition, device, "getPosition");
            mGetPosition = getPos;
            Object pos = getPos.invoke(device);
            boolean isFront = pos != null && "FRONT".equalsIgnoreCase(pos.toString());
            currentLensIsFront = isFront;

            Method getSup = resolveMethod(mGetSupportsEv, device, "getSupportsExposureBias");
            Method getMin = resolveMethod(mGetMinEv, device, "getMinExposureBias");
            Method getMax = resolveMethod(mGetMaxEv, device, "getMaxExposureBias");
            mGetSupportsEv = getSup;
            mGetMinEv = getMin;
            mGetMaxEv = getMax;
            Object supVal = getSup.invoke(device);
            Object minVal = getMin.invoke(device);
            Object maxVal = getMax.invoke(device);
            cachedSupportsEv = supVal instanceof Boolean && ((Boolean) supVal).booleanValue();
            if (minVal instanceof Number) {
                cachedMinEv = ((Number) minVal).doubleValue();
            }
            if (maxVal instanceof Number) {
                cachedMaxEv = ((Number) maxVal).doubleValue();
            }

            double resolvedStep = 0.0d;
            try {
                Method getId = resolveMethod(mGetId, device, "getId");
                mGetId = getId;
                Object idVal = getId.invoke(device);
                if (idVal instanceof String && !((String) idVal).isEmpty()) {
                    Context ctx = LocketLifecycle.getAppContext();
                    if (ctx != null) {
                        CameraManager cm = (CameraManager) ctx.getSystemService(Context.CAMERA_SERVICE);
                        if (cm != null) {
                            CameraCharacteristics chars = cm.getCameraCharacteristics((String) idVal);
                            Rational rational = chars.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP);
                            if (rational != null) {
                                double step = rational.doubleValue();
                                if (!Double.isNaN(step) && !Double.isInfinite(step) && step > 0.01d) {
                                    resolvedStep = step;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable stepEx) {
                LocketPatchesLogger.debug("CameraPro", "AE compensation step fallback: " + stepEx.getMessage());
            }
            if (resolvedStep <= 0.01d) {
                resolvedStep = (cachedMaxEv >= 4.0d) ? (2.0d / cachedMaxEv) : 1.0d;
            }
            cachedEvStep = resolvedStep;

            LocketPatchesLogger.debug("CameraPro", String.format(
                    Locale.US,
                    "Camera ready: lens=%s supportsEV=%b range=[%.1f..%.1f] step=%.4f",
                    isFront ? "FRONT" : "BACK",
                    cachedSupportsEv,
                    cachedMinEv,
                    cachedMaxEv,
                    cachedEvStep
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
            Method setEv = resolveMethod(mSetExposureBias, controller, "setExposureBias", double.class);
            mSetExposureBias = setEv;
            double compIndex = evStopsToCompensationIndex(desiredEv, cachedEvStep, cachedMinEv, cachedMaxEv);
            setEv.invoke(controller, Double.valueOf(compIndex));
            LocketPatchesLogger.info("CameraPro", String.format(
                    Locale.US,
                    "Applied hardware exposure bias: %+.1f EV (index=%.0f, step=%.4f)",
                    desiredEv,
                    compIndex,
                    cachedEvStep
            ));
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("CameraPro", "setExposureBias failed: " + t.getMessage());
            return false;
        }
    }

    private static float clamp01(float v) {
        if (v < 0f) {
            return 0f;
        }
        if (v > 1f) {
            return 1f;
        }
        return v;
    }

    /** Test helper to control simulated front/back lens state in JVM unit tests. */
    static void setFrontCameraForTesting(boolean isFront) {
        currentLensIsFront = isFront;
    }
}
