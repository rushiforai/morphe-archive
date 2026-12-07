package app.template.extension.sofascore;

import android.app.AlarmManager;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

/**
 * Shows Sofascore's push notifications (and the text-to-speech announcement) after a delay,
 * so a live score never arrives before the TV picture.
 *
 * The patch replaces the calls in FCMListenerService.onMessageReceived with the static methods
 * below. The finished notification is handed to an AlarmManager alarm, which delivers it to
 * {@link DelayedNotificationReceiver}. This works even if Android stops the app in between.
 * If anything goes wrong, the notification is shown immediately as before.
 */
@SuppressWarnings("unused")
public final class DelayedNotifications {
    private static final String TAG = "SofaDelay";

    static final String EXTRA_ID = "sofadelay_id";
    static final String EXTRA_NOTIFICATION = "sofadelay_notification";
    static final String EXTRA_SERVICE = "sofadelay_service";

    private static long sequence;

    private DelayedNotifications() {
    }

    /**
     * Delay in milliseconds. The patch replaces the body with the configured value.
     */
    public static long delayMillis() {
        return 60_000L;
    }

    /**
     * Replaces {@code NotificationManager.notify(int, Notification)}.
     */
    public static void notify(NotificationManager manager, int id, Notification notification) {
        Intent payload = new Intent();
        payload.putExtra(EXTRA_ID, id);
        payload.putExtra(EXTRA_NOTIFICATION, notification);
        if (!schedule(payload)) {
            manager.notify(id, notification);
        }
    }

    /**
     * Replaces {@code Context.startForegroundService(Intent)} for the text-to-speech service,
     * which would otherwise read the score out loud right away.
     */
    public static ComponentName startForegroundService(Context context, Intent service) {
        Intent payload = new Intent();
        payload.putExtra(EXTRA_SERVICE, service);
        if (!schedule(payload)) {
            return context.startForegroundService(service);
        }
        return service.getComponent();
    }

    private static boolean schedule(Intent payload) {
        long delay = delayMillis();
        if (delay <= 0) {
            return false;
        }
        try {
            Context context = application();
            if (context == null) {
                return false;
            }

            long number;
            synchronized (DelayedNotifications.class) {
                number = ++sequence;
            }
            payload.setClass(context, DelayedNotificationReceiver.class);
            // PendingIntents are told apart by their data, not their extras: make each one unique,
            // so two goals within the delay do not overwrite each other.
            payload.setData(Uri.parse("sofadelay://" + System.currentTimeMillis() + "/" + number));

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context, 0, payload, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT);

            AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
            long triggerAt = System.currentTimeMillis() + delay;
            if (Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                // Without the "Alarms & reminders" permission Android may deliver it a bit later.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not delay, showing now", t);
            return false;
        }
    }

    private static Context application() {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            return app;
        } catch (Throwable t) {
            Log.w(TAG, "No application context", t);
            return null;
        }
    }
}
