/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketViewfinderOverlay.java
// Java / Android API 26+ / Canvas Viewfinder Grid, Accelerometer Horizon Bar, Selfie Fill Light & Self-Timer HUD

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class LocketViewfinderOverlay extends View implements SensorEventListener {

    private static final String TAG_OVERLAY = "kazexor_locket_vf_overlay";
    private static final String TAG_TIMER = "kazexor_locket_timer_hud";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean pocketLockActive = false;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint horizonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    private volatile float rollDegrees = 0f;

    public LocketViewfinderOverlay(Context context) {
        super(context);
        setTag(TAG_OVERLAY);
        setClickable(false);
        setFocusable(false);

        float d = context.getResources().getDisplayMetrics().density;
        gridPaint.setColor(0x66FFFFFF);
        gridPaint.setStrokeWidth(Math.max(1f, d * 0.9f));
        gridPaint.setStyle(Paint.Style.STROKE);

        horizonPaint.setStrokeWidth(Math.max(2f, d * 2f));
        horizonPaint.setStrokeCap(Paint.Cap.ROUND);

        fillLightPaint.setColor(0x99FFF1D6);
        fillLightPaint.setStyle(Paint.Style.STROKE);
        fillLightPaint.setStrokeWidth(d * 18f);

        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    public static boolean isPocketLockActive() {
        return pocketLockActive;
    }

    public static void setPocketLockActive(boolean active) {
        pocketLockActive = active;
    }

    public static void syncForActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        View existing = root.findViewWithTag(TAG_OVERLAY);

        boolean needOverlay = LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)
                || LocketSettings.isActive(LocketPatchFeature.SELFIE_FLASH);

        if (!needOverlay) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing == null) {
            LocketViewfinderOverlay overlay = new LocketViewfinderOverlay(activity);
            root.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } else {
            if (existing instanceof LocketViewfinderOverlay) {
                ((LocketViewfinderOverlay) existing).syncSensor();
            }
            existing.invalidate();
        }
    }

    public static void triggerSelfTimerCountdown(final Activity activity, final int seconds) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        final FrameLayout root = (FrameLayout) decor;

        MAIN.post(() -> {
            View old = root.findViewWithTag(TAG_TIMER);
            if (old != null) root.removeView(old);

            final TextView hud = new TextView(activity);
            hud.setTag(TAG_TIMER);
            hud.setTextColor(Color.WHITE);
            hud.setTextSize(54f);
            hud.setShadowLayer(8f, 0f, 2f, Color.BLACK);
            hud.setGravity(Gravity.CENTER);
            root.addView(hud, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
            ));

            final int[] rem = { Math.max(1, seconds) };
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (rem[0] <= 0) {
                        root.removeView(hud);
                        return;
                    }
                    hud.setText(String.valueOf(rem[0]));
                    rem[0]--;
                    MAIN.postDelayed(this, 1000L);
                }
            };
            tick.run();
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncSensor();
    }

    private void syncSensor() {
        if (sensorManager == null || accelerometer == null) return;
        try {
            if (isAttachedToWindow() && LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            } else {
                sensorManager.unregisterListener(this);
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (sensorManager != null) {
            try {
                sensorManager.unregisterListener(this);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.values == null || event.values.length < 2) return;
        float x = event.values[0];
        float y = event.values[1];
        rollDegrees = (float) Math.toDegrees(Math.atan2(x, y));
        postInvalidateOnAnimation();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (LocketSettings.isActive(LocketPatchFeature.SELFIE_FLASH)) {
            float half = fillLightPaint.getStrokeWidth() / 2f;
            canvas.drawRect(half, half, w - half, h - half, fillLightPaint);
        }

        if (LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
            // Centered square viewfinder region (Rule of Thirds)
            float side = Math.min(w, h) * 0.88f;
            float left = (w - side) / 2f;
            float top = (h - side) / 2f;
            float third = side / 3f;
            canvas.drawLine(left + third, top, left + third, top + side, gridPaint);
            canvas.drawLine(left + 2f * third, top, left + 2f * third, top + side, gridPaint);
            canvas.drawLine(left, top + third, left + side, top + third, gridPaint);
            canvas.drawLine(left, top + 2f * third, left + side, top + 2f * third, gridPaint);

            // Real-time tilt horizon bar
            boolean level = Math.abs(rollDegrees) < 2.0f;
            horizonPaint.setColor(level ? 0xFF10B981 : 0xCCFFB800);
            float cx = w / 2f;
            float cy = h / 2f;
            float halfBar = side * 0.12f;
            canvas.save();
            canvas.rotate(-Math.max(-35f, Math.min(35f, rollDegrees)), cx, cy);
            canvas.drawLine(cx - halfBar, cy, cx + halfBar, cy, horizonPaint);
            canvas.restore();
        }
    }
}
