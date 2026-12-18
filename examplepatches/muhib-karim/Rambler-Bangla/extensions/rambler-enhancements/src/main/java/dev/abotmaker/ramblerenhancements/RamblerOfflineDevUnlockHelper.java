/*
 * Hidden 15-tap Developer Options unlock controller for Rambler Bangla Offline Voice.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/**
 * Tracks secret taps on disabled Offline Voice controls so developers can preview Offline Voice
 * only after Android Developer Options are enabled.
 *
 * <p>Taps 1–4 are silent, taps 5–14 display a live remaining-tap countdown toast (cancelling the
 * previous toast for crisp feedback), and tap 15 persists the preview unlock.
 */
public final class RamblerOfflineDevUnlockHelper {
    public static final int REQUIRED_TAPS = 15;
    public static final int COUNTDOWN_START_TAP = 5;
    static final long TAP_RESET_WINDOW_MS = 3_000L;

    private static final Object LOCK = new Object();
    private static final LongSupplier SYSTEM_CLOCK_MS =
            () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime());

    private static volatile LongSupplier clockMs = SYSTEM_CLOCK_MS;
    private static int tapCount;
    private static long lastTapMs;
    private static boolean hasLastTap;
    private static Toast activeToast;

    private RamblerOfflineDevUnlockHelper() {}

    /**
     * Processes one tap on a locked "Offline (Coming soon)" row.
     *
     * @return {@code true} only on the tap that unlocks Offline Voice.
     */
    public static boolean handleSecretTap(Context ctx, Runnable onUnlocked) {
        if (ctx == null) {
            return false;
        }
        if (!RamblerEnhancementsSettings.isAndroidDeveloperOptionsEnabled(ctx)
                || RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            resetTapStateForTesting();
            return false;
        }

        int currentTap;
        synchronized (LOCK) {
            long now = clockMs.getAsLong();
            if (hasLastTap && (now < lastTapMs || (now - lastTapMs) > TAP_RESET_WINDOW_MS)) {
                tapCount = 0;
            }
            tapCount++;
            lastTapMs = now;
            hasLastTap = true;
            currentTap = tapCount;
            if (currentTap >= REQUIRED_TAPS) {
                resetTapStateLocked();
            }
        }

        if (currentTap < COUNTDOWN_START_TAP) {
            return false;
        }
        if (currentTap >= REQUIRED_TAPS) {
            RamblerEnhancementsSettings.writeOfflineVoiceDevUnlocked(ctx, true);
            try {
                RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon();
            } catch (Throwable ignored) {}
            showReplacedToast(ctx, "Offline Voice unlocked (Developer Preview)");
            if (onUnlocked != null) {
                try {
                    onUnlocked.run();
                } catch (Throwable ignored) {}
            }
            return true;
        }

        int remaining = REQUIRED_TAPS - currentTap;
        String msg = remaining == 1
                ? String.format(Locale.US, "1 more tap to unlock Offline Voice (%d/%d)",
                        currentTap, REQUIRED_TAPS)
                : String.format(Locale.US, "%d more taps to unlock Offline Voice (%d/%d)",
                        remaining, currentTap, REQUIRED_TAPS);
        showReplacedToast(ctx, msg);
        return false;
    }

    static void resetTapStateForTesting() {
        synchronized (LOCK) {
            resetTapStateLocked();
        }
        cancelActiveToastOnMain();
    }

    static void setClockForTesting(LongSupplier customClockMs) {
        clockMs = customClockMs != null ? customClockMs : SYSTEM_CLOCK_MS;
    }

    private static void resetTapStateLocked() {
        tapCount = 0;
        lastTapMs = 0L;
        hasLastTap = false;
    }

    private static void showReplacedToast(Context ctx, String message) {
        Context appCtx = ctx.getApplicationContext();
        Context toastCtx = appCtx != null ? appCtx : ctx;
        Runnable showTask = () -> {
            try {
                if (activeToast != null) {
                    activeToast.cancel();
                }
                Toast toast = Toast.makeText(toastCtx, message, Toast.LENGTH_SHORT);
                activeToast = toast;
                toast.show();
            } catch (Throwable ignored) {}
        };
        runOnMainOrDirect(showTask);
    }

    private static void cancelActiveToastOnMain() {
        runOnMainOrDirect(() -> {
            try {
                if (activeToast != null) {
                    activeToast.cancel();
                    activeToast = null;
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void runOnMainOrDirect(Runnable action) {
        try {
            Looper main = Looper.getMainLooper();
            if (main == null || Looper.myLooper() == main) {
                action.run();
            } else {
                new Handler(main).post(action);
            }
        } catch (Throwable ignored) {
            action.run();
        }
    }
}
