package app.southstar21.extension.reddit.bar;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import app.southstar21.extension.reddit.RedditHooks;

/** Remembers which run had our bar, asks Android how it ended, and lets {@link StartRule} decide. */
@TargetApi(32) // The oldest Android this Reddit runs on.
final class CrashGuard {
    private static final String RUN = "bar_run_pid", CRASHES = "bar_crashes";
    private static final long GOOD_RUN_MS = 5 * 60_000;

    private static StartRule rule;
    private static boolean standing;

    private CrashGuard() {
    }

    private static SharedPreferences state(Context context) {
        return RedditApp.INSTANCE.state(context.getApplicationContext());
    }

    static boolean allows(Context context) {
        try {
            SharedPreferences state = state(context);
            int run = state.getInt(RUN, 0);
            rule = StartRule.after(state.getInt(CRASHES, 0), run != 0 && crashed(context, run));
            state.edit().remove(RUN).putInt(CRASHES, rule.crashes).commit();
            if (!rule.allowed) Log.w(RedditHooks.TAG, "Navigation bar: Reddit closed with ours on, so this start has Reddit's own");
            return rule.allowed;
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "How the last run ended is unknown", t);
            return true;
        }
    }

    private static boolean crashed(Context context, int pid) {
        ActivityManager manager = context.getSystemService(ActivityManager.class);
        for (ApplicationExitInfo end : manager.getHistoricalProcessExitReasons(null, pid, 1)) {
            int why = end.getReason();
            return why == ApplicationExitInfo.REASON_CRASH || why == ApplicationExitInfo.REASON_CRASH_NATIVE
                    || why == ApplicationExitInfo.REASON_ANR;
        }
        return false;
    }

    /** Ours is about to be put up. On disk before that: what goes wrong may do so at once. */
    static void standing(Context context) {
        if (standing) return;
        standing = true;
        SharedPreferences state = state(context);
        state.edit().putInt(RUN, Process.myPid()).commit();
        new Handler(Looper.getMainLooper()).postDelayed(() -> state.edit().putInt(CRASHES, 0).apply(), GOOD_RUN_MS);
    }

    /** What the menu says about it, or null when this start wasn't kept from having our bar. */
    static String line() {
        if (rule == null || rule.allowed) return null;
        return rule.staysOff()
                ? "Reddit closed unexpectedly more than once with it on, so Reddit's own bar shows. Tap to restart Reddit and try it again."
                : "Reddit closed unexpectedly with it on, so this start has Reddit's own bar. The next one tries again: tap to restart now.";
    }

    static void forget(Context context) {
        state(context).edit().remove(RUN).putInt(CRASHES, 0).commit();
    }
}
