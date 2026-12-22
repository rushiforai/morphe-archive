package app.mapsvoice.extension.settings;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

/**
 * For a setting Maps reads only when it starts (owner, 2026-12-20: "it should ask the user to restart"): saved at once,
 * then a question whether to restart Maps now. Restart now: Maps closes and opens again by itself; Later: it applies the
 * next time Maps starts.
 */
public final class RestartPrompt {
    private static final String TAG = "MapsSettings";

    private RestartPrompt() {
    }

    /** Asks after [what] changed (e.g. "EV/Hybrid"), saying [why] it needs a restart. */
    public static void ask(Activity host, String what, String why) {
        if (host == null || host.isFinishing()) return;
        new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle("Restart Maps?")
                .setMessage(what + ": " + why + " Active navigation stops.")
                .setPositiveButton("Restart now", (dialog, which) -> restart(host))
                .setNegativeButton("Later", null)
                .show();
    }

    /** Closes Maps and opens it again half a second later. Settings must be saved with commit() before. */
    public static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pending = PendingIntent.getActivity(host, 0, launch,
                        PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                AlarmManager alarms = (AlarmManager) host.getSystemService(Context.ALARM_SERVICE);
                if (alarms != null) alarms.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 500, pending);
            }
        } catch (Throwable t) {
            Log.w(TAG, "restart scheduling failed", t);
        }
        host.finishAffinity();
        Process.killProcess(Process.myPid());
    }
}
