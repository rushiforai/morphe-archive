package fr.josselinonduty.snapchat.tools;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONObject;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/** Posts a local notification when a streak is within 24 hours of expiring. */
public final class StreakAlert {
    private static final String CHANNEL_ID = "snaptweaks_streak_alert";
    private static final String TAG = "SnapTweaksStreakAlert";

    private StreakAlert() {}

    public static void onStreakSeen(String conversationId, int count, long expiryMs, boolean frozen, long nowMs) {
        try {
            if (!Prefs.getBool(Prefs.STREAK_ALERT, false)) return;
            if (count <= 0 || frozen || expiryMs <= 0L) return;
            long remaining = expiryMs - nowMs;
            if (remaining <= 0L || remaining > 24L * 3600_000L) return;
            Context app = ModOverlay.getAppContext();
            if (app == null) return;
            String key = (conversationId == null ? "" : conversationId) + ":" + expiryMs + ":" + count;
            String fired = Prefs.getString("streak_alert_fired", "");
            if (fired.contains(key)) return;
            Prefs.setString("streak_alert_fired", key);
            notifyStreak(app, conversationId, count, remaining);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "alert failed: " + t);
        }
    }

    private static void notifyStreak(Context app, String conversationId, int count, long remainingMs) {
        NotificationManager nm = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Snapstreak expiry alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Exact hours left when a Snapstreak expires within 24 hours");
            nm.createNotificationChannel(ch);
        }
        long hours = remainingMs / 3600_000L;
        long mins = (remainingMs % 3600_000L) / 60_000L;
        String left = hours > 0 ? (mins > 0 ? hours + "h " + mins + "m" : hours + "h") : Math.max(1L, mins) + "m";
        String title = count + "-day Snapstreak expires in " + left;
        String body = "Open Snapchat and send a Snap to keep your streak alive.";
        String chat = MessageVault.titleForConversationHex(conversationId);
        if (chat != null && !chat.isEmpty()) body = "With " + chat + " — send a Snap to keep the streak alive.";

        Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
        if (launch == null) launch = new Intent();
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(app, 7711, launch, flags);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(app, CHANNEL_ID)
                : new Notification.Builder(app);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(pi);
        if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_HIGH);
        try {
            int id = 7800 + Math.abs((conversationId == null ? "" : conversationId).hashCode() % 200);
            nm.notify(id, b.build());
        } catch (Throwable t) {
            android.util.Log.w(TAG, "notify failed (notification permission?): " + t);
        }
    }
}
