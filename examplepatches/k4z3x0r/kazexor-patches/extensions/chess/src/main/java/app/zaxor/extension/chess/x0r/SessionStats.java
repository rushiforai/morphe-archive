package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * 100% offline local chess session time tracker & configurable Tilt-Guard break reminder.
 * Zero network calls, zero telemetry — all counters live strictly in local SharedPreferences.
 */
public final class SessionStats {
    public static final String PREF_TILT_MINUTES = "x0r_tilt_guard_minutes";
    public static final String PREF_MAX_GAMES_STREAK = "x0r_tilt_max_games";
    private static final String PREF_TODAY_KEY = "x0r_stats_day";
    private static final String PREF_TODAY_MS = "x0r_stats_today_ms";
    private static final String PREF_TOTAL_MS = "x0r_stats_total_ms";
    private static final String PREF_GAMES_STARTED = "x0r_stats_games_started";
    private static final String PREF_PUZZLE_SESSIONS = "x0r_stats_puzzle_sessions";
    private static final String PREF_REVIEW_SESSIONS = "x0r_stats_review_sessions";
    private static final long BREAK_RESET_MS = 5 * 60_000L;

    private static volatile long resumedAtElapsedMs = 0L;
    private static volatile long backgroundedAtElapsedMs = 0L;
    private static volatile long continuousMs = 0L;
    private static volatile int continuousGames = 0;
    private static volatile long cooldownUntilElapsedMs = 0L;
    private static volatile boolean tiltNotifiedThisStretch = false;
    private static volatile WeakReference<Activity> lastCountedActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> activeActivity = new WeakReference<>(null);
    private static volatile Handler mainHandler;
    private static final Runnable TILT_ALARM = SessionStats::fireTiltGuardIfDue;

    private SessionStats() {}

    public static boolean enabled() {
        return Features.sessionStatsPatched() && Features.isEnabled(Features.SESSION_STATS);
    }

    public static int tiltGuardMinutes() {
        SharedPreferences p = Features.preferences();
        return p == null ? 45 : Math.max(0, p.getInt(PREF_TILT_MINUTES, 45));
    }

