// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.util.Log;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Answers the app's gallery request, {@code GET /api/info.json?id=t3_<post>}, which Reddit refuses this client (403),
 * from the post's own page {@code /comments/<post>}, which it still serves. The page's first element is the same
 * listing, holding the post with its {@code gallery_data} and {@code media_metadata}. A gallery's images Reddit marks
 * as failed are repaired by {@link GalleryRepair}; without that the app rejects the gallery or shows a blank slide.
 */
public final class Galleries {
    private static final String ENDPOINT = "https://oauth.reddit.com/api/info.json?id=t3_";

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
            Http.Reply reply = Http.send("GET", PostPage.pageUrl(url, post), request.getHeaders(), null, true);
            if (reply.status != 200) return VolleyHook.response(reply);
            return VolleyHook.json(200, listing(reply.body, post, Galleries::headOk));
        } catch (Exception error) {
            Log.w(VolleyHook.TAG, "Gallery request failed: " + url, error);
            return VolleyHook.json(502, new byte[0]);
        }
    }

    /** The post's listing from its page, with a gallery repaired. */
    static byte[] listing(byte[] page, String post, GalleryRepair.Probe probe) throws JSONException {
        JSONObject listing = PostPage.listing(new JSONArray(new String(page, StandardCharsets.UTF_8)), post);
        JSONObject data = listing.getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        GalleryRepair.repair(data, probe);
        return listing.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** i.redd.it answers a missing image with 404 and a placeholder image, and an existing one with 200. */
    private static boolean headOk(String url) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", Http.systemUserAgent());
        headers.put("Accept", "image/*");
        try {
            return Http.send("HEAD", url, headers, null, false).status == 200;
        } catch (IOException error) {
            Log.w(VolleyHook.TAG, "Gallery image lookup failed: " + url, error);
            throw error;
        }
    }
}
