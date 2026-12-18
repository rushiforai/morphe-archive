package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * What's That Genre?: the genres of an artist, or of a song's first artist. The desktop one shows the
 * playing artist's under Now Playing, and a tap on one fetches its description from the author's site.
 */
final class WhatsThatGenre extends Port {
    static final String ID = "whats_that_genre";
    private static final String TITLE = "Artist genres";

    WhatsThatGenre() {
        super(ID, "LucasOe/spicetify-genres/dist/whatsThatGenre.js", "What's That Genre?",
                "Shows an artist's genres, from the Spicetify item in a song's or artist's menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        if (Links.id(uri, Links.TRACK) == null) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> Links.lookUp(activity, ID, uri,
                track -> "spotify:artist:" + track.getJSONArray("artists").getJSONObject(0).getString("id"),
                artist -> show(activity, artist))));
    }

    @Override
    List<Action> artistActions(String uri) {
        if (Links.id(uri, Links.ARTIST) == null) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> show(activity, uri)));
    }

    private static void show(Activity activity, String artist) {
        Links.<JSONObject>lookUp(activity, ID, artist, item -> item,
                item -> InfoSheet.show(activity, ID, item.optString("name"), genres(item.optJSONArray("genres"))));
    }

    private static List<InfoSheet.Row> genres(JSONArray genres) {
        List<InfoSheet.Row> rows = new ArrayList<>();
        for (int i = 0; genres != null && i < genres.length(); i++) {
            rows.add(new InfoSheet.Row(InfoSheet.capitalized(genres.optString(i)), null, null));
        }
        if (rows.isEmpty()) rows.add(new InfoSheet.Row("Spotify lists no genres for this artist", null, null));
        return rows;
    }
}
