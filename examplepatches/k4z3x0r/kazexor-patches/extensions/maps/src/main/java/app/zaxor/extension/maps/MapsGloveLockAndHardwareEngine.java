/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 100% clean-room KazeXor Rain & Glove Touch Lock (blocks stray raindrops on motorcycle rides,
 * unlocks via 2-second hold on corner badge), Hardware Volume-Key Map Zoom, and Stationary
 * Red-Light Auto-Dimmer (dims screen after 45s at 0 km/h and restores instantly above 5 km/h).
 */
public final class MapsGloveLockAndHardwareEngine {

    private static final String TAG_RAIN_SHIELD = "zaxor_maps_rain_touch_shield";
    private static final long STATIONARY_DIM_DELAY_MS = 45_000L;

    private static volatile boolean touchLocked = false;
    private static volatile long stationarySinceMs = 0L;
    private static volatile boolean stationaryDimmed = false;

    private MapsGloveLockAndHardwareEngine() {}

    /** Pure-JVM stationary auto-dimmer state machine. Returns true when screen should be dimmed. */
    public static boolean evaluateStationaryDim(float speedKmh, long nowElapsedMs) {
        if (speedKmh >= 5.0f) {
            stationarySinceMs = 0L;
            stationaryDimmed = false;
            return false;
        }
        if (speedKmh < 1.5f) {
            if (stationarySinceMs == 0L) {
                stationarySinceMs = nowElapsedMs;
            } else if ((nowElapsedMs - stationarySinceMs) >= STATIONARY_DIM_DELAY_MS) {
                stationaryDimmed = true;
            }
        }
        return stationaryDimmed;
    }

    static void resetStationaryForTest() {
        stationarySinceMs = 0L;
        stationaryDimmed = false;
    }

    public static void applyStationaryDim(Activity activity, float speedKmh) {
        if (activity == null || !ZaxorMapsPrefs.gloveLockHardwarePatched()
                || !ZaxorMapsPrefs.STATIONARY_AUTO_DIM || ZaxorMapsPrefs.isMasterPaused()) {
            return;
        }
        boolean dim = evaluateStationaryDim(speedKmh, SystemClock.elapsedRealtime());
        try {
            WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
            float desired = dim ? 0.08f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            if (Math.abs(lp.screenBrightness - desired) > 0.02f) {
                lp.screenBrightness = desired;
                activity.getWindow().setAttributes(lp);
                ZaxorMapsPrefs.recordHit(dim ? "hardware.stationary_dim_on" : "hardware.stationary_dim_off");
            }
        } catch (Throwable ignored) {}
    }

    /** Handles Volume Up/Down hardware keys for glove-friendly map zoom when enabled. */
    public static boolean handleVolumeKey(Activity activity, int keyCode) {
        if (activity == null || ZaxorMapsPrefs.isMasterPaused()
                || !ZaxorMapsPrefs.gloveLockHardwarePatched()
                || !ZaxorMapsPrefs.VOLUME_KEY_ZOOM) {
            return false;
        }
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            MapsViewDeclutterAndZoomEngine.performSyntheticPinch(activity, true);
            ZaxorMapsPrefs.recordHit("hardware.vol_zoom_in");
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            MapsViewDeclutterAndZoomEngine.performSyntheticPinch(activity, false);
            ZaxorMapsPrefs.recordHit("hardware.vol_zoom_out");
            return true;
        }
        return false;
    }

    public static void setRainTouchLock(Activity activity, boolean locked) {
        touchLocked = locked;
        if (activity != null) {
            if (locked) attachRainShield(activity);
            else removeRainShield(activity);
        }
    }

    public static boolean isRainTouchLocked() {
        return touchLocked;
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.gloveLockHardwarePatched()) {
            removeRainShield(activity);
            return;
        }
        if (ZaxorMapsPrefs.RAIN_TOUCH_LOCK && touchLocked) {
            attachRainShield(activity);
        } else {
            removeRainShield(activity);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeRainShield(activity);
    }

    private static void attachRainShield(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeRainShield(activity);

            FrameLayout shield = new FrameLayout(activity);
            shield.setTag(TAG_RAIN_SHIELD);
            shield.setClickable(true);
            shield.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return true; // Absorb all stray raindrop touches
                }
            });

            TextView unlockPill = new TextView(activity);
            unlockPill.setText(MapsI18n.isVietnamese(activity)
                    ? "🌧 Đã khóa mưa (Giữ 2s để mở)" : "🌧 Rain Lock (Hold 2s to Unlock)");
            unlockPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            unlockPill.setTextColor(Color.WHITE);
            unlockPill.setTypeface(Typeface.DEFAULT_BOLD);
            unlockPill.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE00284C7);
            bg.setCornerRadius(dp(activity, 16));
            bg.setStroke(dp(activity, 1), Color.WHITE);
            unlockPill.setBackground(bg);
            unlockPill.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    touchLocked = false;
                    removeRainShield(activity);
                    Toast.makeText(activity,
                            MapsI18n.isVietnamese(activity) ? "Đã mở khóa cảm ứng!" : "Touch unlocked!",
                            Toast.LENGTH_SHORT).show();
                    ZaxorMapsPrefs.recordHit("hardware.rain_lock_unlocked");
                    return true;
                }
            });

            FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            plp.topMargin = dp(activity, 46);
            shield.addView(unlockPill, plp);

            root.addView(shield, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ZaxorMapsPrefs.recordHit("hardware.rain_lock_active");
        } catch (Throwable ignored) {}
    }

    private static void removeRainShield(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_RAIN_SHIELD);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
