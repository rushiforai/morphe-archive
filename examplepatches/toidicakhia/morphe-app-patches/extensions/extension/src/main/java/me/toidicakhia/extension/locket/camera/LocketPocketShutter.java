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
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Blocks accidental captures while the proximity sensor is covered over a live viewfinder. */
public final class LocketPocketShutter extends View implements SensorEventListener {
    private static final String TAG = "LocketPocketShutter";
    private static volatile LocketPocketShutter active;

    private final SensorManager sensors;
    private final Sensor proximity;
    private final Rect preview = new Rect();
    private final LocketPreviewTracker tracker = new LocketPreviewTracker(this, this::updateListening);
    private volatile boolean listening;
    private volatile boolean covered;

    private LocketPocketShutter(Context context, SensorManager sensors, Sensor proximity) {
        super(context);
        this.sensors = sensors;
        this.proximity = proximity;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** Called on activity creation and when the Locket Extra switch changes. */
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
            if (!LocketSettings.POCKET_SHUTTER.isActive()) {
                if (existing != null) {
                    decor.removeView(existing);
                }
                return;
            }
            if (existing == null) {
                SensorManager manager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
                Sensor sensor = manager == null ? null : manager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
                if (sensor != null) {
                    LocketPocketShutter guard = new LocketPocketShutter(activity, manager, sensor);
                    guard.setTag(TAG);
                    decor.addView(guard, new FrameLayout.LayoutParams(0, 0));
                }
            }
        });
    }

    /** Returns true only for a new capture while the active viewfinder sensor is covered. */
    public static boolean shouldBlock(boolean recordingOrReview) {
        LocketPocketShutter guard = active;
        return shouldBlock(LocketSettings.POCKET_SHUTTER.isActive(), guard != null && guard.listening,
                guard != null && guard.covered, recordingOrReview);
    }

    static boolean shouldBlock(boolean enabled, boolean listening, boolean covered,
            boolean recordingOrReview) {
        return enabled && listening && covered && !recordingOrReview;
    }

    static boolean isNear(float distance, float maxRange) {
        return !Float.isNaN(distance) && distance >= 0f && distance < maxRange;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        tracker.attach();
    }

    @Override protected void onDetachedFromWindow() {
        tracker.detach();
        stopListening();
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) tracker.request(); else stopListening();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) tracker.request(); else stopListening();
    }

    private boolean hasLivePreview() {
        return isAttachedToWindow() && getWindowVisibility() == VISIBLE && hasWindowFocus()
                && LocketSettings.POCKET_SHUTTER.isActive()
                && !LocketCameraControls.isReviewScreen() && tracker.area(preview);
    }

    private void updateListening() {
        if (hasLivePreview()) {
            if (!listening) {
                covered = false;
                listening = sensors.registerListener(this, proximity, SensorManager.SENSOR_DELAY_NORMAL);
                if (listening) active = this;
            }
        } else {
            stopListening();
        }
    }

    private void stopListening() {
        if (listening) sensors.unregisterListener(this);
        listening = false;
        covered = false;
        if (active == this) active = null;
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (!listening) return;
        if (!hasLivePreview()) {
            stopListening();
            return;
        }
        if (event.sensor == proximity && event.values.length > 0) {
            covered = isNear(event.values[0], proximity.getMaximumRange());
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
