package fr.josselinonduty.snapchat.filter;

import android.content.Context;
import android.util.Log;

import fr.josselinonduty.snapchat.Hooks;
import fr.josselinonduty.snapchat.Prefs;

/**
 * App-wide Snapchat theme hook using Snapchat's own appearance controller (mv2) and its xu2 theme
 * enum. The controller is captured by a patch hook at mv2.&lt;init&gt;; apply() invokes
 * mv2.c(xu2) and subscribes the returned Completable, which persists the theme in Snapchat's
 * APPEARANCE_STARTUP_CONFIG store exactly like Settings -&gt; Appearance does. Restart Snapchat
 * after changing so the startup theme alias is picked up.
 */
public final class AppearanceMode {
    private static final String TAG = "SnapTweaksNight";

    private AppearanceMode() {}

    /** xu2 static field names for each choice value (0 = leave Snapchat's stored appearance alone). */
    public static String fieldFor(int value) {
        switch (value) {
            case 1: return "a";  // ALWAYS_LIGHT
            case 2: return "b";  // ALWAYS_DARK
            case 3: return "c";  // MATCH_SYSTEM
            case 4: return "t";  // DARK_BLUE
            case 5: return "I";  // DARK_MINT
            case 6: return "X";  // DARK_PINK
            case 7: return "Y";  // DARK_PURPLE
            case 8: return "Z";  // LIGHT_BLUE
            case 9: return "m0"; // LIGHT_MINT
            case 10: return "n0"; // LIGHT_PINK
            case 11: return "o0"; // LIGHT_PURPLE
            case 12: return "p0"; // LIGHT_YELLOW
            default: return null;
        }
    }

    public static String labelFor(int value) {
        switch (value) {
            case 1: return "Light";
            case 2: return "Dark";
            case 3: return "Match system";
            case 4: return "Dark Blue";
            case 5: return "Dark Mint";
            case 6: return "Dark Pink";
            case 7: return "Dark Purple";
            case 8: return "Light Blue";
            case 9: return "Light Mint";
            case 10: return "Light Pink";
            case 11: return "Light Purple";
            case 12: return "Light Yellow";
            default: return "Off";
        }
    }

    public static void apply(Context context, int value) {
        if (value <= 0) {
            Log.i(TAG, "internal appearance Off (Snapchat setting left unchanged)");
            return;
        }
        String field = fieldFor(value);
        if (field == null) return;
        boolean ok = Hooks.applySnapchatAppearance(field);
        Log.i(TAG, "internal appearance=" + labelFor(value) + " field=" + field + " written=" + ok);
    }
}
