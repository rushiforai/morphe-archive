package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.Intent;

/**
 * Restarts the app for a setting that takes effect from the app's start (goal S2: one button, no trip to
 * Android's settings): the launcher's screen opens in a fresh task, and this process ends, so the next one
 * reads every setting again.
 */
public final class Restart {
    private Restart() {
    }

    /** [exit] ends the process; the settings screen passes Runtime's exit. */
    public static void now(Context context, Runnable exit) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) context.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        exit.run();
    }
}
