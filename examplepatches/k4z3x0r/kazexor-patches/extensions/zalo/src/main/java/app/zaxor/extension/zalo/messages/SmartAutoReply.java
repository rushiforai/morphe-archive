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
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConfirmSendGuard;
import app.zaxor.extension.zalo.chat.ReadOnlyChats;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Opt-in Away / Driving Smart Auto-Reply using Android's official notification {@link RemoteInput}
 * quick-reply action — zero protocol forgery, per-conversation cooldown, and strict loop guard.
 */
public final class SmartAutoReply {
    private static final String TAG = "SmartAutoReply";
    public static final int DEFAULT_COOLDOWN_MIN = 30;
    public static final int MAX_COOLDOWN_MIN = 180;
    public static final int MAX_REPLIES_PER_CHAT_PER_SESSION = 3;
    private static final int MAX_TRACKED_CHATS = 256;
    private static final int SEMANTIC_ACTION_NONE = 0;
    private static final int SEMANTIC_ACTION_REPLY = 1;
    public static final String DEFAULT_MESSAGE_VI = "Mình đang bận / đang lái xe, lát nữa mình sẽ nhắn lại ngay nhé!";
    public static final String DEFAULT_MESSAGE_EN = "I'm currently busy / driving — I'll get back to you soon!";

