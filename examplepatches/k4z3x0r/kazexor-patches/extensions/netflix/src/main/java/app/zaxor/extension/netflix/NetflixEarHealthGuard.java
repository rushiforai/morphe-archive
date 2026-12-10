/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixEarHealthGuard.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 100% Non-Root & Local Ear Health Guard for Netflix headphones playback.
 * Synchronized exposure state machine:
 * - Tracks continuous high-volume (>= 80% STREAM_MUSIC) playback on personal headphone/BT/USB routes.
 * - Resets exposure cleanly after >= 5 minutes paused (including in-player pause gaps) OR >= 5 minutes
 *   quiet (< 75% hysteresis or speaker output).
 * - Enforces a 10-minute alert cooldown and optional safe -15% volume step-down (only when
 *   {@code !AudioManager.isVolumeFixed()}, personal headphone route, and volume still >= 80%).
 */
@SuppressWarnings("unused")
public final class NetflixEarHealthGuard {

    static final int HIGH_VOLUME_PCT = 80;
    static final int QUIET_HYSTERESIS_PCT = 75;
    static final long PAUSE_RESET_MS = 5L * 60_000L;
    static final long ALERT_COOLDOWN_MS = 10L * 60_000L;

    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;

    private static int highVolumeSeconds;
    private static int sessionAlerts;
    private static boolean hasPausedSince;
    private static long pausedSinceUptimeMs;
    private static boolean hasLastTick;
    private static long lastTickUptimeMs;
    private static boolean hasQuietSince;
    private static long quietSinceUptimeMs;
    private static boolean hasLastAlert;
    private static long lastAlertUptimeMs;

    private NetflixEarHealthGuard() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void onPlaybackTick(int deltaSec) {
        if (deltaSec <= 0 || deltaSec > 10) {
            return;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
            return;
        }
        Context ctx = NetflixSettings.getAppContext();
        if (ctx == null) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        boolean headphone = NetflixDeviceAudioProfile.isPersonalHeadphoneRoute(ctx);
        int volPct = readMusicVolumePercent(ctx);
        int thresholdMin = NetflixSettings.getEarHealthThresholdMin();
        if (evaluateTick(now, deltaSec, headphone, volPct, thresholdMin)) {
            int elapsedMin = Math.max(thresholdMin, getHighVolumeSeconds() / 60);
            triggerAlert(ctx, elapsedMin);
        }
    }

    public static void onPlaybackPaused() {
        synchronized (LOCK) {
            if (!hasPausedSince) {
                hasPausedSince = true;
                pausedSinceUptimeMs = SystemClock.elapsedRealtime();
            }
        }
    }

    /** Test/helper pause hook accepting an explicit monotonic timestamp. */
    static void onPlaybackPausedAt(long nowUptimeMs) {
        synchronized (LOCK) {
            if (!hasPausedSince) {
                hasPausedSince = true;
                pausedSinceUptimeMs = nowUptimeMs;
            }
        }
    }

    public static void resetTimer() {
        synchronized (LOCK) {
            highVolumeSeconds = 0;
            hasPausedSince = false;
            pausedSinceUptimeMs = 0L;
            hasLastTick = false;
            lastTickUptimeMs = 0L;
            hasQuietSince = false;
            quietSinceUptimeMs = 0L;
            hasLastAlert = false;
            lastAlertUptimeMs = 0L;
        }
    }

    public static int getHighVolumeSeconds() {
        synchronized (LOCK) {
            return highVolumeSeconds;
        }
    }

    public static int getSessionAlerts() {
        synchronized (LOCK) {
            return sessionAlerts;
        }
    }

