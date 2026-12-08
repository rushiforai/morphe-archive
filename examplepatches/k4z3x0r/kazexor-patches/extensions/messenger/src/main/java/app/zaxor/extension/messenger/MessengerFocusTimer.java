package app.zaxor.extension.messenger;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * 100% on-device foreground session focus timer & mindful break reminder for Messenger X0R.
 * Zero background services, zero wake locks, zero telemetry.
 */
@SuppressWarnings("unused")
public final class MessengerFocusTimer {
    private static final long REMINDER_COOLDOWN_MS = 10 * 60_000L;
    private static final long TICK_INTERVAL_MS = 30_000L;

    private static final Object LOCK = new Object();
    private static long sessionStartMs;
    private static long accumulatedTodayMs;
    private static int trackedDayKey = -1;
    private static long lastReminderMs;
    private static WeakReference<Activity> activeRef = new WeakReference<>(null);
    private static Handler mainHandler;
    private static final Runnable TICK_RUNNABLE = MessengerFocusTimer::onPeriodicTick;

    private MessengerFocusTimer() {}

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            rolloverDayLocked(now);
            activeRef = new WeakReference<>(activity);
            if (sessionStartMs == 0L) {
                sessionStartMs = now;
            }
        }
        scheduleNextTick();
    }

    public static void onActivityPaused(Activity activity) {
        long now = System.currentTimeMillis();
        boolean wasActive;
        synchronized (LOCK) {
            wasActive = (activeRef.get() == activity);
            if (wasActive) {
                flushElapsedLocked(now);
                activeRef = new WeakReference<>(null);
            }
        }
        if (wasActive) {
            cancelTicks();
        }
    }

    public static int getTodayMinutes() {
        return getTodayMinutesAt(System.currentTimeMillis());
    }

    public static int getTodayMinutesAt(long nowMs) {
        synchronized (LOCK) {
            rolloverDayLocked(nowMs);
            long total = accumulatedTodayMs;
            if (sessionStartMs > 0L && nowMs > sessionStartMs) {
                total += (nowMs - sessionStartMs);
            }
            return (int) (total / 60_000L);
        }
    }

    public static void resetToday() {
        synchronized (LOCK) {
            accumulatedTodayMs = 0L;
            lastReminderMs = 0L;
            if (sessionStartMs > 0L) {
                sessionStartMs = System.currentTimeMillis();
            }
        }
    }

    /** Pure decision helper for unit tests and periodic foreground ticks. */
    public static boolean shouldShowBreakReminder(
            boolean featureActive,
            int todayMinutes,
            int limitMinutes,
            long nowMs,
            long lastRemindedMs
    ) {
        if (!featureActive || limitMinutes <= 0) return false;
        if (todayMinutes < limitMinutes) return false;
        return lastRemindedMs <= 0L || (nowMs - lastRemindedMs) >= REMINDER_COOLDOWN_MS;
    }

    private static void onPeriodicTick() {
        long now = System.currentTimeMillis();
        Activity act;
        int minutes;
        int limit = MessengerSettings.getFocusLimitMin();
        boolean shouldAlert;
        synchronized (LOCK) {
            act = activeRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                flushElapsedLocked(now);
                return;
            }
            rolloverDayLocked(now);
            long total = accumulatedTodayMs + (sessionStartMs > 0L ? Math.max(0L, now - sessionStartMs) : 0L);
            minutes = (int) (total / 60_000L);
            shouldAlert = shouldShowBreakReminder(
                    MessengerSettings.isActive(MessengerPatchFeature.CHAT_FOCUS_TIMER),
                    minutes,
                    limit,
                    now,
                    lastReminderMs
            );
            if (shouldAlert) {
                lastReminderMs = now;
            }
        }
        if (shouldAlert) {
            final int shownMin = minutes;
            final int shownLimit = limit;
            try {
                Toast.makeText(
                        act,
                        MessengerI18n.t(
                                "Đã chat " + shownMin + " phút hôm nay (mốc " + shownLimit + "p) — nghỉ mắt chút nhé!",
                                "You've chatted " + shownMin + " min today (limit " + shownLimit + "m) — take a quick eye break!"
                        ),
                        Toast.LENGTH_LONG
                ).show();
            } catch (Throwable ignored) {}
        }
        scheduleNextTick();
    }

    private static void scheduleNextTick() {
        try {
            if (mainHandler == null) {
                mainHandler = new Handler(Looper.getMainLooper());
            }
            mainHandler.removeCallbacks(TICK_RUNNABLE);
            mainHandler.postDelayed(TICK_RUNNABLE, TICK_INTERVAL_MS);
        } catch (Throwable ignored) {}
    }

    private static void cancelTicks() {
        try {
            if (mainHandler != null) {
                mainHandler.removeCallbacks(TICK_RUNNABLE);
            }
        } catch (Throwable ignored) {}
    }

    private static void flushElapsedLocked(long nowMs) {
        rolloverDayLocked(nowMs);
        if (sessionStartMs > 0L && nowMs > sessionStartMs) {
            accumulatedTodayMs += Math.min(nowMs - sessionStartMs, 4 * 3600_000L);
        }
        sessionStartMs = 0L;
    }

    private static void rolloverDayLocked(long nowMs) {
        int day = (int) (nowMs / 86_400_000L);
        if (trackedDayKey != day) {
            trackedDayKey = day;
            accumulatedTodayMs = 0L;
            lastReminderMs = 0L;
            if (sessionStartMs > 0L) {
                sessionStartMs = nowMs;
            }
        }
    }

    static void simulateForegroundWindowForTest(long startMs, long endMs) {
        synchronized (LOCK) {
            rolloverDayLocked(startMs);
            sessionStartMs = startMs;
            flushElapsedLocked(endMs);
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            sessionStartMs = 0L;
            accumulatedTodayMs = 0L;
            trackedDayKey = -1;
            lastReminderMs = 0L;
            activeRef = new WeakReference<>(null);
        }
    }
}
