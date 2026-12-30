package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.annotation.Nullable;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Controls system bar hiding and transient swipe-reveal behavior in NewX's fullscreen video and
 * immersive media chrome layers.
 */
@SuppressWarnings("unused")
public final class FullscreenSystemBarsHelper {
    /**
     * Matches {@code WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE} and
     * {@code WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE}.
     */
    public static final int BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE = 2;

    private FullscreenSystemBarsHelper() {}

    /** Pure logic helper for JVM tests and runtime dispatch. */
    public static boolean shouldHideSystemBars(
            boolean originalHideSystemBars,
            boolean settingEnabled
    ) {
        return settingEnabled || originalHideSystemBars;
    }

    /** Pure logic helper for JVM tests and runtime dispatch. */
    public static int resolveSystemBarsBehavior(int originalBehavior, boolean settingEnabled) {
        return settingEnabled ? BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE : originalBehavior;
    }

    /**
     * Hooked into NewX's {@code ImmersiveChromeLayer} composable to opt fullscreen video and
     * media viewers into hiding status and navigation bars whenever controls hide.
     */
    public static boolean shouldHideSystemBars(boolean originalHideSystemBars) {
        return shouldHideSystemBars(originalHideSystemBars, isEnabled());
    }

    /**
     * Hooked into NewX's {@code HideSystemBars} Compose effect so hidden bars use
     * {@link #BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE} instead of sticky/default behavior.
     */
    public static int resolveSystemBarsBehavior(int originalBehavior) {
        return resolveSystemBarsBehavior(originalBehavior, isEnabled());
    }

    /**
     * Directly hides or restores system bars on an Activity window using the API 30+
     * {@link WindowInsetsController} with an API 29 fallback.
     */
    @SuppressWarnings("deprecation")
    public static void applyToActivity(@Nullable Activity activity, boolean hide) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                if (hide) {
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                    controller.hide(WindowInsets.Type.systemBars());
                } else {
                    controller.show(WindowInsets.Type.systemBars());
                }
            }
            return;
        }
        View decorView = window.getDecorView();
        int current = decorView.getSystemUiVisibility();
        int immersiveFlags =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        if (hide) {
            decorView.setSystemUiVisibility(current | immersiveFlags);
        } else {
            decorView.setSystemUiVisibility(current & ~immersiveFlags);
        }
    }

    private static boolean isEnabled() {
        return SettingsRegistry.getBooleanOrDefault(
                "newx.post_actions_media.hide_fullscreen_system_bars",
                false
        );
    }
}
