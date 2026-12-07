/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;

import app.zaxor.extension.chess.Features;

/** The welcome screens open once, the first time chess.com's Home shows after patching. */
public final class Welcome {
    private static final String HOME_SCREEN = "com.chess.home.HomeActivity";
    private static final String SHOWN = "welcome_shown";

    private Welcome() {}

    public static void maybeShow(Activity activity) {
        onScreenShown(activity);
    }

    public static void onScreenShown(Activity activity) {
        if (activity == null || !activity.getClass().getName().equals(HOME_SCREEN)) return;
        SharedPreferences preferences = Features.preferences();
        if (preferences == null || preferences.getBoolean(SHOWN, false)) return;
        preferences.edit().putBoolean(SHOWN, true).apply();
        activity.startActivity(new Intent(activity, ChessX0RSettingsActivity.class)
            .putExtra(ChessX0RSettingsActivity.EXTRA_PAGE, Features.PAGE_WELCOME));
    }
}
