/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketHorizonSensor.java
// Java / Android API 26+ / Zero-permission foreground-only Virtual Horizon Spirit Level sensor

package app.zaxor.extension.locket;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;

/**
 * Lightweight, zero-permission foreground sensor tracker powering Locket's Leica/iPhone-style
 * Virtual Horizon Spirit Level overlay inside {@link LocketGridDrawable}.
 *
 * <p>Uses {@link Sensor#TYPE_GRAVITY} (falling back to {@link Sensor#TYPE_ACCELEROMETER}) at
 * {@link SensorManager#SENSOR_DELAY_UI} (~16 Hz), smoothed via an exponential moving average, and
 * unregisters immediately whenever no viewfinder is active (0% background battery drain).
 */
@SuppressWarnings("unused")
public final class LocketHorizonSensor {

    public static final float LEVEL_TOLERANCE_DEG = 1.6f;
    public static final float FLAT_LAY_TOLERANCE = 0.045f;
    private static final float EMA_ALPHA = 0.24f;
    private static final long HAPTIC_COOLDOWN_MS = 700L;

    private static final Object LOCK = new Object();
    private static SensorManager sensorManager;
    private static SensorEventListener activeListener;
    private static volatile boolean registered;
    private static volatile float smoothedRollDeg;
    private static volatile float smoothedFlatX;
    private static volatile float smoothedFlatY;
    private static volatile boolean flatLayMode;
    private static volatile boolean hasReading;
    private static volatile boolean wasLevelLocked;
    private static volatile long lastHapticMs;

    private LocketHorizonSensor() {
    }

