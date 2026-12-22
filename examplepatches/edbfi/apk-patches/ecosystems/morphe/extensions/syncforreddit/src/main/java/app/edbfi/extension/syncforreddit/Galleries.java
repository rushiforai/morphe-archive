// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.util.Log;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import app.edbfi.runtime.reddit.media.ImageProbe;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Answers the app's gallery request, {@code GET /api/info.json?id=t3_<post>}, which Reddit refuses this client (403),
 * from the post's own page {@code /comments/<post>}, which it still serves. The page's first element is the same
 * listing, holding the post with its {@code gallery_data} and {@code media_metadata}. A gallery's images Reddit marks
 * as failed are repaired by {@link GalleryRepair}; without that the app rejects the gallery or shows a blank slide.
 * The probe remembers the images it found, so a gallery requested again doesn't look them up again.
 *
 * <p>The app caches its gallery answers for an hour whatever their headers say. A gallery missing images only because
 * a lookup failed (a lost connection, a rate limit or a server error) isn't cached, so the next open repairs it again.
 */
public final class Galleries {
    private static final String HOST = "oauth.reddit.com";
    private static final String ENDPOINT = "https://" + HOST + "/api/info.json?id=t3_";
    private static final ImageProbe PROBE = new ImageProbe(VolleyHook.TIMEOUT_MS, true);

    private Galleries() {}

    /** Turned on by the "Fix galleries" patch. */
    public static boolean isEnabled() {
        return false;
    }

    static boolean handles(String url) {
        return url != null && url.startsWith(ENDPOINT);
    }

    /**
     * Never returns null: the app's own request would only get Reddit's 403. A failure becomes an error response, which
     * the app reports as "Error loading album".
     */
    static NetworkResponse answer(Request<?> request) {
        String url = request.getUrl();
        try {
            String post = handles(url) ? PostPage.postId(url) : null;
            if (post == null) throw new IllegalArgumentException("Unexpected gallery URL: " + url);
            Http.Reply reply = RedditApi.get(Http.NETWORK, PostPage.pageUrl(url, post), HOST, request.getHeaders(),
                    VolleyHook.TIMEOUT_MS);
            if (reply.status != 200) return VolleyHook.response(reply);
            Lookups lookups = new Lookups();
            byte[] listing = listing(reply.body, post, lookups);
            if (lookups.failed) {
                request.setShouldCache(false);
                Log.i(VolleyHook.TAG, "Gallery left uncached after a failed image lookup: " + url);
            }
            return VolleyHook.json(200, listing);
        } catch (Exception error) {
            Log.w(VolleyHook.TAG, "Gallery request failed: " + url, error);
            return VolleyHook.json(502, new byte[0]);
        }
    }

    /** {@link #PROBE}, noting whether a lookup failed. */
    static final class Lookups implements GalleryRepair.Probe {
        boolean failed;

        @Override
        public boolean exists(String url) throws IOException {
            try {
                return PROBE.exists(url);
            } catch (IOException error) {
                failed = true;
                throw error;
            }
        }
    }

    /** The post's listing from its page, with a gallery repaired. */
    static byte[] listing(byte[] page, String post, GalleryRepair.Probe probe) throws JSONException {
        JSONObject listing = PostPage.listing(new JSONArray(new String(page, StandardCharsets.UTF_8)), post);
        JSONObject data = listing.getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        GalleryRepair.repair(data, probe);
        return listing.toString().getBytes(StandardCharsets.UTF_8);
    }
}
