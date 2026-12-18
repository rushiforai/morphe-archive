/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraHardwarePro.java
// Java / Android API 26+ / VisionCamera 5 Nitro hardware pro controls (Low-Light Boost, Smooth AF, Torch Dimmer, AE/AF Lock, Smooth Zoom)

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure non-root VisionCamera 5 Nitro hardware camera controller bridge operating exclusively
 * through public {@code com.margelo.nitro.camera.HybridCameraControllerSpec} and
 * {@code HybridCameraDeviceSpec} methods (zero hardcoded R8 names).
 *
 * <p>Powers three Wave 10 capabilities:
 * <ol>
 *   <li><b>Interactive Smooth Zoom Picker</b>: jumps smoothly to any focal length via
 *       {@code startZoomAnimation(zoom, rate)} / {@code setZoom(zoom)}, clamped safely to lens bounds.</li>
 *   <li><b>Night Low-Light Boost, Smooth AF, Lens Distortion Correction &amp; Torch Dimmer</b>:
 *       applies {@code CameraControllerConfiguration} + {@code enableTorchWithStrength(double)} +
 *       {@code lockCurrentExposure()} / {@code lockCurrentFocus()} / {@code resetFocus()}.</li>
 *   <li><b>Live DSLR Sensor Telemetry</b>: reads {@code getIso()}, {@code getExposureDuration()},
 *       {@code getDevice().getLensAperture()}, {@code getFocalLength()}, and {@code getZoom()}.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketCameraHardwarePro {

    private static final String CONFIG_CLASS = "com.margelo.nitro.camera.CameraControllerConfiguration";
    private static final String TORCH_MODE_CLASS = "com.margelo.nitro.camera.TorchMode";
    private static final String FOCUS_OPTIONS_CLASS = "com.margelo.nitro.camera.FocusOptions";
    private static final String METERING_MODE_CLASS = "com.margelo.nitro.camera.MeteringMode";
    private static final String SCENE_ADAPTIVENESS_CLASS = "com.margelo.nitro.camera.SceneAdaptiveness";
    private static final String VARIANT_NULL_DOUBLE_CLASS = "com.margelo.nitro.camera.Variant_NullType_Double";
    private static final String NULL_TYPE_CLASS = "com.margelo.nitro.core.NullType";
    /** VisionCamera 5 {@code startZoomAnimation(zoom, durationMs)} takes milliseconds (cast via double-to-long). */
    private static final double DEFAULT_ZOOM_ANIM_DURATION_MS = 180.0d;
    private static final double[] FALLBACK_QUICK_STOPS = {0.5d, 1.0d, 2.0d, 3.0d, 5.0d};
    private static final ConcurrentHashMap<Class<?>, Method[]> ZOOM_BOUNDS_METHODS = new ConcurrentHashMap<>();

    private static volatile boolean aeAfLocked;
    private static volatile boolean torchTestActive;
    private static final ThreadLocal<Boolean> TORCH_INTERCEPT_REENTRANT = new ThreadLocal<>();
    private static volatile double cachedMinZoom = 0.5d;
    private static volatile double cachedMaxZoom = 10.0d;
    private static volatile double cachedCurrentZoom = 1.0d;
    private static volatile double cachedMinTorchStrength = 1.0d;
    private static volatile double cachedMaxTorchStrength = 1.0d;
    private static volatile long lastZoomCommandUptimeMs;
    private static volatile boolean cachedSupportsLowLight;
    private static volatile boolean cachedSupportsTorchStrength;
    private static volatile boolean cachedSupportsPhotoHdr;
    private static volatile boolean cachedSupportsDistortion;
    private static volatile boolean cachedSupportsSmoothAf;

    public static final class SensorTelemetry {
        public final double iso;
        public final double exposureDurationSec;
        public final double aperture;
        public final double focalLengthMm;
        public final double zoom;
        public final boolean lowLightEnabled;
        public final boolean lowLightSupported;
        public final boolean photoHdrSupported;
        public final boolean torchStrengthSupported;
        public final boolean aeAfLocked;
        public final boolean connected;

        public SensorTelemetry(
                double iso,
                double exposureDurationSec,
                double aperture,
                double focalLengthMm,
                double zoom,
                boolean lowLightEnabled,
                boolean lowLightSupported,
                boolean photoHdrSupported,
                boolean torchStrengthSupported,
                boolean aeAfLocked,
                boolean connected
        ) {
            this.iso = iso;
            this.exposureDurationSec = exposureDurationSec;
            this.aperture = aperture;
            this.focalLengthMm = focalLengthMm;
            this.zoom = zoom;
            this.lowLightEnabled = lowLightEnabled;
            this.lowLightSupported = lowLightSupported;
            this.photoHdrSupported = photoHdrSupported;
            this.torchStrengthSupported = torchStrengthSupported;
            this.aeAfLocked = aeAfLocked;
            this.connected = connected;
        }
    }

    private LocketCameraHardwarePro() {
    }

    public static boolean isNightBoostOpticalActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO);
    }

    public static boolean isZoomPickerActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.INTERACTIVE_ZOOM_PICKER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.INTERACTIVE_ZOOM_PICKER);
    }

    public static boolean isAeAfLocked() {
        return aeAfLocked;
    }

    public static boolean isTorchTestActive() {
        return torchTestActive;
    }

    public static double getCachedCurrentZoom() {
        return cachedCurrentZoom;
    }

    public static double getCachedMinZoom() {
        return cachedMinZoom;
    }

    public static double getCachedMaxZoom() {
        return cachedMaxZoom;
    }

    /** Called automatically from {@link LocketCameraProController#onControllerCreated(Object)}. */
    public static void onControllerReady(Object controller) {
        if (controller == null) {
            return;
        }
        aeAfLocked = false;
        torchTestActive = false;
        probeCapabilities(controller);
        if (isNightBoostOpticalActive()) {
            boolean lowLight = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_LOW_LIGHT_BOOST)
                    && cachedSupportsLowLight;
            boolean smoothAf = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_SMOOTH_AUTOFOCUS)
                    && cachedSupportsSmoothAf;
            boolean distortion = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_DISTORTION_CORRECTION)
                    && cachedSupportsDistortion;
            if (shouldApplyStartupOpticalConfig(true, lowLight, smoothAf, distortion)) {
                final WeakReference<Object> controllerRef = new WeakReference<>(controller);
                try {
                    android.os.Looper main = android.os.Looper.getMainLooper();
                    if (main != null) {
                        new android.os.Handler(main).post(() -> {
                            Object active = controllerRef.get();
                            if (active != null && active == LocketCameraProController.getActiveController()) {
                                applyOpticalConfigToController(active, true);
                            }
                        });
                        return;
                    }
                } catch (Throwable ignored) {
                    // Fallback for headless JVM tests.
                }
                applyOpticalConfigToController(controller, true);
            }
        }
    }

    /**
     * Hooked at instruction 0 of VisionCamera 5's {@code HybridCameraControllerSpec.setZoom(double)}
     * and {@code startZoomAnimation(double, double)}. Guards against {@code NaN}/infinite inputs and
     * clamps out-of-range zoom ratios only when the lens reports a usable hardware range
     * ({@code maxZoom > 1.0 && maxZoom > minZoom}) so VisionCamera's uninitialized {@code ZoomState}
     * sentinel {@code (1.0, 1.0)} never pins Photo-mode zoom to {@code 1x} (Issue #32).
     */
    public static double clampNativeZoomRequest(Object controller, double requestedZoom) {
        if (Double.isNaN(requestedZoom) || Double.isInfinite(requestedZoom) || requestedZoom <= 0.0d) {
            return 1.0d;
        }
        if (controller == null) {
            return requestedZoom;
        }
        try {
            Method[] bounds = resolveZoomBoundsMethods(controller.getClass());
            if (bounds == null) {
                return requestedZoom;
            }
            Object minObj = bounds[0].invoke(controller);
            Object maxObj = bounds[1].invoke(controller);
            if (!(minObj instanceof Number) || !(maxObj instanceof Number)) {
                return requestedZoom;
            }
            return clampZoomWhenRangeValid(
                    requestedZoom,
                    ((Number) minObj).doubleValue(),
                    ((Number) maxObj).doubleValue()
            );
        } catch (Throwable ignored) {
            return requestedZoom;
        }
    }

    private static Method[] resolveZoomBoundsMethods(Class<?> controllerClass) {
        Method[] cached = ZOOM_BOUNDS_METHODS.get(controllerClass);
        if (cached != null) {
            return cached.length == 2 ? cached : null;
        }
        try {
            Method minM = AuroraReflectCache.findPublicMethod(controllerClass, "getMinZoom");
            Method maxM = AuroraReflectCache.findPublicMethod(controllerClass, "getMaxZoom");
            if (minM == null || maxM == null) {
                ZOOM_BOUNDS_METHODS.put(controllerClass, new Method[0]);
                return null;
            }
            Method[] resolved = new Method[]{minM, maxM};
            ZOOM_BOUNDS_METHODS.put(controllerClass, resolved);
            return resolved;
        } catch (Throwable ignored) {
            ZOOM_BOUNDS_METHODS.put(controllerClass, new Method[0]);
            return null;
        }
    }

    private static boolean isMainLooperThread() {
        try {
            android.os.Looper main = android.os.Looper.getMainLooper();
            return main != null && android.os.Looper.myLooper() == main;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Re-applies Night Low-Light Boost, Smooth AF & Lens Distortion Correction live. */
    public static boolean applyLiveOpticalConfig() {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            return false;
        }
        return applyOpticalConfigToController(controller, false);
    }

    /**
     * Pure guard (Issue #32): skip calling {@code HybridCameraController.configure(...)} during
     * camera startup when all hardware optical overrides are OFF so Android 15–17 multi-lens
     * sessions stay completely stock until the user explicitly opts in.
     */
    static boolean shouldApplyStartupOpticalConfig(
            boolean active,
            boolean lowLight,
            boolean smoothAf,
            boolean distortion
    ) {
        return active && (lowLight || smoothAf || distortion);
    }

    private static boolean applyOpticalConfigToController(Object controller, boolean fromStartup) {
        try {
            boolean active = isNightBoostOpticalActive();
            boolean lowLight = active
                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_LOW_LIGHT_BOOST)
                    && cachedSupportsLowLight;
            boolean smoothAf = active
                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_SMOOTH_AUTOFOCUS)
                    && cachedSupportsSmoothAf;
            boolean distortion = active
                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.OPTICAL_DISTORTION_CORRECTION)
                    && cachedSupportsDistortion;

            if (fromStartup && !shouldApplyStartupOpticalConfig(active, lowLight, smoothAf, distortion)) {
                return false;
            }

            ClassLoader cl = controller.getClass().getClassLoader();
            Class<?> cfgClass = AuroraReflectCache.findClass(cl, CONFIG_CLASS);
            if (cfgClass == null) {
                return false;
            }
            Constructor<?> ctor = AuroraReflectCache.findConstructor(cfgClass, Boolean.class, Boolean.class, Boolean.class);
            if (ctor == null) {
                return false;
            }
            // VisionCamera 5 CameraControllerConfiguration constructor order:
            // (enableLowLightBoost, enableSmoothAutoFocus, enableDistortionCorrection) — verify via getters if needed.
            Object cfg = buildControllerConfiguration(cfgClass, ctor, lowLight, smoothAf, distortion);
            Method configure = AuroraReflectCache.findPublicMethod(controller.getClass(), "configure", cfgClass);
            if (configure == null) {
                return false;
            }
            configure.invoke(controller, cfg);
            LocketPatchesLogger.info("CameraHardwarePro",
                    "Applied CameraControllerConfiguration (lowLight=" + lowLight
                            + ", smoothAF=" + smoothAf + ", distortion=" + distortion + ")");
            if (!active) {
                if (aeAfLocked) {
                    try {
                        invokeZeroArg(controller, "resetFocus");
                    } catch (Throwable ignored) {
                    }
                    aeAfLocked = false;
                }
                if (torchTestActive) {
                    setTorchStrengthLive(100, false);
                }
            } else if (torchTestActive) {
                int pct = LocketPatchesSettings.getOptionInt(LocketPatchOption.OPTICAL_TORCH_STRENGTH_PCT);
                setTorchStrengthLive(pct, true);
            }
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraHardwarePro", "configure() skipped: " + t.getMessage());
            return false;
        }
    }

    /**
     * Instantiates {@code CameraControllerConfiguration} and self-verifies field order using its
     * generated Kotlin getters so it never mismatches across VisionCamera versions.
     */
    private static Object buildControllerConfiguration(
            Class<?> cfgClass,
            Constructor<?> ctor,
            boolean lowLight,
            boolean smoothAf,
            boolean distortion
    ) throws Exception {
        // Test candidate parameter mapping by inspecting getters on a probe instance.
        Object probe = ctor.newInstance(Boolean.TRUE, Boolean.FALSE, Boolean.FALSE);
        Method gLow = AuroraReflectCache.findPublicMethod(cfgClass, "getEnableLowLightBoost");
        Method gSmooth = AuroraReflectCache.findPublicMethod(cfgClass, "getEnableSmoothAutoFocus");
        Method gDist = AuroraReflectCache.findPublicMethod(cfgClass, "getEnableDistortionCorrection");
        if (gLow == null || gSmooth == null || gDist == null) {
            throw new NoSuchMethodException("Missing CameraControllerConfiguration getters");
        }

        Boolean[] args = new Boolean[3];
        if (Boolean.TRUE.equals(gLow.invoke(probe))) {
            args[0] = lowLight;
            Object probe2 = ctor.newInstance(Boolean.FALSE, Boolean.TRUE, Boolean.FALSE);
            if (Boolean.TRUE.equals(gSmooth.invoke(probe2))) {
                args[1] = smoothAf;
                args[2] = distortion;
            } else {
                args[1] = distortion;
                args[2] = smoothAf;
            }
        } else if (Boolean.TRUE.equals(gSmooth.invoke(probe))) {
            args[0] = smoothAf;
            Object probe2 = ctor.newInstance(Boolean.FALSE, Boolean.TRUE, Boolean.FALSE);
            if (Boolean.TRUE.equals(gLow.invoke(probe2))) {
                args[1] = lowLight;
                args[2] = distortion;
            } else {
                args[1] = distortion;
                args[2] = lowLight;
            }
        } else {
            args[0] = distortion;
            Object probe2 = ctor.newInstance(Boolean.FALSE, Boolean.TRUE, Boolean.FALSE);
            if (Boolean.TRUE.equals(gLow.invoke(probe2))) {
                args[1] = lowLight;
                args[2] = smoothAf;
            } else {
                args[1] = smoothAf;
                args[2] = lowLight;
            }
        }
        return ctor.newInstance(args[0], args[1], args[2]);
    }

    /**
     * Applies a target zoom ratio directly to the active VisionCamera 5 Nitro controller,
     * refreshing live min/max lens bounds first and preferring {@code startZoomAnimation(zoom, 180ms)}
     * when smooth animation is enabled.
     */
    public static boolean setZoomLive(double requestedZoom, boolean smoothAnimation) {
        return !Double.isNaN(setZoomLiveClamped(requestedZoom, smoothAnimation));
    }

    /**
     * Applies a target zoom ratio and returns the exact clamped zoom ratio applied to hardware,
     * or {@link Double#NaN} if the camera controller is not active / rejected the call.
     */
    public static double setZoomLiveClamped(double requestedZoom, boolean smoothAnimation) {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            if (LocketNativeCameraXBridge.hasLiveControl()) {
                float minZ = LocketNativeCameraXBridge.getLiveMinZoom();
                float maxZ = LocketNativeCameraXBridge.getLiveMaxZoom();
                cachedMinZoom = minZ;
                cachedMaxZoom = maxZ;
                double clampedNative = clampZoom(requestedZoom, minZ, maxZ);
                if (LocketNativeCameraXBridge.setZoomRatio((float) clampedNative)) {
                    cachedCurrentZoom = clampedNative;
                    lastZoomCommandUptimeMs = System.currentTimeMillis();
                    return clampedNative;
                }
            }
            double clampedOffline = clampZoom(requestedZoom, cachedMinZoom, cachedMaxZoom);
            cachedCurrentZoom = clampedOffline;
            lastZoomCommandUptimeMs = System.currentTimeMillis();
            return Double.NaN;
        }
        refreshLiveZoomBounds(controller);
        double clamped = clampZoom(requestedZoom, cachedMinZoom, cachedMaxZoom);
        try {
            if (smoothAnimation && isMainLooperThread()) {
                try {
                    Method anim = AuroraReflectCache.findPublicMethod(
                            controller.getClass(), "startZoomAnimation", double.class, double.class);
                    if (anim != null) {
                        anim.invoke(controller, clamped, DEFAULT_ZOOM_ANIM_DURATION_MS);
                        cachedCurrentZoom = clamped;
                        lastZoomCommandUptimeMs = System.currentTimeMillis();
                        LocketPatchesLogger.info("ZoomPicker", "Animated zoom -> " + formatZoomFactor(clamped)
                                + " (bounds=" + formatZoomFactor(cachedMinZoom) + ".." + formatZoomFactor(cachedMaxZoom) + ")");
                        return clamped;
                    }
                } catch (Throwable ignored) {
                    // Fall through to setZoom(double).
                }
            }
            Method setZoom = AuroraReflectCache.findPublicMethod(controller.getClass(), "setZoom", double.class);
            if (setZoom == null) {
                return Double.NaN;
            }
            setZoom.invoke(controller, clamped);
            cachedCurrentZoom = clamped;
            lastZoomCommandUptimeMs = System.currentTimeMillis();
            LocketPatchesLogger.info("ZoomPicker", "Set zoom -> " + formatZoomFactor(clamped));
            return clamped;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("ZoomPicker", "setZoom failed: " + t.getMessage());
            return Double.NaN;
        }
    }

    /** Polls live zoom ratio & bounds from VisionCamera 5 (used when Quick Zoom Bar is open). */
    public static double pollLiveZoom() {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            return cachedCurrentZoom;
        }
        refreshLiveZoomBounds(controller);
        if ((System.currentTimeMillis() - lastZoomCommandUptimeMs) >= 350L) {
            double zoom = invokeDouble(controller, "getZoom", cachedCurrentZoom);
            if (!Double.isNaN(zoom) && zoom > 0.05d) {
                cachedCurrentZoom = zoom;
            }
        }
        return cachedCurrentZoom;
    }

    private static void refreshLiveZoomBounds(Object controller) {
        double minZ = invokeDouble(controller, "getMinZoom", -1d);
        double maxZ = invokeDouble(controller, "getMaxZoom", -1d);
        if (!Double.isNaN(minZ) && minZ > 0.05d && !Double.isNaN(maxZ) && maxZ > 1.0d && maxZ > minZ) {
            cachedMinZoom = minZ;
            cachedMaxZoom = maxZ;
        }
    }

    /** Applies LED torch strength (10..100%) mapped cleanly to hardware levels {@code [min..max]}. */
    public static boolean setTorchStrengthLive(int strengthPct, boolean enable) {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            torchTestActive = false;
            return false;
        }
        int clampedPct = Math.max(10, Math.min(100, strengthPct));
        try {
            if (!enable) {
                setTorchEnum(controller, "OFF");
                torchTestActive = false;
                return true;
            }
            if (cachedSupportsTorchStrength && cachedMaxTorchStrength > 1.0d) {
                double hwLevel = mapTorchPercentToHardwareLevel(
                        clampedPct, cachedMinTorchStrength, cachedMaxTorchStrength);
                try {
                    Method m = AuroraReflectCache.findPublicMethod(
                            controller.getClass(), "enableTorchWithStrength", double.class);
                    if (m != null) {
                        m.invoke(controller, hwLevel);
                        torchTestActive = true;
                        LocketPatchesLogger.info("CameraHardwarePro",
                                "LED torch strength set to " + clampedPct + "% (hwLevel=" + (int) hwLevel
                                        + "/" + (int) cachedMaxTorchStrength + ")");
                        return true;
                    }
                } catch (Throwable ignored) {
                    // Fall back to standard ON enum.
                }
            }
            setTorchEnum(controller, "ON");
            torchTestActive = true;
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraHardwarePro", "Torch control failed: " + t.getMessage());
            torchTestActive = false;
            return false;
        }
    }

    /**
     * DEX entry hook on VisionCamera 5's {@code setTorchMode(TorchMode)}.
     * When LED torch is turned ON while Night Boost &amp; Optical Pro is active on Android 13+
     * dimmable hardware ({@code maxTorchStrength > 1}), maps {@link LocketPatchOption#OPTICAL_TORCH_STRENGTH_PCT}
     * into the valid integer range {@code [minTorchStrength, maxTorchStrength]} and invokes
     * {@code enableTorchWithStrength(double)}, returning its exact {@code Promise} (never a non-Promise
     * sentinel). Returns {@code null} to fall through cleanly to stock {@code setTorchMode}.
     */
    public static Object interceptTorchMode(Object controller, Object torchModeEnum) {
        if (controller == null || torchModeEnum == null) {
            return null;
        }
        if (Boolean.TRUE.equals(TORCH_INTERCEPT_REENTRANT.get())) {
            return null;
        }
        String modeName = String.valueOf(torchModeEnum);
        if ("OFF".equalsIgnoreCase(modeName)) {
            torchTestActive = false;
            return null;
        }
        if (!"ON".equalsIgnoreCase(modeName)) {
            return null;
        }
        if (!isNightBoostOpticalActive() || !cachedSupportsTorchStrength || cachedMaxTorchStrength <= 1.0d) {
            return null;
        }
        int pct = LocketPatchesSettings.getOptionInt(LocketPatchOption.OPTICAL_TORCH_STRENGTH_PCT);
        int clampedPct = Math.max(10, Math.min(100, pct));
        double hwLevel = mapTorchPercentToHardwareLevel(
                clampedPct, cachedMinTorchStrength, cachedMaxTorchStrength);
        TORCH_INTERCEPT_REENTRANT.set(Boolean.TRUE);
        try {
            Method m = AuroraReflectCache.findPublicMethod(
                    controller.getClass(), "enableTorchWithStrength", double.class);
            Object res = m != null ? m.invoke(controller, hwLevel) : null;
            if (res == null) {
                return null;
            }
            LocketPatchesLogger.info("CameraHardwarePro",
                    "Intercepted setTorchMode(ON) -> enableTorchWithStrength(" + clampedPct
                            + "%, hwLevel=" + (int) hwLevel + "/" + (int) cachedMaxTorchStrength + ")");
            return res;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraHardwarePro",
                    "interceptTorchMode fallback to stock: " + t.getMessage());
            return null;
        } finally {
            TORCH_INTERCEPT_REENTRANT.remove();
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setTorchEnum(Object controller, String enumName) throws Exception {
        TORCH_INTERCEPT_REENTRANT.set(Boolean.TRUE);
        try {
            ClassLoader cl = controller.getClass().getClassLoader();
            Class<?> enumCls = AuroraReflectCache.findClass(cl, TORCH_MODE_CLASS);
            if (enumCls == null) {
                throw new ClassNotFoundException(TORCH_MODE_CLASS);
            }
            Object val = Enum.valueOf((Class<Enum>) enumCls, enumName);
            Method m = AuroraReflectCache.findPublicMethod(controller.getClass(), "setTorchMode", enumCls);
            if (m != null) {
                m.invoke(controller, val);
            }
        } finally {
            TORCH_INTERCEPT_REENTRANT.remove();
        }
    }

    /**
     * Locks or unlocks current sensor Exposure (AE) and Focus (AF) live on the active camera.
     * VisionCamera 5 Android throws {@code java.lang.Error} from {@code lockCurrentExposure/Focus};
     * uses its real CameraX metering-lock API: {@code focusTo(centerPoint, FocusOptions(LOCKED, [AE, AF], NULL))}.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean toggleAeAfLock() {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            aeAfLocked = false;
            return false;
        }
        try {
            if (!aeAfLocked) {
                if (lockAeAfViaFocusTo(controller)) {
                    aeAfLocked = true;
                    LocketPatchesLogger.info("CameraHardwarePro", "Locked AE/AF via VisionCamera focusTo(LOCKED)");
                    return true;
                }
                return false;
            } else {
                invokeZeroArg(controller, "resetFocus");
                aeAfLocked = false;
                LocketPatchesLogger.info("CameraHardwarePro", "Unlocked AE/AF (returned to continuous AF)");
                return true;
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("CameraHardwarePro", "AE/AF lock toggle failed: " + t.getMessage());
            return false;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean lockAeAfViaFocusTo(Object controller) throws Exception {
        Object previewView = LocketCameraProController.getActivePreviewView();
        if (previewView == null) {
            return false;
        }
        double cxDp = 180.0d;
        double cyDp = 180.0d;
        try {
            Object rawView = invokeZeroArg(previewView, "getView");
            if (rawView instanceof android.view.View) {
                android.view.View v = (android.view.View) rawView;
                float density = v.getResources() != null
                        ? Math.max(1f, v.getResources().getDisplayMetrics().density) : 1f;
                if (v.getWidth() > 0 && v.getHeight() > 0) {
                    cxDp = (v.getWidth() * 0.5d) / density;
                    cyDp = (v.getHeight() * 0.5d) / density;
                }
            }
        } catch (Throwable ignored) {
        }
        Method createPt = AuroraReflectCache.findPublicMethod(
                previewView.getClass(), "createMeteringPoint", double.class, double.class, Double.class);
        if (createPt == null) {
            return false;
        }
        Object meteringPoint = createPt.invoke(previewView, cxDp, cyDp, null);
        if (meteringPoint == null) {
            return false;
        }
        ClassLoader cl = controller.getClass().getClassLoader();
        Class<?> focusOptCls = AuroraReflectCache.findClass(cl, FOCUS_OPTIONS_CLASS);
        Class<?> modeCls = AuroraReflectCache.findClass(cl, METERING_MODE_CLASS);
        Class<?> adaptCls = AuroraReflectCache.findClass(cl, SCENE_ADAPTIVENESS_CLASS);
        Class<?> variantCls = AuroraReflectCache.findClass(cl, VARIANT_NULL_DOUBLE_CLASS);
        Class<?> nullCls = AuroraReflectCache.findClass(cl, NULL_TYPE_CLASS);
        if (focusOptCls == null || modeCls == null || adaptCls == null || variantCls == null || nullCls == null) {
            return false;
        }

        Object lockedEnum = Enum.valueOf((Class<Enum>) adaptCls, "LOCKED");
        Object aeEnum = Enum.valueOf((Class<Enum>) modeCls, "AE");
        Object afEnum = Enum.valueOf((Class<Enum>) modeCls, "AF");
        Object modesArr = java.lang.reflect.Array.newInstance(modeCls, 2);
        java.lang.reflect.Array.set(modesArr, 0, aeEnum);
        java.lang.reflect.Array.set(modesArr, 1, afEnum);
        Field nullField = AuroraReflectCache.findPublicField(nullCls, "NULL");
        Method createVariant = AuroraReflectCache.findPublicMethod(variantCls, "create", nullCls);
        if (nullField == null || createVariant == null) {
            return false;
        }
        Object nullSingleton = nullField.get(null);
        Object autoResetNull = createVariant.invoke(null, nullSingleton);

        Object focusOpts = null;
        for (Constructor<?> ctor : focusOptCls.getConstructors()) {
            Class<?>[] pt = ctor.getParameterTypes();
            if (pt.length == 4 && pt[1] == adaptCls && pt[2] == modesArr.getClass() && pt[3] == variantCls) {
                focusOpts = ctor.newInstance(null, lockedEnum, modesArr, autoResetNull);
                break;
            }
        }
        if (focusOpts == null) {
            return false;
        }
        Class<?> mpSpecCls = AuroraReflectCache.findClass(cl, "com.margelo.nitro.camera.HybridMeteringPointSpec");
        Method focusTo = mpSpecCls != null
                ? AuroraReflectCache.findPublicMethod(controller.getClass(), "focusTo", mpSpecCls, focusOptCls)
                : null;
        if (focusTo == null) {
            return false;
        }
        LocketCameraProController.setInternalFocusLockInFlight(true);
        try {
            focusTo.invoke(controller, meteringPoint, focusOpts);
        } finally {
            LocketCameraProController.setInternalFocusLockInFlight(false);
        }
        return true;
    }

    /** Reads live sensor telemetry from VisionCamera 5 Nitro without throwing if camera is closed. */
    public static SensorTelemetry readLiveSensorTelemetry() {
        Object controller = LocketCameraProController.getActiveController();
        if (controller == null) {
            return new SensorTelemetry(
                    0d, 0d, 0d, 0d, cachedCurrentZoom,
                    false, cachedSupportsLowLight, cachedSupportsPhotoHdr,
                    cachedSupportsTorchStrength, aeAfLocked, false
            );
        }
        refreshLiveZoomBounds(controller);
        double iso = invokeDouble(controller, "getIso", 0d);
        double expSec = invokeDouble(controller, "getExposureDuration", 0d);
        double zoom = invokeDouble(controller, "getZoom", cachedCurrentZoom);
        boolean recentCmd = (System.currentTimeMillis() - lastZoomCommandUptimeMs) < 350L;
        if (!recentCmd && zoom > 0.05d && !Double.isNaN(zoom)) {
            cachedCurrentZoom = zoom;
        }
        boolean lowLightNow = invokeBoolean(controller, "isLowLightBoostEnabled", false);
        boolean connected = invokeBoolean(controller, "isConnected", true);
        double aperture = 0d;
        double focalMm = 0d;
        try {
            Object dev = invokeZeroArg(controller, "getDevice");
            if (dev != null) {
                aperture = invokeDouble(dev, "getLensAperture", 0d);
                Object fl = invokeZeroArg(dev, "getFocalLength");
                if (fl instanceof Number) {
                    focalMm = ((Number) fl).doubleValue();
                }
            }
        } catch (Throwable ignored) {
        }
        return new SensorTelemetry(
                iso, expSec, aperture, focalMm, cachedCurrentZoom,
                lowLightNow, cachedSupportsLowLight, cachedSupportsPhotoHdr,
                cachedSupportsTorchStrength, aeAfLocked, connected
        );
    }

    private static void probeCapabilities(Object controller) {
        refreshLiveZoomBounds(controller);
        double curZ = invokeDouble(controller, "getZoom", 1.0d);
        if (!Double.isNaN(curZ) && curZ > 0d) {
            cachedCurrentZoom = curZ;
        }
        try {
            Object dev = invokeZeroArg(controller, "getDevice");
            if (dev != null) {
                cachedSupportsLowLight = invokeBoolean(dev, "getSupportsLowLightBoost", false);
                cachedSupportsTorchStrength = invokeBoolean(dev, "getSupportsTorchStrength", false);
                cachedMinTorchStrength = Math.max(1.0d, invokeDouble(dev, "getMinTorchStrength", 1.0d));
                cachedMaxTorchStrength = Math.max(cachedMinTorchStrength, invokeDouble(dev, "getMaxTorchStrength", 1.0d));
                cachedSupportsPhotoHdr = invokeBoolean(dev, "getSupportsPhotoHDR", false);
                cachedSupportsDistortion = invokeBoolean(dev, "getSupportsDistortionCorrection", false);
                cachedSupportsSmoothAf = invokeBoolean(dev, "getSupportsSmoothAutoFocus", false);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Object invokeZeroArg(Object target, String name) throws Exception {
        Method m = AuroraReflectCache.findPublicMethod(target.getClass(), name);
        if (m == null) {
            throw new NoSuchMethodException(name);
        }
        return m.invoke(target);
    }

    private static double invokeDouble(Object target, String name, double fallback) {
        Object v = AuroraReflectCache.invoke(target, name);
        if (v instanceof Number) {
            double d = ((Number) v).doubleValue();
            return Double.isNaN(d) || Double.isInfinite(d) ? fallback : d;
        }
        return fallback;
    }

    private static boolean invokeBoolean(Object target, String name, boolean fallback) {
        Object v = AuroraReflectCache.invoke(target, name);
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        return fallback;
    }

    // =========================================================================
    // Pure-JVM helpers (unit-tested without Android runtime)
    // =========================================================================

    public static double clampZoom(double requested, double minZoom, double maxZoom) {
        if (Double.isNaN(requested) || Double.isInfinite(requested)) {
            return 1.0d;
        }
        double lo = Math.max(0.25d, Math.min(minZoom, maxZoom));
        double hi = Math.max(lo, Math.max(minZoom, maxZoom));
        if (requested < lo) return lo;
        if (requested > hi) return hi;
        return requested;
    }

    /**
     * Pure-JVM helper for {@link #clampNativeZoomRequest(Object, double)}.
     * Only clamps when {@code maxZoom > 1.0 && maxZoom > minZoom && minZoom > 0.05} so VisionCamera's
     * uninitialized {@code ZoomState} fallback {@code (1.0, 1.0)} never pins zoom to {@code 1x},
     * and compares at {@code float} precision to match CameraX's {@code setZoomRatio(float)} check.
     */
    public static double clampZoomWhenRangeValid(double requested, double minZoom, double maxZoom) {
        if (Double.isNaN(requested) || Double.isInfinite(requested) || requested <= 0.0d) {
            return 1.0d;
        }
        if (Double.isNaN(minZoom) || Double.isNaN(maxZoom)
                || Double.isInfinite(minZoom) || Double.isInfinite(maxZoom)
                || minZoom <= 0.05d || maxZoom <= 1.0d || maxZoom <= minZoom) {
            return requested;
        }
        float minF = (float) minZoom;
        float maxF = (float) maxZoom;
        float reqF = (float) requested;
        if (reqF < minF) {
            return minF;
        }
        if (reqF > maxF) {
            return maxF;
        }
        return requested;
    }

    /**
     * Maps user percentage {@code [10..100]} to VisionCamera 5 / CameraX integer torch strength
     * level {@code [minLevel..maxLevel]} (always {@code >= 1.0}, matching {@code double-to-int}).
     */
    public static double mapTorchPercentToHardwareLevel(int strengthPct, double minLevel, double maxLevel) {
        double lo = Math.max(1.0d, Double.isNaN(minLevel) ? 1.0d : Math.rint(minLevel));
        double hi = Math.max(lo, Double.isNaN(maxLevel) ? lo : Math.rint(maxLevel));
        int pct = Math.max(10, Math.min(100, strengthPct));
        if (hi <= lo) {
            return lo;
        }
        double mapped = lo + (hi - lo) * ((pct - 10.0d) / 90.0d);
        return Math.max(lo, Math.min(hi, Math.rint(mapped)));
    }

    /** Returns the single closest zoom stop index within half-gap tolerance, or {@code -1}. */
    public static int findActiveStopIndex(double[] stops, double currentZoom) {
        if (stops == null || stops.length == 0 || Double.isNaN(currentZoom)) {
            return -1;
        }
        int bestIdx = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < stops.length; i++) {
            double dist = Math.abs(stops[i] - currentZoom);
            if (dist < bestDist) {
                bestDist = dist;
                bestIdx = i;
            }
        }
        if (bestIdx < 0) {
            return -1;
        }
        double tol = 0.22d;
        if (bestIdx > 0) {
            tol = Math.min(tol, Math.abs(stops[bestIdx] - stops[bestIdx - 1]) * 0.45d);
        }
        if (bestIdx + 1 < stops.length) {
            tol = Math.min(tol, Math.abs(stops[bestIdx + 1] - stops[bestIdx]) * 0.45d);
        }
        return bestDist <= Math.max(0.05d, tol) ? bestIdx : -1;
    }

    /** Parses comma-separated zoom stops into a deduplicated ascending array (shared with Settings parser). */
    public static double[] parseQuickZoomStops(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return FALLBACK_QUICK_STOPS.clone();
        }
        try {
            List<Double> parsed = LocketZoomStopsParser.parseStops(raw);
            if (parsed != null && !parsed.isEmpty()) {
                int cap = Math.min(6, parsed.size());
                double[] arr = new double[cap];
                for (int i = 0; i < cap; i++) {
                    arr[i] = parsed.get(i).doubleValue();
                }
                return arr;
            }
        } catch (IllegalArgumentException ignored) {
            // Fall through to lenient parser below.
        }
        List<Double> out = new ArrayList<>();
        String[] parts = raw.split("[,;\\s]+");
        for (String p : parts) {
            String t = p.trim().toLowerCase(Locale.US).replace("x", "").replace("×", "");
            if (t.isEmpty()) {
                continue;
            }
            try {
                double v = Double.parseDouble(t);
                if (!Double.isNaN(v) && !Double.isInfinite(v) && v >= 0.3d && v <= 20.0d) {
                    double rounded = Math.round(v * 10.0d) / 10.0d;
                    if (!out.contains(rounded)) {
                        out.add(rounded);
                    }
                    if (out.size() >= 8) {
                        break;
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (out.isEmpty()) {
            return FALLBACK_QUICK_STOPS.clone();
        }
        java.util.Collections.sort(out);
        double[] arr = new double[out.size()];
        for (int i = 0; i < out.size(); i++) {
            arr[i] = out.get(i);
        }
        return arr;
    }

    /** Formats a zoom factor cleanly: {@code 0.5 -> "0.5×"}, {@code 1.0 -> "1×"}, {@code 2.5 -> "2.5×"}. */
    public static String formatZoomFactor(double zoom) {
        double rounded = Math.round(zoom * 10.0d) / 10.0d;
        if (Math.abs(rounded - Math.rint(rounded)) < 0.01d) {
            return ((int) Math.rint(rounded)) + "\u00D7";
        }
        return String.format(Locale.US, "%.1f\u00D7", rounded);
    }

    /** Formats exposure duration in seconds as classic DSLR shutter notation (e.g. {@code 1/125s}). */
    public static String formatShutterSpeed(double seconds) {
        if (Double.isNaN(seconds) || seconds <= 0d) {
            return "--";
        }
        if (seconds >= 0.5d) {
            return String.format(Locale.US, "%.1fs", seconds);
        }
        int denom = Math.max(1, (int) Math.round(1.0d / seconds));
        return "1/" + denom + "s";
    }

    /** Formats compact single-line telemetry HUD text for the camera viewfinder top strip. */
    public static String formatTelemetryStrip(SensorTelemetry t) {
        if (t == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(64);
        if (t.iso > 0d) {
            sb.append("ISO ").append(Math.round(t.iso));
        }
        if (t.exposureDurationSec > 0d) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append(formatShutterSpeed(t.exposureDurationSec));
        }
        if (t.aperture > 0d) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append(String.format(Locale.US, "f/%.1f", t.aperture));
        }
        if (t.focalLengthMm > 0d) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append(String.format(Locale.US, "%.0fmm", t.focalLengthMm));
        }
        if (t.zoom > 0d) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append(formatZoomFactor(t.zoom));
        }
        if (t.iso <= 0d && t.exposureDurationSec <= 0d && sb.length() > 0) {
            sb.append(LocketI18n.tr(" \u2022 TỰ ĐỘNG", " \u2022 AUTO"));
        }
        if (t.lowLightEnabled) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append("NIGHT");
        }
        if (t.aeAfLocked) {
            if (sb.length() > 0) sb.append(" \u2022 ");
            sb.append("AE/AF");
        }
        if (sb.length() == 0) {
            return formatZoomFactor(t.zoom) + LocketI18n.tr(" \u2022 TỰ ĐỘNG", " \u2022 AUTO");
        }
        return sb.toString();
    }
}
