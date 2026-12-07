package app.template.extension.sofascore;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Receives the alarms set by {@link DelayedNotifications} and shows the notification
 * or starts the text-to-speech service. Declared in the manifest by the patch.
 */
public final class DelayedNotificationReceiver extends BroadcastReceiver {
    private static final String TAG = "SofaDelay";

    @Override
    @SuppressWarnings("deprecation")
    public void onReceive(Context context, Intent intent) {
        try {
            Notification notification = intent.getParcelableExtra(DelayedNotifications.EXTRA_NOTIFICATION);
            if (notification != null) {
                int id = intent.getIntExtra(DelayedNotifications.EXTRA_ID, 0);
                context.getSystemService(NotificationManager.class).notify(id, notification);
            }

            Intent service = intent.getParcelableExtra(DelayedNotifications.EXTRA_SERVICE);
            if (service != null) {
                // An exact alarm allows starting a foreground service from the background.
                context.startForegroundService(service);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not show delayed notification", t);
        }
    }
}
