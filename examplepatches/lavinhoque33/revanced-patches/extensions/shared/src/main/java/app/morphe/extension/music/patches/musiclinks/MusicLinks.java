/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5669
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.HttpURLConnection;

import app.morphe.extension.shared.requests.Requester;

/**
 * What the links of other music services share. Only the parts that sharing a link needs are here.
 */
final class MusicLinks {

    private static final int CONNECT_TIMEOUT_MILLISECONDS = 5_000;
    private static final int READ_TIMEOUT_MILLISECONDS = 8_000;

    private MusicLinks() {
    }

    /**
     * @param artist Artist of a track, searched together with the title.
     */
    static String query(String title, @Nullable String artist) {
        return artist == null || artist.isEmpty() ? title : title + " " + artist;
    }

    /**
     * Connection for the API requests of the services, which need no browser user agent.
     */
    static HttpURLConnection openConnection(String url) throws IOException {
        HttpURLConnection connection = Requester.openConnection(url);
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);

        return connection;
    }
}
