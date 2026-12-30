/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.jigar.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;

/**
 * Light or dark as the app itself is showing it. Many apps (Cricbuzz, MX Player) pick their own theme instead of
 * following the phone, so the phone's setting is the wrong answer for the Jigar menu. Each time one of the app's own
 * screens comes to the front, its configuration — which already carries the app's choice — is noted here.
 */
public final class HostTheme {
    /** Null until an app screen has been seen; then whether that screen was dark. */
    public static volatile Boolean night;

    private HostTheme() {
    }

    static void install(Context context) {
        try {
            Application app = (Application) context.getApplicationContext();
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    String name = activity.getClass().getName();
                    if (name.startsWith("app.jigar.") || name.startsWith("app.linkedin.extension.")) return;
                    try {
                        night = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                                == Configuration.UI_MODE_NIGHT_YES;
                    } catch (Throwable ignored) {
                        // Keep the last answer.
                    }
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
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

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            });
        } catch (Throwable error) {
            JigarLog.debug("host theme: " + error);
        }
    }
}
