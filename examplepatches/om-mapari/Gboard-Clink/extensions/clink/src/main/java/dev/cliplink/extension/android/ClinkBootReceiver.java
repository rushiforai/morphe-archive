package dev.cliplink.extension.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Restarts the service after a device boot or an app update, when the user turned Clipboard
 * Link on. The receiver is not exported. Only the system can send these broadcasts to it.
 */
public final class ClinkBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String action = intent.getAction();
        boolean wanted = Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        if (wanted && ClinkPrefs.isEnabled(context)) {
            ClinkService.start(context);
        }
    }
}
