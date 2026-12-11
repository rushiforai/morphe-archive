/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/**
 * 100% offline continuous-driving fatigue & rest-break reminder.
 * Accumulates active moving time (>= 10 km/h), auto-resets after >= 10 minutes stationary
 * or paused gap, and shows a non-blocking dismissible / snoozable banner inside MapsActivity
 * DecorView (strictly below MapsAppLock shield, zero SYSTEM_ALERT_WINDOW permission).
 */
public final class MapsDrivingGuard {
    private static final String TAG_BANNER = "zaxor_driving_break_banner";
    private static final String TAG_BANNER_MSG = "zaxor_driving_break_msg";
    private static final float MOVING_SPEED_MS = 2.78f; // ~10 km/h
    private static final long REST_RESET_MS = 10L * 60_000L; // 10 minutes stationary/gap resets session
    private static final long SNOOZE_MS = 15L * 60_000L;
    private static final long MAX_STEP_MS = 60_000L;

    private static final Object LISTENER_LOCK = new Object();
    private static LocationManager standaloneLm;
    private static LocationListener standaloneListener;
    private static WeakReference<Activity> listenerHost = new WeakReference<>(null);

    private static volatile WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static long continuousDrivingMs = 0L;
    private static long lastSampleElapsedMs = 0L;
    private static long stationarySinceMs = 0L;
    private static long snoozedUntilMs = 0L;
    private static volatile boolean bannerDue = false;

    private MapsDrivingGuard() {}

    /** Clamps break interval: 0 = Off, or 30..240 minutes. */
    public static int clampBreakMinutes(int minutes) {
        if (minutes <= 0) return 0;
        if (minutes < 30) return 30;
        if (minutes > 240) return 240;
        return minutes;
    }

    public static boolean isEnabled() {
        return ZaxorMapsPrefs.drivingGuardPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && clampBreakMinutes(ZaxorMapsPrefs.DRIVING_BREAK_MIN) > 0;
    }

    public static synchronized void resetSession() {
        continuousDrivingMs = 0L;
        lastSampleElapsedMs = 0L;
        stationarySinceMs = 0L;
        snoozedUntilMs = 0L;
        bannerDue = false;
        Activity a = hostRef.get();
        if (a != null) hideBanner(a);
    }

    public static synchronized void snooze(long nowElapsedMs) {
        snoozedUntilMs = nowElapsedMs + SNOOZE_MS;
        bannerDue = false;
        Activity a = hostRef.get();
        if (a != null) hideBanner(a);
    }

    public static synchronized long continuousDrivingMinutes() {
        return continuousDrivingMs / 60_000L;
    }

    public static synchronized String hudBadge() {
        if (!isEnabled()) return "";
        long mins = continuousDrivingMs / 60_000L;
        if (mins < 5L) return "";
        long h = mins / 60L;
        long m = mins % 60L;
        return h > 0 ? ("DRV " + h + "h" + (m < 10 ? "0" : "") + m) : ("DRV " + m + "m");
    }

    private static synchronized boolean recomputeBannerDue(long nowElapsedMs, int breakMinutes) {
        int thresholdMin = clampBreakMinutes(breakMinutes);
        if (thresholdMin <= 0) {
            bannerDue = false;
            return false;
        }
        if (lastSampleElapsedMs > 0L && nowElapsedMs > lastSampleElapsedMs
                && (nowElapsedMs - lastSampleElapsedMs) >= REST_RESET_MS) {
            continuousDrivingMs = 0L;
            stationarySinceMs = 0L;
            snoozedUntilMs = 0L;
            bannerDue = false;
            return false;
        }
        long thresholdMs = thresholdMin * 60_000L;
        bannerDue = continuousDrivingMs >= thresholdMs && nowElapsedMs >= snoozedUntilMs;
        return bannerDue;
    }

