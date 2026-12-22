/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5669
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONArray;

import java.net.HttpURLConnection;

import app.morphe.extension.shared.requests.Requester;

/**
 * Finds songs on Spotify.
 */
final class SpotifyLinks {

    private static final String SITE_URL = "https://open.spotify.com/";

    /**
     * Spotify IDs of the songs with a title and an artist, from ListenBrainz, as the search of Spotify
     * needs an account. The album (release) is required, but can be empty.
     */
    private static final String ID_FROM_METADATA_URL = "https://labs.api.listenbrainz.org/"
            + "spotify-id-from-metadata/json?release_name=&artist_name=%s&track_name=%s";

    private SpotifyLinks() {
    }

    /**
     * @return Spotify link of the song, or null if ListenBrainz knows none.
     */
    @Nullable
    static String findSong(String title, String artist) throws Exception {
        HttpURLConnection connection = MusicLinks.openConnection(
                String.format(ID_FROM_METADATA_URL, Uri.encode(artist), Uri.encode(title)));
        JSONArray ids = new JSONArray(Requester.parseStringAndDisconnect(connection))
                .getJSONObject(0).getJSONArray("spotify_track_ids");

        return ids.length() == 0 ? null : SITE_URL + "track/" + ids.getString(0);
    }
}
