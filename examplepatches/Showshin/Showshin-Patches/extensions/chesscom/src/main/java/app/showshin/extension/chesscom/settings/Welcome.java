package app.showshin.extension.chesscom.settings;

import android.app.Activity;
import android.content.SharedPreferences;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.UiKit;

/**
 * The welcome screens open once per patch version, the first time chess.com's Home shows after
 * installing or updating to a new Showshin's Patches release.
 */
public final class Welcome {
    private static final String HOME_SCREEN = "com.chess.home.HomeActivity";
    private static final String SHOWN_PREFIX = "welcome_shown_";

    private Welcome() {}

    public static void onScreenShown(Activity activity) {
        if (activity == null || !activity.getClass().getName().equals(HOME_SCREEN)) return;
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return;
        String key = SHOWN_PREFIX + UiKit.patchVersion(activity);
        if (preferences.getBoolean(key, false)) return;
        // Marked only once it really shows, so a screen that could not open yet comes back later.
        if (MorpheSettingsActivity.show(activity, Features.PAGE_WELCOME)) {
            preferences.edit().putBoolean(key, true).apply();
        }
    }
}
