// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.media;

import app.edbfi.behaviour.reddit.api.PostPage;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The listing {@code /api/info.json?id=t3_<post>} would answer with, read from the post's own page
 * ({@link PostPage}): Reddit refuses the first (403) and still serves the second.
 */
public final class GalleryListing {
    private GalleryListing() {}

    /**
     * The post's listing from its page, with a gallery repaired through {@code probe} ({@link GalleryRepair}), or as
     * Reddit sent it for a null one. Throws for anything but that post's page.
     */
    public static byte[] read(byte[] page, String post, GalleryRepair.Probe probe) throws JSONException {
        JSONObject listing = PostPage.listing(new JSONArray(new String(page, StandardCharsets.UTF_8)), post);
        if (probe != null) {
            GalleryRepair.repair(listing.getJSONObject("data").getJSONArray("children").getJSONObject(0)
                    .getJSONObject("data"), probe);
        }
        return listing.toString().getBytes(StandardCharsets.UTF_8);
    }
}
