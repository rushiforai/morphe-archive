package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.Arrays;
import java.util.Locale;

/**
 * Auto Skip, after daksh2k's desktop {@code autoSkip.js}: skips the kinds of songs the user picks, told
 * apart by words in their title and by whether they're explicit or liked. Desktop also reads Spotify's
 * audio features and queues the original instead; neither is done here.
 */
final class AutoSkip extends Skips.Rule {
    static final String ID = "auto_skip";
    /** Each filter: its key, its row's title, then the words in a title that mark it. */
    private static final String[][] FILTERS = {
            {"acoustic", "Acoustic songs", "acoustic", "stripped", "unplugged"},
            {"acapella", "A cappella songs", "acapella", "a cappella", "a-cappella"},
            {"cover", "Covers", "- cover"},
            {"instrumental", "Instrumentals", "instrumental"},
            {"remix", "Remixes", "remix"},
            {"live", "Live songs", "- live", "live version", "(live)"},
            {"sped_up", "Sped up songs", "sped up", "speed up"},
            {"slowed", "Slowed down songs", "slowed"},
            {"radio", "Radio edits", "radio edit"},
            {"christmas", "Christmas songs",
                    "xmas", "christmas", "jingle", "mistletoe", "merry", "santa", "feliz", "navidad"},
            {"explicit", "Explicit songs"},
            {"liked", "Liked songs"},
            {"not_liked", "Songs you haven't liked"},
    };

    AutoSkip() {
        super(ID, "daksh2k/Spicetify-stuff/Extensions/Wrappers/autoSkipWrapper.js", "Auto Skip",
                "Skip the kinds of songs you pick, such as remixes, live or acoustic versions.", true);
    }

    @Override
    String reason(Context context, Esperanto.PlayerState state) {
        if (state.title == null) return Skips.UNDECIDED; // the song's details haven't arrived
        String title = state.title.toLowerCase(Locale.ROOT);
        SharedPreferences preferences = Extensions.preferences(context);
        for (String[] filter : FILTERS) {
            if (preferences.getBoolean(key(filter), false) && matches(filter, title, state)) {
                return filter[1].toLowerCase(Locale.ROOT);
            }
        }
        return null;
    }

    private static boolean matches(String[] filter, String title, Esperanto.PlayerState state) {
        switch (filter[0]) {
            case "explicit":
                return state.explicit;
            case "liked":
                return state.liked;
            case "not_liked":
                return !state.liked;
            default:
                for (int i = 2; i < filter.length; i++) if (title.contains(filter[i])) return true;
                return false;
        }
    }

    private static String key(String[] filter) {
        return ID + ":" + filter[0];
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        SharedPreferences preferences = Extensions.preferences(rows.getContext());
        for (String[] filter : FILTERS) {
            String words = filter.length == 2 ? null
                    : "Titles with " + TextUtils.join(", ", Arrays.asList(filter).subList(2, filter.length));
            SpotifyStyle.toggleRow(rows, filter[1], words, preferences.getBoolean(key(filter), false),
                    (button, on) -> Skips.tap(ID, () -> {
                        preferences.edit().putBoolean(key(filter), on).apply();
                        Skips.again();
                    }));
        }
    }
}