    public static void setTiltGuardMinutes(int minutes) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_TILT_MINUTES, Math.max(0, minutes)).apply();
        tiltNotifiedThisStretch = false;
        scheduleTiltAlarm();
    }

    public static int maxGamesStreak() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0 : Math.max(0, Math.min(25, p.getInt(PREF_MAX_GAMES_STREAK, 0)));
    }

    public static void setMaxGamesStreak(int games) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_MAX_GAMES_STREAK, Math.max(0, Math.min(25, games))).apply();
    }

    /** Voluntary self-selected focus cooldown (monotonic clock, non-blocking gentle reminder). */
    public static void startCooldownMinutes(int minutes) {
        if (minutes <= 0) {
            cooldownUntilElapsedMs = 0L;
            return;
        }
        Features.setEnabled(Features.SESSION_STATS, true);
        cooldownUntilElapsedMs = nowElapsedMs() + (minutes * 60_000L);
    }

    public static void clearCooldown() {
        cooldownUntilElapsedMs = 0L;
    }

    public static long cooldownRemainingMs() {
        long until = cooldownUntilElapsedMs;
        if (until <= 0L) return 0L;
        long rem = until - nowElapsedMs();
        if (rem <= 0L) {
            cooldownUntilElapsedMs = 0L;
            return 0L;
        }
        return rem;
    }

    public static boolean isPuzzleScreen(String cls) {
        if (cls == null) return false;
        return cls.contains("PuzzlesGameActivity")
            || cls.endsWith(".NewDailyPuzzleActivity")
            || cls.endsWith(".ReviewPuzzlesActivity")
            || cls.endsWith(".DiagramPuzzleActivity");
    }

    public static boolean isReviewScreen(String cls) {
        return cls != null && cls.contains("GameReviewActivity");
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !enabled()) return;
        long now = nowElapsedMs();
        if (backgroundedAtElapsedMs > 0L) {
            if (now - backgroundedAtElapsedMs >= BREAK_RESET_MS) {
                resetContinuousTimer();
            }
            backgroundedAtElapsedMs = 0L;
        }
        String cls = activity.getClass().getName();
        activeActivity = new WeakReference<>(activity);
        resumedAtElapsedMs = now;
        // Skip our own settings/utility screens so opening Studio mid-game never double-counts
        // the same match, while consecutive rematches (new Activity instance) ARE counted cleanly.
        if (!cls.startsWith("app.zaxor.extension.chess.") && lastCountedActivityRef.get() != activity) {
            lastCountedActivityRef = new WeakReference<>(activity);
            if (ZenMode.isGameScreen(cls)) {
                incrementCounter(PREF_GAMES_STARTED);
                continuousGames++;
                long remCooldown = cooldownRemainingMs();
                if (remCooldown > 0L) {
                    int mins = (int) Math.max(1L, (remCooldown + 59_999L) / 60_000L);
                    Utils.toast(ChessI18n.t(
                        "Đang trong thời gian nghỉ hạ hỏa (còn " + mins + " phút). Bình tĩnh trước khi đánh tiếp nhé!",
                        "Voluntary Tilt Cooldown active (" + mins + "m left). Take a calm breath before playing!"
                    ));
                } else {
                    int maxStreak = maxGamesStreak();
                    if (maxStreak > 0 && continuousGames >= maxStreak && (continuousGames % maxStreak == 0)) {
                        Utils.toast(ChessI18n.t(
                            "Tilt Guard: Bạn vừa đánh liên tục " + continuousGames + " ván. Nghỉ giải lao vài phút để giữ Elo nhé!",
                            "Tilt Guard: " + continuousGames + " continuous games reached. Consider a short break to protect your Elo!"
                        ));
                    }
                }
            } else if (isPuzzleScreen(cls)) {
                incrementCounter(PREF_PUZZLE_SESSIONS);
            } else if (isReviewScreen(cls)) {
                incrementCounter(PREF_REVIEW_SESSIONS);
            }
        }
        scheduleTiltAlarm();
    }

    public static void onActivityPaused(Activity activity) {
        Activity cur = activeActivity.get();
        if (cur != null && activity != null && cur != activity) return;
        activeActivity = new WeakReference<>(null);
        cancelTiltAlarm();
        long started = resumedAtElapsedMs;
        resumedAtElapsedMs = 0L;
        if (started <= 0L || !enabled()) return;
        long delta = nowElapsedMs() - started;
        if (delta <= 0L || delta > 6 * 3600_000L) return;
        addDurationMs(delta);
        continuousMs += delta;
        fireTiltGuardIfDue();
    }

    public static void onAppBackgrounded() {
        cancelTiltAlarm();
        backgroundedAtElapsedMs = nowElapsedMs();
    }

    /** Deterministic helper for unit tests verifying break-reset logic. */
    public static boolean shouldResetStretchAfterBreak(long awayMs) {
        return awayMs >= BREAK_RESET_MS;
    }

    private static void scheduleTiltAlarm() {
        cancelTiltAlarm();
        if (!enabled() || tiltNotifiedThisStretch || resumedAtElapsedMs <= 0L) return;
        int limitMin = tiltGuardMinutes();
        if (limitMin <= 0) return;
        long limitMs = limitMin * 60_000L;
        long activeMs = continuousMs + Math.max(0L, nowElapsedMs() - resumedAtElapsedMs);
        long delayMs = Math.max(1_000L, limitMs - activeMs);
        Handler h = handler();
        if (h != null) h.postDelayed(TILT_ALARM, delayMs);
    }

    private static void cancelTiltAlarm() {
        Handler h = mainHandler;
        if (h != null) {
            try { h.removeCallbacks(TILT_ALARM); } catch (Throwable ignored) {}
        }
    }

    private static void fireTiltGuardIfDue() {
        if (!enabled() || tiltNotifiedThisStretch) return;
        int limitMin = tiltGuardMinutes();
        if (limitMin <= 0) return;
        long liveDelta = resumedAtElapsedMs > 0L ? Math.max(0L, nowElapsedMs() - resumedAtElapsedMs) : 0L;
        if (continuousMs + liveDelta >= limitMin * 60_000L) {
            tiltNotifiedThisStretch = true;
            Utils.toast(ChessI18n.t(
                "Tilt Guard: Bạn đã chơi liên tục " + limitMin + " phút. Nghỉ tay vài phút nhé!",
                "Tilt Guard: You have played for " + limitMin + " mins straight. Consider a quick break!"
            ));
        }
    }

    private static Handler handler() {
        if (mainHandler == null) {
            try {
                mainHandler = new Handler(Looper.getMainLooper());
            } catch (Throwable ignored) {}
        }
        return mainHandler;
    }

    private static long nowElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {}
        return System.currentTimeMillis();
    }

    public static void resetContinuousTimer() {
        cancelTiltAlarm();
        continuousMs = 0L;
        continuousGames = 0;
        tiltNotifiedThisStretch = false;
        if (resumedAtElapsedMs > 0L) {
            resumedAtElapsedMs = nowElapsedMs();
            scheduleTiltAlarm();
        }
    }

    public static void resetAllStats() {
        SharedPreferences p = Features.preferences();
        if (p != null) {
            p.edit()
                .putLong(PREF_TODAY_MS, 0L)
                .putLong(PREF_TOTAL_MS, 0L)
                .putInt(PREF_GAMES_STARTED, 0)
                .putInt(PREF_PUZZLE_SESSIONS, 0)
                .putInt(PREF_REVIEW_SESSIONS, 0)
                .apply();
        }
        resetContinuousTimer();
    }

    public static long todayMs() {
        SharedPreferences p = Features.preferences();
        if (p == null) return 0L;
        if (!todayKey().equals(p.getString(PREF_TODAY_KEY, ""))) return 0L;
        return p.getLong(PREF_TODAY_MS, 0L);
    }

    public static long totalMs() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0L : p.getLong(PREF_TOTAL_MS, 0L);
    }

    public static int gamesStarted() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0 : p.getInt(PREF_GAMES_STARTED, 0);
    }

    public static int puzzleSessions() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0 : p.getInt(PREF_PUZZLE_SESSIONS, 0);
    }

    public static int reviewSessions() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0 : p.getInt(PREF_REVIEW_SESSIONS, 0);
    }

    public static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long hours = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        if (hours > 0) return hours + "h " + mins + "m";
        if (mins > 0) return mins + "m";
        return totalSec + "s";
    }

    private static void addDurationMs(long deltaMs) {
        SharedPreferences p = Features.preferences();
        if (p == null) return;
        String today = todayKey();
        long prevToday = today.equals(p.getString(PREF_TODAY_KEY, "")) ? p.getLong(PREF_TODAY_MS, 0L) : 0L;
        long prevTotal = p.getLong(PREF_TOTAL_MS, 0L);
        p.edit()
            .putString(PREF_TODAY_KEY, today)
            .putLong(PREF_TODAY_MS, prevToday + deltaMs)
            .putLong(PREF_TOTAL_MS, prevTotal + deltaMs)
            .apply();
    }

    private static void incrementCounter(String key) {
        SharedPreferences p = Features.preferences();
        if (p == null) return;
        p.edit().putInt(key, p.getInt(key, 0) + 1).apply();
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
