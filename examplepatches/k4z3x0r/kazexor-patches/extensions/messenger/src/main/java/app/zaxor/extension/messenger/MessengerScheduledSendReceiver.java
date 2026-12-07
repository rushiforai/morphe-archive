package app.zaxor.extension.messenger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Non-exported BroadcastReceiver dispatching scheduled messages & re-arming alarms after boot/update.
 */
public final class MessengerScheduledSendReceiver extends BroadcastReceiver {
    public static final String ACTION_SEND_SCHEDULED = "app.zaxor.messenger.ACTION_SEND_SCHEDULED";
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-ScheduledRx");
        t.setDaemon(true);
        return t;
    });

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (context == null || intent == null) return;
        final String action = intent.getAction();
        final boolean isBoot = Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        final boolean isDue = ACTION_SEND_SCHEDULED.equals(action);
        if (!isBoot && !isDue) return;

        final Context appCtx = context.getApplicationContext();
        final PendingResult pr = goAsync();
        EXEC.execute(() -> {
            try {
                MessengerSettings.init(appCtx);
                if (isBoot) {
                    MessengerInboxAndChatHelpers.armNextAlarm(appCtx);
                } else {
                    MessengerInboxAndChatHelpers.processDueScheduledMessages(appCtx);
                }
            } catch (Throwable ignored) {
            } finally {
                if (pr != null) {
                    try { pr.finish(); } catch (Throwable ignored) {}
                }
            }
        });
    }
}
