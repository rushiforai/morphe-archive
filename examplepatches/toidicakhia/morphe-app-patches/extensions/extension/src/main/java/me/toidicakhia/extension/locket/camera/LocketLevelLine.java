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
import android.graphics.Canvas;
import android.graphics.Paint;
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

/** A thin horizon line over the camera preview. It is a separate view, so it is never in the photo. */
public final class LocketLevelLine extends View implements SensorEventListener {

    private static final Object TAG = new Object();
    static final float LEVEL_TOLERANCE = 1f;
    /** Beyond this the phone points at the floor or the sky and has no useful horizon. */
    private static final float FLAT_Z = 8.6f;

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect preview = new Rect();
    private final SensorManager sensors;
    private final LocketPreviewTracker tracker = new LocketPreviewTracker(this, this::onPreview);
    private boolean listening;
    private float gravityX;
    private float gravityY = SensorManager.GRAVITY_EARTH;
    private float gravityZ;

    private LocketLevelLine(Context context) {
        super(context);
        sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        line.setStrokeCap(Paint.Cap.ROUND);
        setClickable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setTag(TAG);
    }

    /** Hook: MainActivity.onCreate; also called when the switch changes. */
    public static void apply(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View root = activity.getWindow().getDecorView();
        if (!(root instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) root;
        decor.post(() -> {
            View existing = decor.findViewWithTag(TAG);
            boolean wanted = LocketSettings.LEVEL_LINE.isActive();
            if (wanted && existing == null) {
                decor.addView(new LocketLevelLine(activity), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else if (!wanted && existing != null) {
                decor.removeView(existing);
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
        listen(false);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            tracker.request();
        } else {
            listen(false);
        }
    }

    private void onPreview() {
        listen(LocketSettings.LEVEL_LINE.isActive() && tracker.area(preview) && getWindowVisibility() == VISIBLE);
        invalidate();
    }

    private void listen(boolean on) {
        if (on == listening || sensors == null) {
            return;
        }
        listening = on;
        if (!on) {
            sensors.unregisterListener(this);
            return;
        }
        Sensor sensor = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (sensor == null) {
            sensor = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (sensor != null) {
            sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // Light smoothing keeps the line calm with a raw accelerometer.
        gravityX += (event.values[0] - gravityX) * 0.35f;
        gravityY += (event.values[1] - gravityY) * 0.35f;
        gravityZ += (event.values[2] - gravityZ) * 0.35f;
        invalidate();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    /** Clockwise screen angle of the real horizon. */
    static float horizonDegrees(float x, float y) {
        return (float) Math.toDegrees(Math.atan2(x, y));
    }

    /** Level in portrait, upside down, or either landscape. */
    static boolean isLevel(float degrees) {
        float turns = degrees / 90f;
        return Math.abs(turns - Math.round(turns)) * 90f <= LEVEL_TOLERANCE;
    }

    static boolean isFlat(float z) {
        return Math.abs(z) > FLAT_Z;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Also covers pausing Locket Extra, which does not remove this view.
        if (!listening || !LocketSettings.LEVEL_LINE.isActive() || preview.isEmpty() || isFlat(gravityZ)) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;
        float degrees = horizonDegrees(gravityX, gravityY);
        boolean level = isLevel(degrees);
        float half = preview.width() * 0.18f;
        canvas.save();
        canvas.clipRect(preview);
        canvas.rotate(degrees, preview.exactCenterX(), preview.exactCenterY());
        line.setStrokeWidth(3f * density);
        line.setColor(0x40000000);
        canvas.drawLine(preview.exactCenterX() - half, preview.exactCenterY(), preview.exactCenterX() + half,
                preview.exactCenterY(), line);
        line.setStrokeWidth((level ? 2f : 1.25f) * density);
        line.setColor(level ? LocketUiKit.COLOR_ACCENT : 0xB3FFFFFF);
        canvas.drawLine(preview.exactCenterX() - half, preview.exactCenterY(), preview.exactCenterX() + half,
                preview.exactCenterY(), line);
        canvas.restore();
    }
}
