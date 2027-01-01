package io.github.slyakotdev.extension.tunein;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Backs the "Patch settings" section that the patches add to TuneIn's Settings screen.
 *
 * The switches are ordinary preferences in res/xml/preferences.xml, so TuneIn's own
 * preference screen draws and saves them. This class only reacts to the saved values.
 */
@SuppressWarnings("unused")
public final class TuneInSettings {
    private static final String KEY_TRUE_BLACK = "slyakot_true_black_oled";
    private static final String KEY_DEVELOPER = "slyakot_developer_settings";
    private static final String KEY_KEEP_SCREEN_ON = "slyakot_keep_screen_on";
    private static final String KEY_START_TAB = "slyakot_start_tab";

    // TuneIn's own developer flag, which the hidden gesture on its About screen also flips.
    private static final String APP_PREFS = "prefs_keep_after_logout";
    private static final String APP_KEY_DEVELOPER = "enableDevPrefs";

    // Lets the switch finish its animation before the screen is redrawn.
    private static final long REDRAW_DELAY_MS = 250;

    // How long to wait for TuneIn to put Home on screen before giving up on the start tab.
    private static final long START_TAB_POLL_MS = 100;
    private static final int START_TAB_POLLS = 200;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final Set<Activity> ACTIVITIES =
            Collections.newSetFromMap(new WeakHashMap<>());

    // SharedPreferences keeps listeners weakly, so this field keeps it alive.
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;
    private static SharedPreferences patchPrefs;

    private TuneInSettings() {
    }

    public static void install(Application app) {
        if (listener != null) {
            return;
        }
        SharedPreferences prefs = patchPrefs = patchPrefs(app);
        syncDeveloperSwitch(app);

        listener = (changed, key) -> {
            if (KEY_TRUE_BLACK.equals(key) || HomeRows.KEY_HIDDEN.equals(key)) {
                HANDLER.postDelayed(TuneInSettings::redraw, REDRAW_DELAY_MS);
            } else if (KEY_DEVELOPER.equals(key)) {
                boolean enabled = changed.getBoolean(KEY_DEVELOPER, false);
                SharedPreferences appPrefs = appPrefs(app);
                if (appPrefs.getBoolean(APP_KEY_DEVELOPER, false) != enabled) {
                    appPrefs.edit().putBoolean(APP_KEY_DEVELOPER, enabled).apply();
                    HANDLER.postDelayed(TuneInSettings::redraw, REDRAW_DELAY_MS);
                }
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(listener);

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                ACTIVITIES.add(activity);
                syncDeveloperSwitch(app);
                if (state == null) {
                    openStartTab(activity);
                }
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                ACTIVITIES.remove(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                keepScreenOn(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }
        });
    }

    /** The saved patch settings. Only valid once the app has started. */
    static SharedPreferences prefs() {
        return patchPrefs;
    }

    private static SharedPreferences patchPrefs(Context context) {
        return context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private static SharedPreferences appPrefs(Context context) {
        return context.getSharedPreferences(APP_PREFS, Context.MODE_PRIVATE);
    }

    private static void syncDeveloperSwitch(Context context) {
        boolean enabled = appPrefs(context).getBoolean(APP_KEY_DEVELOPER, false);
        SharedPreferences prefs = patchPrefs(context);
        if (prefs.getBoolean(KEY_DEVELOPER, false) != enabled) {
            prefs.edit().putBoolean(KEY_DEVELOPER, enabled).apply();
        }
    }

    private static void keepScreenOn(Activity activity) {
        // NowPlayingActivity and ScrollableNowPlayingActivity.
        if (activity.getClass().getName().endsWith("NowPlayingActivity")
                && patchPrefs.getBoolean(KEY_KEEP_SCREEN_ON, false)) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    /** Taps the chosen bottom tab once TuneIn has opened Home, so Back still leads to Home. */
    private static void openStartTab(Activity activity) {
        String tab = patchPrefs.getString(KEY_START_TAB, "home");
        Intent intent = activity.getIntent();
        String action = intent == null ? null : intent.getAction();
        boolean normalStart = intent != null && intent.getData() == null
                && (action == null || Intent.ACTION_MAIN.equals(action));
        if ("home".equals(tab) || !normalStart
                || !activity.getClass().getName().equals("tunein.ui.activities.HomeActivity")) {
            return;
        }
        HANDLER.postDelayed(new Runnable() {
            private int polls;
            private boolean ready;

            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed() || polls++ > START_TAB_POLLS) {
                    return;
                }
                View button = findView(activity, "menu_navigation_" + tab);
                View content = findView(activity, "content_frame");
                if (ready && button != null) {
                    button.performClick();
                    return;
                }
                // TuneIn selects its own first tab in the same pass that adds the page, so
                // the tap waits for one more round.
                ready = content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0
                        && activity.hasWindowFocus();
                HANDLER.postDelayed(this, START_TAB_POLL_MS);
            }
        }, START_TAB_POLL_MS);
    }

    private static View findView(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    /**
     * Called at the end of AppCompatActivity.attachBaseContext(). The night colors are pure
     * black, and TuneIn's original navy ones are kept in res/values-night-wheel. "wheel" is a
     * navigation type that no phone reports, so overriding it here selects the original colors
     * without affecting anything else. It has to be a real override: changes made to the live
     * Resources are lost whenever Android rebuilds them, for example when WebView loads.
     */
    public static void applyPalette(Activity activity) {
        if (patchPrefs(activity).getBoolean(KEY_TRUE_BLACK, true)) {
            return;
        }
        Configuration override = new Configuration();
        override.fontScale = 0; // Undefined, so the system's font size still applies.
        override.navigation = Configuration.NAVIGATION_WHEEL;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            // AppCompat's own override holds the Light/Dark choice here, and this replaces it.
            override.uiMode =
                    activity.getBaseContext().getResources().getConfiguration().uiMode;
        }
        activity.applyOverrideConfiguration(override);
    }

    private static void redraw() {
        for (Activity activity : new ArrayList<>(ACTIVITIES)) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.recreate();
            }
        }
    }
}