    /**
     * Pure deterministic fatigue tracker for unit tests and live GPS updates.
     * Returns true iff a rest-break reminder should currently be displayed.
     */
    public static synchronized boolean recordMovement(float speedMs, long nowElapsedMs, int breakMinutes) {
        int thresholdMin = clampBreakMinutes(breakMinutes);
        if (thresholdMin <= 0 || !Float.isFinite(speedMs) || speedMs < 0f) {
            bannerDue = false;
            return false;
        }
        if (lastSampleElapsedMs == 0L || nowElapsedMs < lastSampleElapsedMs) {
            lastSampleElapsedMs = nowElapsedMs;
            stationarySinceMs = speedMs < MOVING_SPEED_MS ? nowElapsedMs : 0L;
            bannerDue = false;
            return false;
        }
        long dt = nowElapsedMs - lastSampleElapsedMs;
        lastSampleElapsedMs = nowElapsedMs;

        // Reset session across >= 10-minute pause/background gaps OR >= 10-minute stationary breaks.
        if (dt >= REST_RESET_MS || (stationarySinceMs > 0L && (nowElapsedMs - stationarySinceMs) >= REST_RESET_MS)) {
            continuousDrivingMs = 0L;
            stationarySinceMs = speedMs < MOVING_SPEED_MS ? nowElapsedMs : 0L;
            snoozedUntilMs = 0L;
            bannerDue = false;
            return false;
        }

        if (speedMs >= MOVING_SPEED_MS) {
            stationarySinceMs = 0L;
            if (dt > 0L && dt <= MAX_STEP_MS) {
                continuousDrivingMs += dt;
            }
        } else {
            if (stationarySinceMs == 0L) {
                stationarySinceMs = nowElapsedMs;
            }
        }
        long thresholdMs = thresholdMin * 60_000L;
        bannerDue = continuousDrivingMs >= thresholdMs && nowElapsedMs >= snoozedUntilMs;
        return bannerDue;
    }

