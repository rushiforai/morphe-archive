/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5713
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.normalize;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import app.morphe.extension.shared.requests.Requester;

/**
 * Finds songs on Apple Music with the search of the iTunes Store, which needs no account.
 */
final class AppleMusicLinks {

    private static final String SEARCH_URL = "https://itunes.apple.com/search?entity=song&limit=10&term=%s&country=%s";

    /** The "uo" parameter that the search adds to its links. */
    private static final Pattern TRACKING_PARAMETER = Pattern.compile("[?&]uo=\\d+");

    private AppleMusicLinks() {
    }

    /**
     * @param country Country of the store to search, such as "fr".
     * @return Apple Music link of the song, or null if the search finds none.
     */
    @Nullable
    static String findSong(String title, String artist, String country) throws Exception {
        String url = String.format(SEARCH_URL, Uri.encode(MusicLinks.query(title, artist)), country);
        JSONArray results = Requester.parseJSONObjectAndDisconnect(MusicLinks.openConnection(url))
                .getJSONArray("results");
        JSONObject song = findMatch(results, title, artist);

        return song == null ? null : TRACKING_PARAMETER.matcher(song.getString("trackViewUrl")).replaceAll("");
    }

    /**
     * The search also finds covers and songs of other artists, which can even come first.
     *
     * @return Result with the same title, or else the first one that differs only in the text in
     *         brackets, such as "(Remastered 2011)". Null if there is none by one of the artists.
     */
    @Nullable
    static JSONObject findMatch(JSONArray results, String title, String artist) throws JSONException {
        Set<String> artists = splitArtists(artist);
        JSONObject otherVersion = null;

        for (int i = 0; i < results.length(); i++) {
            JSONObject song = results.getJSONObject(i);
            String songTitle = song.getString("trackName");
            if (!normalize(songTitle).equals(normalize(title))
                    || Collections.disjoint(splitArtists(song.getString("artistName")), artists)) continue;

            if (songTitle.equalsIgnoreCase(title)) return song;
            if (otherVersion == null) otherVersion = song;
        }

        return otherVersion;
    }

    private static Set<String> splitArtists(String artists) {
        Set<String> names = new HashSet<>();
        for (String name : artists.split("[,&]")) {
            names.add(normalize(name));
        }

        return names;
    }
}
