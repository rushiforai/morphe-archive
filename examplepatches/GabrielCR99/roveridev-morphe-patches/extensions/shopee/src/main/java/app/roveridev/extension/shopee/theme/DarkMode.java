/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.theme;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * The Dark mode switch. The patch lets Android darken every screen through the app's themes, which
 * cannot change at runtime, so turning the switch off opts each screen out of that darkening.
 */
@SuppressWarnings("unused")
public final class DarkMode {

    private DarkMode() {
    }

    /** Called by the patch at the start of Application.attachBaseContext. */
    public static void register(Application application, Context context) {
        if (PatchSettings.register(context, PatchSettings.DARK_MODE)) {
            return;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                activity.getWindow().getDecorView().setForceDarkAllowed(false);
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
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
}
