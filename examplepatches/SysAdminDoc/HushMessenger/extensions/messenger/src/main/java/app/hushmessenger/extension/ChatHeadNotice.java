package app.hushmessenger.extension;

import android.app.Notification;

/**
 * The Chat heads active notice (#410). Chat heads run in a foreground service, and Android shows that service's notice
 * for as long as they're up. Messenger builds it again each time a chat head opens and hands it to startForeground, so
 * a paired watch got the notice with every new message, next to the message's own notification. Android won't let an
 * app hide a foreground service's notice, and turning its channel off took the chat heads with it, so with the switch
 * on the notice stays on the phone (local only, which keeps watches from bridging it), alerts once at most, makes no
 * sound or vibration, sits at the bottom of the shade and stays off the lock screen. Public, since the call comes from
 * Messenger's own package.
 */
public final class ChatHeadNotice {
    static final String KEY = "quiet_chat_head_notice";

    /** NotificationCompat's copy of the local-only flag, which its own readers check on older Android versions. */
    static final String COMPAT_LOCAL_ONLY = "android.support.localOnly";

    private ChatHeadNotice() {}

    /** The notice Messenger just built, quieted in place while the switch is on. Always returns the same object. */
    @SuppressWarnings("deprecation")
    public static Notification quiet(Notification notice) {
        if (notice == null) return null;
        try {
            if (!Settings.quietChatHeadNotice()) return notice;
            notice.flags |= Notification.FLAG_LOCAL_ONLY | Notification.FLAG_ONLY_ALERT_ONCE;
            notice.priority = Notification.PRIORITY_MIN;
            notice.visibility = Notification.VISIBILITY_SECRET;
            notice.sound = null;
            notice.vibrate = null;
            notice.defaults &= ~(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE);
            if (notice.extras != null) notice.extras.putBoolean(COMPAT_LOCAL_ONLY, true);
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't quiet the chat heads notice", error);
        }
        return notice;
    }
}
