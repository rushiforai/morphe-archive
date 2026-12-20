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
// Handles Always-on flash (hold icon) with CameraX torch and front camera brightness boost.

package me.toidicakhia.extension.locket.camera;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Adds a long-press continuous torch / front brightness boost mode to Locket's top-left viewfinder
 * flash button.
 *
 * <ul>
 *   <li>Short tap when idle: toggles stock capture flash ({@code OFF <-> ON}).</li>
 *   <li>Hold on rear camera: latches CameraX {@code enableTorch(true)} ({@code Ls02.i(Z)}) across
 *       live preview, capture, and video recording.</li>
 *   <li>Hold on front camera (when {@link LocketSettings#TORCH_FRONT_BRIGHTNESS_BOOST} is enabled):
 *       latches {@code WindowManager.LayoutParams.screenBrightness = 1.0f} and restores the exact
 *       prior window brightness on exit.</li>
 *   <li>Short tap when latched: turns {@code TORCH} off in one tap without toggling stock flash.</li>
 *   <li>Safety cleanup: always turns off hardware LED and restores window brightness on Capture
 *       Review ({@code Lhm2.a == true}), rear/front flip, leaving the camera viewfinder (History /
 *       Chat / Settings), {@code onActivityPaused}, and Master Pause.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketAlwaysOnFlash {

    public enum FlashState {
        OFF,
        ON,
        TORCH
    }

    public enum TapOutcome {
        TORCH_DISMISSED,
        STOCK_FLASH_TOGGLED
    }

    public static final int MIN_HOLD_DELAY_MS = 200;
    public static final int MAX_HOLD_DELAY_MS = 1000;
    public static final int DEFAULT_HOLD_DELAY_MS = 350;

    static final int COLOR_TORCH_CIRCLE = 0xFFFFB800;
    static final int COLOR_TORCH_BOLT = 0xFF000000;

    static final float PREVIEW_INSET_DP = 24f;
    static final float TOUCH_TARGET_DP = 48f;
    static final float BUTTON_DIAMETER_DP = 34f;
    static final float TARGET_INSET_DP = PREVIEW_INSET_DP - (TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) / 2f; // 17dp
    static final float BOLT_WIDTH_DP = 13.86f;
    static final float BOLT_HEIGHT_DP = 19.8f;
    static final float MAX_SAVABLE_BRIGHTNESS = 0.99f;

    static final String FLASH_ICON_RES_NAME = "ic_flash_small";
    static final String STOCK_LOCKET_PACKAGE = "com.locket.Locket";

    private static final String TAG = "LocketAlwaysOnFlash";
    private static final String OVERLAY_TAG = "locket_always_on_flash_overlay";
    private static final int OVERLAY_VIEW_TAG_KEY = 0x5A017F01;
    private static final long POLL_INTERVAL_MS = 200L;
    private static final float VISIBLE_HOST_MIN_RATIO = 0.45f;

    private static final Map<Class<?>, Method> TORCH_METHODS = new ConcurrentHashMap<>();

    interface ResourceIdentifierLookup {
        int getIdentifier(String name, String defType, String defPackage);
    }

    interface HardwareSink {
        boolean setRearTorch(boolean enabled);

        void setFrontBrightnessBoost(boolean enabled);

        boolean invokeStockFlashToggle();
    }

    /**
     * Pure-JVM deterministic 3-state machine for flash / torch / front brightness boost lifecycle.
     */
    static final class StateMachine {
        private boolean latched;
        private boolean latchedFront;
        private boolean suspendedForReview;
        private boolean rearHardwareOn;
        private boolean frontBoostOn;
        private boolean hasFacing;
        private boolean lastFrontFacing;
        private boolean lastReviewScreen;

        synchronized FlashState currentState(boolean stockFlashEnabled) {
            if (isOutputActive()) {
                return FlashState.TORCH;
            }
            return stockFlashEnabled ? FlashState.ON : FlashState.OFF;
        }

        synchronized boolean isOutputActive() {
            return latched && !suspendedForReview && (rearHardwareOn || frontBoostOn);
        }

        synchronized boolean isTorchLatched() {
            return isOutputActive();
        }

        synchronized boolean isRearTorchActive() {
            return latched && !latchedFront && !suspendedForReview && rearHardwareOn;
        }

        synchronized boolean isFrontBoostActive() {
            return latched && latchedFront && !suspendedForReview && frontBoostOn;
        }

        synchronized boolean isSuspendedForReview() {
            return latched && suspendedForReview;
        }

        synchronized boolean shouldKeepTorchOnRebind(
                boolean featureActive,
                boolean frontFacing,
                boolean reviewScreen) {
            return featureActive
                    && !frontFacing
                    && !reviewScreen
                    && latched
                    && !latchedFront
                    && !suspendedForReview
                    && rearHardwareOn;
        }

        synchronized boolean onLongPress(
                boolean featureActive,
                boolean frontFacing,
                boolean frontBoostSettingEnabled,
                boolean reviewScreen,
                boolean viewfinderVisible,
                HardwareSink sink) {
            hasFacing = true;
            lastFrontFacing = frontFacing;
            lastReviewScreen = reviewScreen;
            if (!featureActive || reviewScreen || !viewfinderVisible) {
                disarmAllLocked(sink);
                return false;
            }
            if (latched) {
                disarmAllLocked(sink);
                return true;
            }
            if (!frontFacing) {
                if (frontBoostOn) {
                    frontBoostOn = false;
                    sink.setFrontBrightnessBoost(false);
                }
                if (!sink.setRearTorch(true)) {
                    return false;
                }
                latched = true;
                latchedFront = false;
                suspendedForReview = false;
                rearHardwareOn = true;
                return true;
            }
            if (!frontBoostSettingEnabled) {
                return false;
            }
            if (rearHardwareOn) {
                rearHardwareOn = false;
                sink.setRearTorch(false);
            }
            sink.setFrontBrightnessBoost(true);
            latched = true;
            latchedFront = true;
            suspendedForReview = false;
            frontBoostOn = true;
            return true;
        }

        synchronized TapOutcome onShortTap(boolean featureActive, HardwareSink sink) {
            if (latched || rearHardwareOn || frontBoostOn) {
                disarmAllLocked(sink);
                return TapOutcome.TORCH_DISMISSED;
            }
            sink.invokeStockFlashToggle();
            return TapOutcome.STOCK_FLASH_TOGGLED;
        }

        synchronized void onEnvironmentUpdate(
                boolean featureActive,
                boolean frontFacing,
                boolean reviewScreen,
                boolean viewfinderVisible,
                boolean autoOffAfterCapture,
                boolean frontBoostSettingEnabled,
                HardwareSink sink) {
            if (!featureActive) {
                disarmAllLocked(sink);
                hasFacing = true;
                lastFrontFacing = frontFacing;
                lastReviewScreen = reviewScreen;
                return;
            }

            boolean flipped = (hasFacing && frontFacing != lastFrontFacing)
                    || (latched && frontFacing != latchedFront);
            hasFacing = true;
            lastFrontFacing = frontFacing;
            if (flipped) {
                disarmAllLocked(sink);
                lastReviewScreen = reviewScreen;
                return;
            }

            if (reviewScreen) {
                if (latched) {
                    if (autoOffAfterCapture) {
                        disarmAllLocked(sink);
                    } else {
                        disarmOutputsLocked(sink);
                        suspendedForReview = true;
                    }
                } else {
                    disarmOutputsLocked(sink);
                }
                lastReviewScreen = true;
                return;
            }

            if (!viewfinderVisible) {
                // Leaving the live viewfinder (History / Chat / Settings) always disarms completely.
                disarmAllLocked(sink);
                lastReviewScreen = false;
                return;
            }

            // Live viewfinder on the same lens.
            if (latched && latchedFront && !frontBoostSettingEnabled) {
                disarmAllLocked(sink);
            } else if (latched && suspendedForReview) {
                if (!latchedFront) {
                    if (sink.setRearTorch(true)) {
                        rearHardwareOn = true;
                        suspendedForReview = false;
                    } else {
                        latched = false;
                        suspendedForReview = false;
                    }
                } else {
                    sink.setFrontBrightnessBoost(true);
                    frontBoostOn = true;
                    suspendedForReview = false;
                }
            }
            lastReviewScreen = false;
        }

        synchronized void onActivityPaused(HardwareSink sink) {
            disarmAllLocked(sink);
        }

        synchronized void reset() {
            latched = false;
            latchedFront = false;
            suspendedForReview = false;
            rearHardwareOn = false;
            frontBoostOn = false;
            hasFacing = false;
            lastFrontFacing = false;
            lastReviewScreen = false;
        }

        private void disarmOutputsLocked(HardwareSink sink) {
            if (rearHardwareOn) {
                rearHardwareOn = false;
                sink.setRearTorch(false);
            }
            if (frontBoostOn) {
                frontBoostOn = false;
                sink.setFrontBrightnessBoost(false);
            }
        }

        private void disarmAllLocked(HardwareSink sink) {
            disarmOutputsLocked(sink);
            latched = false;
            latchedFront = false;
            suspendedForReview = false;
        }
    }

    private static final StateMachine STATE = new StateMachine();

    private static final HardwareSink LIVE_SINK = new HardwareSink() {
        @Override
        public boolean setRearTorch(boolean enabled) {
            return applyRearTorchOnController(enabled);
        }

        @Override
        public void setFrontBrightnessBoost(boolean enabled) {
            applyFrontBrightnessBoost(enabled);
        }

        @Override
        public boolean invokeStockFlashToggle() {
            return LocketCameraControls.invokeStockFlashToggle();
        }
    };

    private static boolean callbacksRegistered;
    private static volatile boolean pollerPaused;
    private static WeakReference<Activity> trackedActivityRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> trackedDecorRef = new WeakReference<>(null);
    private static WeakReference<FlashOverlayView> trackedOverlayRef = new WeakReference<>(null);
    private static WeakReference<Object> lastTorchControllerRef = new WeakReference<>(null);
    private static volatile Handler mainHandler;

    private static final Object BRIGHTNESS_LOCK = new Object();
    private static boolean brightnessBoostApplied;
    private static float savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;

    private static final Runnable POLL_RUNNABLE = LocketAlwaysOnFlash::pollSync;

    private LocketAlwaysOnFlash() {
    }

    /**
     * Clamps the configured flash hold delay into {@code [200, 1000]} ms.
     */
    public static int clampHoldDelayMs(int delayMs) {
        if (delayMs < MIN_HOLD_DELAY_MS) {
            return MIN_HOLD_DELAY_MS;
        }
        if (delayMs > MAX_HOLD_DELAY_MS) {
            return MAX_HOLD_DELAY_MS;
        }
        return delayMs;
    }

    /**
     * Sanitizes a captured window brightness so an already-boosted {@code 1.0f} (or invalid
     * negative / NaN value) is never saved as the user's original brightness.
     */
    static float sanitizeSavedBrightness(float rawBrightness) {
        if (Float.isNaN(rawBrightness)
                || rawBrightness < 0.0f
                || rawBrightness >= MAX_SAVABLE_BRIGHTNESS) {
            return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        }
        return rawBrightness;
    }

    /**
     * Resolves {@code ic_flash_small} using the host package first (supporting cloned APKs) and
     * falling back to {@code com.locket.Locket}.
     */
    static int resolveFlashDrawableResId(ResourceIdentifierLookup lookup, String packageName) {
        if (lookup == null) {
            return 0;
        }
        if (packageName != null && !packageName.isEmpty()) {
            int resId = lookup.getIdentifier(FLASH_ICON_RES_NAME, "drawable", packageName);
            if (resId != 0) {
                return resId;
            }
        }
        if (!STOCK_LOCKET_PACKAGE.equals(packageName)) {
            return lookup.getIdentifier(FLASH_ICON_RES_NAME, "drawable", STOCK_LOCKET_PACKAGE);
        }
        return 0;
    }

    /**
     * Installs the viewfinder flash touch interceptor and lifecycle cleanup hooks on {@code MainActivity}.
     */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        registerLifecycleCallbacks(activity);
        if (trackedActivityRef.get() == activity && trackedOverlayRef.get() != null) {
            return;
        }
        if (trackedActivityRef.get() != activity) {
            clearTracked(null, trackedDecorRef.get());
            trackedActivityRef = new WeakReference<>(activity);
            trackedDecorRef = new WeakReference<>(decor);
            trackedOverlayRef = new WeakReference<>(null);
            pollerPaused = false;
        }
        if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (trackedActivityRef.get() != activity) {
                return;
            }
            if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
                return;
            }
            FlashOverlayView overlay = ensureOverlayView(activity, decor);
            embedAndSync(activity, decor, overlay);
        });
    }

    /**
     * Called from patched {@code Lja2.h1()V} to skip CameraX {@code Lvr.i(false)} during camera
     * rebind while rear always-on torch is actively latched on the live viewfinder.
     */
    public static boolean shouldKeepTorchOnRebind() {
        return STATE.shouldKeepTorchOnRebind(
                LocketSettings.ALWAYS_ON_FLASH.isActive(),
                LocketCameraControls.isFrontFacing(),
                LocketCameraControls.isReviewScreen());
    }

    /**
     * Returns {@code true} while always-on rear LED torch or front screen brightness boost is
     * actively latched.
     */
    public static boolean isTorchLatched() {
        return STATE.isTorchLatched();
    }

    /**
     * Re-evaluates settings and viewfinder state immediately (for example after toggling switches
     * in Locket Extra settings).
     */
    public static void refresh() {
        Activity activity = trackedActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        if (activity == null || decor == null || activity.isFinishing() || activity.isDestroyed()) {
            if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
                STATE.onActivityPaused(LIVE_SINK);
            }
            return;
        }
        Runnable task = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
                decor.removeCallbacks(POLL_RUNNABLE);
                STATE.onEnvironmentUpdate(false, false, false, false, false, false, LIVE_SINK);
                FlashOverlayView existing = trackedOverlayRef.get();
                if (existing != null) {
                    existing.cancelPendingHold();
                    if (existing.getVisibility() != View.GONE) {
                        existing.setVisibility(View.GONE);
                    }
                }
                return;
            }
            FlashOverlayView overlay = ensureOverlayView(activity, decor);
            embedAndSync(activity, decor, overlay);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            decor.post(task);
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application application = activity.getApplication();
        if (application == null) {
            return;
        }
        synchronized (LocketAlwaysOnFlash.class) {
            if (callbacksRegistered) {
                return;
            }
            callbacksRegistered = true;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed == null || resumed != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = false;
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null && !resumed.isFinishing() && !resumed.isDestroyed()) {
                    if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
                        decor.removeCallbacks(POLL_RUNNABLE);
                        return;
                    }
                    ensureOverlayView(resumed, decor);
                    decor.removeCallbacks(POLL_RUNNABLE);
                    decor.post(POLL_RUNNABLE);
                }
            }

            @Override
            public void onActivityPaused(Activity paused) {
                if (paused == null || paused != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                }
                FlashOverlayView overlay = trackedOverlayRef.get();
                if (overlay != null) {
                    overlay.cancelPendingHold();
                }
                STATE.onActivityPaused(LIVE_SINK);
                if (overlay != null) {
                    overlay.invalidate();
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed == null || destroyed != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                STATE.onActivityPaused(LIVE_SINK);
                clearTracked(destroyed, trackedDecorRef.get());
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }
        });
    }

    private static FlashOverlayView ensureOverlayView(Activity activity, ViewGroup decor) {
        FlashOverlayView overlay = trackedOverlayRef.get();
        if (overlay != null) {
            if (decor.getTag(OVERLAY_VIEW_TAG_KEY) != overlay) {
                decor.setTag(OVERLAY_VIEW_TAG_KEY, overlay);
            }
            return overlay;
        }
        Object tagged = decor.getTag(OVERLAY_VIEW_TAG_KEY);
        if (tagged instanceof FlashOverlayView) {
            overlay = (FlashOverlayView) tagged;
            trackedOverlayRef = new WeakReference<>(overlay);
            return overlay;
        }
        View existing = decor.findViewWithTag(OVERLAY_TAG);
        if (existing != null) {
            detach(existing);
        }
        overlay = new FlashOverlayView(activity);
        decor.setTag(OVERLAY_VIEW_TAG_KEY, overlay);
        trackedOverlayRef = new WeakReference<>(overlay);
        return overlay;
    }

    private static void clearTracked(Activity activity, ViewGroup decor) {
        if (decor != null) {
            decor.removeCallbacks(POLL_RUNNABLE);
            Object tagged = decor.getTag(OVERLAY_VIEW_TAG_KEY);
            if (tagged instanceof FlashOverlayView) {
                FlashOverlayView existing = (FlashOverlayView) tagged;
                existing.cancelPendingHold();
                detach(existing);
            }
            decor.setTag(OVERLAY_VIEW_TAG_KEY, null);
        }
        FlashOverlayView overlay = trackedOverlayRef.get();
        if (overlay != null) {
            overlay.cancelPendingHold();
            detach(overlay);
        }
        if (activity == null || trackedActivityRef.get() == activity) {
            trackedActivityRef.clear();
            trackedDecorRef.clear();
            trackedOverlayRef.clear();
            lastTorchControllerRef.clear();
        }
    }

    private static void pollSync() {
        if (pollerPaused) {
            return;
        }
        Activity activity = trackedActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        if (activity == null || decor == null) {
            return;
        }
        if (activity.isFinishing() || activity.isDestroyed()) {
            STATE.onActivityPaused(LIVE_SINK);
            clearTracked(activity, decor);
            return;
        }
        FlashOverlayView overlay = ensureOverlayView(activity, decor);
        embedAndSync(activity, decor, overlay);
    }

    private static void embedAndSync(Activity activity, ViewGroup decor, FlashOverlayView overlay) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            STATE.onActivityPaused(LIVE_SINK);
            clearTracked(activity, decor);
            return;
        }

        boolean featureActive = LocketSettings.ALWAYS_ON_FLASH.isActive();
        if (!featureActive) {
            STATE.onEnvironmentUpdate(false, false, false, false, false, false, LIVE_SINK);
            overlay.cancelPendingHold();
            if (overlay.getVisibility() != View.GONE) {
                overlay.setVisibility(View.GONE);
            }
            decor.removeCallbacks(POLL_RUNNABLE);
            return;
        }
        boolean frontFacing = LocketCameraControls.isFrontFacing();
        boolean reviewScreen = LocketCameraControls.isReviewScreen();
        boolean autoOffAfterCapture = LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get();
        boolean frontBoostSetting = LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get();

        View parent = overlay.getParent() instanceof View ? (View) overlay.getParent() : null;
        View host = parent != null && parent.isAttachedToWindow()
                && parent.getWidth() > 0 && parent.getHeight() > 0
                ? parent
                : LocketCameraControls.findPreviewHost(decor);

        boolean hostVisibleOnScreen = false;
        if (host instanceof FrameLayout) {
            Rect visibleRect = new Rect();
            if (host.isAttachedToWindow()
                    && host.getVisibility() == View.VISIBLE
                    && host.getWidth() > 0
                    && host.getHeight() > 0
                    && host.getGlobalVisibleRect(visibleRect)
                    && !visibleRect.isEmpty()
                    && visibleRect.width() > 0
                    && visibleRect.height() >= host.getHeight() * VISIBLE_HOST_MIN_RATIO) {
                hostVisibleOnScreen = true;
            }
        }

        STATE.onEnvironmentUpdate(
                featureActive,
                frontFacing,
                reviewScreen,
                hostVisibleOnScreen,
                autoOffAfterCapture,
                frontBoostSetting,
                LIVE_SINK);

        // If CameraX created a fresh rear Ls02 controller after rebind while torch is active,
        // re-assert enableTorch(true) so LED stays continuously lit.
        if (STATE.isRearTorchActive()) {
            Object currentController = LocketCameraZoom.currentControllerInstance(false);
            if (currentController != null && currentController != lastTorchControllerRef.get()) {
                if (invokeEnableTorch(currentController, true)) {
                    lastTorchControllerRef = new WeakReference<>(currentController);
                }
            }
        }

        if (!(host instanceof FrameLayout)) {
            overlay.cancelPendingHold();
            detach(overlay);
        } else {
            if (overlay.getParent() != host) {
                detach(overlay);
                float density = activity.getResources().getDisplayMetrics().density;
                int sizePx = Math.round(TOUCH_TARGET_DP * density);
                int targetInsetPx = Math.round(TARGET_INSET_DP * density);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(sizePx, sizePx);
                params.gravity = Gravity.TOP | Gravity.START;
                params.topMargin = targetInsetPx;
                params.leftMargin = targetInsetPx;
                params.setMarginStart(targetInsetPx);
                overlay.setTag(OVERLAY_TAG);
                ((ViewGroup) host).addView(overlay, params);
            }
            boolean showOverlay = featureActive
                    && hostVisibleOnScreen
                    && LocketCameraControls.isControlsVisible()
                    && !reviewScreen;
            int wantVisibility = showOverlay ? View.VISIBLE : View.GONE;
            if (overlay.getVisibility() != wantVisibility) {
                if (wantVisibility != View.VISIBLE) {
                    overlay.cancelPendingHold();
                }
                overlay.setVisibility(wantVisibility);
            }
            if (showOverlay) {
                overlay.syncVisualState();
            }
        }

        if (!pollerPaused && !activity.isFinishing() && !activity.isDestroyed()) {
            decor.removeCallbacks(POLL_RUNNABLE);
            decor.postDelayed(POLL_RUNNABLE, POLL_INTERVAL_MS);
        }
    }

    private static boolean applyRearTorchOnController(boolean enabled) {
        Object current = LocketCameraZoom.currentControllerInstance(false);
        if (enabled) {
            if (current == null) {
                LocketLogger.d(TAG, "Rear torch enable skipped: no captured CameraX controller");
                return false;
            }
            boolean ok = invokeEnableTorch(current, true);
            if (ok) {
                lastTorchControllerRef = new WeakReference<>(current);
            }
            return ok;
        }
        boolean anyAttempted = false;
        if (current != null) {
            anyAttempted |= invokeEnableTorch(current, false);
        }
        Object previous = lastTorchControllerRef.get();
        if (previous != null && previous != current) {
            anyAttempted |= invokeEnableTorch(previous, false);
        }
        lastTorchControllerRef = new WeakReference<>(null);
        return anyAttempted;
    }

    static boolean invokeEnableTorch(Object controller, boolean enabled) {
        if (controller == null) {
            return false;
        }
        Method method = torchMethodFor(controller.getClass());
        if (method == null) {
            LocketLogger.d(TAG, "CameraX controller has no enableTorch(boolean) method: "
                    + controller.getClass().getName());
            return false;
        }
        try {
            method.invoke(controller, enabled);
            LocketLogger.d(TAG, "CameraX enableTorch(" + enabled + ")");
            return true;
        } catch (Throwable t) {
            LocketLogger.w(TAG, "CameraX enableTorch(" + enabled + ") failed", t);
            return false;
        }
    }

    private static Method torchMethodFor(Class<?> type) {
        Method cached = TORCH_METHODS.get(type);
        if (cached != null) {
            return cached;
        }
        Method found = null;
        try {
            found = type.getMethod("i", boolean.class);
        } catch (NoSuchMethodException ignored) {
            try {
                found = type.getMethod("enableTorch", boolean.class);
            } catch (NoSuchMethodException ignoredAgain) {
                for (Method candidate : type.getDeclaredMethods()) {
                    if (candidate.getParameterCount() == 1
                            && candidate.getParameterTypes()[0] == boolean.class
                            && Future.class.isAssignableFrom(candidate.getReturnType())) {
                        candidate.setAccessible(true);
                        found = candidate;
                        break;
                    }
                }
            }
        }
        if (found != null) {
            found.setAccessible(true);
            TORCH_METHODS.put(type, found);
        }
        return found;
    }

    private static void applyFrontBrightnessBoost(boolean enabled) {
        Runnable task = () -> applyFrontBrightnessBoostOnMain(enabled);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            Handler h = resolveMainHandler();
            if (h != null) {
                h.post(task);
            }
        }
    }

    private static void applyFrontBrightnessBoostOnMain(boolean enabled) {
        Activity activity = trackedActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            synchronized (BRIGHTNESS_LOCK) {
                if (!enabled) {
                    brightnessBoostApplied = false;
                    savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                }
            }
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp == null) {
            return;
        }
        synchronized (BRIGHTNESS_LOCK) {
            if (enabled) {
                if (!brightnessBoostApplied) {
                    savedBrightness = sanitizeSavedBrightness(lp.screenBrightness);
                    brightnessBoostApplied = true;
                }
                lp.screenBrightness = 1.0f;
                window.setAttributes(lp);
                LocketLogger.d(TAG, "Front brightness boost ON (saved=" + savedBrightness + ")");
            } else {
                if (!brightnessBoostApplied) {
                    return;
                }
                brightnessBoostApplied = false;
                float restoreValue = savedBrightness;
                savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                if (LocketSettings.CAMERA_BRIGHTNESS_BOOST.isActive()) {
                    lp.screenBrightness = 1.0f;
                } else {
                    lp.screenBrightness = restoreValue;
                }
                window.setAttributes(lp);
                LocketLogger.d(TAG, "Front brightness boost OFF (restored=" + lp.screenBrightness + ")");
            }
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            mainHandler = h;
        }
        return h;
    }

    private static void detach(View view) {
        Object parent = view.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(view);
        }
    }

    /**
     * Transparent {@code 48dp x 48dp} touch interceptor aligned over Locket's stock top-left
     * {@code 34dp} Flash icon ({@code inset = 24dp - 7dp = 17dp}). Renders solid gold circle +
     * crisp black bolt only when {@link FlashState#TORCH} is latched.
     */
    private static final class FlashOverlayView extends View {
        private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path fallbackBoltPath = new Path();
        private final float density;
        private final float touchSlopSq;

        private Drawable flashDrawable;
        private boolean drawableLookupAttempted;
        private FlashState lastRenderedState = FlashState.OFF;

        private float downX;
        private float downY;
        private boolean holdFired;
        private boolean gestureCancelled;

        private final Runnable holdRunnable = () -> {
            if (gestureCancelled) {
                return;
            }
            holdFired = true;
            boolean changed = STATE.onLongPress(
                    LocketSettings.ALWAYS_ON_FLASH.isActive(),
                    LocketCameraControls.isFrontFacing(),
                    LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get(),
                    LocketCameraControls.isReviewScreen(),
                    isAttachedToWindow() && getVisibility() == VISIBLE,
                    LIVE_SINK);
            if (changed && !LocketSettings.DISABLE_HAPTICS.isActive()) {
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
            syncVisualState();
        };

        FlashOverlayView(Context context) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            int slop = ViewConfiguration.get(context).getScaledTouchSlop();
            this.touchSlopSq = (float) slop * slop;
            circlePaint.setStyle(Paint.Style.FILL);
            circlePaint.setColor(COLOR_TORCH_CIRCLE);
            boltPaint.setStyle(Paint.Style.FILL);
            boltPaint.setColor(COLOR_TORCH_BOLT);
            setClickable(true);
            setFocusable(true);
            setWillNotDraw(false);
            setContentDescription("Toggle flash");
        }

        void cancelPendingHold() {
            removeCallbacks(holdRunnable);
            gestureCancelled = true;
        }

        void syncVisualState() {
            FlashState state = STATE.currentState(LocketCameraControls.isFlashEnabled());
            if (state != lastRenderedState) {
                lastRenderedState = state;
                setContentDescription(state == FlashState.TORCH
                        ? "Always-on flash active"
                        : "Toggle flash");
                invalidate();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            cancelPendingHold();
            super.onDetachedFromWindow();
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!LocketSettings.ALWAYS_ON_FLASH.isActive()) {
                return false;
            }
            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    downX = event.getX();
                    downY = event.getY();
                    holdFired = false;
                    gestureCancelled = false;
                    removeCallbacks(holdRunnable);
                    int holdDelay = clampHoldDelayMs(LocketSettings.TORCH_HOLD_DELAY_MS.get());
                    postDelayed(holdRunnable, holdDelay);
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (!holdFired && !gestureCancelled) {
                        float dx = event.getX() - downX;
                        float dy = event.getY() - downY;
                        if (dx * dx + dy * dy > touchSlopSq) {
                            cancelPendingHold();
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    removeCallbacks(holdRunnable);
                    if (!holdFired && !gestureCancelled) {
                        STATE.onShortTap(LocketSettings.ALWAYS_ON_FLASH.isActive(), LIVE_SINK);
                        syncVisualState();
                    }
                    holdFired = false;
                    gestureCancelled = false;
                    return true;
                }
                case MotionEvent.ACTION_CANCEL: {
                    cancelPendingHold();
                    holdFired = false;
                    return true;
                }
                default:
                    return super.onTouchEvent(event);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            FlashState state = STATE.currentState(LocketCameraControls.isFlashEnabled());
            lastRenderedState = state;
            if (state != FlashState.TORCH) {
                return;
            }
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = (BUTTON_DIAMETER_DP * 0.5f) * density;
            canvas.drawCircle(cx, cy, radius, circlePaint);

            float boltW = BOLT_WIDTH_DP * density;
            float boltH = BOLT_HEIGHT_DP * density;
            int left = Math.round(cx - boltW * 0.5f);
            int top = Math.round(cy - boltH * 0.5f);
            int right = Math.round(cx + boltW * 0.5f);
            int bottom = Math.round(cy + boltH * 0.5f);

            Drawable icon = resolveBoltDrawable();
            if (icon != null) {
                icon.setBounds(left, top, right, bottom);
                icon.draw(canvas);
            } else {
                drawFallbackBolt(canvas, cx, cy, boltW, boltH);
            }
        }

        private Drawable resolveBoltDrawable() {
            if (!drawableLookupAttempted) {
                drawableLookupAttempted = true;
                Context context = getContext();
                if (context != null) {
                    try {
                        Resources resources = context.getResources();
                        if (resources != null) {
                            int resId = resolveFlashDrawableResId(
                                    resources::getIdentifier, context.getPackageName());
                            if (resId != 0) {
                                Drawable loaded = context.getDrawable(resId);
                                if (loaded != null) {
                                    Drawable mutated = loaded.mutate();
                                    mutated.setColorFilter(new PorterDuffColorFilter(
                                            COLOR_TORCH_BOLT, PorterDuff.Mode.SRC_IN));
                                    flashDrawable = mutated;
                                }
                            }
                        }
                    } catch (Throwable t) {
                        LocketLogger.d(TAG, "ic_flash_small drawable lookup failed, using fallback vector: " + t);
                    }
                }
            }
            return flashDrawable;
        }

        private void drawFallbackBolt(Canvas canvas, float cx, float cy, float w, float h) {
            float l = cx - w * 0.5f;
            float t = cy - h * 0.5f;
            fallbackBoltPath.reset();
            fallbackBoltPath.moveTo(l + w * 0.62f, t);
            fallbackBoltPath.lineTo(l + w * 0.08f, t + h * 0.56f);
            fallbackBoltPath.lineTo(l + w * 0.46f, t + h * 0.56f);
            fallbackBoltPath.lineTo(l + w * 0.36f, t + h);
            fallbackBoltPath.lineTo(l + w * 0.92f, t + h * 0.44f);
            fallbackBoltPath.lineTo(l + w * 0.54f, t + h * 0.44f);
            fallbackBoltPath.close();
            canvas.drawPath(fallbackBoltPath, boltPaint);
        }
    }
}
