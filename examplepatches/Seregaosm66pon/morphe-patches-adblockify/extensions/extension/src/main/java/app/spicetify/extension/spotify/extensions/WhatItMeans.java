package app.spicetify.extension.spotify.extensions;

import android.net.Uri;
import java.util.List;
import org.json.JSONObject;

/**
 * What It Means: its song menu action looks the song up on Genius. The desktop one marks the
 * explained lines in Spotify's lyrics and shows their notes beside them.
 */
final class WhatItMeans extends Port {
    static final String ID = "what_it_means";
    /** What Spotify adds to a title and Genius leaves out, such as " - Remastered 2011" or "(feat. X)". */
    private static final String EXTRAS =
            "(?i)\\s+- .*|\\s*[(\\[](?:(?:feat|ft|with|from)\\b|[^)\\]]*remaster)[^)\\]]*[)\\]]";

    WhatItMeans() {
        super(ID, "SrPictus/Pic-studio/extensions/what-it-means/what-it-means.js", "What It Means",
                "Looks a song up on Genius, which explains lyrics, from the Spicetify item in its menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        return Links.opens(ID, uri, Links.TRACK, "What It Means", WhatItMeans::page);
    }

    // ponytail: Genius's search, where the song's page is the first hit. The desktop extension finds the page
    // through its author's own server; use that, or match Genius's results here, if a search isn't enough.
    static String page(JSONObject track) throws Exception {
        String name = Links.name(track);
        String title = name.replaceAll(EXTRAS, "").trim();
        return "https://genius.com/search?q="
                + Uri.encode((title.isEmpty() ? name : title) + " " + Links.artist(track));
    }
}
