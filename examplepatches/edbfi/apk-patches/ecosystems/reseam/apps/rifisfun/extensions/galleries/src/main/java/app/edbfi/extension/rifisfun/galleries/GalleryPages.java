// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.galleries;

import android.net.Uri;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.reseam.runtime.Export;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * rif's gallery and inline-video requests, sent to the post's page and read back as the listing rif expects. A
 * gallery's images Reddit marks as failed are repaired by {@link GalleryRepair}.
 */
public final class GalleryPages {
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
        return new ByteArrayInputStream(listing(readAll(body), requestUrl, ImageProbe.INSTANCE));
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

    static byte[] readAll(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int count; (count = input.read(buffer)) != -1; ) output.write(buffer, 0, count);
        return output.toByteArray();
    }
}
