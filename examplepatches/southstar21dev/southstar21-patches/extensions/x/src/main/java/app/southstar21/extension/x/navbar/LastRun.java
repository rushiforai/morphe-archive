package app.southstar21.extension.x.navbar;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import java.util.List;

import app.southstar21.extension.x.XHooks;

/**
 * Whether the app went down while our bar was in it. A failure in our own code is caught and brings
 * X's bar back; one in X's or Android's code, set off by our view, takes the app with it. So a run with
 * our bar is noted on disk, and the next start looks at how it ended: after a crash that start has X's own
 * bar, and after a second one, with no good while in between, X's stays until the user wants ours again
 * or installs the app anew, which may well be with what broke repaired. Before Android 11 there's no telling a crash
 * from the app being closed, so our bar stays up there.
 */
public final class LastRun {
    private static final String FILE = "southstar21_bar", PROCESS = "process_with_our_bar", CRASHES = "crashes",
            INSTALLED = "installed";
    static final int MOST_CRASHES = 2;
    private static final long GOOD_RUN_MS = 5 * 60_000;
    /** No word from Android on how it ended. */
    static final int UNKNOWN = -1;

    private static volatile String line;

    private LastRun() {
    }

    /**
     * At the start of the app: whether our bar may go up in this one.
     *
     * @param elsewhere a process that ended over something else of ours, which the bar isn't blamed for, or 0
     */
    @SuppressWarnings("ApplySharedPref") // A crash leaves no time for later.
    static boolean allows(Context context, int elsewhere) {
        SharedPreferences file = file(context);
        startOver(context, file);
        int process = file.getInt(PROCESS, 0);
        boolean crashed = process != 0 && process != elsewhere && process != Process.myPid()
                && crashed(context, process, false);
        int crashes = file.getInt(CRASHES, 0) + (crashed ? 1 : 0);
        file.edit().remove(PROCESS).putInt(CRASHES, crashes).commit();
        line = allows(crashes, crashed) ? null : crashes >= MOST_CRASHES
                ? "X closed unexpectedly more than once with it on, so X's own bar shows. Tap to try it again."
                : "X closed unexpectedly with it on, so this start has X's own bar. The next one tries again.";
        if (line != null) Log.w(XHooks.TAG, line);
        return line == null;
    }

    /** Forgets what's in {@code file} if it's from before the app was installed as it is now. */
    @SuppressWarnings("ApplySharedPref")
    public static void startOver(Context context, SharedPreferences file) {
        try {
            long installed = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
            if (file.getLong(INSTALLED, 0) != installed) file.edit().clear().putLong(INSTALLED, installed).commit();
        } catch (Throwable t) {
            Log.e(XHooks.TAG, "When X was installed can't be read", t); // i18n: skip
        }
    }

    /** @param crashes since what's asked about last ran well, the last run's included */
    public static boolean allows(int crashes, boolean lastRunCrashed) {
        return !lastRunCrashed && crashes < MOST_CRASHES;
    }

    /** Our bar goes up. */
    @SuppressWarnings("ApplySharedPref")
    static void up(Context context) {
        SharedPreferences file = file(context);
        file.edit().putInt(PROCESS, Process.myPid()).commit();
        new Handler(Looper.getMainLooper()).postDelayed(() -> file.edit().putInt(CRASHES, 0).apply(), GOOD_RUN_MS);
    }

    /** X's own bar is back: what happens from here isn't ours. */
    static void down(Context context) {
        if (context != null) file(context).edit().remove(PROCESS).apply();
    }

    /** The user wants our bar again. */
    static void forget(Context context) {
        file(context).edit().remove(PROCESS).putInt(CRASHES, 0).apply();
    }

    /**
     * Whether {@code process} ended with something broken.
     *
     * @param untold the answer before Android 11, which doesn't tell how an app ended
     */
    public static boolean crashed(Context context, int process, boolean untold) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return untold;
        List<ApplicationExitInfo> ends = context.getSystemService(ActivityManager.class)
                .getHistoricalProcessExitReasons(null, process, 1);
        if (ends.isEmpty()) return isCrash(UNKNOWN, 0, 0);
        ApplicationExitInfo end = ends.get(0);
        return isCrash(end.getReason(), end.getImportance(), end.getStatus());
    }

    /** Whether an end means something broke. Android or the user closing the app doesn't. */
    static boolean isCrash(int reason, int importance, int status) {
        switch (reason) {
            case ApplicationExitInfo.REASON_EXIT_SELF:
                // The restart from our menu ends with 0; one after an error that was caught doesn't.
                return status != 0;
            case ApplicationExitInfo.REASON_LOW_MEMORY:
            case ApplicationExitInfo.REASON_PERMISSION_CHANGE:
            case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE:
            case ApplicationExitInfo.REASON_USER_REQUESTED:
            case ApplicationExitInfo.REASON_USER_STOPPED:
            case ApplicationExitInfo.REASON_DEPENDENCY_DIED:
            case ApplicationExitInfo.REASON_OTHER:
            case 14: // REASON_FREEZER, from Android 14
            case 15: // REASON_PACKAGE_STATE_CHANGE
            case 16: // REASON_PACKAGE_UPDATED
                return false;
            case ApplicationExitInfo.REASON_SIGNALED:
                // Also how some phones report a kill for memory, which only hits apps nobody looks at.
                return importance <= RunningAppProcessInfo.IMPORTANCE_VISIBLE;
            default:
                return true;
        }
    }

    /** Why this start has X's own bar, for the menu, or null. */
    static String line() {
        return line;
    }

    private static SharedPreferences file(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