    /** Pure-JVM testable synchronized exposure, quiet-hysteresis, pause-reset & cooldown state machine. */
    static boolean evaluateTick(long nowUptimeMs, int deltaSec, boolean personalHeadphone, int volumePct, int thresholdMin) {
        synchronized (LOCK) {
            if (hasPausedSince) {
                if (nowUptimeMs >= pausedSinceUptimeMs && (nowUptimeMs - pausedSinceUptimeMs) >= PAUSE_RESET_MS) {
                    highVolumeSeconds = 0;
                    hasQuietSince = false;
                }
                hasPausedSince = false;
            }
            if (hasLastTick && nowUptimeMs >= lastTickUptimeMs && (nowUptimeMs - lastTickUptimeMs) >= PAUSE_RESET_MS) {
                // Covers in-player Pause (where PlayerActivity remains resumed so Activity.onPause never fires).
                highVolumeSeconds = 0;
                hasQuietSince = false;
            }
            hasLastTick = true;
            lastTickUptimeMs = nowUptimeMs;

            if (!personalHeadphone || volumePct < QUIET_HYSTERESIS_PCT) {
                if (!hasQuietSince) {
                    hasQuietSince = true;
                    quietSinceUptimeMs = nowUptimeMs;
                } else if (nowUptimeMs >= quietSinceUptimeMs && (nowUptimeMs - quietSinceUptimeMs) >= PAUSE_RESET_MS) {
                    highVolumeSeconds = 0;
                    quietSinceUptimeMs = nowUptimeMs;
                }
                return false;
            }
            if (volumePct < HIGH_VOLUME_PCT) {
                // Deadband 75..79%: neither increments exposure nor resets quiet clock prematurely.
                return false;
            }

            hasQuietSince = false;
            highVolumeSeconds += deltaSec;
            int thresholdSec = Math.max(15, Math.min(120, thresholdMin)) * 60;
            if (highVolumeSeconds >= thresholdSec) {
                if (!hasLastAlert || (nowUptimeMs - lastAlertUptimeMs) >= ALERT_COOLDOWN_MS) {
                    hasLastAlert = true;
                    lastAlertUptimeMs = nowUptimeMs;
                    sessionAlerts++;
                    return true;
                }
            }
            return false;
        }
    }

