package dev.jason.gboardpatches.extension.frostedglass;

import android.content.Context;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

final class GboardLiquidVisualSettings {
    static final String RGB = "pref_liquid_rgb_border";
    static final String RGB_OPACITY = "pref_liquid_rgb_opacity";
    static final String WALLPAPER_OPACITY = "pref_liquid_wallpaper_opacity";
    static final String WALLPAPER = "gboard-patches-keyboard-wallpaper";
    private GboardLiquidVisualSettings() { }
    static boolean rgbEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(context,
                preferences -> preferences.getBoolean(RGB, false), false);
    }
    static int rgbOpacity(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(context,
                preferences -> preferences.getInt(RGB_OPACITY, 90), 90);
    }
    static int wallpaperOpacity(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(context,
                preferences -> preferences.getInt(WALLPAPER_OPACITY, 35), 35);
    }
}
