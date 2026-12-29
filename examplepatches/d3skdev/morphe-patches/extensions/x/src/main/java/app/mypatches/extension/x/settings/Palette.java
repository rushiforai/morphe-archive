// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;

/**
 * Colors of the settings screen, following X's own display settings. X applies its light/dark choice only
 * inside its Compose UI, so the system's night mode alone can be the opposite of what X shows.
 */
final class Palette {
    private static final String DARK_MODE_OFF = "0";
    private static final String DARK_MODE_ON = "1";

    final boolean dark;
    final int background;
    final int primaryText;
    final int secondaryText;
    final int switchOn;
    final int switchOnThumb;
    final int switchOff;

    private Palette(boolean dark, boolean dim, String accent) {
        this.dark = dark;
        background = !dark ? Color.WHITE : dim ? 0xFF15202B : Color.BLACK;
        primaryText = dark ? 0xFFE7E9EA : 0xFF0F1419;
        secondaryText = dark ? 0xFFA9B4BE : 0xFF536471;
        switchOff = dark ? 0xFF5F6E7A : 0xFF7B8894;
        switchOn = accentColor(accent);
        boolean brightAccent = "yellow".equals(accent) || "orange".equals(accent) || "green".equals(accent);
        switchOnThumb = brightAccent ? Color.BLACK : Color.WHITE;
    }

    static Palette of(Context context) {
        SharedPreferences x =
                context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        String darkMode = string(x, "dark_mode_state");
        boolean dark = DARK_MODE_ON.equals(darkMode) || (!DARK_MODE_OFF.equals(darkMode) && isSystemDark(context));
        // Piko's "Theme" patch can turn X's black background into the classic dim one.
        SharedPreferences piko = context.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
        boolean dim = "dim".equals(string(piko, "newx.theme.dark_style"));
        return new Palette(dark, dim, string(x, "xlite_accent_color"));
    }

    private static boolean isSystemDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int accentColor(String accent) {
        if (accent == null) return 0xFF1D9BF0;
        switch (accent) {
            case "yellow":
                return 0xFFFFD400;
            case "pink":
                return 0xFFF91880;
            case "purple":
                return 0xFF7856FF;
            case "orange":
                return 0xFFFF7A00;
            case "green":
                return 0xFF00BA7C;
            default:
                return 0xFF1D9BF0;
        }
    }

    private static String string(SharedPreferences preferences, String key) {
        try {
            return preferences.getString(key, null);
        } catch (ClassCastException ignored) {
            return null;
        }
    }
}
