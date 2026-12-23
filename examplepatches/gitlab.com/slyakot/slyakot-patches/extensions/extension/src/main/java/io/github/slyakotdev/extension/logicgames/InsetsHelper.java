package io.github.slyakotdev.extension.logicgames;

import android.app.Activity;
import android.app.Application;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;

/**
 * Runtime helper for the LogicGames "Remove ads" patch.
 *
 * Pages lay their content out against the full display, so on modern Android
 * (enforced edge-to-edge) content runs underneath the display cutout at the
 * top and, on the flowing first-launch page, underneath the gesture bar at
 * the bottom. Padding each activity's content view by the cutout top inset
 * (and, on the first-launch page only, the navigation bar bottom inset)
 * keeps content clear of both.
 * Registered from the patched LogicGamesApplication.onCreate().
 */
@SuppressWarnings("unused")
public final class InsetsHelper {

    private InsetsHelper() {
    }

    public static void register(Application application) {
        if (application == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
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

                @Override
                public void onActivityPostCreated(Activity activity, Bundle savedInstanceState) {
                    applyInsetsPadding(activity);
                }

            });
        } catch (Throwable ignored) {
            // Best effort: inset padding is cosmetic, never fatal.
        }
    }

    private static void applyInsetsPadding(Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) {
                return;
            }
            View content = activity.getWindow().getDecorView().findViewById(android.R.id.content);
            if (content == null) {
                return;
            }
            boolean firstLaunchPage =
                    activity.getClass().getName().endsWith(".FirstTimeInfoPage");
            content.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                try {
                    // Keep content clear of a punch-hole/notch camera at the top.
                    // The app's usable-height calculation leaves headroom for this
                    // shift at the bottom. Bottom padding is only for the flowing
                    // first-launch page, whose button sits at the very bottom.
                    Insets cutout = windowInsets.getInsetsIgnoringVisibility(
                            WindowInsets.Type.displayCutout());
                    int bottom = 0;
                    if (firstLaunchPage) {
                        bottom = windowInsets.getInsetsIgnoringVisibility(
                                WindowInsets.Type.navigationBars()).bottom;
                    }
                    view.setPadding(0, cutout.top, 0, bottom);
                } catch (Throwable ignored) {
                    // Best effort: inset padding is cosmetic, never fatal.
                }
                return windowInsets;
            });
            content.requestApplyInsets();
        } catch (Throwable ignored) {
            // Best effort: inset padding is cosmetic, never fatal.
        }
    }
}
