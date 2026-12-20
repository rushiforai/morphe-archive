package app.template.extension.zalo.chat;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import java.util.HashSet;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Group notifications by conversation": gives every chat notification its own group key so Android shows
 * each conversation as a separate top-level notification instead of one shared "Zalo" bundle.
 *
 * <p>The patch calls {@link #groupKey} in Zalo's notification builder right after it has set the group key
 * (the notification channel id, shared by every chat), and stores a non-null result back as the group key. Only
 * 1-1 and group chat notifications are regrouped; every other type, and any failure keep the
 * key Zalo chose.
 */
public final class GroupNotifications {
    private GroupNotifications() { }

    private static final Patch PATCH = Patch.GROUP_NOTIFICATIONS_BY_CONVERSATION;
    private static final String PREFIX = "zalo_chat_";
    /** Hidden-content chats share one key so neither the uid nor the count leaks into the group. */
    static final String HIDDEN_KEY = PREFIX + "hidden";

    /** Tag, marker extra and delay for the per-conversation summaries (the tag keeps their ids apart from Zalo's). */
    private static final String SUMMARY_TAG = "nezumi_group_summary";
    private static final String SUMMARY_MARKER = "nezumi_group_summary";
    private static final long SWEEP_DELAY_MS = 1500;
    private static volatile boolean sweepScheduled;

    /**
     * Called right after Zalo posted [child]. Android 16+ force-groups notifications without a summary of
     * their own, so a conversation notification gets a silent per-conversation summary (same group key) that
     * keeps each chat a separate top-level notification. No-op when the toggle is off or the child is not a
     * per-conversation chat notification. Never throws.
     */
    public static void postSummary(Notification child) {
        try {
            if (child == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
            String group = child.getGroup();
            if (!isConversationGroup(group) || (child.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
            Context context = ZaloEnv.appContext(PATCH);
            if (!NezumiPrefs.bool(context, NezumiPrefs.GROUP_NOTIFICATIONS_BY_CONVERSATION, true)) return;
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            sweepNow(manager);
            Notification.Builder builder = new Notification.Builder(context, child.getChannelId());
            Icon icon = child.getSmallIcon();
            if (icon == null) return;
            builder.setSmallIcon(icon)
                .setGroup(group)
                .setGroupSummary(true)
                .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setWhen(child.when)
                .setContentIntent(child.contentIntent);
            Bundle childExtras = child.extras;
            if (childExtras != null) {
                builder.setContentTitle(childExtras.getCharSequence(Notification.EXTRA_TITLE))
                    .setContentText(childExtras.getCharSequence(Notification.EXTRA_TEXT));
            }
            Bundle marker = new Bundle();
            marker.putBoolean(SUMMARY_MARKER, true);
            builder.addExtras(marker);
            manager.notify(SUMMARY_TAG, summaryId(group), builder.build());
            scheduleSweep();
        } catch (Throwable failure) {
            try {
                NezumiLog.e(PATCH, "GroupNotifications", "post summary failed", failure);
            } catch (Throwable ignored) {
                // never let logging break a notification
            }
        }
    }

    /**
     * Cancels every summary of ours whose group has no conversation notification left. Runs whatever the
     * toggle says, so turning the feature off still cleans leftovers. Re-checks once shortly after, because
     * a cancel just issued may not be reflected in the active list yet. Never throws.
     */
    public static void sweep() {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            NotificationManager manager = context == null ? null : context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            sweepNow(manager);
            scheduleSweep();
        } catch (Throwable failure) {
            try {
                NezumiLog.e(PATCH, "GroupNotifications", "sweep failed", failure);
            } catch (Throwable ignored) {
                // never let logging break a cancel
            }
        }
    }

    private static void scheduleSweep() {
        if (sweepScheduled) return;
        sweepScheduled = true;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            sweepScheduled = false;
            try {
                Context context = ZaloEnv.appContext(PATCH);
                NotificationManager manager = context == null ? null : context.getSystemService(NotificationManager.class);
                if (manager != null) sweepNow(manager);
            } catch (Throwable ignored) {
                // best effort
            }
        }, SWEEP_DELAY_MS);
    }

    private static void sweepNow(NotificationManager manager) {
        StatusBarNotification[] active = manager.getActiveNotifications();
        if (active == null) return;
        Set<String> liveGroups = new HashSet<>();
        for (StatusBarNotification sbn : active) {
            if (isSummary(sbn)) continue;
            Notification notification = sbn.getNotification();
            String group = notification == null ? null : notification.getGroup();
            if (isConversationGroup(group)) liveGroups.add(group);
        }
        for (StatusBarNotification sbn : active) {
            if (!isSummary(sbn)) continue;
            if (!liveGroups.contains(sbn.getNotification().getGroup())) manager.cancel(sbn.getTag(), sbn.getId());
        }
    }

    private static boolean isSummary(StatusBarNotification sbn) {
        Notification notification = sbn == null ? null : sbn.getNotification();
        return notification != null && SUMMARY_TAG.equals(sbn.getTag())
            && notification.extras != null && notification.extras.getBoolean(SUMMARY_MARKER, false);
    }

    static boolean isConversationGroup(String group) {
        return group != null && group.startsWith(PREFIX);
    }

    static int summaryId(String group) {
        return (SUMMARY_TAG + ":" + group).hashCode();
    }

    /**
     * @return the per-conversation group key, or null to keep the key Zalo set (toggle off, a type that is not
     *     regrouped, or any failure). The patch only calls this when a group key is already set.
     */
    public static String groupKey(String type, String subType) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (!NezumiPrefs.bool(context, NezumiPrefs.GROUP_NOTIFICATIONS_BY_CONVERSATION, true)) return null;
            return keyFor(type, subType);
        } catch (Throwable failure) {
            try {
                NezumiLog.e(PATCH, "GroupNotifications", "group key failed", failure);
            } catch (Throwable ignored) {
                // never let logging break a notification
            }
            return null;
        }
    }

    /** Pure mapping, without the toggle; null keeps Zalo's key. */
    static String keyFor(String type, String subType) {
        if ("hidden".equals(type)) return HIDDEN_KEY;
        if (("chat_1_1".equals(type) || "chat_group".equals(type)) && subType != null && !subType.isEmpty()) {
            return PREFIX + subType;
        }
        return null;
    }
}