    public static boolean isHorizonActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.VIRTUAL_HORIZON_HUD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIRTUAL_HORIZON_HUD)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.HORIZON_LEVEL_VISIBLE);
    }

    public static boolean isTelemetryHudActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.VIRTUAL_HORIZON_HUD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIRTUAL_HORIZON_HUD)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SENSOR_TELEMETRY_HUD);
    }

    public static boolean hasLiveReading() {
        return hasReading;
    }

    public static float getSmoothedRollDegrees() {
        return smoothedRollDeg;
    }

    public static boolean isFlatLayMode() {
        return flatLayMode;
    }

    public static float getSmoothedFlatX() {
        return smoothedFlatX;
    }

    public static float getSmoothedFlatY() {
        return smoothedFlatY;
    }

    /** Ensures the gravity/accelerometer listener is registered iff Horizon Level is active. */
    public static void syncRegistration(Context context, boolean viewfinderVisible) {
        if (!viewfinderVisible || !isHorizonActive()) {
            unregister();
            return;
        }
        synchronized (LOCK) {
            if (registered) {
                return;
            }
            Context app = context != null ? context.getApplicationContext() : LocketPatchesSettings.getAppContext();
            if (app == null) {
                return;
            }
            try {
                SensorManager sm = (SensorManager) app.getSystemService(Context.SENSOR_SERVICE);
                if (sm == null) {
                    return;
                }
                Sensor sensor = sm.getDefaultSensor(Sensor.TYPE_GRAVITY);
                if (sensor == null) {
                    sensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                }
                if (sensor == null) {
                    return;
                }
                SensorEventListener listener = new SensorEventListener() {
                    @Override
                    public void onSensorChanged(SensorEvent event) {
                        if (event == null || event.values == null || event.values.length < 3) {
                            return;
                        }
                        float ax = event.values[0];
                        float ay = event.values[1];
                        float az = event.values[2];
                        float mag = (float) Math.sqrt(ax * ax + ay * ay + az * az);
                        if (mag < 1.0f) {
                            return;
                        }
                        float rawDeg = computeRollDegrees(ax, ay, az);
                        boolean nowLevel;
                        if (Float.isNaN(rawDeg)) {
                            // Overhead / flat-lay camera mode (food, desk, coffee top-down shots).
                            float nx = ax / mag;
                            float ny = ay / mag;
                            if (!hasReading || !flatLayMode) {
                                smoothedFlatX = nx;
                                smoothedFlatY = ny;
                            } else {
                                smoothedFlatX = smoothedFlatX + EMA_ALPHA * (nx - smoothedFlatX);
                                smoothedFlatY = smoothedFlatY + EMA_ALPHA * (ny - smoothedFlatY);
                            }
                            flatLayMode = true;
                            hasReading = true;
                            nowLevel = isFlatLayLevelLocked(smoothedFlatX, smoothedFlatY);
                        } else {
                            if (!hasReading || flatLayMode) {
                                smoothedRollDeg = rawDeg;
                            } else {
                                smoothedRollDeg = smoothRollStep(smoothedRollDeg, rawDeg, EMA_ALPHA);
                            }
                            flatLayMode = false;
                            hasReading = true;
                            nowLevel = isLevelLocked(smoothedRollDeg);
                        }
                        if (nowLevel && !wasLevelLocked) {
                            long now = SystemClock.uptimeMillis();
                            if (now - lastHapticMs >= HAPTIC_COOLDOWN_MS
                                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.HORIZON_LEVEL_HAPTIC)) {
                                lastHapticMs = now;
                                LocketGridDrawable.triggerGentleLevelTick();
                            }
                        }
                        wasLevelLocked = nowLevel;
                        LocketGridDrawable.invalidateHorizonOnly();
                    }

                    @Override
                    public void onAccuracyChanged(Sensor sensor1, int accuracy) {
                    }
                };
                if (sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)) {
                    sensorManager = sm;
                    activeListener = listener;
                    registered = true;
                }
            } catch (Throwable t) {
                LocketPatchesLogger.debug("HorizonSensor", "Registration skipped: " + t.getMessage());
            }
        }
    }

    public static void unregister() {
        synchronized (LOCK) {
            if (!registered) {
                return;
            }
            try {
                if (sensorManager != null && activeListener != null) {
                    sensorManager.unregisterListener(activeListener);
                }
            } catch (Throwable ignored) {
            } finally {
                activeListener = null;
                registered = false;
                wasLevelLocked = false;
            }
        }
    }

    // =========================================================================
    // Pure-JVM math helpers (unit-tested without Android runtime)
    // =========================================================================

    /**
     * Computes portrait/landscape roll deviation in degrees clamped to {@code [-45, +45]} from
     * gravity/accelerometer vector {@code (ax, ay, az)}. Returns {@link Float#NaN} when the phone
     * is held nearly flat (table-top overhead shot, {@code |az| > 9.1 m/s^2}).
     */
    public static float computeRollDegrees(float ax, float ay, float az) {
        float mag = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        if (mag < 1.0f) {
            return Float.NaN;
        }
        // Hide horizon bar when device is laid flat face-up/face-down (>70 deg pitch).
        if (Math.abs(az) / mag > 0.93f) {
            return Float.NaN;
        }
        double angleRad = Math.atan2(ax, ay);
        double deg = Math.toDegrees(angleRad);
        // Normalize relative to nearest 90-degree cardinal orientation (portrait / landscape).
        double cardinal = Math.round(deg / 90.0d) * 90.0d;
        double delta = deg - cardinal;
        if (delta > 45.0d) delta -= 90.0d;
        if (delta < -45.0d) delta += 90.0d;
        return (float) Math.max(-45.0d, Math.min(45.0d, delta));
    }

    /** Modular 90-degree EMA step preventing false 0-degree sweeps when crossing ±45 degrees. */
    public static float smoothRollStep(float prevDeg, float rawDeg, float alpha) {
        if (Float.isNaN(prevDeg)) {
            return rawDeg;
        }
        float diff = rawDeg - prevDeg;
        if (diff > 45.0f) {
            diff -= 90.0f;
        } else if (diff < -45.0f) {
            diff += 90.0f;
        }
        float next = prevDeg + alpha * diff;
        if (next > 45.0f) {
            next -= 90.0f;
        } else if (next < -45.0f) {
            next += 90.0f;
        }
        return next;
    }

    /** Returns {@code true} when roll angle is within {@link #LEVEL_TOLERANCE_DEG} of perfectly level. */
    public static boolean isLevelLocked(float rollDegrees) {
        return !Float.isNaN(rollDegrees) && Math.abs(rollDegrees) <= LEVEL_TOLERANCE_DEG;
    }

    /** Returns {@code true} when normalized flat-lay tilt {@code (nx, ny)} is dead-flat within {@link #FLAT_LAY_TOLERANCE}. */
    public static boolean isFlatLayLevelLocked(float normX, float normY) {
        return !Float.isNaN(normX) && !Float.isNaN(normY)
                && Math.hypot(normX, normY) <= FLAT_LAY_TOLERANCE;
    }
}
