/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Prevents repeated sound/vibration bursts when the same conversation sends rapid consecutive
 * messages within a configurable cooldown window (5s / 15s / 30s / 60s), by setting
 * {@link Notification#FLAG_ONLY_ALERT_ONCE}. Incoming calls are never silenced.
 */
public final class NotificationCooldown {
    private NotificationCooldown() { }

    private static final String TAG = "NotificationCooldown";
    private static final int MAX_TRACKED_CONVERSATIONS = 128;
    private static final long DUPLICATE_CONTENT_WINDOW_MS = 180_000L;
    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Long> LAST_ALERT_MS = new LinkedHashMap<>(32, 0.75f, true);
    private static final LinkedHashMap<String, String> LAST_CONTENT_SIG = new LinkedHashMap<>(32, 0.75f, true);
    private static final LinkedHashMap<String, Long> LAST_CONTENT_MS = new LinkedHashMap<>(32, 0.75f, true);

    /** Allowed cooldown values in seconds; 0 disables burst silencing. */
    public static int clampSeconds(int seconds) {
        if (seconds == 5 || seconds == 15 || seconds == 30 || seconds == 60) return seconds;
        return 0;
    }

    public static int resolveEffectiveSeconds(int rawSeconds, boolean masterPaused) {
        return masterPaused ? 0 : clampSeconds(rawSeconds);
    }

    public static int cooldownSeconds(Context context) {
        if (context == null) return 0;
        return resolveEffectiveSeconds(
            ZaxorPrefs.integer(context, ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC, 0),
            ZaxorPrefs.isMasterPaused(context));
    }

    /** Hooked at entry of Zalo's central notification poster before {@code NotificationManager.notify}. */
    public static void apply(int notificationId, Notification notification) {
        try {
            if (notification == null) return;
            if ((notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) return;
            Context context = ZaloEnv.appContext(Patch.NOTIFICATION_BURST_COOLDOWN);
            int sec = cooldownSeconds(context);
            if (sec <= 0) return;

            Bundle extras = notification.extras;
            String type = extras == null ? "" : safe(extras.getString("EXTRA_KEY_TYPE"));
            String channelId = Build.VERSION.SDK_INT >= 26 ? safe(notification.getChannelId()) : "";
            // Never silence incoming call notifications (defense-in-depth across category, full-screen intent, and channel/type).
            if (Notification.CATEGORY_CALL.equals(notification.category)
                    || notification.fullScreenIntent != null
                    || NotificationHistory.CAT_CALL.equals(NotificationHistory.classifyCategory(type, channelId))) {
                return;
            }
            String title = "";
            String text = "";
            if (extras != null) {
                CharSequence cs = extras.getCharSequence(Notification.EXTRA_TITLE);
                if (cs != null) title = cs.toString().trim();
                CharSequence tx = extras.getCharSequence(Notification.EXTRA_TEXT);
                if (tx != null) text = tx.toString().trim();
            }
            String key = buildKey(notificationId, channelId, title);
            long nowMs = SystemClock.elapsedRealtime();
            if (shouldSuppressAlert(key, nowMs, sec * 1000L)
                    || shouldSuppressDuplicateContent(key, title + "\u0000" + text, nowMs, DUPLICATE_CONTENT_WINDOW_MS)) {
                notification.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                ZaxorLog.i(Patch.NOTIFICATION_BURST_COOLDOWN, TAG,
                    "burst/dup muted id=" + notificationId + " cooldownSec=" + sec);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_BURST_COOLDOWN, TAG, "cooldown apply failed", failure);
        }
    }

    public static String buildKey(int notificationId, String channelId, String title) {
        if (notificationId != 0) {
            return "id:" + notificationId;
        }
        String ch = safe(channelId);
        String t = safe(title);
        if (ch.isEmpty() && t.isEmpty()) return "";
        return "ch:" + ch + "|" + t;
    }

    /**
     * Pure thread-safe cooldown gate (also unit-tested directly).
     * Returns true when an alert for {@code key} was already emitted within {@code cooldownMs}.
     */
    public static boolean shouldSuppressAlert(String key, long nowMs, long cooldownMs) {
        if (key == null || key.isEmpty() || cooldownMs <= 0L) return false;
        synchronized (LOCK) {
            Long last = LAST_ALERT_MS.get(key);
            if (last != null && nowMs >= last && (nowMs - last) < cooldownMs) {
                return true;
            }
            LAST_ALERT_MS.put(key, nowMs);
            if (LAST_ALERT_MS.size() > MAX_TRACKED_CONVERSATIONS) {
                Iterator<Map.Entry<String, Long>> it = LAST_ALERT_MS.entrySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            return false;
        }
    }

    /**
     * Suppresses repeated alert sound/vibration when the exact same notification content
     * (e.g., already-read group re-posted on reconnect/sync) arrives within {@code windowMs}.
     * Legitimate new messages have different text and are never suppressed.
     */
    public static boolean shouldSuppressDuplicateContent(String key, String contentSignature, long nowMs, long windowMs) {
        if (key == null || key.isEmpty() || contentSignature == null || contentSignature.isEmpty() || windowMs <= 0L) {
            return false;
        }
        synchronized (LOCK) {
            String prevSig = LAST_CONTENT_SIG.get(key);
            Long prevMs = LAST_CONTENT_MS.get(key);
            if (contentSignature.equals(prevSig) && prevMs != null && nowMs >= prevMs && (nowMs - prevMs) < windowMs) {
                return true;
            }
            LAST_CONTENT_SIG.put(key, contentSignature);
            LAST_CONTENT_MS.put(key, nowMs);
            if (LAST_CONTENT_SIG.size() > MAX_TRACKED_CONVERSATIONS) {
                Iterator<Map.Entry<String, String>> it = LAST_CONTENT_SIG.entrySet().iterator();
                if (it.hasNext()) {
                    String k = it.next().getKey();
                    it.remove();
                    LAST_CONTENT_MS.remove(k);
                }
            }
            return false;
        }
    }

    public static void reset() {
        synchronized (LOCK) {
            LAST_ALERT_MS.clear();
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
