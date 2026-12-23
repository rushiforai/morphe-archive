package app.morphe.extension.syncforreddit.ui.glass;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Tilt: the wash drifts a little against the way the phone is tilted, so the glass seems to sit
 * a little above it. Off unless chosen.
 *
 * <p>Read from gravity. Side to side it is measured from level, since a phone is held level that
 * way; forward and back it is measured from a baseline that follows over about twenty seconds,
 * since how far a phone is tipped back depends on how it is held. A baseline that followed in two
 * seconds, as the first version's did, took back any tilt that was held, so on a phone the wash
 * seemed not to move at all. The sensor is only
 * listened to while a screen of the app is in front, the Glass style is chosen, and Tilt is on.
 */
final class GlassTilt implements SensorEventListener {
    private GlassTilt() {}

    private static final GlassTilt LISTENER = new GlassTilt();

    /** How far the phone is tilted from where it settled, from -1 to 1 across and down. */
    static volatile float across;
    static volatile float down;

    private static float baseAcross = Float.NaN;
    private static float baseDown;
    private static float drawnAcross;
    private static float drawnDown;
    private static long drawnAt;

    /** How quickly the forward baseline follows, per reading: about twenty seconds to settle. */
    private static final float SETTLE = 0.003f;
    /** How much of the gap to the reading the shown tilt closes, per reading. */
    private static final float FOLLOW = 0.18f;
    /** At most this often is the wash drawn again, and only for a visible change. */
    private static final long EVERY_MS = 33;

    private static final Set<Aurora> washes =
            Collections.newSetFromMap(new WeakHashMap<>());

    @Nullable
    private static WeakReference<Activity> listeningFor;

    /** A wash drawn somewhere, to be drawn again as the phone tilts. */
    static void drawing(Aurora wash) {
        synchronized (washes) {
            washes.add(wash);
        }
    }

    /** As a screen comes to the front, or a setting changes with one in front. */
    static void resumed(@Nullable Activity activity) {
        if (activity == null) return;
        boolean wanted = GlassConfig.tilt && GlassLook.on();
        if (!wanted) {
            stop();
            return;
        }
        Activity current = listeningFor == null ? null : listeningFor.get();
        if (current == activity) return;
        stop();
        try {
            SensorManager sensors = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sensors == null) return;
            Sensor gravity = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
            if (gravity == null) gravity = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (gravity == null) return;
            baseAcross = Float.NaN;
            sensors.registerListener(LISTENER, gravity, SensorManager.SENSOR_DELAY_UI);
            listeningFor = new WeakReference<>(activity);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: no tilt: " + ex);
        }
    }

    static void paused(@Nullable Activity activity) {
        Activity current = listeningFor == null ? null : listeningFor.get();
        if (current == null || current == activity) stop();
    }

    private static void stop() {
        Activity current = listeningFor == null ? null : listeningFor.get();
        listeningFor = null;
        if (current != null) {
            try {
                SensorManager sensors =
                        (SensorManager) current.getSystemService(Context.SENSOR_SERVICE);
                if (sensors != null) sensors.unregisterListener(LISTENER);
            } catch (Throwable ignored) {
                // Gone with the screen.
            }
        }
        if (across != 0f || down != 0f) {
            across = 0f;
            down = 0f;
            redraw();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0] / SensorManager.GRAVITY_EARTH;
        float y = event.values[1] / SensorManager.GRAVITY_EARTH;
        if (Float.isNaN(baseAcross)) {
            baseAcross = x;
            baseDown = y;
        }
        baseDown += (y - baseDown) * SETTLE;
        float wantAcross = clamp(-x * 2f);
        float wantDown = clamp((y - baseDown) * 2.5f);
        across += (wantAcross - across) * FOLLOW;
        down += (wantDown - down) * FOLLOW;
        long now = SystemClock.uptimeMillis();
        if (now - drawnAt >= EVERY_MS
                && (Math.abs(across - drawnAcross) > 0.004f || Math.abs(down - drawnDown) > 0.004f)) {
            drawnAt = now;
            drawnAcross = across;
            drawnDown = down;
            redraw();
        }
    }

    private static float clamp(float value) {
        return Math.max(-1f, Math.min(1f, value));
    }

    private static void redraw() {
        Aurora[] all;
        synchronized (washes) {
            all = washes.toArray(new Aurora[0]);
        }
        for (Aurora wash : all) {
            if (wash != null) wash.invalidateSelf();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
