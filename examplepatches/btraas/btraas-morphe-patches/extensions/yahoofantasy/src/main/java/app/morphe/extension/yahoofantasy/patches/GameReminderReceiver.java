package app.morphe.extension.yahoofantasy.patches;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Runs the daily check and shows the reminder of {@link GameReminderPatch}. Added to the app's
 * manifest during patching.
 */
public final class GameReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (GameReminderPatch.ACTION_REMIND.equals(action)) {
            GameReminderPatch.remind(context, intent.getStringExtra(GameReminderPatch.EXTRA_TITLE),
                    intent.getStringExtra(GameReminderPatch.EXTRA_TEXT));
        } else if (GameReminderPatch.ACTION_CHECK.equals(action)) {
            PendingResult result = goAsync();
            new Thread(() -> {
                try {
                    GameReminderPatch.check(context);
                } finally {
                    result.finish();
                }
            }).start();
        } else if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            // Alarms do not survive a restart of the phone or an update of the app.
            GameReminderPatch.schedule(context, GameReminderPatch.ACTION_CHECK,
                    System.currentTimeMillis() + 60_000, null, null);
        }
    }
}
