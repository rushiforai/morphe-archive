/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Drives Locket's native Compose zoom button (Lhb2;.a) with custom zoom stops and zero polling.

package me.toidicakhia.extension.locket.camera;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;

@SuppressWarnings("unused")
public final class LocketZoomPicker {

    public static final class ZoomStep {
        public final boolean useUltrawideLens;
        public final float displayRatio;
        public final float targetRatio;

        public ZoomStep(boolean useUltrawideLens, float displayRatio, float targetRatio) {
            this.useUltrawideLens = useUltrawideLens;
            this.displayRatio = displayRatio;
            this.targetRatio = targetRatio;
        }
    }

    interface ClickAdapter {
        Object wrap(Object rawOnClick);

        boolean isWrapped(Object candidate);
    }

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static final String TAG = "LocketZoomPicker";
    static final float[] OPTIONS = {0.5f, 1.0f, 2.0f, 3.0f};
    private static final float EPSILON = 0.01f;
    private static final long PENDING_RATIO_MS = 500L;
    private static final long POST_EXIT_ZOOM_DELAY_MS = 250L;

    private static final Object WRAPPER_LOCK = new Object();
    // Values are WeakReferences so wrapper->delegate->key never pins stock lambdas in memory.
    private static final WeakHashMap<Object, WeakReference<Object>> CLICK_WRAPPERS = new WeakHashMap<>();

    private static volatile ClickAdapter clickAdapterForTest;
    private static volatile float lastAppliedRatio = Float.NaN;
    private static volatile Boolean pendingUltrawideBound;
    private static volatile long lastTapUptimeMs;
    private static volatile boolean hasFacing;
    private static volatile boolean lastFrontFacing;
    private static volatile boolean recordingActive;
    private static volatile boolean reviewOrBusy;
    private static volatile Runnable pendingPostExitZoom;

    private static volatile boolean kotlinUnitResolved;
    private static volatile Object cachedKotlinUnit;

    private LocketZoomPicker() {}

    public static float[] tapStops() {
        if (LocketSettings.ZOOM_TAP_STOPS.isApplied() && !LocketSettings.isPaused()) {
            List<Float> custom = LocketSettings.getZoomTapStopsList();
            if (!custom.isEmpty()) {
                float[] stops = new float[custom.size()];
                for (int i = 0; i < custom.size(); i++) {
                    stops[i] = custom.get(i);
                }
                return stops;
            }
        }
        return OPTIONS;
    }

    /**
     * Triggers an immediate native Compose recomposition of {@code Lxk2;.a} and {@code Lhb2;.a}
     * (called on Master Pause toggle or zoom state changes).
     */
    public static void refresh() {
        if (LocketSettings.isPaused()) {
            cancelPendingPostExitZoom();
            lastAppliedRatio = Float.NaN;
            pendingUltrawideBound = null;
        }
        LocketComposeBridge.notifyCameraChanged();
    }

    // -------------------------------------------------------------------------
    // Native Compose Hooks (Lxk2;.a visibility & Lhb2;.a state / mode / click)
    // -------------------------------------------------------------------------

    /**
     * Widens {@code Lxk2;.a}'s stock zoom button visibility predicate ({@code minZoom < 1.0 &&
     * !cameraFailed}) so stock {@code Lhb2;.a} shows on every device with zoom stops whenever the
     * viewfinder controls are active, falling back to {@code stockShowZoom} when paused.
     */
    public static boolean shouldShowNativeZoomButton(boolean stockShowZoom, Object captureUi) {
        LocketComposeBridge.observeCameraTick();
        updateCaptureSnapshot(captureUi);
        if (LocketSettings.isPaused()) {
            return stockShowZoom;
        }
        return !(LocketSettings.HIDE_CORNER_ZOOM.isApplied() && LocketSettings.HIDE_CORNER_ZOOM.get())
                && !isCameraFailed(captureUi) && tapStops().length > 0;
    }

