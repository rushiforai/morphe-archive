/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Window;
import android.widget.Button;

import java.lang.ref.WeakReference;
import java.util.Calendar;
import java.util.Locale;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.theme.AccentColors;

/**
 * Mindful daily usage tracker and break gate (100% local, zero background battery drain).
 *
 * <p>Tracks active foreground time per local calendar day ({@code yyyyMMdd}) using Activity
 * resume/pause transitions plus a 15-second foreground heartbeat. When daily usage reaches the
 * user's configured limit and is not snoozed, shows a clean break prompt with a 15-minute snooze
 * or quick exit option.
 */
public final class ConsciousUsageGate {
    private static final long TICK_INTERVAL_MS = 15_000L;
    private static final long SNOOZE_DURATION_MS = 15L * 60_000L;
    private static final int MIN_LIMIT_MINUTES = 5;
    private static final int MAX_LIMIT_MINUTES = 240;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile long sessionStartElapsedMs = -1L;
    private static volatile WeakReference<Activity> foregroundActivity;
    private static volatile WeakReference<Activity> activeDialogHost;
    private static volatile WeakReference<AlertDialog> activeDialog;
    private static volatile boolean tickScheduled;

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            tickScheduled = false;
            Activity current = foregroundActivity == null ? null : foregroundActivity.get();
            if (current == null || current.isFinishing() || current.isDestroyed()
                    || !Utils.settingsReady() || !Settings.CONSCIOUS_USAGE_GATE.get()) {
                sessionStartElapsedMs = -1L;
                return;
            }
            flushSessionElapsed(SystemClock.elapsedRealtime());
            maybeShowGate(current);
            scheduleTick();
        }
    };

    private ConsciousUsageGate() {
    }

    public static String todayDayKey() {
        Calendar cal = Calendar.getInstance();
        return String.format(Locale.US, "%04d%02d%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    public static int parseLimitMinutes(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 45;
        try {
            int mins = Integer.parseInt(raw.trim());
            return Math.max(MIN_LIMIT_MINUTES, Math.min(MAX_LIMIT_MINUTES, mins));
        } catch (NumberFormatException ignored) {
            return 45;
        }
    }

    public static int limitMinutes() {
        if (!Utils.settingsReady()) return 45;
        return parseLimitMinutes(ThreadsX0rSettings.USAGE_DAILY_LIMIT_MIN.get());
    }

    /** Ensures persisted day counter rolls over cleanly when the calendar date changes. */
    static void ensureDayCurrent(String dayKey) {
        if (!Utils.settingsReady()) return;
        String storedDay = ThreadsX0rSettings.USAGE_TRACKED_DAY.savedValue();
        if (!dayKey.equals(storedDay)) {
            ThreadsX0rSettings.USAGE_TRACKED_DAY.save(dayKey);
            ThreadsX0rSettings.USAGE_TRACKED_SECONDS.save(0L);
            ThreadsX0rSettings.USAGE_SNOOZE_UNTIL_MS.save(0L);
        }
    }

    /** Adds foreground seconds to the persisted counter for {@code dayKey}. */
    static long recordSeconds(String dayKey, long deltaSeconds) {
        if (!Utils.settingsReady()) return 0L;
        ensureDayCurrent(dayKey);
        long current = Math.max(0L, ThreadsX0rSettings.USAGE_TRACKED_SECONDS.savedValue());
        if (deltaSeconds > 0L && deltaSeconds <= 43_200L) {
            current += deltaSeconds;
            ThreadsX0rSettings.USAGE_TRACKED_SECONDS.save(current);
        }
        return current;
    }

    public static long todaySeconds() {
        if (!Utils.settingsReady()) return 0L;
        ensureDayCurrent(todayDayKey());
        long stored = Math.max(0L, ThreadsX0rSettings.USAGE_TRACKED_SECONDS.savedValue());
        long start = sessionStartElapsedMs;
        if (start > 0L) {
            long live = Math.max(0L, (SystemClock.elapsedRealtime() - start) / 1000L);
            if (live <= 43_200L) stored += live;
        }
        return stored;
    }

    public static int todayMinutes() {
        return (int) (todaySeconds() / 60L);
    }

    public static boolean isLimitReached(long usedSeconds, int limitMinutes, long nowWallMs, long snoozeUntilMs) {
        if (limitMinutes <= 0) return false;
        if (snoozeUntilMs > nowWallMs) return false;
        return usedSeconds >= (long) limitMinutes * 60L;
    }

    public static void snooze15Minutes(long nowWallMs) {
        if (!Utils.settingsReady()) return;
        ThreadsX0rSettings.USAGE_SNOOZE_UNTIL_MS.save(nowWallMs + SNOOZE_DURATION_MS);
    }

    public static void resetToday() {
        if (!Utils.settingsReady()) return;
        ThreadsX0rSettings.USAGE_TRACKED_DAY.save(todayDayKey());
        ThreadsX0rSettings.USAGE_TRACKED_SECONDS.save(0L);
        ThreadsX0rSettings.USAGE_SNOOZE_UNTIL_MS.save(0L);
        sessionStartElapsedMs = foregroundActivity != null && foregroundActivity.get() != null
                ? SystemClock.elapsedRealtime() : -1L;
        dismissActiveDialog();
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !SettingsStatus.consciousUsageGate() || !Utils.settingsReady()) return;
        if (!Settings.CONSCIOUS_USAGE_GATE.get()) {
            sessionStartElapsedMs = -1L;
            foregroundActivity = null;
            cancelTick();
            return;
        }
        try {
            HookStatus.invoked(FamilyNames.CONSCIOUS_USAGE_GATE);
            long nowElapsed = SystemClock.elapsedRealtime();
            if (sessionStartElapsedMs > 0L) {
                flushSessionElapsed(nowElapsed);
            }
            foregroundActivity = new WeakReference<>(activity);
            sessionStartElapsedMs = nowElapsed;
            scheduleTick();
            maybeShowGate(activity);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.CONSCIOUS_USAGE_GATE, "onResumed", t);
        }
    }

    public static void onActivityPaused(Activity activity) {
        if (activity == null || !SettingsStatus.consciousUsageGate() || !Utils.settingsReady()) return;
        try {
            Activity current = foregroundActivity == null ? null : foregroundActivity.get();
            if (current == null || current == activity) {
                flushSessionElapsed(SystemClock.elapsedRealtime());
                sessionStartElapsedMs = -1L;
                foregroundActivity = null;
                cancelTick();
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.CONSCIOUS_USAGE_GATE, "onPaused", t);
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        WeakReference<Activity> hostRef = activeDialogHost;
        if (hostRef != null && hostRef.get() == activity) {
            dismissActiveDialog();
        }
        Activity current = foregroundActivity == null ? null : foregroundActivity.get();
        if (current == activity) {
            foregroundActivity = null;
            sessionStartElapsedMs = -1L;
            cancelTick();
        }
    }

    private static void flushSessionElapsed(long nowElapsed) {
        long start = sessionStartElapsedMs;
        if (start <= 0L) return;
        long deltaSec = (nowElapsed - start) / 1000L;
        if (deltaSec > 0L) {
            recordSeconds(todayDayKey(), deltaSec);
            sessionStartElapsedMs = nowElapsed;
        }
    }

    private static void scheduleTick() {
        if (tickScheduled) return;
        tickScheduled = true;
        MAIN.postDelayed(TICK, TICK_INTERVAL_MS);
    }

    private static void cancelTick() {
        if (!tickScheduled) return;
        tickScheduled = false;
        MAIN.removeCallbacks(TICK);
    }

    private static boolean isSettingsOpenOn(Activity activity) {
        try {
            // Allow the user to adjust or disable Conscious Usage Gate without fighting the overlay.
            //noinspection deprecation
            android.app.Fragment f = activity.getFragmentManager().findFragmentByTag("hushthreads_settings");
            return f != null && f.isVisible();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void maybeShowGate(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!Settings.CONSCIOUS_USAGE_GATE.get()) {
            dismissActiveDialog();
            return;
        }
        if (ThreadsAppLock.isLocked() || isSettingsOpenOn(activity)) return;
        long used = todaySeconds();
        int limit = limitMinutes();
        long nowWall = System.currentTimeMillis();
        long snoozeUntil = ThreadsX0rSettings.USAGE_SNOOZE_UNTIL_MS.savedValue();
        if (!isLimitReached(used, limit, nowWall, snoozeUntil)) return;

        AlertDialog existing = activeDialog == null ? null : activeDialog.get();
        if (existing != null && existing.isShowing()) {
            Activity host = activeDialogHost == null ? null : activeDialogHost.get();
            if (host == activity) return;
            dismissActiveDialog();
        }

        int usedMin = Math.max(limit, (int) (used / 60L));
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(L10n.t(activity, "Mindful break"))
                .setMessage(L10n.f(activity,
                        "You've spent %1$d min on Threads today (daily limit: %2$d min).",
                        usedMin, limit))
                .setCancelable(false)
                .setPositiveButton(L10n.t(activity, "Close Threads"), (d, which) -> {
                    activeDialog = null;
                    activeDialogHost = null;
                    HookStatus.counted(FamilyNames.CONSCIOUS_USAGE_GATE, "breaks taken");
                    activity.moveTaskToBack(true);
                })
                .setNegativeButton(L10n.t(activity, "Snooze 15 min"), (d, which) -> {
                    activeDialog = null;
                    activeDialogHost = null;
                    snooze15Minutes(System.currentTimeMillis());
                    HookStatus.counted(FamilyNames.CONSCIOUS_USAGE_GATE, "15m snoozes used");
                })
                .create();

        Window w = dialog.getWindow();
        if (w != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF141418);
            bg.setCornerRadius(16f * activity.getResources().getDisplayMetrics().density);
            w.setBackgroundDrawable(bg);
            ThreadsWindowController.applyToDialogWindow(w, activity);
        }
        activeDialogHost = new WeakReference<>(activity);
        activeDialog = new WeakReference<>(dialog);
        dialog.show();
        HookStatus.counted(FamilyNames.CONSCIOUS_USAGE_GATE, "break gates shown");

        int accent = AccentColors.headingArgb();
        Button pos = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (pos != null) pos.setTextColor(accent);
        Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (neg != null) neg.setTextColor(Color.LTGRAY);
    }

    private static void dismissActiveDialog() {
        WeakReference<AlertDialog> ref = activeDialog;
        activeDialog = null;
        activeDialogHost = null;
        if (ref != null) {
            AlertDialog dlg = ref.get();
            if (dlg != null && dlg.isShowing()) {
                try {
                    dlg.dismiss();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
