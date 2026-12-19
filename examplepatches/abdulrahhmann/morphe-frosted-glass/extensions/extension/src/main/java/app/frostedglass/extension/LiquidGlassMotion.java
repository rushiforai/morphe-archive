package app.frostedglass.extension;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.WeakHashMap;

/**
 * Low-power gravity/accelerometer specular light tracker for iOS Liquid Glass.
 * Smoothly shifts Fresnel rim catchlights as the user tilts their phone, and
 * automatically unregisters when all activities pause so idle power draw is zero.
 */
public final class LiquidGlassMotion {

    private static final float SMOOTHING = 0.16f;
    private static final float DELTA_THRESHOLD = 0.014f;
    private static final long MIN_INVALIDATE_INTERVAL_MS = 32L; // ~30 fps max shimmer update

    private static final Object LOCK = new Object();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<LiquidGlassDrawable, Boolean> ACTIVE_DRAWABLES = new WeakHashMap<>();

    private static SensorManager sensorManager;
    private static Sensor activeSensor;
    private static boolean registered;
    private static boolean motionEnabled = true;
    private static int resumedActivities = 0;

    private static volatile float tiltX = 0f;
    private static volatile float tiltY = 0f;
    private static float lastNotifiedX = 0f;
    private static float lastNotifiedY = 0f;
    private static long lastInvalidateMs = 0L;
    private static boolean invalidateScheduled = false;

    private static final Runnable INVALIDATE_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            invalidateScheduled = false;
            synchronized (LOCK) {
                Iterator<LiquidGlassDrawable> it = ACTIVE_DRAWABLES.keySet().iterator();
                while (it.hasNext()) {
                    LiquidGlassDrawable drawable = it.next();
                    if (drawable == null) {
                        it.remove();
                        continue;
                    }
                    View host = drawable.getHostView();
                    if (host == null || !host.isAttachedToWindow()) {
                        continue;
                    }
                    if (host.getVisibility() == View.VISIBLE && host.isShown()) {
                        drawable.invalidateSelf();
                    }
                }
            }
        }
    };

    private static final SensorEventListener LISTENER = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (!motionEnabled || event == null || event.values == null || event.values.length < 2) {
                return;
            }
            // Gravity in m/s^2 (~9.81). Map tilt gently to [-1, 1] for specular light shift.
            float rawX = clamp(-event.values[0] / 6.5f, -1f, 1f);
            float rawY = clamp((event.values[1] - 4.8f) / 6.5f, -1f, 1f);

            float nextX = tiltX + (rawX - tiltX) * SMOOTHING;
            float nextY = tiltY + (rawY - tiltY) * SMOOTHING;
            tiltX = nextX;
            tiltY = nextY;

            if (Math.abs(nextX - lastNotifiedX) >= DELTA_THRESHOLD
                    || Math.abs(nextY - lastNotifiedY) >= DELTA_THRESHOLD) {
                long now = SystemClock.uptimeMillis();
                if (now - lastInvalidateMs >= MIN_INVALIDATE_INTERVAL_MS) {
                    lastNotifiedX = nextX;
                    lastNotifiedY = nextY;
                    lastInvalidateMs = now;
                    scheduleInvalidate();
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    private LiquidGlassMotion() {
    }

    public static float getTiltX() {
        return motionEnabled ? tiltX : 0f;
    }

    public static float getTiltY() {
        return motionEnabled ? tiltY : 0f;
    }

    public static void setEnabled(Context context, boolean enabled) {
        synchronized (LOCK) {
            motionEnabled = enabled;
            if (!enabled) {
                tiltX = 0f;
                tiltY = 0f;
                lastNotifiedX = 0f;
                lastNotifiedY = 0f;
                unregisterLocked();
                scheduleInvalidate();
            } else if (resumedActivities > 0 && context != null) {
                registerLocked(context);
            }
        }
    }

    public static void registerDrawable(LiquidGlassDrawable drawable) {
        if (drawable == null) {
            return;
        }
        synchronized (LOCK) {
            ACTIVE_DRAWABLES.put(drawable, Boolean.TRUE);
        }
    }

    public static void unregisterDrawable(LiquidGlassDrawable drawable) {
        if (drawable == null) {
            return;
        }
        synchronized (LOCK) {
            ACTIVE_DRAWABLES.remove(drawable);
        }
    }

    public static void onActivityResumed(Activity activity, boolean enabled) {
        if (activity == null) {
            return;
        }
        synchronized (LOCK) {
            resumedActivities++;
            motionEnabled = enabled;
            if (motionEnabled) {
                registerLocked(activity);
            }
        }
    }

    public static void onActivityPaused() {
        synchronized (LOCK) {
            resumedActivities = Math.max(0, resumedActivities - 1);
            if (resumedActivities == 0) {
                unregisterLocked();
            }
        }
    }

    public static void notifyScrollInvalidation(View root) {
        if (root == null) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastInvalidateMs < 14L) {
            return;
        }
        lastInvalidateMs = now;
        synchronized (LOCK) {
            for (LiquidGlassDrawable drawable : ACTIVE_DRAWABLES.keySet()) {
                if (drawable == null || !drawable.usesBackdropRefraction()) {
                    continue;
                }
                View host = drawable.getHostView();
                if (host != null && host.isAttachedToWindow() && host.isShown()
                        && host.getRootView() == root.getRootView()) {
                    drawable.invalidateSelf();
                }
            }
        }
    }

    private static void registerLocked(Context context) {
        if (registered || context == null) {
            return;
        }
        try {
            if (sensorManager == null) {
                sensorManager = (SensorManager) context.getApplicationContext()
                        .getSystemService(Context.SENSOR_SERVICE);
            }
            if (sensorManager == null) {
                return;
            }
            if (activeSensor == null) {
                activeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
                if (activeSensor == null) {
                    activeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                }
            }
            if (activeSensor != null) {
                registered = sensorManager.registerListener(
                        LISTENER, activeSensor, SensorManager.SENSOR_DELAY_UI);
            }
        } catch (Throwable ignored) {
            registered = false;
        }
    }

    private static void unregisterLocked() {
        if (!registered || sensorManager == null) {
            return;
        }
        try {
            sensorManager.unregisterListener(LISTENER);
        } catch (Throwable ignored) {
        } finally {
            registered = false;
        }
    }

    private static void scheduleInvalidate() {
        if (!invalidateScheduled) {
            invalidateScheduled = true;
            MAIN_HANDLER.post(INVALIDATE_RUNNABLE);
        }
    }

    private static float clamp(float v, float min, float max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}
