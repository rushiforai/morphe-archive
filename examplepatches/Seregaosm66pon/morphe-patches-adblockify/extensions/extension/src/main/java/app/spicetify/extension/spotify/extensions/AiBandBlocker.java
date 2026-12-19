package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * AI Band Blocker, after Reginald-Gillespie's desktop extension: skips songs whose first artist
 * zoundhub.com's list scores as AI, at or above the user's score. The list is fetched whole from
 * {@link #URL}, where desktop gets it, and again every 12 hours.
 */
final class AiBandBlocker extends Skips.Rule {
    static final String ID = "ai_band_blocker";
    static final String URL = "https://zoundhub.com/data/artists-all.json";
    private static final String THRESHOLD = ID + ":threshold";
    private static final String ALLOW_LIKED = ID + ":allow_liked";
    private static final int DEFAULT_THRESHOLD = 80;

    final SkipList list = new SkipList(ID, 12 * 60 * 60 * 1000L, AiBandBlocker::download);

    AiBandBlocker() {
        super(ID, "Reginald-Gillespie/Spotify-AI-Band-Blocker/dist/ai_band_blocker.js", "AI Band Blocker",
                "Skip artists that zoundhub.com's list scores as AI.", true);
    }

    /** Each scored artist's id, with "score name". As on desktop, an artist without a score isn't taken for AI. */
    static Map<String, String> download(SkipList.Fetch fetch) throws Exception {
        JSONArray artists = new JSONObject(fetch.get(URL)).getJSONArray("artists");
        Map<String, String> scores = new HashMap<>(artists.length() * 2);
        for (int i = 0; i < artists.length(); i++) {
            JSONObject artist = artists.getJSONObject(i);
            String id = artist.optString("id");
            double score = artist.optDouble("sh_score");
            // org.json's optString turns a JSON null into "null".
            String name = artist.isNull("name") ? "" : artist.optString("name");
            if (!id.isEmpty() && !Double.isNaN(score)) scores.put(id, score + " " + name);
        }
        return scores;
    }

    @Override
    String reason(Context context, Esperanto.PlayerState state) {
        Map<String, String> scores = list.entries(context);
        if (scores == null || state.title == null) return Skips.UNDECIDED;
        // As on desktop, only the first artist counts, so featuring on someone's song doesn't skip it.
        String entry = state.artistUris.isEmpty() ? null : scores.get(SkipList.id(state.artistUris.get(0)));
        if (entry == null) return null;
        int space = entry.indexOf(' ');
        double score = Double.parseDouble(entry.substring(0, space));
        SharedPreferences preferences = Extensions.preferences(context);
        if (score < preferences.getInt(THRESHOLD, DEFAULT_THRESHOLD)) return null;
        if (state.liked && preferences.getBoolean(ALLOW_LIKED, false)) return null;
        return "AI artist " + entry.substring(space + 1) + " (" + Math.round(score) + "% AI)";
    }

    @Override
    void onSwitch(Context context, boolean on) {
        if (on && Extensions.isOn(context, ID)) list.entries(context); // fetch before the first song needs it
        super.onSwitch(context, on);
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        SharedPreferences preferences = Extensions.preferences(rows.getContext());
        list.rows(rows, whileOn,
                "zoundhub.com/data/artists-all.json, where the desktop extension gets it. Updated every 12 hours.");
        Skips.valueRow(rows, ID, "Skip artists scored at least",
                "A score from 1 to 100. The higher it is, the surer zoundhub is that the artist is AI.",
                InputType.TYPE_CLASS_NUMBER,
                () -> preferences.getInt(THRESHOLD, DEFAULT_THRESHOLD) + "% AI",
                text -> {
                    if (!text.matches("100|[1-9]\\d?")) return false;
                    preferences.edit().putInt(THRESHOLD, Integer.parseInt(text)).apply();
                    return true;
                });
        SpotifyStyle.toggleRow(rows, "Let liked songs play", null, preferences.getBoolean(ALLOW_LIKED, false),
                (button, on) -> Skips.tap(ID, () -> {
                    preferences.edit().putBoolean(ALLOW_LIKED, on).apply();
                    Skips.again();
                }));
    }
}
