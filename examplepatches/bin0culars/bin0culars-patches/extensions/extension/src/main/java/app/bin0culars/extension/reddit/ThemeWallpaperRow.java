/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5717
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import app.bin0culars.extension.reddit.ThemePatch.ThemeAccent;
import app.bin0culars.extension.reddit.ThemePatch.ThemeBackground;
import app.bin0culars.extension.reddit.settings.BinocularsMods;

@SuppressWarnings("unused")
public final class ThemeWallpaperRow implements BinocularsMods.CustomRow {

    private static final String TAG = "bin0culars";
    private static final String STRING_PREFIX = "bin0culars_theme_wallpaper_";

    public ThemeWallpaperRow() {
    }

    @Override
    public String getSummary(Context context) {
        if (context == null) {
            return "";
        }
        String suffix;
        if (ThemePatch.isUpstreamThemeIncluded()) {
            suffix = "upstream";
        } else {
            suffix = matches() ? "summary_on" : "summary_off";
        }
        return BinocularsMods.getString(context, STRING_PREFIX + suffix);
    }

    @Override
    public void open(Context context, Runnable onChanged) {
        if (context == null) {
            return;
        }
        try {
            if (ThemePatch.isUpstreamThemeIncluded()) {
                Toast.makeText(
                        context,
                        BinocularsMods.getString(context, STRING_PREFIX + "upstream"),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            if (!matches()) {
                BinocularsMods.putStoredString(ThemePatch.KEY_DARK, "material_you_neutral");
                BinocularsMods.putStoredString(ThemePatch.KEY_DARK_SECONDARY, "material_you_secondary");
                BinocularsMods.putStoredString(ThemePatch.KEY_LIGHT, "material_you_neutral");
                BinocularsMods.putStoredString(ThemePatch.KEY_LIGHT_SECONDARY, "material_you_secondary");
                if (ThemePatch.isAccentSupported()) {
                    BinocularsMods.putStoredString(ThemePatch.KEY_ACCENT, "material_you_primary");
                }
                if (onChanged != null) {
                    onChanged.run();
                }
            }
            Toast.makeText(
                    context,
                    BinocularsMods.getString(context, STRING_PREFIX + "applied"),
                    Toast.LENGTH_SHORT
            ).show();
        } catch (Exception ex) {
            Log.e(TAG, "ThemeWallpaperRow.open failure", ex);
        }
    }

    private static boolean matches() {
        return ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK) == ThemeBackground.MATERIAL_YOU_NEUTRAL
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK_SECONDARY) == ThemeBackground.MATERIAL_YOU_SECONDARY
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT) == ThemeBackground.MATERIAL_YOU_NEUTRAL
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT_SECONDARY) == ThemeBackground.MATERIAL_YOU_SECONDARY
                && (!ThemePatch.isAccentSupported()
                || ThemePatch.getAccent() == ThemeAccent.MATERIAL_YOU_PRIMARY);
    }
}
