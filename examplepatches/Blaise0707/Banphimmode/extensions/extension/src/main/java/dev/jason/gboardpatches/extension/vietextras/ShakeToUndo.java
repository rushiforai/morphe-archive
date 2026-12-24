package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.util.Arrays;

/** Shaking the phone while the keyboard is open offers undo and redo. */
final class ShakeToUndo implements SensorEventListener {
    private static final float FORCE = 13f;
    private static final int SWINGS = 4;
    private static final long WINDOW_NS = 900_000_000L;
    private static final long PAUSE_NS = 2_000_000_000L;

    private static ShakeToUndo active;

    private final View anchor;
    private final SensorManager manager;
    private final float[] gravity = new float[3];
    private boolean started;
    private int axis = -1;
    private float sign;
    private int swings;
    private long firstSwing;
    private long quietUntil;

    private ShakeToUndo(View anchor, SensorManager manager) {
        this.anchor = anchor;
        this.manager = manager;
    }

    static void onKeyboardShown(View anchor) {
        Context context = anchor.getContext();
        if (!ExtrasSettings.shakeToUndo(context)) return;
        SensorManager manager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        Sensor sensor = manager == null ? null : manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (sensor == null) return;
        active = new ShakeToUndo(anchor, manager);
        manager.registerListener(active, sensor, SensorManager.SENSOR_DELAY_UI, KeyboardHost.MAIN);
    }

    static void onKeyboardHidden() {
        if (active != null) active.manager.unregisterListener(active);
        active = null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        try {
            // A hidden keyboard draws no frames, so this is what notices it and stops the sensor.
            if (!KeyboardHost.isKeyArea(anchor)) {
                KeyboardHost.hidden();
            } else if (isShake(event)) {
                offer();
            }
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "shake failed", t);
        }
    }

    /** Counts strong swings that keep reversing along one axis. */
    private boolean isShake(SensorEvent event) {
        int strongest = 0;
        float[] force = new float[3];
        for (int i = 0; i < 3; i++) {
            if (!started) gravity[i] = event.values[i];
            gravity[i] += 0.1f * (event.values[i] - gravity[i]);
            force[i] = event.values[i] - gravity[i];
            if (Math.abs(force[i]) > Math.abs(force[strongest])) strongest = i;
        }
        started = true;
        if (event.timestamp < quietUntil || Math.abs(force[strongest]) < FORCE) return false;
        if (swings == 0 || event.timestamp - firstSwing > WINDOW_NS || strongest != axis) {
            axis = strongest;
            sign = Math.signum(force[strongest]);
            swings = 1;
            firstSwing = event.timestamp;
        } else if (Math.signum(force[strongest]) != sign) {
            sign = -sign;
            swings++;
        }
        if (swings < SWINGS) return false;
        swings = 0;
        quietUntil = event.timestamp + PAUSE_NS;
        return true;
    }

    private void offer() {
        InputMethodService service = KeyboardHost.service(anchor);
        if (service == null) return;
        KeyboardHost.showChips(anchor, Arrays.asList("Hoàn tác", "Làm lại", ""),
                Arrays.asList(PanelIcons.UNDO, PanelIcons.REDO, PanelIcons.CLOSE), 5000,
                position -> {
                    InputConnection connection = service.getCurrentInputConnection();
                    if (connection == null || position > 1) return;
                    connection.finishComposingText();
                    connection.performContextMenuAction(
                            position == 0 ? android.R.id.undo : android.R.id.redo);
                });
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
