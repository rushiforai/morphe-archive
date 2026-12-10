/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Requires double-tapping the same sticker within {@value #CONFIRM_WINDOW_MS} ms before sending
 * when "Confirm before sending stickers" is enabled in Zaxor Settings.
 */
public final class StickerSendGuard {
    private StickerSendGuard() { }

    private static final String TAG = "StickerSendGuard";
    public static final long CONFIRM_WINDOW_MS = 2500L;

    private static final Object LOCK = new Object();
    private static int pendingStickerId = Integer.MIN_VALUE;
    private static int pendingCategoryId = Integer.MIN_VALUE;
    private static long pendingAtMs;
    private static Toast activeToast;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CONFIRM_STICKER_SEND, false);
    }

    /**
     * Hooked at entry of Zalo's sticker send dispatcher. Returns {@code true} to allow sending
     * immediately, or {@code false} to swallow the first tap and prompt for a second tap.
     */
    public static boolean shouldAllowSend(int stickerId, int categoryId) {
        try {
            Context context = ZaloEnv.appContext(Patch.CONFIRM_BEFORE_SENDING_STICKERS);
            if (!isEnabled(context)) return true;
            boolean allowed = evaluate(stickerId, categoryId, SystemClock.elapsedRealtime());
            if (allowed) {
                cancelToast();
                ZaxorLog.i(Patch.CONFIRM_BEFORE_SENDING_STICKERS, TAG,
                    "sticker send confirmed id=" + stickerId + " cat=" + categoryId);
                return true;
            }
            showConfirmToast(context);
            ZaxorLog.i(Patch.CONFIRM_BEFORE_SENDING_STICKERS, TAG,
                "blocked first sticker tap id=" + stickerId + " cat=" + categoryId);
            return false;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_BEFORE_SENDING_STICKERS, TAG, "sticker guard error", failure);
            return true;
        }
    }

    /** Pure deterministic state-machine evaluation for unit tests. */
    public static boolean evaluate(int stickerId, int categoryId, long nowMs) {
        synchronized (LOCK) {
            boolean sameSticker = (stickerId == pendingStickerId && categoryId == pendingCategoryId);
            long elapsed = nowMs - pendingAtMs;
            if (sameSticker && pendingAtMs > 0L && elapsed >= 0L && elapsed <= CONFIRM_WINDOW_MS) {
                pendingStickerId = Integer.MIN_VALUE;
                pendingCategoryId = Integer.MIN_VALUE;
                pendingAtMs = 0L;
                return true;
            }
            pendingStickerId = stickerId;
            pendingCategoryId = categoryId;
            pendingAtMs = nowMs;
            return false;
        }
    }

    /** Clears pending confirmation state (used by unit tests and settings toggles). */
    public static void reset() {
        synchronized (LOCK) {
            pendingStickerId = Integer.MIN_VALUE;
            pendingCategoryId = Integer.MIN_VALUE;
            pendingAtMs = 0L;
        }
    }

    private static void showConfirmToast(Context context) {
        if (context == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CONFIRM_BEFORE_SENDING_STICKERS, context);
        String msg = vietnamese
            ? "Chạm lần nữa để gửi nhãn dán"
            : "Tap again to send sticker";
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (activeToast != null) activeToast.cancel();
                activeToast = Toast.makeText(context, msg, Toast.LENGTH_SHORT);
                activeToast.show();
            } catch (RuntimeException ignored) { }
        });
    }

    private static void cancelToast() {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (activeToast != null) {
                    activeToast.cancel();
                    activeToast = null;
                }
            } catch (RuntimeException ignored) { }
        });
    }
}
