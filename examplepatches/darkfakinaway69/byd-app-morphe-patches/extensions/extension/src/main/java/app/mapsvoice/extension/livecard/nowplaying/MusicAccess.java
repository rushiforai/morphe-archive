package app.mapsvoice.extension.livecard.nowplaying;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.util.Log;

/**
 * Lets Maps see the music players of other apps (owner, 2026-12-30: any player, without patching it). Android shows them
 * only to an app with "notification access", which it gives to a service like this one.
 * <p>
 * It reads no notification: Android starts it once the access is given, and at each start of the car, and it lets go
 * right away. The access stays ({@link android.media.session.MediaSessionManager#getActiveSessions} asks whether it was
 * given, not whether the service runs), so Maps isn't kept in memory for it either.
 */
public final class MusicAccess extends NotificationListenerService {
    @Override
    public void onListenerConnected() {
        try {
            requestUnbind();
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "notification access: could not let go", t);
        }
    }

    static ComponentName component(Context context) {
        return new ComponentName(context.getPackageName(), MusicAccess.class.getName());
    }

    /** Whether the access was given to this Maps. */
    static boolean given(Context context) {
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            return manager != null && manager.isNotificationListenerAccessGranted(component(context));
        } catch (Throwable t) {
            return false;
        }
    }

    /** What gives it, run as the shell user. */
    static String command(Context context) {
        return "cmd notification allow_listener " + component(context).flattenToString();
    }
}
