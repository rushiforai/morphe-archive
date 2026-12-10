/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraGestures.java
// Java / Android API 26+ / Bluetooth headset remote shutter & foreground-only wrist-shake camera gestures

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;

import java.lang.ref.WeakReference;

/**
 * Hands-free camera control engine (100% non-root, zero background battery drain):
 * <ul>
 *   <li><b>Bluetooth Headset / Remote Shutter:</b> Intercepts {@code KEYCODE_HEADSETHOOK},
 *       {@code KEYCODE_MEDIA_PLAY_PAUSE}, and {@code KEYCODE_CAMERA} while Locket's camera
 *       viewfinder is active and fires Locket's capture bridge immediately.</li>
 *   <li><b>Foreground Wrist-Shake Gestures:</b> Registers {@link Sensor#TYPE_ACCELEROMETER} only
 *       between {@code MainActivity.onResume} and {@code onPause}, executing shutter capture,
 *       live filter cycling, or selfie brightness boost toggle on a clear wrist flick.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketCameraGestures {

    public static final String ACTION_OFF = "off";
    public static final String ACTION_SHUTTER = "shutter";
    public static final String ACTION_NEXT_FILTER = "next_filter";
    public static final String ACTION_BRIGHTNESS_BOOST = "brightness_boost";

    public static final String SENS_LIGHT = "light";
    public static final String SENS_MEDIUM = "medium";
    public static final String SENS_STRONG = "strong";

    private static final long SHAKE_COOLDOWN_MS = 1300L;
    private static final long REMOTE_SHUTTER_DEBOUNCE_MS = 500L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();

    private static SensorManager sensorManager;
    private static SensorEventListener activeListener;
    private static WeakReference<Activity> resumedActivityRef = new WeakReference<>(null);
    private static volatile long lastShakeTriggerMs;
    private static volatile long lastRemoteTriggerMs;

    private LocketCameraGestures() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GESTURES_REMOTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_GESTURES_REMOTE);
    }

    /**
     * Checks if [event] is a Bluetooth headset / hardware shutter key and triggers live capture.
     *
     * @return {@code true} when consumed by remote shutter; {@code false} to let stock handling proceed.
     */
    public static boolean handleRemoteShutterKeyEvent(Object volumeModule, KeyEvent event, boolean cameraActive) {
        if (event == null || !cameraActive || !isFeatureActive()) {
            return false;
        }
        if (!LocketPatchesSettings.getOptionBoolean(LocketPatchOption.HEADSET_REMOTE_SHUTTER)) {
            return false;
        }
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_HEADSETHOOK
                && code != KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                && code != KeyEvent.KEYCODE_CAMERA) {
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastRemoteTriggerMs >= REMOTE_SHUTTER_DEBOUNCE_MS) {
                lastRemoteTriggerMs = now;
                LocketPatchesLogger.info("Gestures", "Remote shutter triggered via keyCode=" + code);
                triggerShutterCapture(volumeModule, LocketI18n.tr("🎧 Chụp từ xa!", "🎧 Remote shutter!"));
            }
        }
        return true;
    }

    /** Registers accelerometer listener if shake gesture is active (foreground-only, 0% background drain). */
    public static void onActivityResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        resumedActivityRef = new WeakReference<>(activity);
        syncSensorRegistration(activity);
    }

    /** Always unregisters accelerometer on pause so battery drain in background is strictly zero. */
    public static void onActivityPaused() {
        resumedActivityRef = new WeakReference<>(null);
        unregisterSensor();
    }

    /** Re-syncs sensor registration immediately when the user toggles shake gesture in Settings. */
    public static void refreshRegistration() {
        Activity act = resumedActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            syncSensorRegistration(act);
        } else {
            unregisterSensor();
        }
    }

    static float resolveThresholdG(String sensitivity) {
        if (SENS_LIGHT.equals(sensitivity)) {
            return 2.05f;
        }
        if (SENS_STRONG.equals(sensitivity)) {
            return 3.15f;
        }
        return 2.55f;
    }

    static boolean isShakeExceedingThreshold(float ax, float ay, float az, String sensitivity) {
        double gForce = Math.sqrt(ax * ax + ay * ay + az * az) / SensorManager.GRAVITY_EARTH;
        return gForce >= resolveThresholdG(sensitivity);
    }

    private static void syncSensorRegistration(Activity activity) {
        String action = LocketPatchesSettings.getOptionString(LocketPatchOption.SHAKE_GESTURE_ACTION);
        boolean shouldRun = isFeatureActive() && action != null && !ACTION_OFF.equals(action);
        if (!shouldRun) {
            unregisterSensor();
            return;
        }
        synchronized (LOCK) {
            if (activeListener != null) {
                return;
            }
            try {
                SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
                Sensor accel = sm != null ? sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
                if (accel == null) {
                    return;
                }
                SensorEventListener listener = new SensorEventListener() {
                    @Override
                    public void onSensorChanged(SensorEvent event) {
                        if (event == null || event.values == null || event.values.length < 3) {
                            return;
                        }
                        if (!isFeatureActive()) {
                            return;
                        }
                        String sens = LocketPatchesSettings.getOptionString(LocketPatchOption.SHAKE_SENSITIVITY);
                        if (!isShakeExceedingThreshold(event.values[0], event.values[1], event.values[2], sens)) {
                            return;
                        }
                        long now = SystemClock.elapsedRealtime();
                        if (now - lastShakeTriggerMs < SHAKE_COOLDOWN_MS) {
                            return;
                        }
                        lastShakeTriggerMs = now;
                        String actMode = LocketPatchesSettings.getOptionString(LocketPatchOption.SHAKE_GESTURE_ACTION);
                        MAIN_HANDLER.post(() -> dispatchShakeAction(actMode));
                    }

                    @Override
                    public void onAccuracyChanged(Sensor sensor, int accuracy) {
                    }
                };
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI);
                sensorManager = sm;
                activeListener = listener;
                LocketPatchesLogger.debug("Gestures", "Accelerometer shake listener registered (action=" + action + ")");
            } catch (Throwable t) {
                LocketPatchesLogger.warn("Gestures", "Sensor registration skipped: " + t.getMessage());
            }
        }
    }

    private static void unregisterSensor() {
        synchronized (LOCK) {
            if (sensorManager != null && activeListener != null) {
                try {
                    sensorManager.unregisterListener(activeListener);
                } catch (Throwable ignored) {
                }
            }
            activeListener = null;
            sensorManager = null;
        }
    }

    private static void dispatchShakeAction(String action) {
        if (action == null || ACTION_OFF.equals(action) || !isFeatureActive()) {
            return;
        }
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()
                || !LocketGridDrawable.hasVisibleCameraViewfinder()) {
            return;
        }
        LocketPatchesLogger.info("Gestures", "Wrist-shake triggered action=" + action);
        if (ACTION_SHUTTER.equals(action)) {
            triggerShutterCapture(LocketJsChannel.getAttachedModule(), LocketI18n.tr("🤝 Đã lắc chụp!", "🤝 Shake shutter!"));
        } else if (ACTION_NEXT_FILTER.equals(action)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS)) {
                Context ctx = resumedActivityRef.get();
                if (!LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_CAMERA_FILTERS)) {
                    LocketPatchesSettings.setEnabled(ctx, LocketPatchFeature.LIVE_CAMERA_FILTERS, true);
                }
                String cur = LocketPatchesSettings.getOptionString(LocketPatchOption.CAMERA_FILTER_PRESET);
                String next = LocketPhotoProcessor.cycleNextFilterPreset(cur);
                LocketPatchesSettings.setOptionString(ctx, LocketPatchOption.CAMERA_FILTER_PRESET, next);
                LocketGridDrawable.refreshAll();
                LocketGridDrawable.showCustomHud("🎨 " + LocketPhotoProcessor.filterDisplayName(next, LocketI18n.isVietnamese()));
            }
        } else if (ACTION_BRIGHTNESS_BOOST.equals(action)) {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)) {
                boolean nextState = !LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST);
                Activity act = resumedActivityRef.get();
                LocketPatchesSettings.setEnabled(act, LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST, nextState);
                if (act != null && !act.isFinishing()) {
                    LocketPatchesEntry.applyWindowPreferences(act);
                }
                LocketGridDrawable.refreshAll();
                LocketGridDrawable.showCustomHud(nextState
                        ? LocketI18n.tr("☀️ Tăng sáng: BẬT", "☀️ Brightness: ON")
                        : LocketI18n.tr("🌙 Tăng sáng: TẮT", "🌙 Brightness: OFF"));
            }
        }
    }

    private static void triggerShutterCapture(Object volumeModule, String hudText) {
        LocketGridDrawable.showCustomHud(hudText);
        int timerSec = LocketBridgeDispatcher.resolveEffectiveTimerSeconds();
        if (timerSec > 0 && !LocketBridgeDispatcher.isTimerCountdownActive()) {
            LocketBridgeDispatcher.startTimerCountdown(timerSec);
        } else {
            LocketJsChannel.emit(volumeModule, "timer", "fire", 0.0d);
        }
    }
}
