package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Forces left-to-right (LTR) layout direction on activities when {@code newx.appearance.disable_rtl}
 * is enabled, allowing users on RTL system locales (Arabic, Hebrew, Farsi, Urdu) to keep their
 * system language while rendering the app layout in LTR.
 */
public final class RtlOverrideHelper {
    public static final String SETTING_ID = "newx.appearance.disable_rtl";

    private RtlOverrideHelper() {
    }

    public static boolean isEnabled() {
        try {
            return SettingsRegistry.getBooleanOrDefault(SETTING_ID, false);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /**
     * Injection point: runs at the start of {@code MainActivity.onCreate} before
     * {@code super.onCreate} so Jetpack Compose initializes {@code LocalLayoutDirection} as LTR
     * without touching {@code Window.getDecorView()} before window feature setup.
     */
    public static void applyConfigurationLtr(@Nullable Activity activity) {
        if (activity == null || !isEnabled()) return;
        try {
            applyConfigurationLtrToResources(activity.getResources());
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to apply LTR configuration override",
                    exception
            );
        }
    }

    /**
     * Injection point: enforces LTR layout direction on both the activity's {@link Configuration}
     * and window decor/content view tree once the window is active (e.g. {@code onResume}).
     */
    public static void applyToActivity(@Nullable Activity activity) {
        if (activity == null || !isEnabled()) return;
        try {
            applyConfigurationLtrToResources(activity.getResources());
            Window window = activity.getWindow();
            if (window == null) return;
            applyLtrToViewTree(window.getDecorView());
        } catch (Exception exception) {
            NewXLogger.printException(
                    () -> "Failed to apply LTR layout direction to activity",
                    exception
            );
        }
    }

    static void applyConfigurationLtrToResources(@Nullable Resources resources) {
        if (resources == null) return;
        Configuration configuration = resources.getConfiguration();
        if (configuration == null) return;
        if (configuration.getLayoutDirection() != View.LAYOUT_DIRECTION_LTR) {
            configuration.setLayoutDirection(Locale.ENGLISH);
        }
    }

    static void applyLtrToViewTree(@Nullable View decorView) {
        if (decorView == null) return;
        decorView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        View contentView = decorView.findViewById(android.R.id.content);
        if (contentView != null) {
            contentView.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            if (contentView instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) contentView;
                int childCount = group.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    View child = group.getChildAt(i);
                    if (child != null) {
                        child.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                    }
                }
            }
        }
    }
}
