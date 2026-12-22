// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.websitepreviews;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** Enable Sync Ultra's website previews in Sync's image client: the shared runtime's {@code WebsitePreviews}. */
public final class WebsitePreviews {
    private WebsitePreviews() {}

    /**
     * Adds website previews to Sync's image client as it is built, on both of its paths (with and without DNS over
     * HTTPS), with a check of each hop and of each name's addresses.
     */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews.addTo(builder);
    }
}
