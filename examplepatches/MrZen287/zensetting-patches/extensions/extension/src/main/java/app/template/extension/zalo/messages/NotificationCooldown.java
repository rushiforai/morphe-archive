package app.template.extension.zalo.messages;

import android.app.Notification;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

// [Antigravity 2026-12-06] Ported from kazexor-patches NotificationCooldown + group-spam aggregation & Zen Settings options
public final class NotificationCooldown {
    private NotificationCooldown() { }

    private static final String TAG = "NotificationCooldown";
    private static final int MAX_TRACKED_CONVERSATIONS = 128;
    private static final int DEFAULT_COOLDOWN_SEC = 15;
    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Long> LAST_ALERT_MS = new LinkedHashMap<>(32, 0.75f, true);

    /** Allowed cooldown values in seconds; 0 disables burst silencing. */
    public static int clampSeconds(int seconds) {
        if (seconds == 0 || seconds == 5 || seconds == 15 || seconds == 30 || seconds == 60 || seconds == 120) {
            return seconds;
        }
        return DEFAULT_COOLDOWN_SEC;
    }

    public static int cooldownSeconds(Context context) {
        if (context == null) return DEFAULT_COOLDOWN_SEC;
        return clampSeconds(ZenPrefs.integer(context, ZenPrefs.NOTIFICATION_COOLDOWN_SEC, DEFAULT_COOLDOWN_SEC));
    }

    public static boolean isGroupOnly(Context context) {
        return context != null && ZenPrefs.bool(context, ZenPrefs.NOTIFICATION_COOLDOWN_GROUP_ONLY, false);
    }

    public static boolean isGroupAggregationEnabled(Context context) {
        return context == null || ZenPrefs.bool(context, ZenPrefs.NOTIFICATION_COOLDOWN_FORCE_GROUPS, true);
    }

