/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5713
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONArray;

import app.morphe.extension.shared.requests.Requester;

/**
 * Finds songs on Deezer with its public API, which needs no account.
 */
final class DeezerLinks {

    private static final String API_URL = "https://api.deezer.com/";

    private DeezerLinks() {
    }

    /**
     * @return Deezer link of the song, or null if the search finds none.
     */
    @Nullable
    static String findSong(String title, String artist) throws Exception {
        // A quote in the title or artist would end the quoted search term.
        String query = "artist:\"" + artist.replace('"', ' ') + "\" track:\"" + title.replace('"', ' ') + "\"";
        JSONArray songs = Requester.parseJSONObjectAndDisconnect(MusicLinks.openConnection(
                API_URL + "search?limit=1&q=" + Uri.encode(query))).getJSONArray("data");

        return songs.length() == 0 ? null : songs.getJSONObject(0).getString("link");
    }
}
