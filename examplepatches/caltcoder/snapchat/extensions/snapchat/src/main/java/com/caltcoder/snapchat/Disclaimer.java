package com.caltcoder.snapchat;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

public final class Disclaimer implements Application.ActivityLifecycleCallbacks {
    private static final String KEY_ACK = "disclaimer_ack";
    private static final String META_ENABLED = "com.caltcoder.snapchat.disclaimer";
    private static final String TAG = "SnapDisclaimer";

    private AlertDialog dialog;
    private Activity host;
    private boolean done;

    private Disclaimer() {}

    public static void register(Application app) {
        app.registerActivityLifecycleCallbacks(new Disclaimer());
    }

    private static boolean enabled(Activity activity) throws Exception {
        ApplicationInfo info = activity.getPackageManager()
                .getApplicationInfo(activity.getPackageName(), PackageManager.GET_META_DATA);
        return info.metaData != null && info.metaData.getBoolean(META_ENABLED, false);
    }

    @Override
    public void onActivityResumed(final Activity activity) {
        if (done || dialog != null) return;
        try {
            if (!enabled(activity)) {
                done = true;
                return;
            }
            final SharedPreferences prefs = Features.prefs(activity);
            if (prefs.getBoolean(KEY_ACK, false)) {
                done = true;
                return;
            }
            dialog = new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                    .setTitle("Modified app")
                    .setMessage("This is a modified version of Snapchat patched with Morphe.\n\n"
                            + "Snapchat has historically been unfriendly to modified clients. "
                            + "Please only use accounts you do not care about.")
                    .setCancelable(false)
                    .setPositiveButton("I understand", (d, which) -> {
                        prefs.edit().putBoolean(KEY_ACK, true).apply();
                        done = true;
                    })
                    .create();
            dialog.setOnDismissListener(d -> dialog = null);
            host = activity;
            dialog.show();
        } catch (Throwable error) {
            Log.e(TAG, "Disclaimer dialog failed", error);
            done = true;
        }
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (dialog != null && host == activity) {
            dialog.dismiss();
            dialog = null;
        }
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