    public static void onLocationFix(Location loc) {
        Activity a = hostRef.get();
        if (loc == null || !isEnabled() || MapsAppLock.isLockedOrUnauthenticated(a)) return;
        float speedMs = loc.hasSpeed() ? loc.getSpeed() : 0f;
        boolean trigger = recordMovement(speedMs, SystemClock.elapsedRealtime(), ZaxorMapsPrefs.DRIVING_BREAK_MIN);
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            if (trigger) {
                a.runOnUiThread(() -> showOrUpdateBanner(a));
            } else {
                hideBanner(a);
            }
        }
    }

    public static void onActivityResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        ZaxorMapsPrefs.refresh(activity);
        hostRef = new WeakReference<>(activity);
        if (!isEnabled() || MapsAppLock.isLockedOrUnauthenticated(activity)) {
            stopStandaloneListener();
            hideBanner(activity);
            return;
        }
        if (recomputeBannerDue(SystemClock.elapsedRealtime(), ZaxorMapsPrefs.DRIVING_BREAK_MIN)) {
            showOrUpdateBanner(activity);
        } else {
            hideBanner(activity);
        }
        boolean hudFeedsUs = ZaxorMapsPrefs.liveHudPatched() && ZaxorMapsPrefs.LIVE_HUD;
        if (!hudFeedsUs && !MapsTripComputer.isActive()) {
            startStandaloneListener(activity);
        } else {
            stopStandaloneListener();
        }
    }

    public static void onActivityPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        boolean shouldStop;
        synchronized (LISTENER_LOCK) {
            Activity host = listenerHost.get();
            shouldStop = (host == null || host == activity);
        }
        if (shouldStop) {
            stopStandaloneListener();
        }
        if (hostRef.get() == activity) {
            hideBanner(activity);
        }
    }

    public static void hideWhileLocked(Activity activity) {
        stopStandaloneListener();
        if (activity != null) {
            hideBanner(activity);
        }
    }

    private static void startStandaloneListener(Activity activity) {
        try {
            if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            stopStandaloneListener();
            Context appCtx = activity.getApplicationContext();
            LocationManager lm = (LocationManager) (appCtx != null ? appCtx : activity).getSystemService(Context.LOCATION_SERVICE);
            if (lm == null || !lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) return;
            LocationListener l = new LocationListener() {
                @Override public void onLocationChanged(Location loc) {
                    if (loc == null) return;
                    Location effective = MapsVirtualLocation.isActive() ? MapsVirtualLocation.transform(loc) : loc;
                    onLocationFix(effective != null ? effective : loc);
                }
                @Override public void onStatusChanged(String p, int s, Bundle e) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onProviderDisabled(String p) {}
            };
            // minDistance=0f ensures stationary samples still fire to trigger 10-minute rest resets.
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000L, 0f, l, Looper.getMainLooper());
            synchronized (LISTENER_LOCK) {
                standaloneLm = lm;
                standaloneListener = l;
                listenerHost = new WeakReference<>(activity);
            }
        } catch (Throwable ignored) {}
    }

    private static void stopStandaloneListener() {
        LocationManager lm;
        LocationListener l;
        synchronized (LISTENER_LOCK) {
            lm = standaloneLm;
            l = standaloneListener;
            standaloneLm = null;
            standaloneListener = null;
            listenerHost = new WeakReference<>(null);
        }
        try {
            if (lm != null && l != null) lm.removeUpdates(l);
        } catch (Throwable ignored) {}
    }

    private static void showOrUpdateBanner(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        try {
            View rawDecor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            long mins = continuousDrivingMinutes();
            String text = MapsI18n.t(activity,
                    "Bạn đã lái liên tục " + mins + " phút — nên nghỉ 5–10 phút!",
                    "Driving " + mins + " min non-stop — take a short break!");
            View existing = decor.findViewWithTag(TAG_BANNER);
            if (existing != null) {
                View msgView = existing.findViewWithTag(TAG_BANNER_MSG);
                if (msgView instanceof TextView) {
                    ((TextView) msgView).setText(text);
                }
                return;
            }

            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(TAG_BANNER);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            int padH = dp(activity, 14);
            int padV = dp(activity, 10);
            bar.setPadding(padH, padV, padH, padV);
            bar.setElevation(dp(activity, 8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE1A1D24);
            bg.setCornerRadius(dp(activity, 14));
            bg.setStroke(dp(activity, 1), 0xFFFFB300);
            bar.setBackground(bg);

            TextView msg = new TextView(activity);
            msg.setTag(TAG_BANNER_MSG);
            msg.setTextColor(Color.WHITE);
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            msg.setText(text);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            bar.addView(msg, mlp);

            TextView snoozeBtn = makeAction(activity, MapsI18n.t(activity, "+15p", "+15m"), 0xFFFFCA28);
            snoozeBtn.setOnClickListener(v -> snooze(SystemClock.elapsedRealtime()));
            bar.addView(snoozeBtn);

            TextView resetBtn = makeAction(activity, MapsI18n.t(activity, "Đã nghỉ", "Rested"), 0xFF69F0AE);
            resetBtn.setOnClickListener(v -> resetSession());
            bar.addView(resetBtn);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP);
            lp.topMargin = dp(activity, 56);
            lp.leftMargin = dp(activity, 12);
            lp.rightMargin = dp(activity, 12);
            View lockShield = decor.findViewWithTag(MapsAppLock.TAG_SHIELD);
            int insertIdx = lockShield != null ? decor.indexOfChild(lockShield) : -1;
            if (insertIdx >= 0) decor.addView(bar, insertIdx, lp);
            else decor.addView(bar, lp);
            ZaxorMapsPrefs.recordHit("driving_guard.alert");
        } catch (Throwable ignored) {}
    }

    private static void hideBanner(final Activity activity) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                View rawDecor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                if (rawDecor instanceof ViewGroup) {
                    ViewGroup decor = (ViewGroup) rawDecor;
                    View existing = decor.findViewWithTag(TAG_BANNER);
                    if (existing != null) decor.removeView(existing);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static TextView makeAction(Context ctx, String label, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 4), dp(ctx, 6));
        return tv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
