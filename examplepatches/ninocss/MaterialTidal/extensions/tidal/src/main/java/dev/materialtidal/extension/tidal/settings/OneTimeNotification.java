package dev.materialtidal.extension.tidal.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

public final class OneTimeNotification {
    private static final String MAIN_ACTIVITY_CLASS = "com.aspiro.wamp.MainActivity";
    private static final String PREFS_NAME = "materialtidal_notifications";
    private static final String KEY_SHOWN = "happy_new_year_2027_shown";

    private OneTimeNotification() {
    }

    public static void maybeShow(Activity activity) {
        if (activity == null || !MAIN_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
            return;
        }
        if (Store.wasShown(activity)) {
            return;
        }

        Store.setShown(activity);
        Toast.makeText(activity, "Happy new year!", Toast.LENGTH_LONG).show();
    }

    private static final class Store {
        static boolean wasShown(Context context) {
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                SharedPreferences prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                return prefs.getBoolean(KEY_SHOWN, false);
            } catch (Throwable ignored) {
                return false;
            }
        }

        static void setShown(Context context) {
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                SharedPreferences prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putBoolean(KEY_SHOWN, true).apply();
            } catch (Throwable ignored) {
            }
        }
    }
}
