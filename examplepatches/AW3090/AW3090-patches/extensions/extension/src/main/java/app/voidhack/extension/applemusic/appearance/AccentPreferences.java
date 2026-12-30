package app.voidhack.extension.applemusic.appearance;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.regex.Pattern;

/**
 * Stores the accent color the user picks inside the app's own Settings screen, so it takes
 * effect immediately without rebuilding or reinstalling the patched APK.
 *
 * This sits in front of {@link MaterialYouAccent}: when a valid custom hex is stored here it
 * always wins over the color baked into the APK at patch time (a fixed hex option or the
 * Android 12+ system palette).
 */
public final class AccentPreferences {
    private static final String PREFS = "voidhack_appearance";
    private static final String KEY_CUSTOM_HEX = "material_you_custom_hex";
    private static final Pattern HEX = Pattern.compile("#?[0-9a-fA-F]{6}");

    private AccentPreferences() {}

    public static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isValidHex(String hex) {
        return hex != null && HEX.matcher(hex.trim()).matches();
    }

    /** The stored hex, without a leading '#', or null when the user hasn't set one. */
    public static String customHex(Context context) {
        String stored = preferences(context).getString(KEY_CUSTOM_HEX, null);
        return isValidHex(stored) ? stored.trim().replace("#", "").toLowerCase() : null;
    }

    public static boolean hasCustomColor(Context context) {
        return customHex(context) != null;
    }

    /** Pass a 6-digit hex (with or without '#'), or null/blank to go back to system colors. */
    public static void setCustomHex(Context context, String hex) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (hex == null || hex.trim().isEmpty()) {
            editor.remove(KEY_CUSTOM_HEX);
        } else {
            editor.putString(KEY_CUSTOM_HEX, hex.trim());
        }
        editor.apply();
    }

    public static void clear(Context context) {
        preferences(context).edit().remove(KEY_CUSTOM_HEX).apply();
    }

    /** -1 when no custom color is set; otherwise an opaque ARGB color int. */
    public static int customArgb(Context context) {
        String hex = customHex(context);
        if (hex == null) return -1;
        try {
            return 0xFF000000 | (Color.parseColor("#" + hex) & 0x00FFFFFF);
        } catch (IllegalArgumentException invalid) {
            return -1;
        }
    }
}
