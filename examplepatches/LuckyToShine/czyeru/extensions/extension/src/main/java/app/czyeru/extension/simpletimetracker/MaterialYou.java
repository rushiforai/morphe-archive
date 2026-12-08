package app.czyeru.extension.simpletimetracker;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;

import java.lang.ref.WeakReference;

/**
 * Applies the Material You, Material 3 and expressive shape overlays that the patch adds to the app resources.
 * Every switch is read from {@link #PREFS}, so changes take effect the next time a theme is built.
 */
@SuppressWarnings("unused")
public final class MaterialYou {
    static final String PREFS = "morphe_settings";
    static final String ACCENTS = "material_you_accents";
    static final String SURFACES = "material_you_surfaces";
    static final String MATERIAL3 = "material3_components";
    static final String SHAPES = "expressive_shapes";

    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean tracking;

    private MaterialYou() {
    }

    static boolean dynamicColorAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean enabled(Context context, String key) {
        return prefs(context).getBoolean(key, true);
    }

    static Activity resumedActivity() {
        return resumed.get();
    }

    private static int id(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /** Replaces ThemeManager's activity.setTheme(AppTheme or AppThemeDark). */
    public static void setTheme(Activity activity, int themeId) {
        track(activity);
        boolean dark = themeId == id(activity, "AppThemeDark", "style");
        boolean material3 = enabled(activity, MATERIAL3);
        if (material3) {
            int clone = id(activity, dark ? "AppThemeDarkMorpheM3" : "AppThemeMorpheM3", "style");
            if (clone != 0) themeId = clone;
        }
        activity.setTheme(themeId);
        applyOverlays(activity, activity.getTheme(), dark, material3);
    }

    /**
     * Called by ResourceRepo.getThemedAttr before it reads the theme of its ContextThemeWrapper,
     * so colors that view models resolve in code follow the same overlays as the views.
     */
    public static void prepareThemedContext(Context wrapper) {
        Resources.Theme theme = wrapper.getTheme();
        TypedValue value = new TypedValue();
        int attr = id(wrapper, "appCurrentTheme", "attr");
        if (attr == 0 || !theme.resolveAttribute(attr, value, false)) return;
        boolean dark = value.data == id(wrapper, "AppThemeDark", "style")
                || value.data == id(wrapper, "AppThemeDarkMorpheM3", "style");
        applyOverlays(wrapper, theme, dark, false);
    }

    private static void applyOverlays(Context context, Resources.Theme theme, boolean dark, boolean material3) {
        if (dynamicColorAvailable()) {
            boolean accents = enabled(context, ACCENTS);
            // Material 3 widgets read the M3 color roles, which only the platform overlay fills from the wallpaper.
            if (material3 && accents) {
                apply(context, theme, dark ? "ThemeOverlay.Material3.DynamicColors.Dark"
                        : "ThemeOverlay.Material3.DynamicColors.Light");
            }
            if (accents) apply(context, theme, dark ? "MorpheYouAccentDark" : "MorpheYouAccentLight");
            if (enabled(context, SURFACES)) apply(context, theme, dark ? "MorpheYouSurfaceDark" : "MorpheYouSurfaceLight");
        }
        if (enabled(context, SHAPES)) apply(context, theme, "MorpheExpressiveShapes");
    }

    private static void apply(Context context, Resources.Theme theme, String style) {
        int overlay = id(context, style, "style");
        if (overlay != 0) theme.applyStyle(overlay, true);
    }

    private static void track(Activity activity) {
        resumed = new WeakReference<>(activity);
        if (tracking) return;
        tracking = true;
        activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity a) {
                resumed = new WeakReference<>(a);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }

            @Override
            public void onActivityDestroyed(Activity a) {
            }
        });
    }
}
