// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.imgur;

import android.util.Log;
import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.runtime.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads rif's Imgur albums and album thumbnails from Imgur's own API, on rif's background threads. rif asked its
 * developer's proxy, {@code api.redditisfun.com/api/imgur/3/…}, whose host no longer exists. Its parser already reads
 * the API's album shape.
 */
public final class ImgurLoader {
    private static final String TAG = "edbfi";
    private static final String API = "https://api.imgur.com/3/";
    // As long as rif's own requests wait.
    private static final int ALBUM_TIMEOUT_MS = 20_000;
    // Covers are looked up on the threads that load every thumbnail, up to two requests each: they give up sooner.
    private static final int COVER_TIMEOUT_MS = 4_000;

    private ImgurLoader() {}

    /**
     * The album for the proxy URL rif's viewer built, as its parser reads it, or null for a failed load, which the
     * viewer reports.
     */
    public static InputStream album(String proxyUrl, String clientId) {
        return album(proxyUrl, api(clientId, ALBUM_TIMEOUT_MS));
    }

    static InputStream album(String proxyUrl, ImgurAlbums.Api api) {
        try {
            return new ByteArrayInputStream(ImgurAlbums.album(ImgurLinks.rifProxyAlbumId(proxyUrl), api));
        } catch (Exception error) {
            Log.w(TAG, "Imgur album failed: " + proxyUrl, error);
            return null;
        }
    }

    /** Notes that rif's parser rejected the album {@link #album} returned, which the viewer reports as a failed load. */
    public static void parseFailed(Throwable error) {
        Log.w(TAG, "Imgur album didn't parse", error);
    }

    /**
     * The thumbnail URL of the album's cover for an Imgur album link, or null for none, which rif's thumbnail loader
     * reports as a failed load.
     */
    public static String cover(String link, String clientId) {
        return cover(link, api(clientId, COVER_TIMEOUT_MS));
    }

    static String cover(String link, ImgurAlbums.Api api) {
        try {
            return ImgurAlbums.thumbnail(ImgurAlbums.cover(ImgurLinks.linkAlbumId(link), api), "l");
        } catch (Exception error) {
            Log.w(TAG, "Imgur album cover failed: " + link, error);
            return null;
        }
    }

    /** Imgur's API, sent the client ID and the system's own User-Agent. Too large an answer is Imgur's. */
    private static ImgurAlbums.Api api(String clientId, int timeoutMs) {
        return path -> {
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Client-ID " + clientId);
            headers.put("Accept", "application/json");
            headers.put("User-Agent", Http.systemUserAgent());
            Http.Reply reply = Http.answer("GET", API + path, headers, null, false, timeoutMs, ImgurAlbums.MAX_REPLY_BYTES);
            return new ImgurAlbums.Reply(reply.status, reply.body);
        };
    }
}
