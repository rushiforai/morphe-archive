package app.mapsvoice.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Process;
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

    /**
     * Opens Maps again and closes this one. Android is asked to open it first, while Maps is still on screen: Android 10
     * blocks a closed app from opening itself (an alarm did that before, and Maps stayed closed). Settings must be saved
     * with commit() before.
     */
    public static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null) host.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        } catch (Throwable t) {
            Log.w(TAG, "Maps could not be opened again", t);
        }
        Process.killProcess(Process.myPid());
    }
}