    /**
     * Keeps the native zoom chip enabled during video recording when the user opted in.
     * Stock {@code Lhb2.a} receives false while recording via {@code wm2.m}; {@code hi9.a}
     * uses that flag to disable the chip's press handler and dim it. In Locket 2.6.2
     * {@code wm2.m} is the recording flag (sm2.a maps it to camera_capture_stop_recording).
     */
    public static boolean resolveNativeEnabled(boolean stockEnabled) {
        if (LocketSettings.isPaused()) {
            return stockEnabled;
        }
        return shouldEnableNativeZoom(stockEnabled,
                LocketSettings.ZOOM_WHILE_RECORDING.isApplied(),
                LocketSettings.ZOOM_WHILE_RECORDING.get(), recordingActive, reviewOrBusy);
    }

    static boolean shouldEnableNativeZoom(boolean stockEnabled, boolean patchApplied, boolean settingEnabled,
            boolean recording, boolean busyOrReview) {
        if (stockEnabled) {
            return true;
        }
        if (!patchApplied || !settingEnabled) {
            return false;
        }
        return recording && !busyOrReview;
    }

    private static void updateCaptureSnapshot(Object captureUi) {
        if (captureUi == null) {
            recordingActive = false;
            reviewOrBusy = false;
            return;
        }
        try {
            Class<?> cls = captureUi.getClass();
            recordingActive = readBoolean(cls, captureUi, "m");
            reviewOrBusy = readBoolean(cls, captureUi, "a")
                    || readBoolean(cls, captureUi, "d")
                    || readBoolean(cls, captureUi, "n");
        } catch (Throwable ignored) {
            recordingActive = false;
            reviewOrBusy = false;
        }
    }

