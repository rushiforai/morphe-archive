/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Notification;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import java.lang.reflect.Field;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Splits Zalo's single bundled message notification group into per-conversation
 * Android notification groups so each chat/group appears cleanly on its own.
 */
public final class ConversationNotifGrouping {
    private static final String TAG = "ConversationNotifGrouping";
    private static final String GROUP_PREFIX = "kzx_conv_";

    private static volatile Field groupKeyField;
    private static volatile boolean groupKeyFieldResolved;

    private ConversationNotifGrouping() {}

    /**
     * Rewrites {@code notification}'s group key to a per-conversation key when enabled.
     *
     * @return {@code true} if this notification is a global message-group summary that
     *         should be skipped so Android keeps conversations separated.
     */
    public static boolean shouldSkipAndRewrite(int notifId, Notification notification) {
        if (notification == null) return false;
        try {
            Context ctx = ZaxorPrefs.appContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.GROUP_NOTIFS_BY_CONVERSATION, true)) {
                return false;
            }
            if ((notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) {
                return false;
            }
            if (Notification.CATEGORY_CALL.equals(notification.category)
                    || Notification.CATEGORY_SERVICE.equals(notification.category)
                    || Notification.CATEGORY_PROGRESS.equals(notification.category)) {
                return false;
            }

            boolean isSummary = (notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0;
            String existingGroup = notification.getGroup();

            // Skip Zalo's global chat summary notification when splitting conversations.
            if (isSummary && isChatGroupCandidate(existingGroup, notification)) {
                Hits.groupNotificationsByConversation();
                return true;
            }

            String convKey = resolveConversationKey(notifId, notification);
            if (convKey == null || convKey.isEmpty()) {
                return false;
            }

            if (setNotificationGroup(notification, GROUP_PREFIX + convKey)) {
                Hits.groupNotificationsByConversation();
            }
            return false;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.GROUP_NOTIFICATIONS_BY_CONVERSATION, TAG,
                "shouldSkipAndRewrite failed", failure);
            return false;
        }
    }

    static boolean isChatGroupCandidate(String group, Notification notification) {
        if (Notification.CATEGORY_MESSAGE.equals(notification.category)) return true;
        if (group == null) return false;
        String lower = group.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("msg") || lower.contains("message") || lower.contains("chat")
            || lower.contains("zalo");
    }

    static String resolveConversationKey(int notifId, Notification notification) {
        if (Build.VERSION.SDK_INT >= 30) {
            String shortcutId = notification.getShortcutId();
            if (shortcutId != null && !shortcutId.trim().isEmpty()) {
                return shortcutId.trim();
            }
        }
        Bundle extras = notification.extras;
        if (extras != null) {
            for (String key : new String[] {
                "EXTRA_UID", "extra_uid", "uid", "sender_id", "thread_id", "conv_id", "conversation_id"
            }) {
                Object val = extras.get(key);
                if (val != null) {
                    String s = String.valueOf(val).trim();
                    if (!s.isEmpty() && !"0".equals(s)) {
                        return s;
                    }
                }
            }
            CharSequence title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
            if (title == null) {
                title = extras.getCharSequence(Notification.EXTRA_TITLE);
            }
            if (title != null) {
                String t = title.toString().trim();
                if (!t.isEmpty()) {
                    return "t_" + Integer.toHexString(t.hashCode());
                }
            }
        }
        return notifId != 0 ? ("id_" + notifId) : null;
    }

    private static boolean setNotificationGroup(Notification notification, String newGroup) {
        try {
            if (!groupKeyFieldResolved) {
                Field f = Notification.class.getDeclaredField("mGroupKey");
                f.setAccessible(true);
                groupKeyField = f;
                groupKeyFieldResolved = true;
            }
            if (groupKeyField != null) {
                groupKeyField.set(notification, newGroup);
                return true;
            }
        } catch (Throwable ignored) {
            // Reflection blocked or field renamed.
        }
        return false;
    }
}
