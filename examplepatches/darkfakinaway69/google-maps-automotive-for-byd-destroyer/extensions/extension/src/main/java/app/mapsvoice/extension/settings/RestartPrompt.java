package app.mapsvoice.extension.settings;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Process;
import android.util.Log;

/**
 * For a setting Maps reads only when it starts (owner, 2026-12-20: "it should ask the user to restart"): saved at once,
 * then a question whether to restart Maps now. Restart now: Maps closes and opens again by itself; Later: it waits for
 * the next start.
 */
public final class RestartPrompt {
    private static final String TAG = "MapsSettings";

    private RestartPrompt() {
    }

    /** Asks after [what] changed (e.g. "EV/Hybrid"), saying [why] it needs a restart. */
    public static void ask(Activity host, String what, String why) {
        if (host == null || host.isFinishing()) return;
        new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle(t("Restart Maps?"))
                .setMessage(t("{0}: {1} A route you are driving ends.", t(what), t(why)))
                .setPositiveButton(t("Restart now"), (dialog, which) -> restart(host))
                .setNegativeButton(t("Later"), null)
                .show();
    }

    /** The same, but asked before: [choice] is kept by [save] only with a yes. */
    public static void before(Activity host, String title, String choice, Runnable save) {
        new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle(t(title))
                .setMessage(t("{0}\n\nMaps has to restart for this. A route you are driving ends.", choice))
                .setPositiveButton(t("Restart now"), (dialog, which) -> {
                    save.run();
                    restart(host);
                })
                .setNegativeButton(android.R.string.cancel, null)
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
