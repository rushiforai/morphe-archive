package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;

/**
 * Auto Skip Tracks by Duration, after Bergbok's desktop extension: skips songs shorter than the user's
 * shortest or, unless that's turned off, longer than the longest. The defaults are desktop's.
 */
final class SkipByDuration extends Skips.Rule {
    static final String ID = "skip_by_duration";
    private static final String SHORTEST = ID + ":shortest";
    private static final String LONGEST = ID + ":longest";
    private static final String SKIP_LONG = ID + ":skip_long";
    private static final long DEFAULT_SHORTEST = 10;
    private static final long DEFAULT_LONGEST = 720;
    private static final String TAKES = "Seconds, or minutes and seconds such as 1:30";

    SkipByDuration() {
        super(ID, "Bergbok/Spicetify-Creations/Extensions/auto-skip-tracks-by-duration/dist/auto-skip-tracks-by-duration.js",
                "Skip by duration", "Skip songs shorter or longer than your limits.", false);
    }

    @Override
    String reason(Context context, Esperanto.PlayerState state) {
        if (state.duration <= 0) return Skips.UNDECIDED;
        SharedPreferences preferences = Extensions.preferences(context);
        long shortest = preferences.getLong(SHORTEST, DEFAULT_SHORTEST);
        long longest = preferences.getLong(LONGEST, DEFAULT_LONGEST);
        if (state.duration < shortest * 1000) return "shorter than " + Skips.time(shortest);
        if (preferences.getBoolean(SKIP_LONG, true) && state.duration > longest * 1000) {
            return "longer than " + Skips.time(longest);
        }
        return null;
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        SharedPreferences preferences = Extensions.preferences(rows.getContext());
        int time = InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME;
        Skips.valueRow(rows, ID, "Shortest song", TAKES, time,
                () -> Skips.time(preferences.getLong(SHORTEST, DEFAULT_SHORTEST)),
                text -> save(preferences, SHORTEST, Skips.seconds(text), 0));
        Skips.valueRow(rows, ID, "Longest song", TAKES, time,
                () -> Skips.time(preferences.getLong(LONGEST, DEFAULT_LONGEST)),
                text -> save(preferences, LONGEST, Skips.seconds(text), 1));
        SpotifyStyle.toggleRow(rows, "Skip songs over the longest", null, preferences.getBoolean(SKIP_LONG, true),
                (button, on) -> Skips.tap(ID, () -> {
                    preferences.edit().putBoolean(SKIP_LONG, on).apply();
                    Skips.again();
                }));
    }

    private static boolean save(SharedPreferences preferences, String key, long seconds, long least) {
        if (seconds < least) return false;
        preferences.edit().putLong(key, seconds).apply();
        return true;
    }
}
