// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.util.Log;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryListing;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.reddit.media.ImageProbe;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.net.URISyntaxException;
import org.json.JSONException;

/**
 * Sync's gallery request, {@code GET /api/info.json?id=t3_<post>}, which Reddit refuses (403). Sync sends it to the
 * post's own page instead, and the reply becomes the listing Sync expects, with the images Reddit marks as failed
 * repaired ({@link GalleryRepair}): without that Sync rejects the gallery or shows a blank slide.
 *
 * <p>The reply is changed before Sync's parser makes its cache entry from it. Sync caches a gallery for an hour, reads it
 * back through the same parser on Volley's one cache thread, and keeps the image you left it at in the cached listing.
 * So the cache must hold a repaired listing: reading one needs no network, and it has room for the position.
 */
public final class GalleryResponse {
    private static final ImageProbe PROBE = new ImageProbe(Answers.TIMEOUT_MS, true);

    private GalleryResponse() {}

    /** The post's page for Sync's gallery URL, which is also its cache key, or that URL for any other. */
    public static String pageUrl(String url) {
        String post = PostPage.postId(url);
        if (post == null) return url;
        try {
            return PostPage.pageUrl(url, post);
        } catch (URISyntaxException error) {
            return url;
        }
    }

    /**
     * The response Sync's gallery parser reads in place of {@code response}: the post's listing for its page, and
     * {@code response} itself when it comes from the cache or isn't that page. A gallery missing images
     * only because a lookup failed isn't cached, so the next open repairs it again. Never throws: Volley's cache thread
     * catches nothing.
     */
    public static NetworkResponse read(Request<?> request, NetworkResponse response) {
        return read(request, response, PROBE);
    }

    static NetworkResponse read(Request<?> request, NetworkResponse response, ImageProbe images) {
        String url = request.getUrl();
        String post = PostPage.pagePostId(url);
        // Volley gives a cached response no network time. An earlier Reseam bundle cached the page itself: left to Sync's
        // parser, which refuses it, Volley drops it and asks Reddit again.
        boolean cached = response.networkTimeMs == 0;
        if (post == null || cached || !isPage(response.data)) return response;
        try {
            ImageProbe.Lookup lookup = images.lookup();
            byte[] listing = GalleryListing.read(response.data, post, lookup);
            if (lookup.failed()) {
                request.setShouldCache(false);
                Log.i(Answers.TAG, "Gallery left uncached after a failed image lookup: " + url);
            }
            return new NetworkResponse(response.statusCode, listing, response.headers, response.notModified,
                    response.networkTimeMs);
        } catch (JSONException | RuntimeException error) {
            Log.w(Answers.TAG, "Unexpected gallery page: " + url, error);
            return response;
        }
    }

    /** Whether the body is a JSON array, as a post's page is. A listing, cached or not, is an object. */
    private static boolean isPage(byte[] body) {
        if (body == null) return false;
        for (byte b : body) {
            if (b != ' ' && b != '\n' && b != '\r' && b != '\t') return b == '[';
        }
        return false;
    }
}
