package app.morphe.extension.ghome.events;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import app.morphe.extension.shared.Logger;

/**
 * In a cloned app, camera notifications go to the original Google Home app, not this one. With
 * notification access, a camera notification of the original app saves events here as a push
 * would (BackgroundSaver.onPush).
 */
@SuppressWarnings("unused")
public final class HomeNotificationListener extends NotificationListenerService {
    public static final String ORIGINAL = "com.google.android.apps.chromecast.app";

    /** Whether this app is a clone, next to the original app. */
    public static boolean cloned(Context context) {
        return !ORIGINAL.equals(context.getPackageName());
    }

    /** The listener is off in the manifest: on in a clone only. */
    static void enableIfCloned(Context context) {
        if (!cloned(context)) return;
        ComponentName listener = new ComponentName(context, HomeNotificationListener.class);
        PackageManager manager = context.getPackageManager();
        if (manager.getComponentEnabledSetting(listener) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return;
        manager.setComponentEnabledSetting(listener, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
    }

    /** Whether the user gave this app notification access. */
    public static boolean allowed(Context context) {
        return context.getSystemService(android.app.NotificationManager.class)
                .isNotificationListenerAccessGranted(new ComponentName(context, HomeNotificationListener.class));
    }

    @Override
    public void onListenerConnected() {
        app.morphe.extension.shared.Utils.setContext(getApplicationContext());
    }

    @Override
    public void onNotificationPosted(StatusBarNotification notification) {
        try {
            if (!ORIGINAL.equals(notification.getPackageName())) return;
            // The original app's camera and doorbell channels ("CameraChannel-<account>").
            String channel = notification.getNotification().getChannelId();
            if (channel == null || !(channel.startsWith("Camera") || channel.startsWith("Doorbell"))) return;
            Logger.printDebug(() -> "HomeNotificationListener camera notification");
            BackgroundSaver.onPush(null);
        } catch (Exception ex) {
            Logger.printException(() -> "HomeNotificationListener failure", ex);
        }
    }
}
