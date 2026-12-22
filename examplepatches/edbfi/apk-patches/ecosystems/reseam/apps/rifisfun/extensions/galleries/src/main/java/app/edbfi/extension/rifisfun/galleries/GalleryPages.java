// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.galleries;

import android.net.Uri;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import app.edbfi.runtime.reddit.media.ImageProbe;
import app.reseam.runtime.Export;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * rif's gallery, inline-video and post lookups, sent to the post's page and read back as the listing rif expects. In
 * the gallery viewer, images Reddit marks as failed are repaired by {@link GalleryRepair}. rif parses each answer
 * once, so the probe remembers nothing.
 */
public final class GalleryPages {
    // As long as rif's own requests wait.
    private static final int PROBE_TIMEOUT_MS = 20_000;
    private static final ImageProbe PROBE = new ImageProbe(PROBE_TIMEOUT_MS, false);

    private GalleryPages() {}

    /** The post's page for a request for one post, or the app's URI for any other request. */
    @Export
    public static Uri pageUri(Uri app) {
        if (app == null) return null;
        String url = app.toString();
        String post = PostPage.postId(url);
        if (post == null) return app;
        try {
            return Uri.parse(PostPage.pageUrl(url, post));
        } catch (URISyntaxException error) {
            return app;
        }
    }

    /** The post's listing from the page the loader asked for. Fails for any other request or page. */
    @Export
    public static InputStream listing(InputStream body, Uri request) throws IOException {
        String requestUrl = request == null ? null : request.toString();
        // Check the request before reading a body it can't be the page for.
        if (PostPage.pagePostId(requestUrl) == null) throw new IOException("Not a post page: " + requestUrl);
        return new ByteArrayInputStream(listing(readAll(body), requestUrl));
    }

    /** As {@link #listing(InputStream, Uri)}, with a gallery repaired. */
    @Export
    public static InputStream galleryListing(InputStream body, Uri request) throws IOException {
        String requestUrl = request == null ? null : request.toString();
        if (PostPage.pagePostId(requestUrl) == null) throw new IOException("Not a post page: " + requestUrl);
        return new ByteArrayInputStream(listing(readAll(body), requestUrl, PROBE));
    }

    /** As {@link #listing(InputStream, Uri)} for a request for one post. Any other request's answer is unchanged. */
    @Export
    public static InputStream thingsListing(InputStream body, Uri request) throws IOException {
        return things(body, request == null ? null : request.toString());
    }

    static InputStream things(InputStream body, String requestUrl) throws IOException {
        if (PostPage.pagePostId(requestUrl) == null) return body;
        return new ByteArrayInputStream(listing(readAll(body), requestUrl));
    }

    static byte[] listing(byte[] body, String requestUrl) throws IOException {
        return listing(body, requestUrl, null);
    }

    /** The listing, with a gallery repaired through {@code probe}, or as it is for none. */
    static byte[] listing(byte[] body, String requestUrl, GalleryRepair.Probe probe) throws IOException {
        String post = PostPage.pagePostId(requestUrl);
        if (post == null) throw new IOException("Not a post page: " + requestUrl);
        try {
            JSONArray page = new JSONArray(new String(body, StandardCharsets.UTF_8));
            JSONObject listing = PostPage.listing(page, post);
            if (probe != null) {
                GalleryRepair.repair(listing.getJSONObject("data").getJSONArray("children").getJSONObject(0)
                        .getJSONObject("data"), probe);
            }
            return listing.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException error) {
            throw new IOException("Unexpected page for post " + post, error);
        }
    }

    /** The page, up to the size a Reddit page may have. */
    static byte[] readAll(InputStream input) throws IOException {
        return Http.read(input, RedditApi.MAX_BYTES);
    }
}
