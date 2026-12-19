package app.pebblepatches.extension.udisc;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Tells the user to install the watchapp when a Pebble is connected but the watchapp never answered.
 * <p>
 * PebbleKit 2 can't list the apps on a watch, so "installed" is inferred: the watchapp counts as
 * installed once it has talked to the phone.
 * <p>
 * A requested prompt stays pending until the user answers it. It is shown once a UDisc screen has
 * stayed in the foreground for a moment, because a round starts with screens closing and opening; a
 * dialog attached to a screen that closes would disappear unanswered.
 */
final class WatchappPrompt {
    private static final String TAG = "PebbleBridge";
    private static final String STORE_APP_ID = "2deda7bc503a4cea914c7092";
    // Opens the listing inside the Core "Pebble" app. Without `source` it looks in the Rebble store.
    private static final String STORE_DEEP_LINK = "pebble://appstore/" + STORE_APP_ID
            + "?source=" + Uri.encode("https://appstore-api.repebble.com/api");
    private static final String STORE_WEB_URL = "https://apps.repebble.com/" + STORE_APP_ID;
    private static final String PREF_WATCHAPP_SEEN = "watchapp_seen";
    private static final String PREF_DONT_SHOW = "watchapp_prompt_dont_show";
    private static final long SETTLE_DELAY_MS = 1000;

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static SharedPreferences preferences;
    // Main thread only.
    private static boolean pending;
    private static boolean answeredThisProcess;
    private static AlertDialog dialog;
    private static Activity dialogActivity;

    private WatchappPrompt() {
    }

    static void init(Application application, SharedPreferences bridgePreferences) {
        preferences = bridgePreferences;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumedActivity = new WeakReference<>(activity);
                scheduleShow();
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumedActivity.get() == activity) resumedActivity = new WeakReference<>(null);
                if (dialogActivity == activity) closeDialogKeepPending();
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    static void markWatchappSeen() {
        if (preferences != null && !preferences.getBoolean(PREF_WATCHAPP_SEEN, false)) {
            preferences.edit().putBoolean(PREF_WATCHAPP_SEEN, true).apply();
        }
    }

    static boolean isWatchappSeen() {
        return preferences != null && preferences.getBoolean(PREF_WATCHAPP_SEEN, false);
    }

    static void show() {
        mainHandler.post(() -> {
            if (!shouldPrompt()) return;
            pending = true;
            scheduleShow();
        });
    }

    private static boolean shouldPrompt() {
        return preferences != null && !isWatchappSeen() && !preferences.getBoolean(PREF_DONT_SHOW, false)
                && !answeredThisProcess;
    }

    private static void scheduleShow() {
        if (!pending) return;
        mainHandler.removeCallbacks(WatchappPrompt::showIfSettled);
        mainHandler.postDelayed(WatchappPrompt::showIfSettled, SETTLE_DELAY_MS);
    }

    private static void showIfSettled() {
        if (!pending || dialog != null) return;
        if (!shouldPrompt()) {
            pending = false;
            return;
        }
        Activity activity = resumedActivity.get();
        if (activity == null || activity.isFinishing()) return;

        Context context = activity;
        dialogActivity = activity;
        dialog = new AlertDialog.Builder(context)
                .setTitle("Install the Pebble watchapp")
                .setMessage("A Pebble is connected, but the Scorecard for UDisc watchapp didn't respond. "
                        + "Install it from the Pebble app store to score this round on your watch.")
                .setPositiveButton("Open app store", (d, which) -> {
                    answered("open store");
                    openStore(context);
                })
                .setNegativeButton("Not now", (d, which) -> answered("not now"))
                .setNeutralButton("Don't show again", (d, which) -> {
                    answered("don't show again");
                    preferences.edit().putBoolean(PREF_DONT_SHOW, true).apply();
                })
                .setOnCancelListener(d -> answered("cancelled"))
                .setOnDismissListener(WatchappPrompt::onDismissed)
                .create();
        dialog.show();
        Log.i(TAG, "Watchapp prompt shown");
    }

    // Recorded at the tap: opening the store pauses the screen before the dialog finishes closing,
    // which would otherwise count as closing unanswered and show the prompt again.
    private static void answered(String how) {
        Log.i(TAG, "Watchapp prompt answered: " + how);
        pending = false;
        answeredThisProcess = true;
    }

    private static void onDismissed(DialogInterface dismissed) {
        if (dismissed != dialog) return;
        dialog = null;
        dialogActivity = null;
    }

    private static void closeDialogKeepPending() {
        if (!pending) return;
        Log.i(TAG, "Watchapp prompt closed with its screen; showing it again on the next screen");
        AlertDialog closing = dialog;
        dialog = null;
        dialogActivity = null;
        if (closing != null) closing.dismiss();
        scheduleShow();
    }

    private static void openStore(Context context) {
        if (open(context, STORE_DEEP_LINK)) return;
        open(context, STORE_WEB_URL);
    }

    private static boolean open(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            return true;
        } catch (RuntimeException e) {
            Log.w(TAG, "No app can open " + url, e);
            return false;
        }
    }
}
