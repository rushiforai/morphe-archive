/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo (#187). See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.reels;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Keeps Instagram's Reels long-press bottom sheet from opening while letting 2x edge holds
 * and three-dot menus work normally.
 */
@SuppressWarnings("unused")
public final class ReelsNoLongPressMenu {
    /** How long after an {@code onLongPress} the sheet may open and still belong to that hold. */
    static final long SHEET_FOLLOWS_MS = 1000L;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long lastDownAt;
    private static long lastPressAt;

    private ReelsNoLongPressMenu() {
    }

    /** Records incoming Reels touch gestures so a newer tap invalidates an earlier long press. */
    public static void onReelTouch(MotionEvent event) {
        if (event == null) return;
        try {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                synchronized (LOCK) {
                    lastDownAt = SystemClock.uptimeMillis();
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "ReelsNoLongPressMenu.onReelTouch failed", t);
        }
    }

    /** Records that Instagram's Reels gesture detector fired {@code onLongPress}. */
    public static void onLongPress(Object listener, MotionEvent event) {
        try {
            synchronized (LOCK) {
                lastPressAt = SystemClock.uptimeMillis();
            }
        } catch (Throwable t) {
            Logger.printException(() -> "ReelsNoLongPressMenu.onLongPress failed", t);
        }
    }

    /** True when a recent Reels long press happened without a newer finger-down event since. */
    static boolean pressing() {
        synchronized (LOCK) {
            if (lastPressAt <= 0L) return false;
            long now = SystemClock.uptimeMillis();
            return now - lastPressAt <= SHEET_FOLLOWS_MS && lastDownAt <= lastPressAt;
        }
    }

    /**
     * Suppresses Instagram's Reels long-press sheet when enabled and opened by holding a reel,
     * notifying the sheet close listener so the reel resumes playing cleanly.
     */
    public static boolean shouldSuppressMenu(Object presenter) {
        try {
            if (presenter == null || !Pref.reelNoLongPressMenu() || !pressing()) return false;
            Object config = sheetConfig(presenter);
            if (config != null) {
                MAIN.post(() -> closeSheet(config));
            }
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "ReelsNoLongPressMenu.shouldSuppressMenu failed", t);
            return false;
        }
    }

    private static void closeSheet(Object config) {
        try {
            sheetClosing(config);
            sheetClosed(config, 0L);
        } catch (Throwable t) {
            Logger.printException(() -> "ReelsNoLongPressMenu.closeSheet failed", t);
        }
    }

    static void forget() {
        synchronized (LOCK) {
            lastDownAt = 0L;
            lastPressAt = 0L;
        }
    }

    // Replaced by the patch.
    private static Object sheetConfig(Object presenter) {
        return null;
    }

    // Replaced by the patch.
    private static void sheetClosing(Object config) {
    }

    // Replaced by the patch.
    private static void sheetClosed(Object config, Long durationMs) {
    }
}
