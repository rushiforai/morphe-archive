package app.laftel.extension.shared;

import android.app.Activity;
import android.content.Intent;

/**
 * Cold restart of the app process.
 *
 * Same steps as the app's own CodePush restart (CodePushModule.restartApp in 3.124.0):
 * relaunch the launcher intent with NEW_TASK | CLEAR_TASK | CLEAR_TOP, finish the task and exit.
 * A full process restart is needed because the JS bundle choice is made once per React host.
 */
public final class AppRestart {

    private static final int RELAUNCH_FLAGS = Intent.FLAG_ACTIVITY_NEW_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TOP;

    private AppRestart() {
    }

    /** @return false if the restart could not be started; the process keeps running then. */
    public static boolean restart(Activity activity) {
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) {
                Utils.logException("restart: no launch intent", new IllegalStateException());
                return false;
            }
            launch.addFlags(RELAUNCH_FLAGS);
            Utils.logInfo("Restarting the app to apply patch settings");
            activity.finishAffinity();
            activity.startActivity(launch);
            Runtime.getRuntime().exit(0);
            return true;
        } catch (Throwable ex) {
            Utils.logException("restart failure", ex);
            return false;
        }
    }
}
