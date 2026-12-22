// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.imgur;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.runtime.net.http.Http;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/** The apps' hooks into the Imgur rules of {@code behaviour/app/imgur/api}, and Imgur's API over HTTPS. */
public final class Imgur {
    private static final String API = "https://api.imgur.com/3/";
    // Covers give up sooner than the album viewer, which waits as long as rif's own requests.
    private static final int COVER_TIMEOUT_MS = 4000;
    // Sync's own link for an album's preview, to its developer's image server, which Sync's image client fails on the
    // phone (ImageServer): Glide then fails the preview without a request. The same link as COVER_PROXY in Sync's
    // FixImgurPatch.kt and ImageServer.PREFIX followed by imgur-album-: keep the three in step.
    private static final String NO_COVER = "https://ap.syncforreddit.com/image?url=imgur-album-";
    // Glide asks again each time a failed preview scrolls back into view. As long as the Morphe bundle waits.
    private static final long RETRY_AFTER_MS = 5 * 60_000;
    private static final Map<String, Long> FAILED = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 256;
        }
    };

    private Imgur() {}

    @Export
    public static Map<String, String> headers(String url, Map<String, String> original, String clientId) {
        Map<String, String> headers = new LinkedHashMap<>(original);
        Iterator<String> names = headers.keySet().iterator();
        while (names.hasNext()) {
            String name = names.next();
            if (name.equalsIgnoreCase("Authorization") || name.equalsIgnoreCase("X-RapidAPI-Key")
                    || name.equalsIgnoreCase("X-RapidAPI-Host")) {
                names.remove();
            }
        }
        if (isApiUrl(url)) {
            headers.put("Authorization", "Client-ID " + clientId);
        }
        return headers;
    }

    @Export
    public static boolean isApiUrl(String url) {
        if (url == null) {
            return false;
        }
        try {
            URI uri = new URI(url);
            return "https".equalsIgnoreCase(uri.getScheme()) && "api.imgur.com".equalsIgnoreCase(uri.getHost())
                    && uri.getRawUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443)
                    && uri.getRawPath().startsWith("/3/");
        } catch (URISyntaxException ignored) {
            return false;
        }
    }

    /** Called by the app's Imgur ID cleanup with one path segment, before it cuts the segment at the first dash. */
    @Export
    public static String withoutTitle(String segment) {
        return ImgurLinks.withoutTitle(segment);
    }

    /** The thumbnail of this size of the album's cover for an Imgur album link, or null for none. */
    public static String cover(String link, String clientId, String size) {
        String album = ImgurLinks.albumIdOrNull(link);
        if (album == null) {
            return null;
        }
        try {
            return ImgurAlbums.thumbnail(ImgurAlbums.cover(album, api(clientId)), size);
        } catch (IOException | JSONException | RuntimeException noCover) {
            return null;
        }
    }

    /** A post's cover model: for a thumbnail-less post that links an Imgur album, the album's page. */
    @Export
    public static String postCoverModel(JSONObject post, String original) {
        if (original != null || post == null || post.optBoolean("over_18") || post.optBoolean("spoiler")) {
            return original;
        }
        String thumbnail = post.optString("thumbnail");
        if (!thumbnail.isEmpty() && !thumbnail.equals("default")) {
            return original;
        }
        String url = post.optString("url");
        String album = ImgurLinks.isPage(url) ? ImgurLinks.albumIdOrNull(url) : null;
        return album == null ? original : "https://imgur.com/a/" + album;
    }

    /**
     * The URL Glide loads for an image model: an Imgur album page becomes its cover's thumbnail; anything else stays.
     * Without a cover, never the page itself, whose HTML Glide would fetch and fail to decode each time.
     */
    @Export
    public static String resolveCoverModel(String url, String clientId) {
        return coverModel(url, api(clientId));
    }

    static String coverModel(String url, ImgurAlbums.Api api) {
        String album = ImgurLinks.isPage(url) ? ImgurLinks.albumIdOrNull(url) : null;
        if (album == null) {
            return url;
        }
        if (failedRecently(album)) {
            return NO_COVER + album;
        }
        try {
            return ImgurAlbums.thumbnail(ImgurAlbums.cover(album, api), "m");
        } catch (IOException noAnswer) {
            // A lost connection: asked again when the preview next shows.
            return NO_COVER + album;
        } catch (JSONException | RuntimeException answer) {
            // Imgur had nothing to show, or refused to say (a 429 or 5xx, which also spares the client's quota).
            failed(album);
            return NO_COVER + album;
        }
    }

    private static synchronized boolean failedRecently(String album) {
        Long at = FAILED.get(album);
        if (at == null) return false;
        if (System.currentTimeMillis() - at < RETRY_AFTER_MS) return true;
        FAILED.remove(album);
        return false;
    }

    private static synchronized void failed(String album) {
        FAILED.put(album, System.currentTimeMillis());
    }

    /** Imgur's API with this client ID, over HTTPS on the calling thread, with the covers' timeouts. */
    public static ImgurAlbums.Api api(String clientId) {
        return api(clientId, COVER_TIMEOUT_MS);
    }

    /** Imgur's API with this client ID, over HTTPS on the calling thread. */
    public static ImgurAlbums.Api api(String clientId, int timeoutMs) {
        return path -> get(API + path, clientId, timeoutMs);
    }

    /** Too large a reply is Imgur's answer, so it isn't IOException, which means none (ImgurAlbums.Api). */
    private static ImgurAlbums.Reply get(String url, String clientId, int timeoutMs) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "Client-ID " + clientId);
        headers.put("Accept", "application/json");
        Http.Reply reply = Http.answer("GET", url, headers, null, false, timeoutMs, ImgurAlbums.MAX_REPLY_BYTES);
        return new ImgurAlbums.Reply(reply.status, reply.body);
    }
}
