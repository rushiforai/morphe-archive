package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;

/** BC05 local reminder notification receiver. Opens the app; never sends a message. */
public final class MessageReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "chapchap_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        try {
            if (intent.getBooleanExtra("cancel", false)) return;
            if (fr.josselinonduty.snapchat.Prefs.getBool(fr.josselinonduty.snapchat.Prefs.BC_QUIET_ENABLED, false)
                    && QuietHours.shouldSuppress(false, true,
                    QuietHours.parseMinutes(fr.josselinonduty.snapchat.Prefs.getString(fr.josselinonduty.snapchat.Prefs.BC_QUIET_START, "22:00"), QuietHours.DEFAULT_START),
                    QuietHours.parseMinutes(fr.josselinonduty.snapchat.Prefs.getString(fr.josselinonduty.snapchat.Prefs.BC_QUIET_END, "07:00"), QuietHours.DEFAULT_END),
                    System.currentTimeMillis())) {
                return; // local quiet-hours window suppresses non-important ChapChap reminders
            }
            String text = intent.getStringExtra("text");
            String conv = intent.getStringExtra("conv");
            String snippet = text == null ? "Saved message reminder" : text.replace('\n', ' ');
            if (snippet.length() > 120) snippet = snippet.substring(0, 120) + "\u2026";
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                Toast.makeText(context, Loc.t("ChapChap reminder: ") + snippet, Toast.LENGTH_LONG).show();
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CHANNEL, "ChapChap reminders", NotificationManager.IMPORTANCE_DEFAULT);
                nm.createNotificationChannel(ch);
            }
            Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (open == null) open = new Intent();
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(context, 0, open, flags);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(context, CHANNEL)
                    : new Notification.Builder(context);
            b.setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("ChapChap reminder")
                    .setContentText(snippet)
                    .setContentIntent(pi)
                    .setAutoCancel(true);
            if (conv != null && !conv.isEmpty()) {
                b.setSubText("Conversation " + (conv.length() > 8 ? conv.substring(0, 8) : conv));
            }
            nm.notify((int) (System.currentTimeMillis() & 0x7fffffff), b.build());
        } catch (Throwable t) {
            try {
                Toast.makeText(context, Loc.t("ChapChap reminder"), Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }
}
