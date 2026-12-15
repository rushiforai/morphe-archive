package app.template.extension.alza;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Fixes links that open the previous screen instead of the linked product.
 *
 * After Android kills the backgrounded app process, a link restores MainActivity from its
 * saved state. onCreate then hands Alza's router the task's original intent again, and the
 * link itself comes through onNewIntent before Alza registers its new-intent listener (only
 * after the splash), so the link is dropped and the old screen stays. A link that arrives in
 * that window is started again in a fresh task, the same as a cold start from a link.
 */
public class AlzaDeepLinkFix {
    private static final String TAG = "MorpheAlza";
    private static final String MAIN_ACTIVITY = "cz.alza.base.android.setup.ui.activity.MainActivity";
    private static final String EXTRA_RESTARTED = "morphe_link_restarted";

    private static WeakReference<Activity> sListenerActivity = new WeakReference<Activity>(null);

    /** Hooked at the start of ComponentActivity.onNewIntent. */
    public static void onNewIntent(Activity activity, Intent intent) {
        try {
            if (activity == null || intent == null) return;
            if (!MAIN_ACTIVITY.equals(activity.getClass().getName())) return;
            // Alza's listener is in place and handles the intent itself.
            if (sListenerActivity.get() == activity) return;
            if (!Intent.ACTION_VIEW.equals(intent.getAction()) || intent.getData() == null) return;
            if (intent.getBooleanExtra(EXTRA_RESTARTED, false)) return;

            Log.i(TAG, "AlzaDeepLinkFix: link arrived before Alza was ready, restarting with it: " + intent.getData());
            Intent restart = new Intent(intent);
            restart.putExtra(EXTRA_RESTARTED, true);
            restart.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(restart);
        } catch (Throwable t) {
            Log.e(TAG, "AlzaDeepLinkFix: onNewIntent failed", t);
        }
    }

    /** Hooked right after MainActivity registers its new-intent listener: from now on Alza handles links. */
    public static void onListenerRegistered(Activity activity, Object consumer) {
        if (activity != null) {
            sListenerActivity = new WeakReference<Activity>(activity);
        }
    }
}
