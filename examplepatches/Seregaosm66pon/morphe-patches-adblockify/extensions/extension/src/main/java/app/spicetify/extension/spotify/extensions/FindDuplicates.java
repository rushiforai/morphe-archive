package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.text.TextUtils;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Find Duplicates: every release of a song, found by its ISRC, in a sheet whose rows open them. The
 * desktop one opens Spotify's search for the ISRC instead, and counts the saved copies of each song.
 */
final class FindDuplicates extends Port {
    static final String ID = "find_duplicates";
    // ponytail: five pages of ten (the most some Web API clients may ask for at once), so 50 releases at most.
    private static final int PAGES = 5;

    FindDuplicates() {
        super(ID, "Konsl/spicetify-extensions/find-duplicates/dist/find-duplicates.js", "Find Duplicates",
                "Lists every release of a song, from the Spicetify item in its menu. Tap one to open it.");
    }

    @Override
    List<Action> trackActions(String uri) {
        if (Links.id(uri, Links.TRACK) == null) return Collections.emptyList();
        return Collections.singletonList(new Action("View duplicates", activity -> Links.lookUp(activity, ID, uri,
                track -> new String[] {Links.name(track), search(track)},
                found -> list(activity, found[0], found[1], new ArrayList<>(), 1))));
    }

    /** The search for the tracks with {@code track}'s ISRC, which are the recording's releases. */
    private static String search(JSONObject track) throws IOException {
        JSONObject ids = track.optJSONObject("external_ids");
        String isrc = ids == null ? "" : ids.optString("isrc");
        if (isrc.isEmpty()) throw new IOException("it has no ISRC");
        try {
            return "https://api.spotify.com/v1/search?q=" + URLEncoder.encode("isrc:" + isrc, "UTF-8")
                    + "&type=track&limit=10&market=from_token";
        } catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Adds the releases on the search's {@code page}th page at {@code url} to {@code rows}, then the next page's. */
    private static void list(Activity activity, String title, String url, List<InfoSheet.Row> rows, int page) {
        Links.get(activity, ID, url, answer -> answer.getJSONObject("tracks"), tracks -> {
            add(rows, tracks.optJSONArray("items"));
            if (!tracks.isNull("next") && page < PAGES) {
                list(activity, title, tracks.optString("next"), rows, page + 1);
                return;
            }
            if (rows.isEmpty()) rows.add(new InfoSheet.Row("No releases found", null, null));
            InfoSheet.show(activity, ID, title, rows);
        });
    }

    /** A row for each of {@code tracks}: the release's name, then its type, date and artists. */
    private static void add(List<InfoSheet.Row> rows, JSONArray tracks) {
        for (int i = 0; tracks != null && i < tracks.length(); i++) {
            JSONObject track = tracks.optJSONObject(i);
            JSONObject album = track == null ? null : track.optJSONObject("album");
            if (album == null) continue;
            List<String> detail = new ArrayList<>();
            detail.add(InfoSheet.capitalized(album.optString("album_type")));
            detail.add(InfoSheet.date(album.optString("release_date"), album.optString("release_date_precision")));
            JSONArray artists = track.optJSONArray("artists");
            for (int a = 0; artists != null && a < artists.length(); a++) {
                JSONObject artist = artists.optJSONObject(a);
                if (artist != null) detail.add(artist.optString("name"));
            }
            detail.removeIf(String::isEmpty);
            rows.add(new InfoSheet.Row(album.optString("name"), TextUtils.join(", ", detail), track.optString("uri")));
        }
    }
}
