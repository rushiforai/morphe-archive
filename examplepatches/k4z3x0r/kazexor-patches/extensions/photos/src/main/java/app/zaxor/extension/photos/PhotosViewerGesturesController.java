/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosViewerGesturesController.java
// Java / Android API 26+ / Window.Callback MX-style Edge Swipe Gestures (Brightness/Volume) & Hold-2x Boost

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;

/**
 * KazeXor {@link Window.Callback} gesture engine for Google Photos full-screen viewer
 * activities ({@code HostPhotoPagerActivity}, {@code PhotoPagerActivity}, {@code VideoPlayerActivity}).
 *
 * <p>Uses Android's official {@link Window.Callback} delegation (zero fragile R8 Activity subclassing):
 * <ul>
 *   <li>Outer-left 22% vertical drag adjusts Window Brightness ({@code 2%..100%}) with translucent HUD.</li>
 *   <li>Outer-right 22% vertical drag adjusts {@code STREAM_MUSIC} Volume ({@code 0%..100%}) with HUD.</li>
 *   <li>Outer-edge 450ms stationary hold engages temporary {@code 2.0x} video playback boost when a
 *       video player session is active, restoring prior speed immediately on finger lift.</li>
 *   <li>Multi-touch pinch-to-zoom, horizontal photo swipes, and top/bottom system gesture bars pass
 *       through untouched.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosViewerGesturesController {

    private static final String HUD_TAG = "zaxor_photos_gesture_hud";
    private static final float EDGE_ZONE_RATIO = 0.22f;
    private static final long HOLD_2X_DELAY_MS = 450L;
    private static final long HUD_HIDE_DELAY_MS = 900L;

    private static final int MODE_NONE = 0;
    private static final int MODE_BRIGHTNESS = 1;
    private static final int MODE_VOLUME = 2;
    private static final int MODE_HOLD_SPEED = 3;

    private static final WeakHashMap<Activity, ViewerWindowCallback> INSTALLED = new WeakHashMap<>();
    private static final Handler UI = new Handler(Looper.getMainLooper());

    private PhotosViewerGesturesController() {
    }

    public static void attachIfViewer(Activity activity, boolean isViewer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isViewer) return;
        boolean gesturesOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SWIPE_GESTURES);
        boolean videoCtrlOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS);
        if (!gesturesOn && !videoCtrlOn) {
            detach(activity);
            return;
        }
        Window w = activity.getWindow();
        if (w == null) return;
        synchronized (INSTALLED) {
            if (INSTALLED.containsKey(activity)) return;
            Window.Callback orig = w.getCallback();
            if (orig == null || orig instanceof ViewerWindowCallback) return;
            ViewerWindowCallback wrapped = new ViewerWindowCallback(activity, orig);
            w.setCallback(wrapped);
            INSTALLED.put(activity, wrapped);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        ViewerWindowCallback removed;
        synchronized (INSTALLED) {
            removed = INSTALLED.remove(activity);
        }
        if (removed != null) {
            removed.release();
            Window w = activity.getWindow();
            if (w != null && w.getCallback() == removed) {
                w.setCallback(removed.delegate);
            }
        }
    }

    /** Pure edge-zone classifier exposed for deterministic unit testing. */
    public static int classifyEdgeZone(float x, int screenWidthPx) {
        if (screenWidthPx <= 0) return 0;
        float ratio = x / (float) screenWidthPx;
        if (ratio <= EDGE_ZONE_RATIO) return -1; // Left brightness edge
        if (ratio >= (1.0f - EDGE_ZONE_RATIO)) return 1; // Right volume edge
        return 0; // Center untouched for stock pager/zoom
    }

    /** Pure vertical-drag dominance guard preventing horizontal photo swipe conflicts. */
    public static boolean isVerticalEdgeSwipe(float dx, float dy, float touchSlop) {
        float absX = Math.abs(dx);
        float absY = Math.abs(dy);
        return absY > touchSlop * 1.6f && absY > absX * 1.75f;
    }

    private static float resolveCurrentBrightness(Activity activity) {
        Window w = activity.getWindow();
        if (w != null && w.getAttributes() != null) {
            float cur = w.getAttributes().screenBrightness;
            if (cur >= 0f && cur <= 1f) return cur;
        }
        try {
            int sys = Settings.System.getInt(activity.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128);
            float maxScale = sys > 255 ? 4095f : 255f;
            return clamp(sys / maxScale, 0.02f, 1.0f);
        } catch (Throwable ignored) {
            return 0.5f;
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static final class ViewerWindowCallback implements Window.Callback {
        private final WeakReference<Activity> actRef;
        final Window.Callback delegate;

        private float downX;
        private float downY;
        private int startEdge;
        private float startBrightness;
        private int startVolume;
        private int maxVolume;
        private int activeMode = MODE_NONE;
        private boolean tracking;
        private Runnable holdTrigger;
        private Runnable hideHud;
        private WeakReference<TextView> hudRef = new WeakReference<>(null);

        ViewerWindowCallback(Activity activity, Window.Callback delegate) {
            this.actRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        void release() {
            cancelHold();
            if (activeMode == MODE_HOLD_SPEED) {
                PhotosVideoPlaybackController.endTemporaryHoldBoost();
            }
            activeMode = MODE_NONE;
            tracking = false;
            if (hideHud != null) {
                UI.removeCallbacks(hideHud);
                hideHud = null;
            }
        }

        private void cancelHold() {
            if (holdTrigger != null) {
                UI.removeCallbacks(holdTrigger);
                holdTrigger = null;
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            Activity activity = actRef.get();
            if (activity != null && ev != null && handleGestureTouch(activity, ev)) {
                return true;
            }
            return delegate.dispatchTouchEvent(ev);
        }

        private void cancelDelegateGesture(MotionEvent source) {
            MotionEvent cancel = null;
            try {
                if (source != null) {
                    cancel = MotionEvent.obtain(source);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                } else {
                    long now = SystemClock.uptimeMillis();
                    cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
                }
                delegate.dispatchTouchEvent(cancel);
            } catch (Throwable ignored) {
            } finally {
                if (cancel != null) cancel.recycle();
            }
        }

        private boolean handleGestureTouch(Activity activity, MotionEvent ev) {
            boolean swipeEnabled = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SWIPE_GESTURES);
            boolean hold2xEnabled = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                    && PhotosSettings.isVideoHold2xEnabled();
            if (!swipeEnabled && !hold2xEnabled) {
                resetGesture();
                return false;
            }
            try {
                int action = ev.getActionMasked();
                if (ev.getPointerCount() > 1) {
                    resetGesture();
                    return false;
                }
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                int width = dm.widthPixels;
                int height = dm.heightPixels;
                if (width <= 0 || height <= 0) return false;
                float topBottomGuard = 84f * dm.density;
                float touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();

                switch (action) {
                    case MotionEvent.ACTION_DOWN: {
                        resetGesture();
                        float x = ev.getRawX();
                        float y = ev.getRawY();
                        if (y < topBottomGuard || y > height - topBottomGuard) {
                            return false;
                        }
                        int edge = classifyEdgeZone(x, width);
                        if (edge == 0) return false;
                        downX = x;
                        downY = y;
                        startEdge = edge;
                        tracking = true;
                        if (hold2xEnabled && PhotosVideoPlaybackController.hasActivePlayer()) {
                            holdTrigger = () -> {
                                if (tracking && activeMode == MODE_NONE
                                        && PhotosVideoPlaybackController.beginTemporaryHoldBoost(2.0f)) {
                                    activeMode = MODE_HOLD_SPEED;
                                    cancelDelegateGesture(null);
                                    PhotosHooks.recordHit("viewer_hold_2x_speed");
                                    showHud(activity, "⚡ 2.0×");
                                }
                            };
                            UI.postDelayed(holdTrigger, HOLD_2X_DELAY_MS);
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (!tracking) return false;
                        float dx = ev.getRawX() - downX;
                        float dy = downY - ev.getRawY(); // positive = swipe up
                        if (Math.hypot(dx, dy) > touchSlop) {
                            cancelHold();
                        }
                        if (activeMode == MODE_HOLD_SPEED) {
                            return true;
                        }
                        if (activeMode == MODE_NONE) {
                            if (Math.abs(dx) > touchSlop * 1.5f && Math.abs(dx) >= Math.abs(dy)) {
                                tracking = false;
                                return false;
                            }
                            if (swipeEnabled && isVerticalEdgeSwipe(dx, dy, touchSlop)) {
                                if (startEdge < 0) {
                                    activeMode = MODE_BRIGHTNESS;
                                    startBrightness = resolveCurrentBrightness(activity);
                                    downY = ev.getRawY();
                                    cancelDelegateGesture(ev);
                                    PhotosHooks.recordHit("viewer_swipe_brightness");
                                } else if (startEdge > 0) {
                                    AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                                    if (am == null) {
                                        tracking = false;
                                        return false;
                                    }
                                    activeMode = MODE_VOLUME;
                                    startVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                                    maxVolume = Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                                    downY = ev.getRawY();
                                    cancelDelegateGesture(ev);
                                    PhotosHooks.recordHit("viewer_swipe_volume");
                                }
                            } else {
                                return false;
                            }
                        }

                        float travel = Math.max(180f, height * 0.52f);
                        float deltaRatio = (downY - ev.getRawY()) / travel;
                        if (activeMode == MODE_BRIGHTNESS) {
                            float next = clamp(startBrightness + deltaRatio, 0.02f, 1.0f);
                            Window w = activity.getWindow();
                            if (w != null && w.getAttributes() != null) {
                                WindowManager.LayoutParams lp = w.getAttributes();
                                lp.screenBrightness = next;
                                w.setAttributes(lp);
                            }
                            showHud(activity, "☀ " + Math.round(next * 100f) + "%");
                            return true;
                        } else if (activeMode == MODE_VOLUME) {
                            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                            if (am != null) {
                                int nextVol = Math.round(clamp(startVolume + deltaRatio * maxVolume, 0f, maxVolume));
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0);
                                int pct = Math.round((nextVol * 100f) / maxVolume);
                                showHud(activity, (nextVol == 0 ? "🔇 " : "🔊 ") + pct + "%");
                            }
                            return true;
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        boolean consumed = activeMode != MODE_NONE;
                        resetGesture();
                        return consumed;
                    }
                    default:
                        return false;
                }
            } catch (Throwable ignored) {
                resetGesture();
                return false;
            }
        }

        private void resetGesture() {
            cancelHold();
            if (activeMode == MODE_HOLD_SPEED) {
                PhotosVideoPlaybackController.endTemporaryHoldBoost();
            }
            activeMode = MODE_NONE;
            tracking = false;
            startEdge = 0;
        }

        private void showHud(Activity activity, String text) {
            Window w = activity.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            TextView hud = hudRef.get();
            if (hud == null || hud.getParent() != root) {
                View existing = root.findViewWithTag(HUD_TAG);
                if (existing instanceof TextView) {
                    hud = (TextView) existing;
                } else {
                    hud = new TextView(activity);
                    hud.setTag(HUD_TAG);
                    hud.setTextColor(Color.WHITE);
                    hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                    hud.setTypeface(Typeface.DEFAULT_BOLD);
                    hud.setGravity(Gravity.CENTER);
                    hud.setClickable(false);
                    hud.setFocusable(false);
                    hud.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    float d = activity.getResources().getDisplayMetrics().density;
                    hud.setPadding(Math.round(18 * d), Math.round(9 * d), Math.round(18 * d), Math.round(9 * d));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(0xCC0D1321);
                    bg.setCornerRadius(22 * d);
                    bg.setStroke(Math.max(1, Math.round(d)), 0x66FFFFFF);
                    hud.setBackground(bg);
                    hud.setElevation(18 * d);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
                    root.addView(hud, lp);
                }
                hudRef = new WeakReference<>(hud);
            }
            hud.setText(text);
            hud.setAlpha(1f);
            hud.setVisibility(View.VISIBLE);
            if (hideHud != null) UI.removeCallbacks(hideHud);
            final TextView targetHud = hud;
            hideHud = () -> targetHud.animate().alpha(0f).setDuration(180L)
                    .withEndAction(() -> targetHud.setVisibility(View.GONE)).start();
            UI.postDelayed(hideHud, HUD_HIDE_DELAY_MS);
        }

        // ---- Standard Window.Callback delegations ----

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }

        @Override
        public void onProvideKeyboardShortcuts(List<android.view.KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
        }

        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            if (Build.VERSION.SDK_INT >= 26) {
                delegate.onPointerCaptureChanged(hasCapture);
            }
        }
    }
}
