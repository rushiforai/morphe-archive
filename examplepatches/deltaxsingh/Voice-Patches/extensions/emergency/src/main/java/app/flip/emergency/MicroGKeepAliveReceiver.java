package app.flip.emergency;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Receives periodic AlarmManager ticks and boot/update broadcasts to keep MicroG RE Cloud Messaging alive.
 */
public class MicroGKeepAliveReceiver extends BroadcastReceiver {
    private static final String TAG = "MorpheMicroGKeepAlive";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String action = intent == null ? null : intent.getAction();
        final boolean forceExemptions = Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);

        MicroGKeepAlive.init(app);
        if (!PatchSettings.isKeepAliveEnabled(app)) {
            MicroGKeepAlive.cancelScheduledTick(app);
            return;
        }
        MicroGKeepAlive.scheduleNextTick(app);

        final PendingResult pendingResult = goAsync();
        Thread worker = new Thread(() -> {
            try {
                MicroGKeepAlive.runTick(app, forceExemptions);
            } catch (Throwable t) {
                Log.e(TAG, "Keep-alive broadcast worker failed", t);
            } finally {
                if (pendingResult != null) {
                    try {
                        pendingResult.finish();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }, "MorpheKeepAliveTick");
        worker.setDaemon(true);
        worker.start();
    }
}