    private static int readMusicVolumePercent(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return 0;
            }
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (max <= 0) {
                return 0;
            }
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            return Math.round((cur * 100f) / max);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void triggerAlert(final Context ctx, final int elapsedMin) {
        boolean steppedDown = false;
        if (NetflixSettings.isEarHealthAutoStepDown() && NetflixDeviceAudioProfile.isPersonalHeadphoneRoute(ctx)) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null && !am.isVolumeFixed()) {
                    int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    if (max > 0) {
                        int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                        int pct = Math.round((cur * 100f) / max);
                        if (pct >= HIGH_VOLUME_PCT) {
                            int step = Math.max(1, Math.round(max * 0.15f));
                            int target = Math.max(1, cur - step);
                            if (target < cur) {
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI);
                                steppedDown = true;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        final boolean lowered = steppedDown;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        if (NetflixAppLock.isLocked()) {
            return;
        }
        getMainHandler().post(new Runnable() {
            @Override
            public void run() {
                if (NetflixAppLock.isLocked()) {
                    return;
                }
                try {
                    String msg = lowered
                            ? NetflixI18n.t(
                                    "Bảo vệ thính giác: Đã nghe tai nghe âm lượng cao " + elapsedMin + " phút — tự hạ nhẹ -15%.",
                                    "Ear Health Guard: High headphone volume for " + elapsedMin + "m — gently lowered -15%.")
                            : NetflixI18n.t(
                                    "Bảo vệ thính giác: Bạn đã nghe tai nghe >= 80% trong " + elapsedMin + " phút. Hãy giảm âm lượng để bảo vệ tai!",
                                    "Ear Health Guard: High headphone volume (>= 80%) for " + elapsedMin + "m. Consider lowering volume!");
                    Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void showDialog(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        final ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(0xFF141414);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = new Runnable() {
            @Override
            public void run() {
                root.removeAllViews();

                TextView title = new TextView(activity);
                title.setText(NetflixI18n.t("Bảo vệ thính giác & Nghe an toàn", "Ear Health & Safe Listening Guard"));
                title.setTextColor(Color.WHITE);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                root.addView(title);

                boolean active = NetflixSettings.isActive(NetflixPatchFeature.EAR_HEALTH_GUARD);
                String route = NetflixDeviceAudioProfile.detectCurrentRoute(activity);
                int volPct = readMusicVolumePercent(activity);
                int threshold = NetflixSettings.getEarHealthThresholdMin();
                int elapsedMin = getHighVolumeSeconds() / 60;
                int alerts = getSessionAlerts();

                TextView status = new TextView(activity);
                status.setText(NetflixI18n.t(
                        "Trạng thái: " + (active ? "ĐANG BẬT" : "ĐANG TẮT (bật công tắc trong Hub)")
                                + "\nNgõ ra: " + NetflixDeviceAudioProfile.routeLabel(route) + " · Âm lượng: " + volPct + "%"
                                + "\nThời gian âm lượng cao (>=80%): " + elapsedMin + " / " + threshold + " phút"
                                + "\nSố lần nhắc phiên này: " + alerts,
                        "Status: " + (active ? "ACTIVE" : "OFF (enable switch in Hub)")
                                + "\nOutput: " + NetflixDeviceAudioProfile.routeLabel(route) + " · Volume: " + volPct + "%"
                                + "\nHigh-volume time (>=80%): " + elapsedMin + " / " + threshold + " min"
                                + "\nAlerts this session: " + alerts));
                status.setTextColor(0xFFD0D0D0);
                status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                status.setPadding(0, dp(activity, 8), 0, dp(activity, 12));
                root.addView(status);

                TextView thHdr = new TextView(activity);
                thHdr.setText(NetflixI18n.t("Ngưỡng nhắc nhở (phút liên tục):", "Reminder threshold (continuous min):"));
                thHdr.setTextColor(0xFFB3B3B3);
                thHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                thHdr.setTypeface(Typeface.DEFAULT_BOLD);
                root.addView(thHdr);

                final int[] mins = {15, 30, 45, 60, 90, 120};
                String[] mLabels = new String[mins.length];
                Runnable[] mActions = new Runnable[mins.length];
                for (int i = 0; i < mins.length; i++) {
                    final int m = mins[i];
                    mLabels[i] = (threshold == m ? "● " : "") + m + "m";
                    mActions[i] = new Runnable() {
                        @Override
                        public void run() {
                            if (NetflixAppLock.isLocked()) {
                                return;
                            }
                            NetflixSettings.setEarHealthThresholdMin(m);
                            rebuild[0].run();
                            if (onChanged != null) {
                                onChanged.run();
                            }
                        }
                    };
                }
                root.addView(makeChipRow(activity, mLabels, mActions));

                final boolean autoStep = NetflixSettings.isEarHealthAutoStepDown();
                Button stepBtn = makeFullPill(activity,
                        NetflixI18n.t("Tự giảm âm lượng nhẹ (-15%): ", "Auto gentle volume step-down (-15%): ")
                                + (autoStep ? NetflixI18n.t("BẬT", "ON") : NetflixI18n.t("TẮT", "OFF")));
                stepBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        NetflixSettings.setEarHealthAutoStepDown(!autoStep);
                        rebuild[0].run();
                        if (onChanged != null) {
                            onChanged.run();
                        }
                    }
                });
                root.addView(stepBtn);
            }
        };
        rebuild[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Xong", "Done"), null)
                .setNeutralButton(NetflixI18n.t("Đặt lại bộ đếm", "Reset Timer"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        resetTimer();
                        synchronized (LOCK) {
                            sessionAlerts = 0;
                        }
                        if (onChanged != null) {
                            onChanged.run();
                        }
                    }
                })
                .create();
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static Button makeFullPill(Context ctx, String label) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2B2B2B);
        bg.setCornerRadius(dp(ctx, 10));
        b.setBackground(bg);
        b.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 12);
        b.setLayoutParams(lp);
        return b;
    }

    private static View makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(ctx, 20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(ctx, 8);
        hsv.setLayoutParams(hlp);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(ctx);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF2B2B2B);
            bg.setCornerRadius(dp(ctx, 8));
            b.setBackground(bg);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                lp.leftMargin = dp(ctx, 6);
            }
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions[idx].run();
                }
            });
            row.addView(b);
        }
        hsv.addView(row);
        return hsv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    static void resetForTest() {
        synchronized (LOCK) {
            highVolumeSeconds = 0;
            sessionAlerts = 0;
            hasPausedSince = false;
            pausedSinceUptimeMs = 0L;
            hasLastTick = false;
            lastTickUptimeMs = 0L;
            hasQuietSince = false;
            quietSinceUptimeMs = 0L;
            hasLastAlert = false;
            lastAlertUptimeMs = 0L;
        }
    }
}
