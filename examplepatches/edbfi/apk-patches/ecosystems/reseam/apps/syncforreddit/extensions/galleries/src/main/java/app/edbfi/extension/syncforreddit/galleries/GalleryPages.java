// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.galleries;

import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.reddit.media.ImageProbe;
import app.reseam.runtime.Export;
import java.net.URISyntaxException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Sync's gallery request, sent to the post's page and read back as the listing the app expects. A gallery's images
 * Reddit marks as failed are repaired by {@link GalleryRepair}; without that the app rejects the gallery or shows a
 * blank slide. Volley parses a cached gallery again each time it opens, so the probe remembers the images it found.
 */
public final class GalleryPages {
    // As long as the extension's other requests in Sync wait.
    private static final int PROBE_TIMEOUT_MS = 10_000;
    private static final ImageProbe PROBE = new ImageProbe(PROBE_TIMEOUT_MS, true);

    private GalleryPages() {}

    /** The post's page for the app's gallery URL, or that URL for any other request. */
    @Export
    public static String pageUrl(String appUrl) {
        String post = PostPage.postId(appUrl);
        if (post == null) return appUrl;
        try {
            return PostPage.pageUrl(appUrl, post);
        } catch (URISyntaxException error) {
            return appUrl;
        }
    }

    /**
     * The post's listing from the page the request asked for, with a gallery repaired. Throws for any other request or
     * page. Runs on Volley's threads.
     */
    @Export
    public static String listing(String body, String requestUrl) throws JSONException {
        return listing(body, requestUrl, PROBE);
    }

    static String listing(String body, String requestUrl, GalleryRepair.Probe probe) throws JSONException {
        String post = PostPage.pagePostId(requestUrl);
        if (post == null) throw new JSONException("Not a post page: " + requestUrl);
        JSONObject listing = PostPage.listing(new JSONArray(body), post);
        GalleryRepair.repair(listing.getJSONObject("data").getJSONArray("children").getJSONObject(0)
                .getJSONObject("data"), probe);
        return listing.toString();
    }
}