    private static final Map<String, Long> LAST_REPLIED_AT_MS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> SESSION_REPLY_COUNTS = new ConcurrentHashMap<>();
    private static final AtomicInteger SENT_COUNT = new AtomicInteger(0);
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-auto-reply");
        t.setDaemon(true);
        return t;
    });

    private SmartAutoReply() { }

    /** Baked by {@code SmartAutoReplyPatch}: conversation ID getter on {@code Lmyu}. */
    public static String bakedCidGetter() {
        return "Q";
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_REPLY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.AUTO_REPLY_ENABLED, enabled).apply();
        if (!enabled) {
            LAST_REPLIED_AT_MS.clear();
            SESSION_REPLY_COUNTS.clear();
        }
    }

    public static boolean includeGroups(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_REPLY_GROUPS, false);
    }

    public static int normalizeCooldownMinutes(int min) {
        if (min < 1) return 1;
        return Math.min(min, MAX_COOLDOWN_MIN);
    }

    public static int cooldownMinutes(Context context) {
        if (context == null) return DEFAULT_COOLDOWN_MIN;
        return normalizeCooldownMinutes(ZaxorPrefs.integer(context, ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN, DEFAULT_COOLDOWN_MIN));
    }

    public static String replyText(Context context) {
        boolean vi = ZaloEnv.isVietnamese(Patch.SMART_AUTO_REPLY, context);
        String fallback = vi ? DEFAULT_MESSAGE_VI : DEFAULT_MESSAGE_EN;
        if (context == null) return fallback;
        String stored = ZaxorPrefs.of(context).getString(ZaxorPrefs.AUTO_REPLY_MESSAGE, null);
        if (stored == null || stored.trim().isEmpty()) return fallback;
        return stored.trim();
    }

    public static void setReplyText(Context context, String text) {
        if (context == null) return;
        String cleaned = text == null ? "" : text.trim();
        if (cleaned.length() > 500) cleaned = cleaned.substring(0, 500);
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.AUTO_REPLY_MESSAGE, cleaned).apply();
    }

    public static int sentCount() {
        return SENT_COUNT.get();
    }

    public static void resetState() {
        LAST_REPLIED_AT_MS.clear();
        SESSION_REPLY_COUNTS.clear();
        SENT_COUNT.set(0);
    }

    /** Pure eligibility check (unit-tested directly). */
    public static boolean shouldReply(
            boolean enabled, boolean includeGroups, String convId, String ownAccount,
            String category, int flags, long lastRepliedMs, long nowMs, int cooldownMin) {
        return shouldReply(enabled, includeGroups, convId, ownAccount, category, null, flags, lastRepliedMs, nowMs, cooldownMin);
    }

    /** Full eligibility check including Zalo's {@code EXTRA_KEY_TYPE}, chat guards, and session cap. */
    public static boolean shouldReply(
            boolean enabled, boolean includeGroups, String convId, String ownAccount,
            String category, String extraType, int flags, long lastRepliedMs, long nowMs, int cooldownMin) {
        return shouldReply(enabled, includeGroups, convId, ownAccount, category, extraType, flags,
            lastRepliedMs, nowMs, cooldownMin, 0, false);
    }

    public static boolean shouldReply(
            boolean enabled, boolean includeGroups, String convId, String ownAccount,
            String category, String extraType, int flags, long lastRepliedMs, long nowMs, int cooldownMin,
            int sessionRepliesSent, boolean protectedOrLockedChat) {
        if (!enabled || protectedOrLockedChat) return false;
        if (sessionRepliesSent >= MAX_REPLIES_PER_CHAT_PER_SESSION) return false;
        if (convId == null || convId.trim().isEmpty() || "0".equals(convId)) return false;
        if (ownAccount != null && !ownAccount.isEmpty() && ownAccount.equals(convId)) return false;
        if (!includeGroups && (convId.startsWith("group_") || "chat_group".equals(extraType))) return false;
        boolean categoryIsMsg = Notification.CATEGORY_MESSAGE.equals(category);
        boolean extraIsChat = "chat_1_1".equals(extraType) || "chat_group".equals(extraType);
        if (category != null && !categoryIsMsg) return false;
        if (!categoryIsMsg && !extraIsChat) return false;
        if (extraType != null && !extraType.isEmpty() && !extraIsChat) return false;
        if ((flags & (Notification.FLAG_GROUP_SUMMARY | Notification.FLAG_ONGOING_EVENT | Notification.FLAG_LOCAL_ONLY)) != 0) {
            return false;
        }
        long cooldownMs = normalizeCooldownMinutes(cooldownMin) * 60_000L;
        if (lastRepliedMs > 0L && nowMs >= lastRepliedMs && (nowMs - lastRepliedMs) < cooldownMs) {
            return false;
        }
        return true;
    }

    /** Hooked right before NotificationManager dispatch in {@code Lpzu.f(int id, Notification, Lmyu)}. */
    public static void onNotificationPosted(int id, Notification notification, Object myuBuilder) {
        try {
            if (notification == null || myuBuilder == null) return;
            Context context = ZaloEnv.appContext(Patch.SMART_AUTO_REPLY);
            if (!isEnabled(context)) return;

            String convId = extractConvId(myuBuilder);
            String ownAccount = ZaloEnv.currentAccount(Patch.SMART_AUTO_REPLY);
            if (OfficialAccounts.isOfficialAccount(context, convId)) return;
            // Never bypass Biometric Chat Lock, Confirm Send Guard, or Read-Only Chat restrictions.
            boolean protectedChat = BiometricLock.isChatLocked(context, convId)
                || ConfirmSendGuard.isChatGuarded(context, convId)
                || ReadOnlyChats.isChatLocked(context, convId);
            if (protectedChat) return;

            Bundle extras = notification.extras;
            String extraType = extras != null ? extras.getString("EXTRA_KEY_TYPE") : null;
            Notification.Action replyAction = findReplyAction(notification);
            if (replyAction == null) return;

            long now = SystemClock.elapsedRealtime();
            int cooldown = cooldownMinutes(context);
            boolean groups = includeGroups(context);
            evictTrackingMapsIfNeeded(now);

            // Atomically verify cooldown & session reply cap so burst notifications never duplicate or loop.
            boolean[] reserved = { false };
            LAST_REPLIED_AT_MS.compute(convId, (k, prev) -> {
                int sentInSession = SESSION_REPLY_COUNTS.getOrDefault(k, 0);
                if (shouldReply(true, groups, convId, ownAccount,
                        notification.category, extraType, notification.flags,
                        prev == null ? -1L : prev, now, cooldown, sentInSession, false)) {
                    reserved[0] = true;
                    SESSION_REPLY_COUNTS.put(k, sentInSession + 1);
                    return now;
                }
                return prev;
            });
            if (!reserved[0]) return;

            String message = replyText(context);
            Context appCtx = context.getApplicationContext();
            EXECUTOR.execute(() -> dispatchRemoteInputReply(appCtx, replyAction, message, convId, now, cooldown));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.SMART_AUTO_REPLY, TAG, "auto-reply hook failed", failure);
        }
    }

    private static void evictTrackingMapsIfNeeded(long now) {
        if (LAST_REPLIED_AT_MS.size() < MAX_TRACKED_CHATS) return;
        long staleFloor = now - (MAX_COOLDOWN_MIN * 60_000L);
        LAST_REPLIED_AT_MS.entrySet().removeIf(e -> {
            if (e.getValue() < staleFloor) {
                SESSION_REPLY_COUNTS.remove(e.getKey());
                return true;
            }
            return false;
        });
        if (LAST_REPLIED_AT_MS.size() >= MAX_TRACKED_CHATS) {
            List<Map.Entry<String, Long>> entries = new ArrayList<>(LAST_REPLIED_AT_MS.entrySet());
            entries.sort(Comparator.comparingLong(Map.Entry::getValue));
            int toDrop = Math.max(32, entries.size() - (MAX_TRACKED_CHATS - 32));
            for (int i = 0; i < toDrop && i < entries.size(); i++) {
                String key = entries.get(i).getKey();
                LAST_REPLIED_AT_MS.remove(key);
                SESSION_REPLY_COUNTS.remove(key);
            }
        }
    }

    private static Notification.Action findReplyAction(Notification notification) {
        if (notification.actions == null) return null;
        for (Notification.Action action : notification.actions) {
            if (action == null || action.actionIntent == null) continue;
            RemoteInput[] inputs = action.getRemoteInputs();
            if (inputs == null || inputs.length == 0 || inputs[0] == null) continue;
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    Method m = Notification.Action.class.getMethod("getSemanticAction");
                    Object semObj = m.invoke(action);
                    if (semObj instanceof Integer) {
                        int sem = (Integer) semObj;
                        if (sem != SEMANTIC_ACTION_REPLY && sem != SEMANTIC_ACTION_NONE) continue;
                    }
                } catch (Throwable ignored) { }
            }
            return action;
        }
        return null;
    }

    private static void dispatchRemoteInputReply(
            Context context, Notification.Action action, String message, String convId, long reservedAt, int cooldownMin) {
        try {
            RemoteInput[] inputs = action.getRemoteInputs();
            if (inputs == null || inputs.length == 0) return;
            Intent fillIn = new Intent();
            Bundle results = new Bundle();
            for (RemoteInput input : inputs) {
                if (input != null && input.getResultKey() != null) {
                    results.putCharSequence(input.getResultKey(), message);
                }
            }
            RemoteInput.addResultsToIntent(inputs, fillIn, results);
            action.actionIntent.send(context, 0, fillIn);
            SENT_COUNT.incrementAndGet();
            Hits.smartAutoReply();
            ZaxorLog.i(Patch.SMART_AUTO_REPLY, TAG, "sent auto-reply via RemoteInput");
        } catch (Throwable failure) {
            // Apply a 30-second backoff instead of clearing immediately so persistent errors never retry-storm.
            long backoffStamp = SystemClock.elapsedRealtime() - (normalizeCooldownMinutes(cooldownMin) * 60_000L) + 30_000L;
            if (backoffStamp > 0L) {
                LAST_REPLIED_AT_MS.replace(convId, reservedAt, backoffStamp);
            } else {
                LAST_REPLIED_AT_MS.remove(convId, reservedAt);
            }
            SESSION_REPLY_COUNTS.computeIfPresent(convId, (k, v) -> v <= 1 ? null : (v - 1));
            ZaxorLog.w(Patch.SMART_AUTO_REPLY, TAG, "RemoteInput auto-reply dispatch failed", failure);
        }
    }

    private static String extractConvId(Object myuBuilder) {
        String name = bakedCidGetter();
        for (Class<?> c = myuBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                Object val = m.invoke(myuBuilder);
                return val instanceof String ? (String) val : "";
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
                return "";
            }
        }
        return "";
    }
}
