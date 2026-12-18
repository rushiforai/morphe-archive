/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketIosViewfinderOverlay.java
// Java / Android API 26+ / Pixel-accurate iOS-style 4-corner vector Viewfinder HUD with real Zoom, Timer, Live Style Tint & Mic Mute

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Renders the clean iOS Locket camera viewfinder controls directly inside the live clipped square
 * camera preview bounds, tracking its position and auto-hiding whenever the user navigates away
 * from the camera (History, Journal, Chat, Profile):
 * <ul>
 *   <li>Top-Left (below Flash): frosted circular Mic toggle (real {@link AudioManager#setMicrophoneMute})</li>
 *   <li>Top-Right: borderless white Timer stopwatch (real 3s / 5s / 10s live countdown + auto-shutter)</li>
 *   <li>Bottom-Left: borderless white Film Camera Styles (instant live viewfinder tint + capture LUT)</li>
 *   <li>Bottom-Center: frosted-glass {@code 1× | 2×} zoom pill (real multi-touch pinch zoom on CameraX)</li>
 *   <li>Bottom-Right: borderless white Face Beauty &amp; FX sparkle (Wave 16 Dark Glass Apex Tools)</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketIosViewfinderOverlay {

    private static final String TAG_IOS_HUD = "kazexor_ios_viewfinder_hud";

    private LocketIosViewfinderOverlay() {
    }

    public static boolean shouldAttach() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        return LocketWave15NativeEngine.isCameraStylesActive()
                || LocketWave16ApexEngine.isAnyQuickToolActive()
                || LocketPatchesSettings.isActive(LocketPatchFeature.INTERACTIVE_ZOOM_PICKER);
    }

    public static void attachOrRefresh(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) {
            return;
        }
        if (!shouldAttach()) {
            detach(activity);
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        root.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            View existing = root.findViewWithTag(TAG_IOS_HUD);
            if (existing instanceof IosHudContainer) {
                ((IosHudContainer) existing).updateLiveStyleTint();
                return;
            }
            IosHudContainer hud = new IosHudContainer(activity, root);
            hud.setTag(TAG_IOS_HUD);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            root.addView(hud, lp);
        });
    }

    public static void detach(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        root.post(() -> {
            View existing = root.findViewWithTag(TAG_IOS_HUD);
            if (existing != null) {
                root.removeView(existing);
            }
        });
    }

    private static final class IosHudContainer extends FrameLayout {

        private final Activity activity;
        private final ViewGroup root;
        private final float dp;
        private final FrameLayout innerBox;
        private final View styleTintView;
        private final TextView countdownView;
        private final View shutterInterceptorView;
        private LinearLayout timerInlineBar;
        private final TextView[] timerOptionViews = new TextView[4];
        private final int[] timerOptionSecs = {0, 3, 5, 10};
        private boolean timerBarExpanded;
        private TextView timerBadgeView;
        private VectorIconView timerBtnView;
        private final int[] locBuf = new int[2];
        private int lastLeft = -1;
        private int lastTop = -1;
        private int lastWidth = -1;
        private int lastHeight = -1;
        private int lastInterceptorLeft = -1;
        private int lastInterceptorTop = -1;
        private boolean lastVisible;
        private int armedTimerSeconds;
        private boolean countdownActive;
        private Runnable pendingCountdownTick;
        private WeakReference<View> lastStyledCamView;

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncBoundsWithCameraPreview();
            return true;
        };

        IosHudContainer(Activity activity, ViewGroup root) {
            super(activity);
            this.activity = activity;
            this.root = root;
            this.dp = activity.getResources().getDisplayMetrics().density;
            setClickable(false);
            setFocusable(false);

            this.innerBox = new FrameLayout(activity);
            innerBox.setClickable(false);
            innerBox.setFocusable(false);
            innerBox.setVisibility(View.GONE);
            addView(innerBox, new LayoutParams(0, 0));

            // 0. Live rounded color-grading tint preview layer (bottom child, non-interactive)
            this.styleTintView = new View(activity);
            styleTintView.setClickable(false);
            styleTintView.setFocusable(false);
            innerBox.addView(styleTintView, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            updateLiveStyleTint();

            // Center countdown display for real auto-shutter self-timer
            this.countdownView = new TextView(activity);
            countdownView.setTextColor(Color.WHITE);
            countdownView.setTextSize(72f);
            countdownView.setTypeface(Typeface.DEFAULT_BOLD);
            countdownView.setGravity(Gravity.CENTER);
            countdownView.setShadowLayer(12f, 0f, 3f, 0xCC000000);
            countdownView.setVisibility(View.GONE);
            countdownView.setOnClickListener(v -> cancelCountdown(true));
            LayoutParams cdLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cdLp.gravity = Gravity.CENTER;
            innerBox.addView(countdownView, cdLp);

            // Transparent shutter-button interceptor: ONLY visible when self-timer is armed (>0s)
            // so tapping Locket's Shutter starts the countdown instead of snapping immediately.
            this.shutterInterceptorView = new View(activity);
            shutterInterceptorView.setClickable(true);
            shutterInterceptorView.setFocusable(false);
            shutterInterceptorView.setContentDescription("Armed Timer Shutter");
            shutterInterceptorView.setVisibility(View.GONE);
            shutterInterceptorView.setOnClickListener(v -> {
                if (countdownActive) {
                    cancelCountdown(true);
                } else if (armedTimerSeconds > 0) {
                    startCountdownAndSnap(armedTimerSeconds);
                }
            });
            addView(shutterInterceptorView, new LayoutParams(dp(116), dp(116)));

            buildIosControls();
            syncBoundsWithCameraPreview();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            cancelCountdown(false);
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
            }
            super.onDetachedFromWindow();
        }

        void updateLiveStyleTint() {
            String style = LocketWave15NativeEngine.getActiveCameraStyle();
            boolean hasStyle = LocketWave15NativeEngine.isCameraStylesActive()
                    && !LocketWave15NativeEngine.STYLE_CLASSIC.equals(style);
            int glowPct = LocketWave16ApexEngine.isPortraitSkinGlowActive()
                    ? LocketWave16ApexEngine.getPortraitGlowIntensity() : 0;
            boolean hasGlow = glowPct > 0;

            View camView = findCameraPreviewView(root);
            if (camView instanceof TextureView) {
                TextureView tv = (TextureView) camView;
                Paint layerPaint = null;
                if (hasStyle || hasGlow) {
                    ColorMatrix cm = hasStyle
                            ? LocketWave15NativeEngine.buildStyleMatrix(style)
                            : new ColorMatrix();
                    if (hasGlow) {
                        float s = glowPct / 100f;
                        cm.postConcat(new ColorMatrix(new float[]{
                                1f + 0.05f * s, 0f, 0f, 0f, 6f * s,
                                0f, 1f + 0.03f * s, 0f, 0f, 4f * s,
                                0f, 0f, 1f + 0.01f * s, 0f, 2f * s,
                                0f, 0f, 0f, 1f, 0f
                        }));
                    }
                    layerPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                    layerPaint.setColorFilter(new ColorMatrixColorFilter(cm));
                }
                try {
                    tv.setLayerPaint(layerPaint);
                    tv.invalidate();
                    lastStyledCamView = new WeakReference<>(tv);
                    styleTintView.setBackgroundColor(Color.TRANSPARENT);
                    return;
                } catch (Throwable ignored) {
                }
            }

            // Fallback translucent tint when running on SurfaceView
            int tint = hasStyle ? resolveLiveTintColor(style) : Color.TRANSPARENT;
            if (tint == Color.TRANSPARENT) {
                styleTintView.setBackgroundColor(Color.TRANSPARENT);
            } else {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(tint);
                gd.setCornerRadius(44f * dp);
                styleTintView.setBackground(gd);
            }
            if (camView != null) {
                lastStyledCamView = new WeakReference<>(camView);
            }
        }

        private void buildIosControls() {
            // 1. Top-Left (below Flash): frosted circular Mic toggle (real AudioManager mute)
            final VectorIconView micBtn = new VectorIconView(activity, dp, VectorIconView.KIND_MIC);
            micBtn.setContentDescription("Mic");
            micBtn.setActiveState(!isMicMuted(activity));
            micBtn.setOnClickListener(v -> {
                boolean nowMuted = !isMicMuted(activity);
                applyMicMute(activity, nowMuted);
                micBtn.setActiveState(!nowMuted);
                Toast.makeText(activity,
                        nowMuted ? LocketI18n.tr("Đã tắt Mic (Tắt tiếng quay video)", "Mic Muted")
                                : LocketI18n.tr("Đã bật Mic", "Mic On"),
                        Toast.LENGTH_SHORT).show();
            });
            LayoutParams micLp = new LayoutParams(dp(36), dp(36));
            micLp.gravity = Gravity.TOP | Gravity.START;
            micLp.leftMargin = dp(20);
            micLp.topMargin = dp(64);
            innerBox.addView(micBtn, micLp);

            // 2. Top-Right: iPhone-style inline frosted pill (Tắt · 3s · 5s · 10s) + crisp white Timer stopwatch
            LinearLayout timerWrap = new LinearLayout(activity);
            timerWrap.setOrientation(LinearLayout.HORIZONTAL);
            timerWrap.setGravity(Gravity.CENTER_VERTICAL);

            this.timerInlineBar = new LinearLayout(activity);
            timerInlineBar.setOrientation(LinearLayout.HORIZONTAL);
            timerInlineBar.setGravity(Gravity.CENTER_VERTICAL);
            int tpH = dp(4);
            int tpV = dp(2);
            timerInlineBar.setPadding(tpH, tpV, tpH, tpV);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(0x77000000);
            barBg.setCornerRadius(18f * dp);
            barBg.setStroke(Math.max(1, Math.round(0.8f * dp)), 0x26FFFFFF);
            timerInlineBar.setBackground(barBg);
            timerInlineBar.setVisibility(View.GONE);

            final String[] optLabels = {LocketI18n.tr("Tắt", "Off"), "3s", "5s", "10s"};
            final String[] optDescs = {"Timer Off", "Timer 3s", "Timer 5s", "Timer 10s"};
            for (int i = 0; i < timerOptionSecs.length; i++) {
                final int sec = timerOptionSecs[i];
                TextView opt = new TextView(activity);
                opt.setText(optLabels[i]);
                opt.setContentDescription(optDescs[i]);
                opt.setTextSize(12f);
                opt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                opt.setGravity(Gravity.CENTER);
                opt.setPadding(dp(9), dp(5), dp(9), dp(5));
                opt.setOnClickListener(v -> {
                    setArmedTimer(sec);
                    setTimerBarExpanded(false);
                });
                timerOptionViews[i] = opt;
                timerInlineBar.addView(opt, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            refreshTimerOptionStyles();
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barLp.rightMargin = dp(6);
            timerWrap.addView(timerInlineBar, barLp);

            this.timerBadgeView = new TextView(activity);
            timerBadgeView.setTextColor(0xFFFDE047);
            timerBadgeView.setTextSize(12f);
            timerBadgeView.setTypeface(Typeface.DEFAULT_BOLD);
            timerBadgeView.setShadowLayer(4f, 0f, 1.5f, 0x99000000);
            timerBadgeView.setPadding(0, 0, dp(4), 0);
            timerBadgeView.setVisibility(View.GONE);
            timerWrap.addView(timerBadgeView);

            this.timerBtnView = new VectorIconView(activity, dp, VectorIconView.KIND_TIMER);
            timerBtnView.setContentDescription("Camera Timer");
            timerBtnView.setActiveState(false);
            timerWrap.addView(timerBtnView, new LinearLayout.LayoutParams(dp(34), dp(34)));

            OnClickListener toggleTimerBar = v -> {
                if (countdownActive) {
                    cancelCountdown(true);
                    return;
                }
                setTimerBarExpanded(!timerBarExpanded);
            };
            timerBtnView.setOnClickListener(toggleTimerBar);
            timerBadgeView.setOnClickListener(toggleTimerBar);

            LayoutParams timerLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            timerLp.gravity = Gravity.TOP | Gravity.END;
            timerLp.rightMargin = dp(18);
            timerLp.topMargin = dp(18);
            innerBox.addView(timerWrap, timerLp);

            // 3. Bottom-Left: borderless crisp white vintage Camera Styles icon
            final VectorIconView styleBtn = new VectorIconView(activity, dp, VectorIconView.KIND_CAMERA_STYLE);
            styleBtn.setContentDescription("Camera Styles");
            styleBtn.setOnClickListener(v -> showDarkCameraStylesPicker(activity, this::updateLiveStyleTint));
            styleBtn.setOnLongClickListener(v -> {
                LocketApexCreativeStudioDialog.show(activity);
                return true;
            });
            LayoutParams styleLp = new LayoutParams(dp(38), dp(38));
            styleLp.gravity = Gravity.BOTTOM | Gravity.START;
            styleLp.leftMargin = dp(18);
            styleLp.bottomMargin = dp(18);
            innerBox.addView(styleBtn, styleLp);

            // 4. Bottom-Center (cleanly above stock Photo/Video toggle): iOS Frosted Glass 1x | 2x Zoom Pill
            LinearLayout zoomPill = new LinearLayout(activity);
            zoomPill.setOrientation(LinearLayout.HORIZONTAL);
            zoomPill.setGravity(Gravity.CENTER_VERTICAL);
            int zp = dp(3);
            zoomPill.setPadding(zp, zp, zp, zp);
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(0x44000000);
            pillBg.setCornerRadius(20f * dp);
            zoomPill.setBackground(pillBg);

            final double[] activeZoom = {1.0};
            final TextView z1 = buildZoomStopButton("1×", true);
            final TextView z2 = buildZoomStopButton("2×", false);
            z1.setOnClickListener(v -> {
                if (activeZoom[0] != 1.0) {
                    activeZoom[0] = 1.0;
                    styleZoomStop(z1, true);
                    styleZoomStop(z2, false);
                    applyRealCameraZoom(1.0, false);
                }
            });
            z2.setOnClickListener(v -> {
                if (activeZoom[0] != 2.0) {
                    activeZoom[0] = 2.0;
                    styleZoomStop(z1, false);
                    styleZoomStop(z2, true);
                    applyRealCameraZoom(2.0, true);
                }
            });
            zoomPill.addView(z1, new LinearLayout.LayoutParams(dp(34), dp(34)));
            LinearLayout.LayoutParams z2Lp = new LinearLayout.LayoutParams(dp(34), dp(34));
            z2Lp.leftMargin = dp(4);
            zoomPill.addView(z2, z2Lp);

            LayoutParams zoomLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zoomLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            zoomLp.bottomMargin = dp(64);
            innerBox.addView(zoomPill, zoomLp);

            // 5. Bottom-Right: borderless crisp white Beauty & FX smiling face + sparkle icon
            final VectorIconView fxBtn = new VectorIconView(activity, dp, VectorIconView.KIND_BEAUTY_FX);
            fxBtn.setContentDescription("Beauty & FX");
            fxBtn.setOnClickListener(v -> LocketWave16ApexEngine.showQuickApexToolsSheet(activity));
            LayoutParams fxLp = new LayoutParams(dp(38), dp(38));
            fxLp.gravity = Gravity.BOTTOM | Gravity.END;
            fxLp.rightMargin = dp(18);
            fxLp.bottomMargin = dp(18);
            innerBox.addView(fxBtn, fxLp);
        }

        private void setTimerBarExpanded(boolean expanded) {
            timerBarExpanded = expanded;
            if (timerInlineBar != null) {
                if (expanded) {
                    refreshTimerOptionStyles();
                    timerInlineBar.setAlpha(0f);
                    timerInlineBar.setVisibility(View.VISIBLE);
                    timerInlineBar.animate().alpha(1f).setDuration(140L).start();
                } else {
                    timerInlineBar.setVisibility(View.GONE);
                }
            }
            if (timerBadgeView != null) {
                boolean showBadge = !expanded && armedTimerSeconds > 0;
                timerBadgeView.setVisibility(showBadge ? View.VISIBLE : View.GONE);
            }
        }

        private void refreshTimerOptionStyles() {
            for (int i = 0; i < timerOptionViews.length; i++) {
                TextView tv = timerOptionViews[i];
                if (tv == null) {
                    continue;
                }
                boolean selected = (timerOptionSecs[i] == armedTimerSeconds);
                if (selected) {
                    GradientDrawable pill = new GradientDrawable();
                    pill.setColor(0x38FFFFFF);
                    pill.setCornerRadius(14f * dp);
                    tv.setBackground(pill);
                    tv.setTextColor(0xFFFDE047);
                } else {
                    tv.setBackgroundColor(Color.TRANSPARENT);
                    tv.setTextColor(0xDDFFFFFF);
                }
            }
        }

        private void setArmedTimer(int seconds) {
            cancelCountdown(false);
            armedTimerSeconds = Math.max(0, seconds);
            refreshTimerOptionStyles();
            if (armedTimerSeconds > 0) {
                if (timerBtnView != null) {
                    timerBtnView.setActiveState(true);
                }
                if (timerBadgeView != null) {
                    timerBadgeView.setText(armedTimerSeconds + "s");
                    timerBadgeView.setVisibility(timerBarExpanded ? View.GONE : View.VISIBLE);
                }
                syncShutterInterceptorBounds();
            } else {
                if (timerBtnView != null) {
                    timerBtnView.setActiveState(false);
                }
                if (timerBadgeView != null) {
                    timerBadgeView.setVisibility(View.GONE);
                }
                shutterInterceptorView.setVisibility(View.GONE);
            }
        }

        private void startCountdownAndSnap(int seconds) {
            setTimerBarExpanded(false);
            cancelCountdown(false);
            countdownActive = true;
            if (timerBtnView != null) {
                timerBtnView.setActiveState(true);
            }
            if (timerBadgeView != null) {
                timerBadgeView.setText(seconds + "s");
                timerBadgeView.setVisibility(View.VISIBLE);
            }
            countdownView.setVisibility(View.VISIBLE);
            final int[] remaining = {seconds};
            pendingCountdownTick = new Runnable() {
                @Override
                public void run() {
                    if (!countdownActive || activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (remaining[0] > 0) {
                        countdownView.setText(String.valueOf(remaining[0]));
                        countdownView.setScaleX(1.25f);
                        countdownView.setScaleY(1.25f);
                        countdownView.animate().scaleX(1f).scaleY(1f).setDuration(260L).start();
                        if (timerBadgeView != null) {
                            timerBadgeView.setText(remaining[0] + "s");
                        }
                        remaining[0]--;
                        postDelayed(this, 1000L);
                    } else {
                        countdownActive = false;
                        armedTimerSeconds = 0;
                        refreshTimerOptionStyles();
                        countdownView.setVisibility(View.GONE);
                        if (timerBadgeView != null) {
                            timerBadgeView.setVisibility(View.GONE);
                        }
                        if (timerBtnView != null) {
                            timerBtnView.setActiveState(false);
                        }
                        // Hide interceptor BEFORE firing the real shutter tap so Locket snaps cleanly once at 0
                        shutterInterceptorView.setVisibility(View.GONE);
                        post(IosHudContainer.this::dispatchShutterTap);
                    }
                }
            };
            pendingCountdownTick.run();
        }

        private void cancelCountdown(boolean showToast) {
            if (pendingCountdownTick != null) {
                removeCallbacks(pendingCountdownTick);
                pendingCountdownTick = null;
            }
            boolean wasActive = countdownActive;
            countdownActive = false;
            countdownView.setVisibility(View.GONE);
            if (armedTimerSeconds > 0 && timerBadgeView != null) {
                timerBadgeView.setText(armedTimerSeconds + "s");
                timerBadgeView.setVisibility(View.VISIBLE);
            }
            if (showToast && wasActive) {
                Toast.makeText(activity, LocketI18n.tr("Đã hủy đếm ngược", "Countdown cancelled"), Toast.LENGTH_SHORT).show();
            }
        }

        private void dispatchShutterTap() {
            int screenW = root.getWidth();
            int screenH = root.getHeight();
            if (screenW <= 0 || screenH <= 0 || lastHeight <= 0) {
                return;
            }
            float cx = screenW * 0.5f;
            float boxBottom = lastTop + lastHeight;
            float cy = boxBottom + (screenH - boxBottom) * 0.31f;
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, cx, cy, 0);
            MotionEvent up = MotionEvent.obtain(downTime, downTime + 45L, MotionEvent.ACTION_UP, cx, cy, 0);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            try {
                root.dispatchTouchEvent(down);
                postDelayed(() -> {
                    try {
                        root.dispatchTouchEvent(up);
                    } finally {
                        up.recycle();
                    }
                }, 45L);
            } finally {
                down.recycle();
            }
        }

        private void applyRealCameraZoom(double targetZoom, boolean zoomIn) {
            double hwResult = LocketCameraHardwarePro.setZoomLiveClamped(targetZoom, true);
            if (Double.isNaN(hwResult)) {
                LocketNativeCameraXBridge.setZoomRatio((float) targetZoom);
            }
        }

        private TextView buildZoomStopButton(String label, boolean active) {
            TextView tv = new TextView(activity);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            styleZoomStop(tv, active);
            return tv;
        }

        private void styleZoomStop(TextView tv, boolean active) {
            if (active) {
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(0x99000000);
                tv.setBackground(circle);
                tv.setTextColor(Color.WHITE);
            } else {
                tv.setBackgroundColor(Color.TRANSPARENT);
                tv.setTextColor(0xCCFFFFFF);
            }
        }

        private void syncBoundsWithCameraPreview() {
            if (!shouldAttach() || activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                setInnerVisible(false);
                return;
            }
            int screenW = root.getWidth();
            int screenH = root.getHeight();
            if (screenW <= 0 || screenH <= 0) {
                setInnerVisible(false);
                return;
            }
            View camView = findCameraPreviewView(root);
            if (camView == null || !camView.isShown()) {
                setInnerVisible(false);
                return;
            }
            Rect vis = new Rect();
            if (!camView.getGlobalVisibleRect(vis) || vis.width() < screenW * 3 / 4) {
                setInnerVisible(false);
                return;
            }

            View boxAnchor = null;
            View cur = camView.getParent() instanceof View ? (View) camView.getParent() : null;
            for (int depth = 0; cur != null && depth < 3; depth++) {
                int pw = cur.getWidth();
                int ph = cur.getHeight();
                if (pw > 300 && pw <= screenW && ph > 300 && Math.abs(pw - ph) <= dp(48)) {
                    boxAnchor = cur;
                    break;
                }
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }

            int boxLeft;
            int boxTop;
            int boxW;
            int boxH;
            if (boxAnchor != null) {
                boxAnchor.getLocationInWindow(locBuf);
                boxLeft = locBuf[0];
                boxTop = locBuf[1];
                boxW = boxAnchor.getWidth();
                boxH = boxAnchor.getHeight();
            } else {
                boxW = Math.min(screenW, vis.width());
                boxH = boxW;
                boxLeft = Math.max(0, Math.min(vis.left, screenW - boxW));
                camView.getLocationInWindow(locBuf);
                int camCenterY = locBuf[1] + camView.getHeight() / 2;
                boxTop = Math.max(dp(140), Math.min(camCenterY - boxH / 2, screenH - boxH - dp(120)));
            }

            boolean onCameraPage = boxLeft >= -boxW / 6 && boxLeft <= screenW / 6
                    && boxTop >= dp(60) && boxTop <= screenH / 2;
            if (!onCameraPage) {
                setInnerVisible(false);
                return;
            }
            setInnerVisible(true);
            if (lastStyledCamView == null || lastStyledCamView.get() != camView) {
                updateLiveStyleTint();
            }
            if (boxLeft != lastLeft || boxTop != lastTop || boxW != lastWidth || boxH != lastHeight) {
                lastLeft = boxLeft;
                lastTop = boxTop;
                lastWidth = boxW;
                lastHeight = boxH;
                LayoutParams lp = (LayoutParams) innerBox.getLayoutParams();
                lp.width = boxW;
                lp.height = boxH;
                lp.leftMargin = boxLeft;
                lp.topMargin = boxTop;
                innerBox.setLayoutParams(lp);
            }
            syncShutterInterceptorBounds();
        }

        private void syncShutterInterceptorBounds() {
            boolean show = lastVisible && armedTimerSeconds > 0 && lastHeight > 0;
            if (!show) {
                if (shutterInterceptorView.getVisibility() != View.GONE) {
                    shutterInterceptorView.setVisibility(View.GONE);
                }
                return;
            }
            int screenW = root.getWidth();
            int screenH = root.getHeight();
            if (screenW <= 0 || screenH <= 0) {
                return;
            }
            int size = dp(116);
            int boxBottom = lastTop + lastHeight;
            int cy = Math.round(boxBottom + (screenH - boxBottom) * 0.31f);
            int left = (screenW - size) / 2;
            int top = cy - size / 2;
            if (left != lastInterceptorLeft || top != lastInterceptorTop) {
                lastInterceptorLeft = left;
                lastInterceptorTop = top;
                LayoutParams lp = (LayoutParams) shutterInterceptorView.getLayoutParams();
                lp.width = size;
                lp.height = size;
                lp.leftMargin = left;
                lp.topMargin = top;
                shutterInterceptorView.setLayoutParams(lp);
            }
            if (shutterInterceptorView.getVisibility() != View.VISIBLE) {
                shutterInterceptorView.setVisibility(View.VISIBLE);
            }
        }

        private void setInnerVisible(boolean visible) {
            if (visible != lastVisible) {
                lastVisible = visible;
                innerBox.setVisibility(visible ? View.VISIBLE : View.GONE);
                if (!visible) {
                    if (timerBarExpanded) {
                        setTimerBarExpanded(false);
                    }
                    if (countdownActive) {
                        cancelCountdown(false);
                    }
                }
                syncShutterInterceptorBounds();
            }
        }

        private int dp(int v) {
            return Math.round(v * dp);
        }
    }

    private static int resolveLiveTintColor(String style) {
        if (LocketWave15NativeEngine.STYLE_DISPOSABLE_90S.equals(style)) return 0x28F59E0B;
        if (LocketWave15NativeEngine.STYLE_CINESTILL_800T.equals(style)) return 0x2A06B6D4;
        if (LocketWave15NativeEngine.STYLE_SOFT_PASTEL.equals(style)) return 0x24F472B6;
        if (LocketWave15NativeEngine.STYLE_NOIR_MONO.equals(style)) return 0x480F172A;
        if (LocketWave15NativeEngine.STYLE_SUNSET_WARMTH.equals(style)) return 0x2CFF7E5F;
        return Color.TRANSPARENT;
    }

    private static View findCameraPreviewView(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (v instanceof SurfaceView || v instanceof TextureView) {
            int w = v.getWidth();
            int h = v.getHeight();
            if (w >= 400 && h >= 400 && Math.abs(w - h) <= Math.round(w * 0.28f)) {
                return v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findCameraPreviewView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isMicMuted(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.isMicrophoneMute()) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.MICROPHONE_AUDIO);
    }

    private static void applyMicMute(Context ctx, boolean muted) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setMicrophoneMute(muted);
            }
        } catch (Throwable ignored) {
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
            LocketPatchesSettings.setEnabled(ctx, LocketPatchFeature.MICROPHONE_AUDIO, muted);
        }
    }

    private static void showDarkCameraStylesPicker(final Activity activity, final Runnable onStyleChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final String[] ids = {
                LocketWave15NativeEngine.STYLE_CLASSIC,
                LocketWave15NativeEngine.STYLE_DISPOSABLE_90S,
                LocketWave15NativeEngine.STYLE_CINESTILL_800T,
                LocketWave15NativeEngine.STYLE_SOFT_PASTEL,
                LocketWave15NativeEngine.STYLE_NOIR_MONO,
                LocketWave15NativeEngine.STYLE_SUNSET_WARMTH
        };
        final String[] names = {
                "Classic (Gốc)",
                "90s Disposable (Ấm hoài cổ)",
                "CineStill 800T (Xanh điện ảnh)",
                "Soft Pastel (Hồng dịu)",
                "Noir Mono (Đen trắng sâu)",
                "Sunset Warmth (Hoàng hôn)"
        };
        String current = LocketWave15NativeEngine.getActiveCameraStyle();
        int checked = 0;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(current)) {
                checked = i;
                break;
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(LocketI18n.tr("Phong Cách Màu Phim Camera", "Camera Film Styles"))
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    LocketWave15NativeEngine.setActiveCameraStyle(ids[which]);
                    if (onStyleChanged != null) {
                        onStyleChanged.run();
                    }
                    Toast.makeText(activity, "Style: " + names[which], Toast.LENGTH_SHORT).show();
                    d.dismiss();
                })
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create();
        applyDarkGlassWindow(dialog, activity);
        dialog.show();
    }

    private static void applyDarkGlassWindow(AlertDialog dialog, Activity activity) {
        if (dialog != null && dialog.getWindow() != null && activity != null) {
            float dp = activity.getResources().getDisplayMetrics().density;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xF211131A);
            bg.setCornerRadius(22f * dp);
            bg.setStroke(Math.max(1, Math.round(1f * dp)), 0x26FFFFFF);
            dialog.getWindow().setBackgroundDrawable(bg);
        }
    }

    /** Crisp SF-Symbol-inspired anti-aliased vector icon View with subtle iOS drop-shadow. */
    private static final class VectorIconView extends View {

        static final int KIND_MIC = 1;
        static final int KIND_TIMER = 2;
        static final int KIND_CAMERA_STYLE = 3;
        static final int KIND_BEAUTY_FX = 4;

        private final float dp;
        private final int kind;
        private final Paint strokePaint;
        private final Paint fillPaint;
        private final Paint circleBgPaint;
        private final Paint slashPaint;
        private boolean activeState = true;

        VectorIconView(Context context, float dp, int kind) {
            super(context);
            this.dp = dp;
            this.kind = kind;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setStrokeWidth(2.1f * dp);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setShadowLayer(3.5f * dp, 0f, 1.2f * dp, 0x80000000);

            fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.WHITE);
            fillPaint.setShadowLayer(3.5f * dp, 0f, 1.2f * dp, 0x80000000);

            circleBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            circleBgPaint.setStyle(Paint.Style.FILL);
            circleBgPaint.setColor(0x55000000);

            slashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            slashPaint.setStyle(Paint.Style.STROKE);
            slashPaint.setStrokeCap(Paint.Cap.ROUND);
            slashPaint.setStrokeWidth(2.2f * dp);
            slashPaint.setColor(0xFFFF6B6B);
        }

        void setActiveState(boolean active) {
            this.activeState = active;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;

            if (kind == KIND_MIC) {
                c.drawCircle(cx, cy, Math.min(w, h) * 0.46f, circleBgPaint);
                strokePaint.setColor(activeState ? Color.WHITE : 0xAAFFFFFF);
                strokePaint.setStrokeWidth(1.8f * dp);
                RectF cap = new RectF(cx - 3.2f * dp, cy - 7.5f * dp, cx + 3.2f * dp, cy + 0.5f * dp);
                c.drawRoundRect(cap, 3.2f * dp, 3.2f * dp, strokePaint);
                RectF arc = new RectF(cx - 6.0f * dp, cy - 3.5f * dp, cx + 6.0f * dp, cy + 4.2f * dp);
                c.drawArc(arc, 0f, 180f, false, strokePaint);
                c.drawLine(cx, cy + 4.2f * dp, cx, cy + 7.5f * dp, strokePaint);
                c.drawLine(cx - 3.2f * dp, cy + 7.5f * dp, cx + 3.2f * dp, cy + 7.5f * dp, strokePaint);
                if (!activeState) {
                    c.drawLine(cx - 7.5f * dp, cy - 7.5f * dp, cx + 7.5f * dp, cy + 7.5f * dp, slashPaint);
                }
            } else if (kind == KIND_TIMER) {
                strokePaint.setColor(activeState ? 0xFFFDE047 : Color.WHITE);
                strokePaint.setStrokeWidth(2.2f * dp);
                float r = 9.5f * dp;
                RectF ring = new RectF(cx - r, cy - r + 1.5f * dp, cx + r, cy + r + 1.5f * dp);
                c.drawArc(ring, -65f, 295f, false, strokePaint);
                c.drawLine(cx - 2.6f * dp, cy - r - 1.2f * dp, cx + 2.6f * dp, cy - r - 1.2f * dp, strokePaint);
                c.drawLine(cx, cy + 1.5f * dp, cx - 3.8f * dp, cy - 3.0f * dp, strokePaint);
            } else if (kind == KIND_CAMERA_STYLE) {
                strokePaint.setColor(Color.WHITE);
                fillPaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(2.1f * dp);
                RectF body = new RectF(cx - 11.5f * dp, cy - 6.8f * dp, cx + 11.5f * dp, cy + 8.2f * dp);
                c.drawRoundRect(body, 3.8f * dp, 3.8f * dp, strokePaint);
                c.drawLine(cx - 5.5f * dp, cy - 6.8f * dp, cx - 3.5f * dp, cy - 9.8f * dp, strokePaint);
                c.drawLine(cx - 3.5f * dp, cy - 9.8f * dp, cx + 3.5f * dp, cy - 9.8f * dp, strokePaint);
                c.drawLine(cx + 3.5f * dp, cy - 9.8f * dp, cx + 5.5f * dp, cy - 6.8f * dp, strokePaint);
                c.drawCircle(cx, cy + 0.8f * dp, 4.3f * dp, strokePaint);
                c.drawCircle(cx + 7.5f * dp, cy - 3.0f * dp, 1.3f * dp, fillPaint);
            } else if (kind == KIND_BEAUTY_FX) {
                strokePaint.setColor(Color.WHITE);
                fillPaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(2.3f * dp);
                RectF smile = new RectF(cx - 7.5f * dp, cy - 4.0f * dp, cx + 6.5f * dp, cy + 7.8f * dp);
                c.drawArc(smile, 20f, 140f, false, strokePaint);
                c.drawCircle(cx - 6.5f * dp, cy - 3.5f * dp, 2.5f * dp, fillPaint);
                float sx = cx + 6.2f * dp;
                float sy = cy - 4.5f * dp;
                float sr = 5.2f * dp;
                Path star = new Path();
                star.moveTo(sx, sy - sr);
                star.quadTo(sx, sy, sx + sr, sy);
                star.quadTo(sx, sy, sx, sy + sr);
                star.quadTo(sx, sy, sx - sr, sy);
                star.quadTo(sx, sy, sx, sy - sr);
                star.close();
                c.drawPath(star, fillPaint);
            }
        }
    }
}
