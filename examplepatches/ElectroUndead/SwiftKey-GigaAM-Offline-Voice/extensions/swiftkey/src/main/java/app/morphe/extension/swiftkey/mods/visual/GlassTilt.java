package app.morphe.extension.swiftkey.mods.visual;

import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.EditorInfo;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tilt-driven highlight offset for Liquid Glass keys. The gravity sensor is only listened to
 * while keys keep drawing; it unregisters itself shortly after the keyboard stops drawing.
 */
final class GlassTilt implements SensorEventListener {
    private static final String TAG = "GlassTilt";
    private static final long IDLE_MS = 2000;
    private static final long FRAME_MS = 33;

    private static GlassTilt instance;
    private static float x, y;

    private final SensorManager sensors;
    private final Sensor sensor;
    private final Map<View, Boolean> views = new WeakHashMap<>();
    private boolean registered;
    private long lastDraw;
    private long lastInvalidate;

    private GlassTilt(SensorManager sensors, Sensor sensor) {
        this.sensors = sensors;
        this.sensor = sensor;
    }

    /** Horizontal highlight shift, -0.5..0.5. */
    static float x() {
        return ModSettings.glassTiltLight() ? x : 0f;
    }

    /** Vertical highlight shift, -0.5..0.5. */
    static float y() {
        return ModSettings.glassTiltLight() ? y : 0f;
    }

    /** Called from each glass key draw. */
    static void onDraw(Drawable drawable) {
        Drawable.Callback cb = drawable.getCallback();
        if (cb instanceof View) applyFrost((View) cb);
        if (!ModSettings.glassTiltLight()) return;
        try {
            Drawable.Callback callback = drawable.getCallback();
            if (!(callback instanceof View)) return;
            View view = (View) callback;
            if (instance == null) {
                Context context = view.getContext().getApplicationContext();
                SensorManager sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
                if (sensors == null) return;
                Sensor sensor = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
                if (sensor == null) sensor = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                if (sensor == null) return;
                instance = new GlassTilt(sensors, sensor);
            }
            instance.views.put(view, Boolean.TRUE);
            instance.lastDraw = SystemClock.uptimeMillis();
            if (!instance.registered) {
                instance.registered = instance.sensors.registerListener(instance, instance.sensor,
                        SensorManager.SENSOR_DELAY_UI);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not start the tilt sensor", t);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long now = SystemClock.uptimeMillis();
        if (!ModSettings.glassTiltLight() || now - lastDraw > IDLE_MS) {
            sensors.unregisterListener(this);
            registered = false;
            x = 0f;
            y = 0f;
            return;
        }
        float nx = clamp(-event.values[0] / 9.81f) * 0.5f;
        float ny = clamp((event.values[1] - 6f) / 9.81f) * 0.5f;
        // Low-pass so the highlight glides instead of jittering.
        float fx = x + (nx - x) * 0.25f;
        float fy = y + (ny - y) * 0.25f;
        boolean moved = Math.abs(fx - x) > 0.004f || Math.abs(fy - y) > 0.004f;
        x = fx;
        y = fy;
        if (!moved || now - lastInvalidate < FRAME_MS) return;
        lastInvalidate = now;
        for (View view : new ArrayList<>(views.keySet())) {
            if (view != null && view.isAttachedToWindow()) view.invalidate();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private static float clamp(float v) {
        return Math.max(-1f, Math.min(1f, v));
    }

    private static int appliedBlur = -1;
    private static WeakReference<android.view.Window> blurWindow = new WeakReference<>(null);

    /**
     * Live blur of what is behind the keyboard window (Android 12+). Only visible where the
     * theme's keyboard background lets the screen show through.
     */
    static void applyFrost(View view) {
        // The IME window blur also blurs the entire activity behind the keyboard,
        // which makes the in-settings keyboard test unreadable. Glass key drawing
        // remains enabled; only the system-wide backdrop blur is disabled.
        if (Build.VERSION.SDK_INT < 31) return;
        Context context = view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof InputMethodService)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof InputMethodService)) return;
        EditorInfo editor = ((InputMethodService) context).getCurrentInputEditorInfo();
        if (editor == null || !"morphe_keyboard_test".equals(editor.privateImeOptions)) return;
        android.view.Window window = blurWindow.get();
        if (window == null) {
            Context c = context;
            while (c instanceof ContextWrapper && !(c instanceof InputMethodService)) {
                c = ((ContextWrapper) c).getBaseContext();
            }
            if (!(c instanceof InputMethodService)) return;
            android.app.Dialog dialog = ((InputMethodService) c).getWindow();
            window = dialog == null ? null : dialog.getWindow();
            if (window == null) return;
            blurWindow = new WeakReference<>(window);
        }
        if (appliedBlur == 0) return;
        try {
            window.setBackgroundBlurRadius(0);
            appliedBlur = 0;
        } catch (Throwable t) {
            Log.e(TAG, "Could not clear the keyboard blur", t);
        }
    }
}
