/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixCinemaClock.java
// Java / Android API 26+ / OLED-Safe Burn-In-Guarded Fullscreen Clock, Battery & Sleep Indicator

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Ultra-lightweight, burn-in-safe fullscreen clock &amp; battery badge for {@code PlayerActivity}.
 *
 * <p>Solves the fullscreen Netflix pain point of pulling down the bright status bar just to check
 * the time or battery percentage. Reads the sticky {@link Intent#ACTION_BATTERY_CHANGED} intent
 * on demand (zero BroadcastReceiver leaks, zero wakelocks), refreshes at most every 15 seconds,
 * and applies gentle 2px OLED pixel shifting every minute.</p>
 */
@SuppressWarnings("unused")
public final class NetflixCinemaClock {

    private static final String TAG_CINEMA_CLOCK = "zaxor_cinema_clock_badge";

    private static volatile WeakReference<Activity> playerRef;
    private static volatile Handler mainHandler;
    private static volatile long lastUpdateUptimeMs;
    private static volatile int pixelShiftStep;

    private NetflixCinemaClock() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void onPlayerResumed(Activity activity) {
        if (activity == null) return;
        playerRef = new WeakReference<>(activity);
        lastUpdateUptimeMs = 0L;
        refreshClock(activity);
    }

    public static void onPlayerDestroyed(Activity activity) {
        Activity cur = playerRef != null ? playerRef.get() : null;
        if (cur == activity) {
            playerRef = null;
        }
        lastUpdateUptimeMs = 0L;
    }

    public static void onPlaybackHeartbeat() {
        if (!NetflixSettings.isShowCinemaClock()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (lastUpdateUptimeMs > 0L && (now - lastUpdateUptimeMs) < 15_000L) {
            return;
        }
        lastUpdateUptimeMs = now;
        final Activity act = playerRef != null ? playerRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    refreshClock(act);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshActiveClock() {
        final Activity act = playerRef != null ? playerRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    refreshClock(act);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshClock(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_CINEMA_CLOCK);

        boolean want = NetflixSettings.isShowCinemaClock()
                && !NetflixPlayerToolbox.isBlackoutActive()
                && !NetflixAppLock.isLocked();
        if (!want) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }

        float d = activity.getResources().getDisplayMetrics().density;
        TextView badge;
        if (existing instanceof TextView) {
            badge = (TextView) existing;
        } else {
            badge = new TextView(activity);
            badge.setTag(TAG_CINEMA_CLOCK);
            badge.setClickable(false);
            badge.setFocusable(false);
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            badge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            badge.setTextColor(0xB8FFFFFF);
            badge.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));
            badge.setElevation(12 * d);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x660A0C12);
            bg.setCornerRadius(10 * d);
            badge.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            lp.setMargins(0, Math.round(14 * d), Math.round(16 * d), 0);
            root.addView(badge, lp);
        }

        int[] bat = readBatterySticky(activity);
        String label = formatBadgeText(
                formatCurrentTime(System.currentTimeMillis()),
                bat[0],
                bat[1] != 0,
                NetflixRuntime.getSleepTimerRemainingMinutes(),
                NetflixRuntime.getSleepRemainingEpisodes());
        badge.setText(label);

        // Gentle 2px cyclic pixel-shift to eliminate OLED static burn-in risk
        int step = (pixelShiftStep++) & 3;
        float shiftPx = 2f * d;
        badge.setTranslationX((step == 1 || step == 2) ? -shiftPx : 0f);
        badge.setTranslationY((step == 2 || step == 3) ? shiftPx : 0f);
    }

    public static String formatCurrentTime(long epochMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        return sdf.format(new Date(epochMs));
    }

    public static String formatBadgeText(
            String timeHHmm,
            int batteryPct,
            boolean charging,
            int sleepMinutes,
            int sleepEpisodes
    ) {
        StringBuilder sb = new StringBuilder(32);
        sb.append(timeHHmm != null ? timeHHmm : "--:--");
        if (batteryPct >= 0 && batteryPct <= 100) {
            sb.append("  ·  ").append(charging ? "⚡" : "🔋").append(batteryPct).append('%');
        }
        if (sleepEpisodes > 0) {
            sb.append("  ·  💤").append(sleepEpisodes).append("Ep");
        } else if (sleepMinutes > 0) {
            sb.append("  ·  💤").append(sleepMinutes).append('m');
        }
        return sb.toString();
    }

    private static int[] readBatterySticky(Context ctx) {
        if (ctx == null) return new int[]{-1, 0};
        try {
            Intent intent = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent == null) return new int[]{-1, 0};
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            int pct = (level >= 0 && scale > 0) ? Math.round((level * 100f) / scale) : -1;
            boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
            return new int[]{pct, charging ? 1 : 0};
        } catch (Throwable ignored) {
            return new int[]{-1, 0};
        }
    }

    static void resetForTest() {
        playerRef = null;
        lastUpdateUptimeMs = 0L;
        pixelShiftStep = 0;
    }
}