    /** Hooked at entry of Zalo's central notification poster before {@code NotificationManager.notify}. */
    public static void apply(int notificationId, Notification notification) {
        try {
            if (notification == null) return;
            sanitizeOutgoingCallNotification(notification);
            if ((notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) return;
            Context context = ZaloEnv.appContext(Patch.NOTIFICATION_COOLDOWN);
            int sec = cooldownSeconds(context);
            if (sec <= 0) return;

            Bundle extras = notification.extras;
            String type = extras == null ? "" : safe(extras.getString("EXTRA_KEY_TYPE"));
            String channelId = Build.VERSION.SDK_INT >= 26 ? safe(notification.getChannelId()) : "";
            if (isCallNotification(notification, type, channelId)) {
                return;
            }

            boolean isGroup = isGroupNotification(notification, extras, type, channelId);
            if (isGroupOnly(context) && !isGroup) {
                return;
            }

            String title = extractCharSeq(extras, Notification.EXTRA_TITLE);
            String conversationTitle = extractCharSeq(extras, Notification.EXTRA_CONVERSATION_TITLE);
            String groupKey = safe(notification.getGroup());

            String key = (isGroup && isGroupAggregationEnabled(context))
                ? buildGroupKey(notificationId, channelId, conversationTitle, groupKey, title)
                : buildKey(notificationId, channelId, title);

            long nowMs = SystemClock.elapsedRealtime();
            if (shouldSuppressAlert(key, nowMs, sec * 1000L)) {
                notification.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                notification.defaults = 0;
                notification.sound = null;
                notification.vibrate = null;
                ZenLog.i(Patch.NOTIFICATION_COOLDOWN, TAG,
                    "burst muted key=" + key + " group=" + isGroup + " cooldownSec=" + sec);
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.NOTIFICATION_COOLDOWN, TAG, "cooldown apply failed", failure);
        }
    }

    static boolean isCallNotification(Notification notification, String type, String channelId) {
        if (Notification.CATEGORY_CALL.equals(notification.category) || notification.fullScreenIntent != null) {
            return true;
        }
        String lowerType = type.toLowerCase(Locale.ROOT);
        String lowerCh = channelId.toLowerCase(Locale.ROOT);
        return lowerType.contains("call") || lowerType.contains("voip")
            || lowerCh.contains("call") || lowerCh.contains("voip") || lowerCh.contains("ring");
    }

    /**
     * Prevents Zalo's outgoing-call ("Đang gọi / Đang đổ chuông") foreground notification from
     * vibrating the phone or triggering a phantom "Incoming Call" alert on connected smartwatches.
     * Real incoming calls (with fullScreenIntent or Answer/Decline actions) are never modified.
     */
    static void sanitizeOutgoingCallNotification(Notification notification) {
        Bundle extras = notification.extras;
        String type = extras == null ? "" : safe(extras.getString("EXTRA_KEY_TYPE"));
        String channelId = Build.VERSION.SDK_INT >= 26 ? safe(notification.getChannelId()) : "";
        if (!isCallNotification(notification, type, channelId)) return;
        if (notification.fullScreenIntent != null) return;
        if (notification.actions != null) {
            for (Notification.Action act : notification.actions) {
                if (act == null || act.title == null) continue;
                String label = act.title.toString().toLowerCase(Locale.ROOT);
                if (label.contains("trả lời") || label.contains("nghe") || label.contains("chấp nhận")
                        || label.contains("từ chối") || label.contains("answer")
                        || label.contains("accept") || label.contains("decline")) {
                    return;
                }
            }
        }
        String combined = (extractCharSeq(extras, Notification.EXTRA_TITLE) + " "
            + extractCharSeq(extras, Notification.EXTRA_TEXT) + " "
            + extractCharSeq(extras, Notification.EXTRA_SUB_TEXT)).toLowerCase(Locale.ROOT);
        boolean outgoing = combined.contains("đang gọi") || combined.contains("đang đổ chuông")
            || combined.contains("đang kết nối") || combined.contains("cuộc gọi đi")
            || combined.contains("calling") || combined.contains("ringing")
            || combined.contains("connecting") || combined.contains("dialing")
            || combined.contains("outgoing");
        if (!outgoing) return;

        notification.flags &= ~Notification.FLAG_INSISTENT;
        notification.flags |= Notification.FLAG_ONLY_ALERT_ONCE | Notification.FLAG_LOCAL_ONLY;
        notification.defaults = 0;
        notification.sound = null;
        notification.vibrate = null;
        if (Notification.CATEGORY_CALL.equals(notification.category)) {
            notification.category = Notification.CATEGORY_SERVICE;
        }
    }

    static boolean isGroupNotification(Notification notification, Bundle extras, String type, String channelId) {
        if (extras != null) {
            if (extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false)) return true;
            CharSequence convTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
            if (convTitle != null && convTitle.toString().trim().length() > 0) return true;
        }
        String group = safe(notification.getGroup());
        if (!group.isEmpty()) return true;
        String lowerCh = channelId.toLowerCase(Locale.ROOT);
        String lowerType = type.toLowerCase(Locale.ROOT);
        return lowerCh.contains("group") || lowerType.contains("group");
    }

    public static String buildGroupKey(int notificationId, String channelId, String conversationTitle,
                                       String groupKey, String title) {
        String conv = safe(conversationTitle);
        if (!conv.isEmpty()) return "grp:" + conv.toLowerCase(Locale.ROOT);
        String gk = safe(groupKey);
        if (!gk.isEmpty()) return "grpkey:" + gk;
        String t = safe(title);
        if (!t.isEmpty()) {
            // Strip sender suffix like "Group Name: Sender" or "(3 messages)" if present
            int colon = t.indexOf(':');
            if (colon > 0) t = t.substring(0, colon).trim();
            return "grp:" + t.toLowerCase(Locale.ROOT);
        }
        return buildKey(notificationId, channelId, title);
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

    public static void reset() {
        synchronized (LOCK) {
            LAST_ALERT_MS.clear();
        }
    }

    private static String extractCharSeq(Bundle extras, String key) {
        if (extras == null) return "";
        CharSequence cs = extras.getCharSequence(key);
        return cs == null ? "" : cs.toString().trim();
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
