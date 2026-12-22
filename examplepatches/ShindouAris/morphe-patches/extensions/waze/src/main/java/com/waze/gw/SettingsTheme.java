package com.waze.gw;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

/** One palette per settings window. The map, signs and warnings keep their own colors. */
final class SettingsTheme {
    static final String MODE = "settings_appearance";
    static final int DARK = 0, LIGHT = 1, SYSTEM = 2;
    final boolean light;
    final int background, surface, raised, text, secondary, primary, onPrimary, container, outline, error;
    private final float density;

    SettingsTheme(Activity host) {
        this(host, host.getSharedPreferences(ModSettingsActivity.PREFS, Activity.MODE_PRIVATE));
    }

    SettingsTheme(Activity host, SharedPreferences prefs) {
        density = host.getResources().getDisplayMetrics().density;
        int mode = prefs.getInt(MODE, DARK);
        light = mode == LIGHT || (mode == SYSTEM && (host.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_NO);
        int seed = AmbientTheme.color(prefs);
        background = blend(light ? 0xfff6f7fb : 0xff101116, seed, .018f);
        surface = blend(light ? 0xffffffff : 0xff1d1e24, seed, .018f);
        raised = blend(light ? 0xffe8ecf2 : 0xff282930, seed, .028f);
        text = light ? 0xff191c20 : 0xfff0f1f5;
        secondary = light ? 0xff525962 : 0xffb6bec7;
        outline = blend(surface, secondary, .24f);
        error = light ? 0xffa82b33 : 0xffffb4ab;
        primary = readable(seed);
        onPrimary = primaryText(primary);
        container = blend(surface, primary, light ? .13f : .19f);
    }

    void applyWindow(Activity host) {
        android.view.Window window = host.getWindow();
        window.setStatusBarColor(background);
        window.setNavigationBarColor(background);
        View decor = window.getDecorView();
        int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~mask) | (light ? mask : 0));
    }

    int dp(int value) { return Math.round(density * value); }

    static int blend(int a, int b, float weight) {
        return Color.rgb(Math.round(Color.red(a)*(1-weight) + Color.red(b)*weight),
                Math.round(Color.green(a)*(1-weight) + Color.green(b)*weight),
                Math.round(Color.blue(a)*(1-weight) + Color.blue(b)*weight));
    }

    static int primaryText(int fill) {
        return Color.luminance(fill) > .18f ? Color.BLACK : Color.WHITE;
    }

    int readable(int color) {
        for (int i = 0; i <= 20; i++) {
            int candidate = blend(color, text, i / 20f);
            double a = Color.luminance(candidate) + .05, b = Color.luminance(raised) + .05;
            if (Math.max(a, b) / Math.min(a, b) >= 4.5) return candidate;
        }
        return text;
    }

    GradientDrawable shape(int color, int top, int bottom) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        float t = dp(top), b = dp(bottom);
        d.setCornerRadii(new float[]{t,t,t,t,b,b,b,b});
        return d;
    }
}
