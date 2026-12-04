// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.imgur;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.reseam.runtime.Export;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONException;
import org.json.JSONObject;

/** The apps' hooks into the Imgur rules of {@code behaviour/app/imgur/api}, and Imgur's API over HTTPS. */
public final class Imgur {
    private static final String API = "https://api.imgur.com/3/";
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    // Covers give up sooner than the album viewer, which waits as long as rif's own requests.
    private static final int COVER_TIMEOUT_MS = 4000;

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

    /** An image model for Glide: an Imgur album page becomes its cover's thumbnail; anything else stays. */
    @Export
    public static String resolveCoverModel(String url, String clientId) {
        if (!ImgurLinks.isPage(url) || ImgurLinks.albumIdOrNull(url) == null) {
            return url;
        }
        String cover = cover(url, clientId, "m");
        return cover != null ? cover : url;
    }

    /** Imgur's API with this client ID, over HTTPS on the calling thread, with the covers' timeouts. */
    public static ImgurAlbums.Api api(String clientId) {
        return api(clientId, COVER_TIMEOUT_MS);
    }

    /** Imgur's API with this client ID, over HTTPS on the calling thread. */
    public static ImgurAlbums.Api api(String clientId, int timeoutMs) {
        return path -> get(API + path, clientId, timeoutMs);
    }

    private static ImgurAlbums.Reply get(String url, String clientId, int timeoutMs) throws IOException {
        HttpsURLConnection request = (HttpsURLConnection) new URL(url).openConnection();
        try {
            request.setInstanceFollowRedirects(false);
            request.setConnectTimeout(timeoutMs);
            request.setReadTimeout(timeoutMs);
            request.setUseCaches(false);
            request.setRequestProperty("Authorization", "Client-ID " + clientId);
            request.setRequestProperty("Accept", "application/json");
            int status = request.getResponseCode();
            InputStream body = status >= 400 ? request.getErrorStream() : request.getInputStream();
            return new ImgurAlbums.Reply(status, body == null ? new byte[0] : readResponse(body));
        } finally {
            request.disconnect();
        }
    }

    private static byte[] readResponse(InputStream input) throws IOException {
        try (InputStream stream = input) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int count;
            while ((count = stream.read(chunk)) >= 0) {
                if (buffer.size() + count > MAX_RESPONSE_BYTES) {
                    // Imgur answered: IOException means no answer (ImgurAlbums.Api).
                    throw new IllegalStateException("Imgur response exceeded the size limit");
                }
                buffer.write(chunk, 0, count);
            }
            return buffer.toByteArray();
        }
    }
}
