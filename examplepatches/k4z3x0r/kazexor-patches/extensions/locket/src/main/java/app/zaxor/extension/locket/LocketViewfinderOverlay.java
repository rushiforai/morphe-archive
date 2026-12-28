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
import android.graphics.Rect;
import android.graphics.RectF;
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

    private final Rect previewClip = new Rect();
    private final RectF framing = new RectF();
    private final int[] previewLocation = new int[2];
    private final int[] overlayLocation = new int[2];
    private final android.view.ViewTreeObserver.OnGlobalLayoutListener previewLayout = this::syncPreview;
    private final java.util.HashMap<Class<?>, Boolean> previewTypes = new java.util.HashMap<>();
    private View cameraPreview;
    private TextView tools;

    private void syncTools(View preview) {
        boolean show = preview != null && LocketSettings.isActive(LocketPatchFeature.VIEWFINDER_TOOLS)
                && preview.getGlobalVisibleRect(new Rect()) && getContext() instanceof Activity;
        if (show && tools == null && getParent() instanceof FrameLayout) {
            Activity host = (Activity) getContext();
            tools = new TextView(host);
            tools.setText("☷");
            tools.setContentDescription(LocketPatchFeature.VIEWFINDER_TOOLS.getTitle());
            tools.setTextSize(24);
            tools.setGravity(Gravity.CENTER);
            tools.setTextColor(Color.WHITE);
            tools.setBackgroundColor(0x99000000);
            tools.setOnClickListener(v -> {
                android.widget.PopupMenu menu = new android.widget.PopupMenu(host, v);
                for (LocketPatchFeature f : LocketPatchFeature.values()) {
                    if (f.section != LocketPatchFeature.Section.CAMERA_CAPTURE || !LocketSettings.hasLiveControl(f)) continue;
                    menu.getMenu().add(f.getTitle()).setCheckable(true).setChecked(LocketSettings.isEnabled(f))
                            .setOnMenuItemClickListener(item -> {
                                LocketSettings.setEnabled(f, !item.isChecked());
                                LocketHooks.refreshTorch();
                                syncForActivity(host);
                                return true;
                            });
                }
                menu.show();
            });
            int size = Math.round(48 * getResources().getDisplayMetrics().density);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.END | Gravity.CENTER_VERTICAL);
            lp.setMarginEnd(size / 4);
            ((FrameLayout) getParent()).addView(tools, lp);
        }
        if (tools != null) tools.setVisibility(show ? VISIBLE : GONE);
    }
    private boolean guideVisible;
    private android.view.ViewTreeObserver previewObserver;

    enum Guide {
        SQUARE("1:1", 1f), CINEMA("2.39:1", 2.39f), WIDE("16:9", 16f / 9), PORTRAIT("4:5", .8f);

        final String label;
        final float ratio;

        Guide(String label, float ratio) {
            this.label = label;
            this.ratio = ratio;
        }
    }

    private static final String GUIDE_KEY = "lk_kx_framing_ratio";

    static Guide currentGuide() {
        String value = LocketSettings.getString(GUIDE_KEY, Guide.SQUARE.name());
        try {
            return Guide.valueOf(value);
        } catch (IllegalArgumentException unknown) {
            return Guide.SQUARE;
        }
    }

    static void chooseGuide(Guide guide) {
        LocketSettings.setString(GUIDE_KEY, guide.name());
    }

    static void fitGuide(Rect clip, Guide guide, RectF out) {
        float width = Math.min(clip.width(), clip.height() * guide.ratio) * .88f;
        float height = width / guide.ratio;
        out.set(clip.exactCenterX() - width / 2, clip.exactCenterY() - height / 2,
                clip.exactCenterX() + width / 2, clip.exactCenterY() + height / 2);
    }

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
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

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

        boolean needOverlay = LocketSettings.isActive(LocketPatchFeature.VIEWFINDER_TOOLS)
                || LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)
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
                ((LocketViewfinderOverlay) existing).syncPreview();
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
        previewObserver = getViewTreeObserver();
        previewObserver.addOnGlobalLayoutListener(previewLayout);
        syncPreview();
    }

    private void syncPreview() {
        View next = getWindowVisibility() == VISIBLE && (LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)
                || LocketSettings.isActive(LocketPatchFeature.VIEWFINDER_TOOLS))
                ? findCameraPreview(getRootView(), 0) : null;
        syncTools(next);
        if (cameraPreview != next) {
            cameraPreview = next;
            guideVisible = false;
        }
        syncSensor();
        invalidate();
    }

    View findCameraPreview(View node, int depth) {
        if (!node.isShown() || node.getAlpha() == 0f || node.getWidth() <= 0 || node.getHeight() <= 0 || depth > 32) return null;
        if (!(node instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) node;
        if (parent instanceof FrameLayout && isPreviewType(parent.getClass())) return node;
        for (int i = parent.getChildCount() - 1; i >= 0; --i) {
            View match = findCameraPreview(parent.getChildAt(i), depth + 1);
            if (match != null) return match;
        }
        return null;
    }

    private boolean isPreviewType(Class<?> type) {
        Boolean known = previewTypes.get(type);
        if (known != null) return known;
        boolean camera;
        // CameraX PreviewView is renamed in 688 but retains this public API.
        try {
            type.getMethod("getSurfaceProvider");
            type.getMethod("getPreviewStreamState");
            type.getMethod("getOutputTransform");
            camera = true;
        } catch (NoSuchMethodException | SecurityException otherView) {
            camera = false;
        }
        previewTypes.put(type, camera);
        return camera;
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (isAttachedToWindow()) syncPreview();
    }

    private void syncSensor() {
        if (sensorManager == null || accelerometer == null) return;
        try {
            if (isAttachedToWindow() && cameraPreview != null && LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            } else {
                sensorManager.unregisterListener(this);
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (previewObserver != null && previewObserver.isAlive()) {
            previewObserver.removeOnGlobalLayoutListener(previewLayout);
        }
        if (tools != null) {
            TextView old = tools;
            old.setVisibility(GONE);
            MAIN.post(() -> { if (old.getParent() instanceof FrameLayout) ((FrameLayout) old.getParent()).removeView(old); });
            tools = null;
        }
        previewObserver = null;
        cameraPreview = null;
        guideVisible = false;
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
            View target = cameraPreview;
            if (target == null || !target.isShown() || !target.getLocalVisibleRect(previewClip)) {
                guideVisible = false;
                return;
            }
            target.getLocationInWindow(previewLocation);
            getLocationInWindow(overlayLocation);
            previewClip.offset(previewLocation[0] - overlayLocation[0], previewLocation[1] - overlayLocation[1]);
            if (!previewClip.intersect(0, 0, w, h)) return;
            Guide guide = currentGuide();
            fitGuide(previewClip, guide, framing);
            if (guide != Guide.SQUARE) canvas.drawRect(framing, gridPaint);
            float horizontal = framing.width() / 3f;
            float vertical = framing.height() / 3f;
            for (int third = 1; third < 3; ++third) {
                float x = framing.left + third * horizontal;
                float y = framing.top + third * vertical;
                canvas.drawLine(x, framing.top, x, framing.bottom, gridPaint);
                canvas.drawLine(framing.left, y, framing.right, y, gridPaint);
            }
            if (!guideVisible) {
                guideVisible = true;
                android.util.Log.d("LocketCamera", "Camera framing guide visible");
            }

            // Real-time tilt horizon bar
            boolean level = Math.abs(rollDegrees) < 2.0f;
            horizonPaint.setColor(level ? 0xFF10B981 : 0xCCFFB800);
            float cx = framing.centerX();
            float cy = framing.centerY();
            float halfBar = Math.min(framing.width(), framing.height()) * 0.12f;
            canvas.save();
            canvas.rotate(-Math.max(-35f, Math.min(35f, rollDegrees)), cx, cy);
            canvas.drawLine(cx - halfBar, cy, cx + halfBar, cy, horizonPaint);
            canvas.restore();
        }
    }
}
