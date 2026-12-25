/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;

/** Read the proximity sensor only while protection is enabled and Locket is in the foreground. */
final class LocketPocketShutter implements SensorEventListener {
    private static volatile LocketPocketShutter active;

    private final Activity owner;
    private final SensorManager manager;
    private final Sensor sensor;
    private volatile boolean covered;

    private LocketPocketShutter(Activity owner, SensorManager manager, Sensor sensor) {
        this.owner = owner;
        this.manager = manager;
        this.sensor = sensor;
    }

    static void syncForeground() {
        if (active == null && LocketRuntime.foregroundActivity() == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(LocketPocketShutter::syncForeground);
            return;
        }
        Activity owner = LocketRuntime.foregroundActivity();
        boolean enabled = owner != null && !(owner instanceof LocketSettingsActivity)
                && LocketSettings.isActive(LocketPatchFeature.POCKET_SHUTTER);
        LocketPocketShutter old = active;
        if (old != null) {
            if (enabled && old.owner == owner) return;
            active = null;
            old.manager.unregisterListener(old);
        }
        if (!enabled) return;
        SensorManager manager = (SensorManager) owner.getSystemService(Context.SENSOR_SERVICE);
        if (manager == null) return;
        Sensor sensor = manager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (sensor == null || !validRange(sensor.getMaximumRange())) return;
        LocketPocketShutter next = new LocketPocketShutter(owner, manager, sensor);
        if (manager.registerListener(next, sensor, SensorManager.SENSOR_DELAY_NORMAL)) active = next;
    }

    static boolean shouldBlock(Object source) {
        LocketPocketShutter listener = active;
        return listener != null && shouldBlock(source, listener.covered,
                LocketSettings.isActive(LocketPatchFeature.POCKET_SHUTTER));
    }

    static boolean shouldBlock(Object source, boolean covered, boolean enabled) {
        return covered && enabled && source instanceof Enum<?>
                && "SOFTWARE_TAP".equals(((Enum<?>) source).name());
    }

    private static boolean validRange(float max) {
        return Float.isFinite(max) && max > 0f;
    }

    static boolean isCovered(float distance, float max) {
        return validRange(max) && Float.isFinite(distance) && distance >= 0f && distance < max;
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor != sensor) return;
        covered = event.values.length > 0 && isCovered(event.values[0], sensor.getMaximumRange());
    }

    @Override public void onAccuracyChanged(Sensor changed, int accuracy) {}
}
