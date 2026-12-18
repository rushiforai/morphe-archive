package app.template.extension.otp;

import android.app.Notification;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Registered in Gboard's manifest by the "OTP auto copy" patch. Android starts it once Gboard has
 * notification access; it only looks at notifications of the apps chosen in the settings screen.
 */
public class OtpNotificationListener extends NotificationListenerService {
    /** Notifications older than this are re-deliveries, not a code that just arrived. */
    private static final long MAX_AGE_MS = 30_000L;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            handle(sbn);
        } catch (Throwable ignored) {
            // Never let a notification crash the keyboard process.
        }
    }

    private void handle(StatusBarNotification sbn) {
        if (sbn == null) {
            return;
        }
        String pkg = sbn.getPackageName();
        if (pkg == null || pkg.equals(getPackageName()) || !OtpStore.isAllowed(this, pkg)) {
            return;
        }
        Notification notification = sbn.getNotification();
        if (notification == null || notification.extras == null) {
            return;
        }
        if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) {
            return;
        }
        if (System.currentTimeMillis() - sbn.getPostTime() > MAX_AGE_MS) {
            return;
        }
        OtpEngine.copyFrom(this, pkg, collectText(notification.extras));
    }

    private static String collectText(Bundle extras) {
        StringBuilder out = new StringBuilder();
        append(out, extras.getCharSequence(Notification.EXTRA_TITLE));
        append(out, extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        append(out, extras.getCharSequence(Notification.EXTRA_TEXT));
        append(out, extras.getCharSequence(Notification.EXTRA_SUB_TEXT));
        append(out, lastMessage(extras));
        return out.toString();
    }

    /** Messaging apps put the newest message in the "messages" list. */
    @SuppressWarnings("deprecation")
    private static CharSequence lastMessage(Bundle extras) {
        try {
            Parcelable[] messages = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            if (messages != null && messages.length > 0) {
                Parcelable last = messages[messages.length - 1];
                if (last instanceof Bundle) {
                    return ((Bundle) last).getCharSequence("text");
                }
            }
        } catch (Throwable ignored) {
            // Fall back to the plain texts.
        }
        return null;
    }

    private static void append(StringBuilder out, CharSequence part) {
        if (part == null || part.length() == 0) {
            return;
        }
        String value = part.toString();
        if (out.indexOf(value) >= 0) {
            return; // Same text again (text and big text are often identical).
        }
        if (out.length() > 0) {
            out.append(' ');
        }
        out.append(value);
    }
}
