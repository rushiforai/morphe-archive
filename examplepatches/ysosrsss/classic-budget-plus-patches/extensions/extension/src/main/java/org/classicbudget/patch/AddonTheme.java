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
        int theme = dark(activity) ? android.R.style.Theme_Material : android.R.style.Theme_Material_Light_DarkActionBar;
        activity.setTheme(theme);
    }

    static boolean dark(Context context) {
        String choice = context.getSharedPreferences("cb-plus-ui", Context.MODE_PRIVATE).getString("dark", "system");
        if ("on".equals(choice)) return true;
        if ("off".equals(choice)) return false;
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * The card of "To review", shared with the Enable Banking review so both inboxes look the same: rounded
     * surface with a thin outline, black on the "black" dark style.
     */
    static android.graphics.drawable.GradientDrawable cardSurface(Context context) {
        boolean dark = dark(context);
        boolean black = dark && black(context);
        float density = context.getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setCornerRadius(Math.round(12 * density));
        surface.setColor(black ? 0xFF000000 : dark ? 0xFF2A2A2A : 0xFFFFFFFF);
        surface.setStroke(Math.round(density), black ? 0xFF535353 : dark ? 0xFF3C3C3C : 0xFFD8DDE1);
        return surface;
    }

    /** The "Black (OLED)" dark style is chosen (whether dark is on is asked separately). */
    static boolean black(Context context) {
        return "black".equals(context.getSharedPreferences("cb-plus-ui", Context.MODE_PRIVATE).getString("dark_style", "gray"));
    }

    /** Card title (payee and amount). */
    static int titleColor(Context context) { return dark(context) ? 0xFFF1F3F4 : 0xFF22282C; }

    /** The card's main action ("Add expense", "+ category"). */
    static int actionColor(Context context) { return dark(context) ? 0xFFA8E2DF : 0xFF075C56; }
}
