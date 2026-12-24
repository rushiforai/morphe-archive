// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.media;

import android.net.Uri;
import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryListing;
import app.edbfi.runtime.reddit.api.RedditApi;
import app.edbfi.runtime.reddit.media.ImageProbe;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.json.JSONException;

/**
 * rif reads a post page as a listing. Its loaders keep the page's URI until they parse the reply. Only its gallery
 * viewer needs to wait for image lookups.
 */
public final class PostListings {
    // Match rif's timeout. Each page is read once so the probe needs no cache.
    private static final ImageProbe IMAGES = new ImageProbe(Http.NETWORK, 20_000, false);

    private PostListings() {}

    /** The page to request for one post. Every other request stays rif's. */
    public static Uri pageUri(Uri app) {
        if (app == null) return null;
        PostPage page = PostPage.fromInfo(app.toString());
        return page == null ? app : Uri.parse(page.url);
    }

    /** The listing in a reply to {@link #pageUri}'s page. The reply to any other request stays as it is. */
    public static InputStream read(InputStream body, Uri request, boolean viewer) throws IOException {
        return read(body, request.toString(), viewer);
    }

    static InputStream read(InputStream body, String request, boolean viewer) throws IOException {
        String post = PostPage.pagePostId(request);
        if (post == null) return body;
        try {
            byte[] page = Http.read(body, RedditApi.MAX_BYTES);
            return new ByteArrayInputStream(GalleryListing.read(page, post, viewer ? IMAGES.lookup() : null));
        } catch (IOException error) {
            Log.w("edbfi", "Failed to read post " + post, error);
            throw error;
        } catch (JSONException error) {
            Log.w("edbfi", "Unexpected page for post " + post, error);
            throw new IOException("Unexpected page for post " + post, error);
        }
    }
}
