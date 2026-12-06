package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;

/**
 * Light or dark Material theme for the addon screens, chosen before the window is created.
 *
 * The manifest gives these activities Theme.Material.Light, and Android's force-dark renderer that
 * darkens the original screens (Display module, AppTheme) does not reach them. The choice follows
 * Plus settings → Display → Dark theme (prefs "cb-plus-ui", key "dark"): "on" = always dark,
 * "off" = always light, anything else = the current night mode of the app (system setting, or the
 * per-app night mode Display sets on Android 12+).
 */
final class AddonTheme {
    private AddonTheme() { }

    /** Call before super.onCreate(). */
    static void apply(Activity activity) {
        int theme = dark(activity) ? android.R.style.Theme_Material : android.R.style.Theme_Material_Light;
        activity.setTheme(theme);
    }

    static boolean dark(Context context) {
        String choice = context.getSharedPreferences("cb-plus-ui", Context.MODE_PRIVATE).getString("dark", "system");
        if ("on".equals(choice)) return true;
        if ("off".equals(choice)) return false;
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }
}
