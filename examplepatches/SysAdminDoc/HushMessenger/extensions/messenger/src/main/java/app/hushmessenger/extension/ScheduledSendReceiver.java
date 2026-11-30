package app.hushmessenger.extension;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Scheduled messages' alarm (#275), and a reboot or an update of Messenger, which take every alarm away, arming it
 * again. The patch declares it in the manifest, not exported.
 */
public final class ScheduledSendReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        try {
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            if (Settings.preferences == null) Settings.initialize(app);
            // Null when called directly rather than delivered, as a test does.
            PendingResult pending = goAsync();
            ScheduledMessages.received(app, intent.getAction(), pending == null ? null : pending::finish);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(ScheduledMessages.KEY, "Can't handle the scheduled message alarm", error);
        }
    }
}
