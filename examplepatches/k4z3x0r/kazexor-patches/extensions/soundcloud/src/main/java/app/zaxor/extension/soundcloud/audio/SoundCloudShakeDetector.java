// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudShakeDetector.java
// Java / Android API 26+ / Accelerometer shake-to-skip or play/pause controller

package app.zaxor.extension.soundcloud.audio;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudShakeDetector {

    private static final long DEBOUNCE_MS = 1200L;
    private static final SensorEventListener LISTENER = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (event == null || event.values == null || event.values.length < 3) return;
            if (!SoundCloudSettings.isActive("shake_controls")) return;
            float magG = computeMagnitudeG(event.values[0], event.values[1], event.values[2]);
            float threshold = thresholdForSensitivity(SoundCloudSettings.getShakeSensitivity());
            long now = SystemClock.elapsedRealtime();
            if (shouldTrigger(magG, threshold, now, lastTriggerWallMs)) {
                lastTriggerWallMs = now;
                String action = SoundCloudSettings.getShakeAction();
                SoundCloudLogger.info("Shake detected (" + magG + "g) -> " + action);
                if ("play_pause".equals(action)) {
                    SoundCloudPlaybackSpeed.togglePlayPause();
                } else {
                    SoundCloudPlaybackSpeed.skipToNext();
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    private static volatile SensorManager registeredManager;
    private static volatile boolean registered;
    private static volatile long lastTriggerWallMs;

    private SoundCloudShakeDetector() {
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !SoundCloudSettings.isActive("shake_controls")) {
            unregister();
            return;
        }
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            if (!registered) {
                sm.registerListener(LISTENER, accel, SensorManager.SENSOR_DELAY_UI);
                registeredManager = sm;
                registered = true;
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityPaused() {
        unregister();
    }

    private static void unregister() {
        SensorManager sm = registeredManager;
        if (registered && sm != null) {
            try {
                sm.unregisterListener(LISTENER);
            } catch (Throwable ignored) {
            }
        }
        registered = false;
        registeredManager = null;
    }

    public static float computeMagnitudeG(float x, float y, float z) {
        return (float) (Math.sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH);
    }

    public static float thresholdForSensitivity(int level) {
        switch (level) {
            case 0: return 3.0f; // Low
            case 2: return 1.85f; // High
            default: return 2.35f; // Medium
        }
    }

    public static boolean shouldTrigger(float magG, float thresholdG, long nowMs, long prevMs) {
        return magG >= thresholdG && (nowMs - prevMs) >= DEBOUNCE_MS;
    }
}
