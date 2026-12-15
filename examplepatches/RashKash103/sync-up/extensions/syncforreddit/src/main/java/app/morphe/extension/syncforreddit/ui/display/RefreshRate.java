package app.morphe.extension.syncforreddit.ui.display;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Asks for the screen's highest refresh rate in every window of the app.
 *
 * <p>A screen that runs at 90 or 120 Hz drops to 60 for any app that does not say otherwise,
 * and Sync does not, so scrolling a feed is visibly less smooth than in the rest of the phone.
 * Each window is asked for the display mode with the screen's current resolution and the
 * highest refresh rate it offers. The system still decides, and lowers it for battery saver or
 * heat as it would for any app.
 *
 * @noinspection unused
 */
public final class RefreshRate {
    private RefreshRate() {}

    private static boolean watching;

    /** Called as the app starts, before any of its windows exist. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching) {
            return;
        }
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                prefer(activity);
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                // Again on coming back: a fold, a rotation, or another display can change which
                // modes there are.
                prefer(activity);
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity,
                                                    @NonNull Bundle state) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }

    @SuppressWarnings("deprecation")
    private static void prefer(Activity activity) {
        try {
            Window window = activity.getWindow();
            Display display = activity.getWindowManager().getDefaultDisplay();
            if (window == null || display == null) {
                return;
            }
            Display.Mode current = display.getMode();
            Display.Mode best = fastest(display.getSupportedModes(), current);
            if (best == null) {
                return;
            }
            WindowManager.LayoutParams attributes = window.getAttributes();
            if (attributes.preferredDisplayModeId == best.getModeId()) {
                return;
            }
            attributes.preferredDisplayModeId = best.getModeId();
            window.setAttributes(attributes);
            Logger.printDebug(() -> "refresh: asked " + activity.getClass().getSimpleName()
                    + " for " + best.getRefreshRate() + " Hz");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "refresh: could not ask for a refresh rate: " + ex);
        }
    }

    /**
     * @return The mode with the current resolution and the highest refresh rate, or null where
     *         there is no choice to make.
     */
    @Nullable
    static Display.Mode fastest(@Nullable Display.Mode[] modes, @Nullable Display.Mode current) {
        if (modes == null || current == null) {
            return null;
        }
        Display.Mode best = null;
        for (Display.Mode mode : modes) {
            if (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight()) {
                continue;
            }
            if (best == null || mode.getRefreshRate() > best.getRefreshRate()) {
                best = mode;
            }
        }
        return best;
    }
}
