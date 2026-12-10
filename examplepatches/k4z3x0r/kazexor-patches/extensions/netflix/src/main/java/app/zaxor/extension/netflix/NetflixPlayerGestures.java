/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixPlayerGestures.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * MX-Player-style vertical swipe gestures on PlayerActivity:
 * left half adjusts window brightness, right half adjusts STREAM_MUSIC volume.
 * Ignores top/bottom edge gestures and horizontal drags so stock seek/tap/hold-speed stay intact.
 */
public final class NetflixPlayerGestures {

    private static final String HUD_TAG = "zaxor_netflix_gesture_hud";
    private static final int MODE_NONE = 0;
    private static final int MODE_BRIGHTNESS = 1;
    private static final int MODE_VOLUME = 2;
    private static final int MODE_SEEK = 3;

    private static float downX;
    private static float downY;
    private static float startBrightness;
    private static int startVolume;
    private static int maxVolume;
    private static long seekStartMs;
    private static long pendingSeekTargetMs = -1L;
    private static int activeMode = MODE_NONE;
    private static boolean tracking;
    private static final Handler UI_HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable hideHudRunnable;
    private static WeakReference<TextView> hudRef;

    private NetflixPlayerGestures() {
    }

    public static boolean onTouchEvent(Activity activity, MotionEvent ev) {
        if (activity == null || ev == null) {
            return false;
        }
        boolean verticalOn = NetflixSettings.isActive(NetflixPatchFeature.PLAYER_SWIPE_GESTURES);
        boolean horizSeekOn = NetflixSettings.isActive(NetflixPatchFeature.HORIZONTAL_SWIPE_SEEK);
        if ((!verticalOn && !horizSeekOn)
                || NetflixPlayerToolbox.isBlackoutActive()
                || NetflixPlayerToolbox.isTouchLockActive()
                || NetflixPlayerToolbox.isPillDragging()) {
            reset();
            return false;
        }
        try {
            int action = ev.getActionMasked();
            if (ev.getPointerCount() > 1) {
                reset();
                return false;
            }
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int width = dm.widthPixels;
            int height = dm.heightPixels;
            if (width <= 0 || height <= 0) {
                return false;
            }
            float edgeMargin = 48f * dm.density;
            float touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();

            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    reset();
                    float x = ev.getRawX();
                    float y = ev.getRawY();
                    if (y < edgeMargin || y > height - edgeMargin) {
                        return false;
                    }
                    downX = x;
                    downY = y;
                    tracking = true;
                    return false;

                case MotionEvent.ACTION_MOVE:
                    if (!tracking) {
                        return false;
                    }
                    float dx = ev.getRawX() - downX;
                    float dy = downY - ev.getRawY(); // positive = swipe up
                    if (activeMode == MODE_NONE) {
                        if (Math.abs(dx) > touchSlop * 2.0f && Math.abs(dx) > Math.abs(dy) * 1.5f) {
                            if (horizSeekOn && NetflixPlayerToolbox.getCurrentPosMs() >= 0L) {
                                activeMode = MODE_SEEK;
                                seekStartMs = NetflixPlayerToolbox.getCurrentPosMs();
                                pendingSeekTargetMs = seekStartMs;
                                downX = ev.getRawX();
                            } else {
                                tracking = false;
                                return false;
                            }
                        } else if (verticalOn && Math.abs(dy) > touchSlop * 1.8f && Math.abs(dy) > Math.abs(dx) * 1.4f) {
                            boolean isLeft = downX < width * 0.48f;
                            boolean isRight = downX > width * 0.52f;
                            if (isLeft && NetflixSettings.isSwipeBrightness()) {
                                activeMode = MODE_BRIGHTNESS;
                                startBrightness = resolveCurrentBrightness(activity);
                                downY = ev.getRawY();
                            } else if (isRight && NetflixSettings.isSwipeVolume()) {
                                activeMode = MODE_VOLUME;
                                AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                                if (am == null) {
                                    tracking = false;
                                    return false;
                                }
                                startVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                                maxVolume = Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                                downY = ev.getRawY();
                            } else {
                                tracking = false;
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }

                    float travel = Math.max(200f, height * 0.55f);
                    float deltaRatio = (downY - ev.getRawY()) / travel;
                    if (activeMode == MODE_SEEK) {
                        float horizTravel = Math.max(240f, width * 0.65f);
                        long deltaMs = Math.round(((ev.getRawX() - downX) / horizTravel) * 120_000L);
                        long targetMs = Math.max(0L, seekStartMs + deltaMs);
                        pendingSeekTargetMs = targetMs;
                        long deltaSec = (targetMs - seekStartMs) / 1000L;
                        String sign = deltaSec >= 0 ? "⏩ +" : "⏪ ";
                        showHud(activity, sign + deltaSec + "s  [" + NetflixPlayerToolbox.formatMs(targetMs) + "]");
                        return true;
                    } else if (activeMode == MODE_BRIGHTNESS) {
                        float next = clamp(startBrightness + deltaRatio, 0.02f, 1.0f);
                        Window w = activity.getWindow();
                        if (w != null) {
                            WindowManager.LayoutParams lp = w.getAttributes();
                            lp.screenBrightness = next;
                            w.setAttributes(lp);
                        }
                        int pct = Math.round(next * 100f);
                        showHud(activity, "☀ " + pct + "%");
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

                case MotionEvent.ACTION_UP:
                    boolean consumedUp = activeMode != MODE_NONE;
                    if (activeMode == MODE_SEEK && pendingSeekTargetMs >= 0L) {
                        NetflixPlayerToolbox.seekActivePlayerTo(pendingSeekTargetMs);
                    }
                    reset();
                    return consumedUp;
                case MotionEvent.ACTION_CANCEL:
                    boolean consumed = activeMode != MODE_NONE;
                    reset();
                    return consumed;
                default:
                    return false;
            }
        } catch (Throwable t) {
            NetflixLogger.error("Player gesture error", t);
            reset();
            return false;
        }
    }

    private static void reset() {
        tracking = false;
        activeMode = MODE_NONE;
        pendingSeekTargetMs = -1L;
    }

    private static float resolveCurrentBrightness(Activity activity) {
        Window w = activity.getWindow();
        if (w != null) {
            float cur = w.getAttributes().screenBrightness;
            if (cur >= 0f && cur <= 1f) {
                return cur;
            }
        }
        try {
            int sys = Settings.System.getInt(activity.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128);
            return clamp(sys / 255f, 0.02f, 1.0f);
        } catch (Throwable ignored) {
            return 0.5f;
        }
    }

    private static void showHud(Activity activity, String label) {
        Window w = activity.getWindow();
        if (w == null) {
            return;
        }
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        TextView hud = hudRef != null ? hudRef.get() : null;
        if (hud == null || hud.getParent() != root) {
            View existing = root.findViewWithTag(HUD_TAG);
            if (existing instanceof TextView) {
                hud = (TextView) existing;
            } else {
                hud = new TextView(activity);
                hud.setTag(HUD_TAG);
                hud.setTextColor(Color.WHITE);
                hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                hud.setTypeface(Typeface.DEFAULT_BOLD);
                hud.setGravity(Gravity.CENTER);
                float d = activity.getResources().getDisplayMetrics().density;
                int padH = Math.round(18 * d);
                int padV = Math.round(10 * d);
                hud.setPadding(padH, padV, padH, padV);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xCC141414);
                bg.setCornerRadius(24 * d);
                bg.setStroke(Math.round(1 * d), 0x44FFFFFF);
                hud.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                lp.topMargin = Math.round(48 * d);
                root.addView(hud, lp);
            }
            hudRef = new WeakReference<>(hud);
        }
        hud.setText(label);
        hud.setVisibility(View.VISIBLE);
        hud.setAlpha(1f);

        if (hideHudRunnable != null) {
            UI_HANDLER.removeCallbacks(hideHudRunnable);
        }
        final TextView target = hud;
        hideHudRunnable = new Runnable() {
            @Override
            public void run() {
                try {
                    target.setVisibility(View.GONE);
                } catch (Throwable ignored) {
                }
            }
        };
        UI_HANDLER.postDelayed(hideHudRunnable, 900L);
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
