// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudFocusTimer.java
// Java / Android API 26+ / Offline Focus Pomodoro listening timer with focus/break cycling & session streak

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudPatchFeature;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

/**
 * Offline Focus Pomodoro cycling engine for SoundCloud X0R.
 * Cycles FOCUS -> BREAK -> FOCUS using monotonic elapsed time and pauses media cleanly on break entry.
 */
public final class SoundCloudFocusTimer {

    public enum Phase {
        IDLE,
        FOCUS,
        BREAK
    }

    private static final long TICK_INTERVAL_MS = 1000L;
    private static final Object LOCK = new Object();

    private static Phase phase = Phase.IDLE;
    private static long phaseEndsAtElapsedMs = 0L;
    private static int activeWorkMinutes = 25;
    private static int activeBreakMinutes = 5;
    private static Handler mainHandler;
    private static Runnable tickRunnable;

    private SoundCloudFocusTimer() {
    }

    private static long nowElapsed() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    public static void start(int workMinutes, int breakMinutes) {
        startAt(workMinutes, breakMinutes, nowElapsed(), true);
    }

    public static void startAt(int workMinutes, int breakMinutes, long nowMs, boolean scheduleTicks) {
        int clampedWork = Math.max(1, Math.min(180, workMinutes));
        int clampedBreak = Math.max(1, Math.min(60, breakMinutes));
        SoundCloudSettings.setPomodoroWorkMinutes(clampedWork);
        SoundCloudSettings.setPomodoroBreakMinutes(clampedBreak);
        synchronized (LOCK) {
            activeWorkMinutes = clampedWork;
            activeBreakMinutes = clampedBreak;
            phase = Phase.FOCUS;
            phaseEndsAtElapsedMs = nowMs + clampedWork * 60_000L;
        }
        SoundCloudLogger.info("Focus Pomodoro started: " + clampedWork + "m focus / " + clampedBreak + "m break");
        if (scheduleTicks) {
            ensureTickerRunning();
        }
    }

    public static void stop() {
        synchronized (LOCK) {
            phase = Phase.IDLE;
            phaseEndsAtElapsedMs = 0L;
            if (mainHandler != null && tickRunnable != null) {
                try {
                    mainHandler.removeCallbacks(tickRunnable);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static Phase getPhase() {
        synchronized (LOCK) {
            return phase;
        }
    }

    public static long getRemainingMs() {
        return getRemainingMsAt(nowElapsed());
    }

    public static long getRemainingMsAt(long nowMs) {
        synchronized (LOCK) {
            if (phase == Phase.IDLE) return 0L;
            return Math.max(0L, phaseEndsAtElapsedMs - nowMs);
        }
    }

    /**
     * Pure deterministic tick handler for both runtime timer and unit tests.
     * Returns the new Phase if a transition occurred, or null if still in the same phase.
     */
    public static Phase evaluateTickAt(long nowMs) {
        if (!SoundCloudSettings.isActive(SoundCloudPatchFeature.FOCUS_POMODORO_TIMER.id)) {
            stop();
            return null;
        }
        Phase transitionedTo = null;
        synchronized (LOCK) {
            if (phase == Phase.IDLE) return null;
            if (nowMs < phaseEndsAtElapsedMs) return null;
            if (phase == Phase.FOCUS) {
                SoundCloudSettings.incrementPomodoroCompleted();
                phase = Phase.BREAK;
                phaseEndsAtElapsedMs = nowMs + activeBreakMinutes * 60_000L;
                transitionedTo = Phase.BREAK;
            } else if (phase == Phase.BREAK) {
                phase = Phase.FOCUS;
                phaseEndsAtElapsedMs = nowMs + activeWorkMinutes * 60_000L;
                transitionedTo = Phase.FOCUS;
            }
        }
        if (transitionedTo != null) {
            onPhaseTransition(transitionedTo);
        }
        return transitionedTo;
    }

    private static void onPhaseTransition(Phase newPhase) {
        Context ctx = SoundCloudSettings.getAppContext();
        if (newPhase == Phase.BREAK) {
            SoundCloudLogger.info("Focus block complete — entering " + activeBreakMinutes + "m break");
            sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PAUSE);
            showToast(ctx, SoundCloudI18n.t(
                    "Focus block done! Take a " + activeBreakMinutes + "m break.",
                    "Hoàn thành phiên tập trung! Nghỉ giải lao " + activeBreakMinutes + " phút."));
        } else if (newPhase == Phase.FOCUS) {
            SoundCloudLogger.info("Break finished — resuming " + activeWorkMinutes + "m focus block");
            showToast(ctx, SoundCloudI18n.t(
                    "Break over — new " + activeWorkMinutes + "m focus block started.",
                    "Hết giờ nghỉ — bắt đầu phiên tập trung " + activeWorkMinutes + " phút mới."));
        }
    }

    private static void sendMediaKey(Context ctx, int keyCode) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long eventTime = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Throwable ignored) {
        }
    }

    private static void showToast(final Context ctx, final String msg) {
        if (ctx == null || msg == null) return;
        try {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void ensureTickerRunning() {
        try {
            synchronized (LOCK) {
                if (mainHandler == null) {
                    mainHandler = new Handler(Looper.getMainLooper());
                }
                if (tickRunnable != null) {
                    mainHandler.removeCallbacks(tickRunnable);
                }
                tickRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (getPhase() == Phase.IDLE) return;
                        evaluateTickAt(nowElapsed());
                        synchronized (LOCK) {
                            if (phase != Phase.IDLE && mainHandler != null) {
                                mainHandler.postDelayed(this, TICK_INTERVAL_MS);
                            }
                        }
                    }
                };
                mainHandler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String formatCountdown(long remainingMs) {
        long totalSec = Math.max(0L, (remainingMs + 999L) / 1000L);
        long mins = totalSec / 60L;
        long secs = totalSec % 60L;
        return String.format(Locale.US, "%02d:%02d", mins, secs);
    }

    public static String getStatusSummary() {
        int completed = SoundCloudSettings.getPomodoroCompletedCount();
        Phase p = getPhase();
        if (p == Phase.IDLE) {
            int w = SoundCloudSettings.getPomodoroWorkMinutes();
            int b = SoundCloudSettings.getPomodoroBreakMinutes();
            return SoundCloudI18n.t(
                    "Idle (" + w + "/" + b + "m · " + completed + " sessions done)",
                    "Đang tắt (" + w + "/" + b + " phút · đã xong " + completed + " phiên)");
        }
        String label = p == Phase.FOCUS
                ? SoundCloudI18n.t("Focus", "Tập trung")
                : SoundCloudI18n.t("Break", "Nghỉ ngắn");
        return label + " · " + formatCountdown(getRemainingMs())
                + " (" + completed + " " + SoundCloudI18n.t("done", "phiên") + ")";
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            phase = Phase.IDLE;
            phaseEndsAtElapsedMs = 0L;
            activeWorkMinutes = 25;
            activeBreakMinutes = 5;
        }
    }
}
