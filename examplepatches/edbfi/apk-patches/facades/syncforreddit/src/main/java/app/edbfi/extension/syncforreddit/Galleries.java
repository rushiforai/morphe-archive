// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.network.GalleryResponse;
import app.edbfi.runtime.syncforreddit.network.SyncHttp;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;

/** Sync's gallery request, sent to the post's page and read back as the listing Sync expects: {@link GalleryResponse}. */
public final class Galleries {
    private static final GalleryResponse GALLERY = new GalleryResponse(new SyncHttp(Volley::client));

    private Galleries() {}

    /** Changes the URL Sync builds for a gallery, also its cache key: {@link GalleryResponse#pageUrl}. */
    @Export
    public static String pageUrl(String url) {
        return GalleryResponse.pageUrl(url);
    }

    /** Called first by Sync's gallery parser with the response it reads: {@link GalleryResponse#read}. */
    @Export
    public static NetworkResponse read(Request<?> request, NetworkResponse response) {
        return GALLERY.read(request, response);
    }
}
