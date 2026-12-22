// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.tenor.TenorImages;
import okhttp3.OkHttpClient;

/**
 * Builds the app's image client with what patches add, after the app's own interceptor. The app loads previews of
 * some links in comments and posts (Imgur albums, Tenor, Gfycat, website previews) from its developer's image server,
 * which refuses links it hasn't cached (401). Imgur album and Tenor previews come from Imgur and Tenor instead, and
 * website previews from the linked page itself; every other preview fails on the phone, so the image client no longer
 * sends the links people scroll past to that server.
 */
public final class ImageServer {
    // Imgur.ALBUM_PREVIEW, which ImgurAlbumPreviews answers, starts with this.
    static final String PREFIX = app.edbfi.runtime.syncforreddit.imageserver.ImageServer.PREFIX;

    private ImageServer() {}

    /**
     * Replaces the app's {@code build()} of its image client: adds the parts of the fixes that are on (Morphe's own
     * Imgur album previews, then Tenor and website previews in Reseam's order), then the runtime's {@code ImageServer},
     * which fails the image server links none of them answered.
     */
    public static OkHttpClient build(OkHttpClient.Builder builder) {
        if (Imgur.isEnabled()) builder.addInterceptor(new ImgurAlbumPreviews(Imgur.COVERS));
        if (Tenor.isEnabled()) TenorImages.addTo(builder);
        if (WebsitePreviews.isEnabled()) app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews.addTo(builder);
        app.edbfi.runtime.syncforreddit.imageserver.ImageServer.addTo(builder);
        return builder.build();
    }
}
