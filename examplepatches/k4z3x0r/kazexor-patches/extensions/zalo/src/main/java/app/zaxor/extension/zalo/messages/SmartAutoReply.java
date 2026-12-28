/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import app.zaxor.aurora.AuroraI18n;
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
    public static final int PROFILE_CUSTOM = 0;
    public static final int PROFILE_DRIVING = 1;
    public static final int PROFILE_AFTER_WORK = 2;
    public static final int PROFILE_MEETING = 3;
    public static final int PROFILE_WEEKEND = 4;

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

    public static int activeProfile(Context context) {
        if (context == null) return PROFILE_CUSTOM;
        int p = ZaxorPrefs.integer(context, ZaxorPrefs.AUTO_REPLY_PROFILE, PROFILE_CUSTOM);
        return (p >= PROFILE_CUSTOM && p <= PROFILE_WEEKEND) ? p : PROFILE_CUSTOM;
    }

    public static void setActiveProfile(Context context, int profile) {
        if (context == null) return;
        int clamped = (profile >= PROFILE_CUSTOM && profile <= PROFILE_WEEKEND) ? profile : PROFILE_CUSTOM;
        ZaxorPrefs.of(context).edit().putInt(ZaxorPrefs.AUTO_REPLY_PROFILE, clamped).apply();
    }

    public static boolean isLinkedToQuietSchedule(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_REPLY_LINK_QUIET, true);
    }

    public static void setLinkedToQuietSchedule(Context context, boolean linked) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.AUTO_REPLY_LINK_QUIET, linked).apply();
    }

    /** Resolves the context-aware reply message for a given profile and schedule context (unit-tested). */
    public static String resolveContextReplyText(String customText, int profile,
            boolean inQuietWindow, boolean isWeekend, boolean vi) {
        int eff = profile;
        if (eff == PROFILE_CUSTOM && inQuietWindow) {
            eff = isWeekend ? PROFILE_WEEKEND : PROFILE_AFTER_WORK;
        }
        switch (eff) {
            case PROFILE_DRIVING:
                return vi ? "Mình đang lái xe nên chưa tiện cầm máy, tới nơi mình gọi/nhắn lại ngay nhé!"
                    : "I'm currently driving — I'll reply as soon as I arrive safely!";
            case PROFILE_AFTER_WORK:
                return vi ? "Hiện đã ngoài giờ làm việc, mình sẽ kiểm tra và phản hồi bạn vào sáng mai nhé!"
                    : "It's currently after work hours — I'll get back to you next morning!";
            case PROFILE_MEETING:
                return vi ? "Mình đang trong cuộc họp, kết thúc họp mình sẽ nhắn lại ngay nhé!"
                    : "I'm currently in a meeting — I'll reply right after!";
            case PROFILE_WEEKEND:
                return vi ? "Hôm nay cuối tuần mình tạm nghỉ công việc, thứ 2 mình xử lý và nhắn lại nhé!"
                    : "Taking a weekend break from work — I'll catch up with you on Monday!";
            default:
                if (customText != null && !customText.trim().isEmpty()) return customText.trim();
                return vi ? DEFAULT_MESSAGE_VI : DEFAULT_MESSAGE_EN;
        }
    }

    /** Opens the Aurora Schedule-Linked Auto-Reply Profile Studio Glass Sheet. */
    public static void openProfileStudio(android.app.Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        int cur = activeProfile(activity);
        boolean linked = isLinkedToQuietSchedule(activity);
        String[] options = {
            AuroraI18n.localize("Custom Message (Default)\nUses your own custom auto-reply text", "Mẫu tự soạn (Mặc định)\nDùng nội dung bạn tự nhập trong cài đặt Auto-Reply"),
            AuroraI18n.localize("Driving Mode\nAuto-notifies contacts that you are on the road", "Đang lái xe (Driving)\nBáo đang di chuyển, tới nơi sẽ nhắn lại ngay"),
            AuroraI18n.localize("After Work Hours\nPolite notice that you will reply next morning", "Ngoài giờ làm việc (After Work)\nBáo lịch sự sẽ phản hồi vào sáng mai"),
            AuroraI18n.localize("In a Meeting\nBrief notice that you will reply right after", "Đang trong cuộc họp (In Meeting)\nBáo ngắn gọn sẽ trả lời ngay khi xong họp"),
            AuroraI18n.localize("Weekend Break\nPolite Monday follow-up (always skips VIPs)", "Nghỉ cuối tuần (Weekend)\nTạm gác tin công việc tới thứ 2 (luôn chừa VIP)"),
            AuroraI18n.localize("Link Quiet Schedule & Skip VIPs (%s)\nNever auto-reply to VIP contacts",
                "Gắn Lịch Im Lặng & Bỏ qua VIP (%s)\nKhông tự động trả lời liên hệ VIP")
                .replace("%s", linked ? AuroraI18n.localize("ON", "BẬT") : AuroraI18n.localize("OFF", "TẮT"))
        };
        app.zaxor.extension.zalo.ui.ZaloUi.showGlassSingleChoice(activity,
            AuroraI18n.localize("Context-Aware Auto-Reply Profiles", "Kịch Bản Auto-Reply Theo Ngữ Cảnh"),
            AuroraI18n.localize("Schedule-linked & automatic VIP bypass", "Tự động nối Lịch Im Lặng & né danh sách VIP"),
            options, cur, which -> {
                if (which == 5) {
                    setLinkedToQuietSchedule(activity, !linked);
                    android.widget.Toast.makeText(activity, !linked
                        ? (AuroraI18n.localize("VIP skip & Quiet Schedule link ON", "Đã bật tự né VIP & gắn Lịch Im Lặng"))
                        : (AuroraI18n.localize("Quiet Schedule link OFF", "Đã tắt liên kết Lịch Im Lặng")),
                        android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    setActiveProfile(activity, which);
                    setEnabled(activity, true);
                    android.widget.Toast.makeText(activity,
                        AuroraI18n.localize("Auto-Reply profile activated!", "Đã kích hoạt kịch bản Auto-Reply!"),
                        android.widget.Toast.LENGTH_SHORT).show();
                }
            });
    }

    public static String replyText(Context context) {
        boolean vi = ZaloEnv.isVietnamese(Patch.SMART_AUTO_REPLY, context);
        String fallback = vi ? DEFAULT_MESSAGE_VI : DEFAULT_MESSAGE_EN;
        if (context == null) return fallback;
        String stored = ZaxorPrefs.of(context).getString(ZaxorPrefs.AUTO_REPLY_MESSAGE, null);
        ZaloWorkQuietSchedule.ScheduleConfig qcfg = ZaloWorkQuietSchedule.load(context);
        java.util.Calendar nowCal = java.util.Calendar.getInstance();
        int dow = nowCal.get(java.util.Calendar.DAY_OF_WEEK);
        boolean weekend = dow == java.util.Calendar.SATURDAY || dow == java.util.Calendar.SUNDAY;
        boolean inQuiet = isLinkedToQuietSchedule(context) && qcfg.enabled
            && ZaloWorkQuietSchedule.isWithinQuietWindow(
                nowCal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + nowCal.get(java.util.Calendar.MINUTE),
                dow, qcfg);
        return resolveContextReplyText(stored, activeProfile(context), inQuiet, weekend, vi);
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
        AiChat.reset();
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
            if (context == null) return;

            String convId = extractConvId(myuBuilder);
            String ownAccount = ZaloEnv.currentAccount(Patch.SMART_AUTO_REPLY);
            if (OfficialAccounts.isOfficialAccount(context, convId)) return;
            // Never bypass Biometric Chat Lock, Confirm Send Guard, or Read-Only Chat restrictions.
            boolean protectedChat = BiometricLock.isChatLocked(context, convId)
                || ConfirmSendGuard.isChatGuarded(context, convId)
                || ReadOnlyChats.isChatLocked(context, convId);
            if (protectedChat) return;

            Notification.Action replyAction = findReplyAction(notification);
            if (replyAction == null) return;
            // An AI chat replaces the fixed away reply there, whether or not the away switch is on.
            Bundle extras = notification.extras;
            String extraType = extras != null ? extras.getString("EXTRA_KEY_TYPE") : null;
            if (shouldReply(true, true, convId, ownAccount, notification.category, extraType,
                    notification.flags, -1L, 0L, 1)
                    && AiChat.onNotification(context, convId, notification, replyAction)) return;
            if (!isEnabled(context)) return;

            // Never send robotic auto-replies to VIP family/partner contacts configured in Work Quiet Schedule.
            if (isLinkedToQuietSchedule(context) && extras != null) {
                CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
                String senderTitle = titleCs != null ? titleCs.toString() : "";
                ZaloWorkQuietSchedule.ScheduleConfig qcfg = ZaloWorkQuietSchedule.load(context);
                if (!senderTitle.isEmpty() && ZaloWorkQuietSchedule.isVipSender(senderTitle, qcfg.vipSenders)) {
                    return;
                }
            }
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
            send(context, action, message);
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

    static void send(Context context, Notification.Action action, String message)
            throws android.app.PendingIntent.CanceledException {
        RemoteInput[] inputs = action.getRemoteInputs();
        Intent fillIn = new Intent();
        Bundle results = new Bundle();
        for (RemoteInput input : inputs) {
            if (input != null && input.getResultKey() != null) {
                results.putCharSequence(input.getResultKey(), message);
            }
        }
        RemoteInput.addResultsToIntent(inputs, fillIn, results);
        action.actionIntent.send(context, 0, fillIn);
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
