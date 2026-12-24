package fr.josselinonduty.snapchat.tools;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import fr.josselinonduty.snapchat.Prefs;

/** Alarm receiver for the background Auto Spotlight loop (every 2-3 minutes). */
public final class AutoSpotlightReceiver extends BroadcastReceiver {
    private static final String TAG = "SnapTweaksAutoSpotlight";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (!AutoSpotlightScheduler.ACTION_RUN.equals(action) || context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if (!AutoSpotlightScheduler.isEnabled()) return;
        // Prefer the foreground service: it keeps the process alive for the whole ~60s upload
        // instead of racing the BroadcastReceiver ANR window.
        try {
            AutoSpotlightService.start(app);
            Log.i(TAG, "alarm handed to AutoSpotlightService");
            return;
        } catch (Throwable t) {
            Log.w(TAG, "foreground service start failed, using receiver fallback: " + t);
        }
        final PendingResult pending = goAsync();
        final PowerManager.WakeLock[] lock = new PowerManager.WakeLock[1];
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                lock[0] = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:AutoSpotlightAlarm");
                lock[0].setReferenceCounted(false);
                lock[0].acquire(8L * 60L * 1000L);
            }
        } catch (Throwable ignored) {
        }
        try {
            AutoSpotlightRunner.run(app, (success, status) -> {
                try {
                    AutoSpotlightScheduler.scheduleAfterRun(app);
                } catch (Throwable ignored) {
                }
                try {
                    if (lock[0] != null && lock[0].isHeld()) lock[0].release();
                } catch (Throwable ignored) {
                }
                try {
                    pending.finish();
                } catch (Throwable ignored) {
                }
            }, true);
        } catch (Throwable t) {
            try {
                AutoSpotlightScheduler.scheduleAfterRun(app);
            } catch (Throwable ignored) {
            }
            try {
                if (lock[0] != null && lock[0].isHeld()) lock[0].release();
            } catch (Throwable ignored) {
            }
            try {
                pending.finish();
            } catch (Throwable ignored) {
            }
        }
    }
}
