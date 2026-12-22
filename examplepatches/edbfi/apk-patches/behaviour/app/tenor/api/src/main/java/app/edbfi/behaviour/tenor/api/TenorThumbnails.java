// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.tenor.api;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The still to show for a Tenor link, which Sync loaded from its developer's image server. Tenor's oEmbed answers a
 * GIF page's link with a small still of it. The caller supplies the HTTP transport.
 */
public final class TenorThumbnails {
    public static final String OEMBED = "https://tenor.com/oembed?url=";
    /** The most of an answer a transport reads: oEmbed's is under 2 KiB. */
    public static final int MAX_BODY_BYTES = 64 * 1024;

    /** A reply's status, body and headers, a copy by case-insensitive name. */
    public static final class Reply {
        public final int status;
        public final byte[] body;
        public final Map<String, String> headers;

        public Reply(int status, byte[] body, Map<String, String> headers) {
            this.status = status;
            this.body = body == null ? new byte[0] : body;
            Map<String, String> copy = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    // HttpURLConnection lists the status line under a null name.
                    if (header.getKey() != null) copy.put(header.getKey(), header.getValue());
                }
            }
            this.headers = copy;
        }

        public String header(String name) {
            return headers.get(name);
        }
    }

    /**
     * One request to Tenor on the calling thread, sent the system's own User-Agent, never the one the app sends Reddit;
     * a fake in tests.
     */
    public interface Transport {
        /**
         * The reply, whatever its status; a redirect not followed is the reply. Throws IOException only when there is
         * none, such as a lost connection. A body over {@link #MAX_BODY_BYTES} is Tenor's answer, not a lost
         * connection, so it throws another exception for it, such as IllegalStateException.
         */
        Reply send(String method, String url, boolean followRedirects) throws IOException;
    }

    private TenorThumbnails() {}

    /**
     * The image to show for a Tenor link: an image on Tenor's media hosts itself, or the still oEmbed gives for a GIF's
     * page or share link. Throws IOException only when the transport does; any other answer, or a link with no
     * preview, throws another exception, and nothing is fetched for a link with none.
     */
    public static String thumbnail(String link, Transport transport) throws IOException {
        String media = TenorLinks.mediaImage(link);
        if (media != null) return media;
        String page = TenorLinks.page(link);
        if (page == null) {
            String share = TenorLinks.shareLink(link);
            if (share == null) throw new IllegalArgumentException("No Tenor preview for " + link);
            page = TenorLinks.page(redirect(share, transport));
            if (page == null) throw new IllegalStateException("No Tenor GIF behind " + link);
        }
        // Not followed: a redirect is Tenor's answer, and the transport checks only the host it is given.
        Reply reply = transport.send("GET", OEMBED + encode(page), false);
        if (reply.status != 200) throw new IllegalStateException("Tenor answered " + reply.status + " for " + page);
        String image;
        try {
            image = new JSONObject(new String(reply.body, StandardCharsets.UTF_8)).optString("thumbnail_url", "");
        } catch (JSONException error) {
            throw new IllegalStateException("Tenor's answer for " + page + " isn't JSON", error);
        }
        if (!TenorLinks.isMediaUrl(image)) throw new IllegalStateException("Tenor has no thumbnail for " + page);
        return image;
    }

    /** Where a share link redirects, read without following it, so the page itself is never loaded. */
    private static String redirect(String share, Transport transport) throws IOException {
        Reply reply = transport.send("HEAD", share, false);
        String location = reply.header("Location");
        if (reply.status / 100 != 3 || location == null) {
            throw new IllegalStateException("Tenor answered " + reply.status + " for " + share);
        }
        try {
            return new URI(share).resolve(new URI(location)).toString();
        } catch (URISyntaxException error) {
            throw new IllegalStateException("Tenor redirected " + share + " to " + location, error);
        }
    }

    private static String encode(String page) {
        try {
            return URLEncoder.encode(page, "UTF-8");
        } catch (UnsupportedEncodingException error) {
            throw new AssertionError(error);
        }
    }
}
