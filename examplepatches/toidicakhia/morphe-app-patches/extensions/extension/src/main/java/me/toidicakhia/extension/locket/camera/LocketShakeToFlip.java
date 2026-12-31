/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Listens for a wrist flick while Locket's live camera preview has focus. */
public final class LocketShakeToFlip extends View implements SensorEventListener {

    private static final String TAG = "LocketShakeToFlip";
    private static WeakReference<Object> flipCallback = new WeakReference<>(null);

    private final Rect preview = new Rect();
    private final LocketPreviewTracker tracker = new LocketPreviewTracker(this, this::updateListening);
    private final FlickDetector detector = new FlickDetector();
    private final SensorManager sensors;
    private final Sensor accelerometer;
    private boolean listening;

    private LocketShakeToFlip(Context context, SensorManager sensors, Sensor accelerometer) {
        super(context);
        this.sensors = sensors;
        this.accelerometer = accelerometer;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** Hook: the stock flip button's content constructor. */
    public static void captureFlipCallback(Object callback, Object captureUi, boolean blocked) {
        boolean canFlip = !blocked && captureUi != null && !LocketViewfinderDrawer.isReviewOrRecording(captureUi);
        flipCallback = new WeakReference<>(canFlip ? callback : null);
    }

    /** Hook: MainActivity.onCreate, and the Locket Extra toggle. */
    public static void apply(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null
                || !(activity.getWindow().getDecorView() instanceof ViewGroup decor)) {
            return;
        }
        decor.post(() -> {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            View existing = decor.findViewWithTag(TAG);
            if (!LocketSettings.SHAKE_TO_FLIP.isApplied() || !LocketSettings.SHAKE_TO_FLIP.get()) {
                if (existing != null) {
                    decor.removeView(existing);
                }
                return;
            }
            if (existing == null) {
                SensorManager sensors = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
                Sensor accelerometer = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                if (accelerometer != null) {
                    LocketShakeToFlip listener = new LocketShakeToFlip(activity, sensors, accelerometer);
                    listener.setTag(TAG);
                    decor.addView(listener, new FrameLayout.LayoutParams(0, 0));
                }
            }
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        tracker.attach();
    }

    @Override
    protected void onDetachedFromWindow() {
        tracker.detach();
        stopListening();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            tracker.request();
        } else {
            stopListening();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) {
            tracker.request();
        } else {
            stopListening();
        }
    }

    private boolean hasLivePreview() {
        return isAttachedToWindow() && getWindowVisibility() == VISIBLE && hasWindowFocus()
                && LocketSettings.SHAKE_TO_FLIP.isActive() && !LocketCameraControls.isReviewScreen()
                && tracker.area(preview);
    }

    private void updateListening() {
        if (hasLivePreview()) {
            if (!listening) {
                listening = sensors.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            }
        } else {
            stopListening();
        }
    }

    private void stopListening() {
        if (listening) {
            sensors.unregisterListener(this);
            listening = false;
            detector.reset();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!listening) {
            return;
        }
        if (!hasLivePreview()) {
            stopListening();
            return;
        }
        Object callback = flipCallback.get();
        if (callback == null || LocketTimer.isCountdownRunning()) {
            detector.reset();
            return;
        }
        if (detector.sample(event.timestamp / 1_000_000L, event.values[0], event.values[1], event.values[2])) {
            try {
                LocketDraftReflect.invokeFunction0(callback);
            } catch (Exception error) {
                LocketLogger.w(TAG, "Could not flip the camera", error);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    static final class FlickDetector {

        private static final float GRAVITY_WEIGHT = 0.12f;
        private static final float PEAK = 8.5f;
        private static final float QUIET = 3f;
        private static final long MIN_REVERSAL_MS = 35L;
        private static final long MAX_REVERSAL_MS = 250L;
        private static final long QUIET_MS = 120L;
        private static final long COOLDOWN_MS = 900L;

        private long lastSample = -1;
        private long firstPeak;
        private long quietSince = -1;
        private long cooldownUntil;
        private int firstAxis = -1;
        private boolean firstPositive;
        private boolean armed;
        private float gravityX;
        private float gravityY;
        private float gravityZ;

        /** Discards an incomplete gesture while keeping the cooldown across camera rebinds. */
        void reset() {
            lastSample = -1;
            firstAxis = -1;
            quietSince = -1;
            armed = false;
        }

        boolean sample(long time, float x, float y, float z) {
            if (lastSample < 0 || time < lastSample || time - lastSample > MAX_REVERSAL_MS) {
                reset();
                lastSample = time;
                gravityX = x;
                gravityY = y;
                gravityZ = z;
                return false;
            }
            lastSample = time;

            // Remove slowly changing gravity, then look for a pair of sharp opposite
            // impulses on the same axis. The reversal distinguishes a flick from a bump.
            x -= gravityX;
            y -= gravityY;
            z -= gravityZ;
            gravityX += x * GRAVITY_WEIGHT;
            gravityY += y * GRAVITY_WEIGHT;
            gravityZ += z * GRAVITY_WEIGHT;

            if (!armed) {
                if (time < cooldownUntil || x * x + y * y + z * z > QUIET * QUIET) {
                    quietSince = -1;
                } else if (quietSince < 0) {
                    quietSince = time;
                } else if (time - quietSince >= QUIET_MS) {
                    armed = true;
                }
                return false;
            }

            if (time - firstPeak > MAX_REVERSAL_MS) {
                firstAxis = -1;
            }
            if (firstAxis >= 0) {
                float reversal = firstAxis == 0 ? x : firstAxis == 1 ? y : z;
                if (time - firstPeak >= MIN_REVERSAL_MS
                        && (firstPositive ? reversal <= -PEAK : reversal >= PEAK)) {
                    cooldownUntil = time + COOLDOWN_MS;
                    armed = false;
                    quietSince = -1;
                    firstAxis = -1;
                    return true;
                }
                return false;
            }

            float absX = Math.abs(x);
            float absY = Math.abs(y);
            float absZ = Math.abs(z);
            if (Math.max(absX, Math.max(absY, absZ)) >= PEAK) {
                firstAxis = absX >= absY && absX >= absZ ? 0 : absY >= absZ ? 1 : 2;
                firstPositive = (firstAxis == 0 ? x : firstAxis == 1 ? y : z) > 0f;
                firstPeak = time;
            }
            return false;
        }
    }
}
