/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

/** Tells the app, and the user, whether MicroG-RE 8 is there. */
public final class MicroG {
    private static final String PACKAGE = "app.morphe.android.gms";
    /** MicroG-RE 7 and older: another app, which apps patched since v3.12.0 cannot use. */
    private static final String OLD_PACKAGE = "app.revanced.android.gms";
    private static final String DOWNLOAD = "https://github.com/MorpheApp/MicroG-RE/releases/latest";
    /** The Play services version Google's Maps library asks for. */
    private static final int MAPS = 13400000;
    private static final String QUIET = "microg_reminder_off";

    private static volatile boolean seen;
    private static boolean asked;

    private MicroG() {
    }

    /**
     * The answer to the app's own "are Play services available" check: 0 (SUCCESS), except for the map when MicroG-RE is
     * missing. The map then gets 1 (SERVICE_MISSING), which it handles; told 0, it loads its code from a package that is
     * not there and crashes the app (issue #51). Other callers keep 0: they would tell the user to install Google Play
     * services, which does not help.
     */
    @SuppressWarnings("unused")
    public static int status(Context context, int minimum) {
        return minimum != MAPS || present(context) ? 0 : 1;
    }

    private static boolean present(Context context) {
        if (!seen) seen = context == null || enabled(context, PACKAGE);
        return seen;
    }

    private static boolean enabled(Context context, String name) {
        try {
            return context.getPackageManager().getApplicationInfo(name, 0).enabled;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    /** Asks for MicroG-RE 8 once per start, on the first screen that stays open. */
    static void install(Context context) {
        if (context == null || !(context.getApplicationContext() instanceof Application)
                || !MenuInfo.on(context, "app.loki.menu.gmscore")) return;
        Application app = (Application) context.getApplicationContext();
        Handler handler = new Handler(Looper.getMainLooper());
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private Activity front;

            @Override
            public void onActivityResumed(Activity activity) {
                front = activity;
                if (!asked) handler.postDelayed(() -> {
                    if (front == activity && !activity.isFinishing() && !activity.isDestroyed()) ask(activity);
                }, 1500);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (front == activity) front = null;
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    private static void ask(Activity activity) {
        if (asked) return;
        asked = true;
        try {
            if (present(activity) || LokiPrefs.store(activity).getBoolean(QUIET, false)) return;
            LokiLog.note("microg: MicroG-RE 8 is not installed");
            boolean night = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            String app = String.valueOf(activity.getApplicationInfo().loadLabel(activity.getPackageManager()));
            String message = (enabled(activity, OLD_PACKAGE)
                    ? "You have MicroG-RE 7. " + app + " now needs MicroG-RE 8, which is a separate app.\n\n"
                    : app + " needs MicroG-RE 8 for Google sign-in, and it is not installed.\n\n")
                    + "1. Install MicroG-RE 8\n2. Add your Google account in it\n3. Close " + app + " and open it again";
            AlertDialog dialog = new AlertDialog.Builder(activity, night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                    .setTitle("Install MicroG-RE 8")
                    .setMessage(message)
                    .setPositiveButton("Download", (d, w) -> {
                        try {
                            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        } catch (Throwable error) {
                            LokiLog.note("microg: could not open the download page: " + error);
                        }
                    })
                    .setNegativeButton("Not now", null)
                    .setNeutralButton("Don't remind me",
                            (d, w) -> LokiPrefs.store(activity).edit().putBoolean(QUIET, true).apply())
                    .show();
            // The app's own theme can leave the button text white on white.
            for (int button : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
                dialog.getButton(button).setTextColor(night ? 0xFFA8C7FA : 0xFF0B57D0);
            }
        } catch (Throwable error) {
            LokiLog.note("microg: could not ask: " + error);
        }
    }
}