    private static boolean readBoolean(Class<?> cls, Object target, String name) {
        try {
            ReflectField field = Reflect.findDeclaredField(cls, name);
            return field != null && field.getType() == boolean.class && field.getBoolean(target);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Resolves the {@code Lcb2;} zoom state passed into stock {@code Lhb2;.a}, substituting the
     * effective/pending display ratio so Locket's native Compose text label stays synced across
     * custom zoom stops and standalone ultrawide transitions with zero polling.
     */
    public static Object resolveNativeZoomState(Object rawZoomState) {
        LocketComposeBridge.observeCameraTick();
        if (rawZoomState == null || LocketSettings.isPaused()) {
            return rawZoomState;
        }
        boolean frontFacing = LocketCameraControls.isFrontFacing();
        noteFacing(frontFacing);
        float[] parsed = readZoomStateFields(rawZoomState);
        if (parsed == null) {
            return rawZoomState;
        }
        float display = computeEffectiveDisplayRatio(frontFacing, parsed[2]);
        if (Float.isNaN(display) || display <= 0f || Math.abs(display - parsed[2]) <= EPSILON) {
            return rawZoomState;
        }
        Object updated = createZoomState(rawZoomState.getClass(), parsed[0], parsed[1], display);
        return updated != null ? updated : rawZoomState;
    }

    /**
     * Keeps stock {@code Lhb2;.a} in numeric text mode ({@code "1x"}, {@code "2x"}, etc.) while
     * active, preserving stock icon mode when Master Pause is enabled.
     */
    public static boolean resolveNativeIconMode(boolean stockIconMode) {
        return LocketSettings.isPaused() ? stockIconMode : false;
    }

    /**
     * Wraps {@code Lhb2;.a}'s {@code p5} ({@code Function0 onClick}) with a cached direct
     * {@code Function0} cycling {@link #tapStops()}, preserving Compose skip-equality.
     */
    public static Object wrapNativeZoomClick(Object rawOnClick, Object rawZoomState) {
        if (rawOnClick == null || LocketSettings.isPaused()) {
            return rawOnClick;
        }
        ClickAdapter adapter = resolveClickAdapter();
        if (adapter.isWrapped(rawOnClick)) {
            return rawOnClick;
        }
        synchronized (WRAPPER_LOCK) {
            WeakReference<Object> cachedRef = CLICK_WRAPPERS.get(rawOnClick);
            Object cached = cachedRef != null ? cachedRef.get() : null;
            if (cached != null) {
                return cached;
            }
            try {
                Object wrapped = adapter.wrap(rawOnClick);
                if (wrapped == null || wrapped == rawOnClick) {
                    return rawOnClick;
                }
                CLICK_WRAPPERS.put(rawOnClick, new WeakReference<>(wrapped));
                return wrapped;
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Failed wrapping native zoom click", error);
                return rawOnClick;
            }
        }
    }

    static void setClickAdapterForTest(ClickAdapter adapter) {
        clickAdapterForTest = adapter;
        synchronized (WRAPPER_LOCK) {
            CLICK_WRAPPERS.clear();
        }
    }

    static void resetStateForTest() {
        cancelPendingPostExitZoom();
        lastAppliedRatio = Float.NaN;
        pendingUltrawideBound = null;
        lastTapUptimeMs = 0L;
        hasFacing = false;
        lastFrontFacing = false;
        recordingActive = false;
        reviewOrBusy = false;
        synchronized (WRAPPER_LOCK) {
            CLICK_WRAPPERS.clear();
        }
        clickAdapterForTest = null;
    }

    private static ClickAdapter resolveClickAdapter() {
        ClickAdapter override = clickAdapterForTest;
        return override != null ? override : KotlinZoomClickAdapter.INSTANCE;
    }

    private static void cancelPendingPostExitZoom() {
        Runnable pending = pendingPostExitZoom;
        pendingPostExitZoom = null;
        if (pending != null) {
            try {
                MainHandlerHolder.INSTANCE.removeCallbacks(pending);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void noteFacing(boolean frontFacing) {
        if (hasFacing && lastFrontFacing != frontFacing) {
            cancelPendingPostExitZoom();
            lastAppliedRatio = Float.NaN;
            pendingUltrawideBound = null;
        }
        hasFacing = true;
        lastFrontFacing = frontFacing;
    }

    static void cycleToNext() {
        applyStop(Float.NaN);
    }

    static boolean supportsStop(float ratio) {
        boolean front = LocketCameraControls.isFrontFacing();
        if (!front && LocketCameraControls.isStandaloneUltrawide() && ratio == .5f) return true;
        float min = LocketCameraZoom.capturedMinZoom(front);
        float max = LocketCameraZoom.capturedMaxZoom(front);
        if (Float.isNaN(min) || Float.isNaN(max)) {
            min = LocketCameraControls.zoomMinRatio();
            max = LocketCameraControls.zoomMaxRatio();
        }
        return ratio >= min && ratio <= max;
    }

    static float displayedRatio() {
        boolean front = LocketCameraControls.isFrontFacing();
        return computeEffectiveDisplayRatio(front, basisRatio(front));
    }

    static void applyStop(float requested) {
        if (!Float.isNaN(requested) && (!supportsStop(requested)
                || !LocketCameraControls.isControlsVisible() || LocketSettings.isPaused())) return;
        cancelPendingPostExitZoom();
        boolean frontFacing = LocketCameraControls.isFrontFacing();
        noteFacing(frontFacing);
        boolean standalone = !frontFacing && LocketCameraControls.isStandaloneUltrawide();
        boolean actualUwBound = !frontFacing && LocketCameraControls.isUltrawideBound();
        boolean rapidTap = uptimeMsSafe() - lastTapUptimeMs <= PENDING_RATIO_MS;
        boolean effectiveUwBound =
                (rapidTap && pendingUltrawideBound != null) ? pendingUltrawideBound.booleanValue() : actualUwBound;

        float minZoom = LocketCameraZoom.capturedMinZoom(frontFacing);
        float maxZoom = LocketCameraZoom.capturedMaxZoom(frontFacing);
        if (Float.isNaN(minZoom) || Float.isNaN(maxZoom) || minZoom <= 0f || maxZoom <= 0f) {
            minZoom = LocketCameraControls.zoomMinRatio();
            maxZoom = LocketCameraControls.zoomMaxRatio();
        }
        float basis = basisRatio(frontFacing);
        ZoomStep step = nextStep(basis, minZoom, maxZoom, standalone, effectiveUwBound,
                Float.isNaN(requested) ? tapStops() : new float[] {requested});
        if (!Float.isNaN(requested) && standalone && effectiveUwBound && requested < 1f) return;
        if (step == null) {
            LocketLogger.d(TAG, "Zoom button has no ratio in the captured range");
            return;
        }
        if (step.useUltrawideLens && !effectiveUwBound) {
            if (LocketCameraControls.invokeStockZoomToggle()) {
                lastAppliedRatio = step.displayRatio;
                pendingUltrawideBound = Boolean.TRUE;
                lastTapUptimeMs = uptimeMsSafe();
                LocketComposeBridge.notifyCameraChanged();
            } else {
                LocketLogger.d(TAG, "Zoom button could not toggle standalone ultrawide lens");
            }
            return;
        }
        if (!step.useUltrawideLens && effectiveUwBound) {
            if (LocketCameraControls.invokeStockZoomToggle()) {
                lastAppliedRatio = step.targetRatio;
                pendingUltrawideBound = Boolean.FALSE;
                lastTapUptimeMs = uptimeMsSafe();
                LocketComposeBridge.notifyCameraChanged();
                if (step.targetRatio > 1.0f + EPSILON) {
                    final float targetAfterExit = step.targetRatio;
                    final Runnable runnable = new Runnable() {
                        @Override
                        public void run() {
                            if (pendingPostExitZoom == this) {
                                pendingPostExitZoom = null;
                            }
                            if (!LocketSettings.isPaused()
                                    && !LocketCameraControls.isFrontFacing()
                                    && !LocketCameraControls.isUltrawideBound()) {
                                LocketCameraZoom.applyRatio(targetAfterExit, false);
                                LocketComposeBridge.notifyCameraChanged();
                            }
                        }
                    };
                    pendingPostExitZoom = runnable;
                    try {
                        MainHandlerHolder.INSTANCE.postDelayed(runnable, POST_EXIT_ZOOM_DELAY_MS);
                    } catch (Throwable ignored) {
                    }
                }
            } else {
                LocketLogger.d(TAG, "Zoom button could not exit standalone ultrawide lens");
            }
            return;
        }
        if (LocketCameraZoom.applyRatio(step.targetRatio, frontFacing)) {
            lastAppliedRatio = step.displayRatio;
            pendingUltrawideBound = null;
            lastTapUptimeMs = uptimeMsSafe();
            LocketComposeBridge.notifyCameraChanged();
        } else {
            LocketLogger.d(TAG, "Zoom button has no usable controller (front=" + frontFacing + ")");
        }
    }

    private static float basisRatio(boolean frontFacing) {
        float current = LocketCameraZoom.currentRatio(frontFacing);
        if (Float.isNaN(current)) {
            current = LocketCameraControls.zoomRatio();
        }
        if (!Float.isNaN(lastAppliedRatio)) {
            if (Float.isNaN(current)) {
                return lastAppliedRatio;
            }
            boolean rapidTap = uptimeMsSafe() - lastTapUptimeMs <= PENDING_RATIO_MS;
            // 🐉 zoom-picker-95d1a2
            if (rapidTap && Math.abs(current - lastAppliedRatio) > EPSILON) {
                return lastAppliedRatio;
            }
        }
        return Float.isNaN(current) ? 1.0f : current;
    }

    private static float computeEffectiveDisplayRatio(boolean frontFacing, float stockRatio) {
        boolean standaloneUwBound =
                !frontFacing && LocketCameraControls.isStandaloneUltrawide() && LocketCameraControls.isUltrawideBound();
        long elapsed = uptimeMsSafe() - lastTapUptimeMs;
        if (pendingUltrawideBound != null) {
            if (standaloneUwBound == pendingUltrawideBound.booleanValue()) {
                pendingUltrawideBound = null;
            } else if (elapsed <= PENDING_RATIO_MS) {
                return !Float.isNaN(lastAppliedRatio) ? lastAppliedRatio : stockRatio;
            } else {
                pendingUltrawideBound = null;
            }
        }
        float current = LocketCameraZoom.currentRatio(frontFacing);
        if (Float.isNaN(current)) {
            current = stockRatio;
        }
        float display;
        if (standaloneUwBound) {
            float raw = (Float.isNaN(current) || current <= 0f) ? 1.0f : current;
            display = 0.5f * raw;
        } else {
            display = current;
        }
        if (!Float.isNaN(lastAppliedRatio) && Math.abs(display - lastAppliedRatio) > EPSILON) {
            if (elapsed <= PENDING_RATIO_MS) {
                return lastAppliedRatio;
            }
            lastAppliedRatio = Float.NaN;
        }
        return display;
    }

    private static long uptimeMsSafe() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    private static boolean isCameraFailed(Object captureUi) {
        if (captureUi == null) {
            return false;
        }
        try {
            Class<?> cls = captureUi.getClass();
            ReflectField field = Reflect.findDeclaredField(cls, "j");
            return field != null && field.getType() == boolean.class && field.getBoolean(captureUi);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float[] readZoomStateFields(Object zoomState) {
        try {
            Class<?> cls = zoomState.getClass();
            ReflectField a = Reflect.declaredField(cls, "a");
            ReflectField b = Reflect.declaredField(cls, "b");
            ReflectField c = Reflect.declaredField(cls, "c");
            return new float[] {a.getFloat(zoomState), b.getFloat(zoomState), c.getFloat(zoomState)};
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object createZoomState(Class<?> cls, float min, float max, float ratio) {
        try {
            ReflectConstructor ctor = Reflect.constructor(cls, float.class, float.class, float.class);
            return ctor.newInstance(min, max, ratio);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Lazy-loaded production adapter implementing {@code kotlin.jvm.functions.Function0} directly
     * with zero {@code java.lang.reflect.Proxy} overhead.
     */
    private static final class KotlinZoomClickAdapter implements ClickAdapter {
        static final ClickAdapter INSTANCE = new KotlinZoomClickAdapter();

        @Override
        @SuppressWarnings("unchecked")
        public Object wrap(Object rawOnClick) {
            if (!(rawOnClick instanceof kotlin.jvm.functions.Function0)) {
                return rawOnClick;
            }
            return new ZoomClickFunction0((kotlin.jvm.functions.Function0<Object>) rawOnClick);
        }

        @Override
        public boolean isWrapped(Object candidate) {
            return candidate instanceof ZoomClickFunction0;
        }
    }

    private static final class ZoomClickFunction0 implements kotlin.jvm.functions.Function0<Object> {
        final kotlin.jvm.functions.Function0<Object> delegate;

        ZoomClickFunction0(kotlin.jvm.functions.Function0<Object> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke() {
            if (LocketSettings.isPaused()) {
                return delegate.invoke();
            }
            cycleToNext();
            return resolveKotlinUnit();
        }
    }

    private static Object resolveKotlinUnit() {
        if (kotlinUnitResolved) {
            return cachedKotlinUnit;
        }
        Object resolved = null;
        try {
            Class<?> unitClass = Reflect.loadClass("kotlin.Unit");
            for (String fieldName : new String[] {"a", "INSTANCE"}) {
                try {
                    ReflectField f = Reflect.declaredField(unitClass, fieldName);
                    if (f.isStatic() && unitClass.isAssignableFrom(f.getType())) {
                        resolved = f.get(null);
                        if (resolved != null) {
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        cachedKotlinUnit = resolved;
        kotlinUnitResolved = true;
        return resolved;
    }

    // -------------------------------------------------------------------------
    // Pure Zoom Stepping & Formatting Logic
    // -------------------------------------------------------------------------

    static String formatContentDescription(String ratioText) {
        if (ratioText == null || ratioText.isEmpty()) {
            return "Zoom";
        }
        return "Zoom " + ratioText;
    }

    public static ZoomStep nextStep(float current, float minZoom, float maxZoom, boolean standaloneUltrawide,
            boolean ultrawideBound, float[] stops) {
        if (stops == null || stops.length == 0) {
            return null;
        }
        float[] sorted = Arrays.copyOf(stops, stops.length);
        Arrays.sort(sorted);
        boolean knownRange = maxZoom > 0f && minZoom > 0f && maxZoom >= minZoom;
        boolean useStandaloneBranch =
                standaloneUltrawide && (ultrawideBound || !knownRange || minZoom >= 1.0f - EPSILON);

        if (useStandaloneBranch && ultrawideBound) {
            for (float option : sorted) {
                if (option >= 1.0f - EPSILON) {
                    return new ZoomStep(false, option, option);
                }
            }
            return new ZoomStep(false, 1.0f, 1.0f);
        }

        if (useStandaloneBranch) {
            List<ZoomStep> candidates = new ArrayList<>(sorted.length);
            boolean addedUltrawide = false;
            for (float option : sorted) {
                if (option < 1.0f - EPSILON) {
                    if (!addedUltrawide) {
                        candidates.add(new ZoomStep(true, option, option));
                        addedUltrawide = true;
                    }
                    continue;
                }
                if (knownRange && (option < minZoom - EPSILON || option > maxZoom + EPSILON)) {
                    continue;
                }
                if (!containsRatio(candidates, option)) {
                    candidates.add(new ZoomStep(false, option, option));
                }
            }
            if (candidates.isEmpty()) {
                return null;
            }
            for (ZoomStep step : candidates) {
                if (Float.isNaN(current) || (!step.useUltrawideLens && step.targetRatio > current + EPSILON)) {
                    return step;
                }
            }
            return candidates.get(0);
        }

        boolean hasLogicalUltrawide = knownRange && minZoom < 1.0f - EPSILON;
        List<ZoomStep> candidates = new ArrayList<>(sorted.length);
        for (float option : sorted) {
            float effective = option;
            if (knownRange) {
                if (effective > maxZoom + EPSILON) {
                    continue;
                }
                if (effective < minZoom - EPSILON) {
                    if (hasLogicalUltrawide && effective < 1.0f - EPSILON) {
                        effective = minZoom;
                    } else {
                        continue;
                    }
                }
            }
            if (!containsRatio(candidates, effective)) {
                candidates.add(new ZoomStep(false, effective, effective));
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        for (ZoomStep step : candidates) {
            if (Float.isNaN(current) || step.targetRatio > current + EPSILON) {
                return step;
            }
        }
        return candidates.get(0);
    }

    private static boolean containsRatio(List<ZoomStep> steps, float ratio) {
        for (int i = 0; i < steps.size(); i++) {
            ZoomStep existing = steps.get(i);
            if (!existing.useUltrawideLens && Math.abs(existing.targetRatio - ratio) <= EPSILON) {
                return true;
            }
        }
        return false;
    }

    static float nextRatio(float current, float minZoom, float maxZoom, float[] stops) {
        ZoomStep step = nextStep(current, minZoom, maxZoom, false, false, stops);
        return step != null ? step.targetRatio : Float.NaN;
    }

    static float nextRatio(float current, float minZoom, float maxZoom) {
        return nextRatio(current, minZoom, maxZoom, tapStops());
    }

    static String formatRatioNumber(float ratio) {
        String formatted = String.format(Locale.US, "%.1f", ratio);
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted;
    }

    static String formatRatio(float ratio) {
        return formatRatioNumber(ratio) + "x";
    }
}
