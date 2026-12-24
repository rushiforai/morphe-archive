// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** Enable Sync Ultra's website previews in Sync's image client: the shared runtime's {@code WebsitePreviews}. */
public final class WebsitePreviews {
    private WebsitePreviews() {}

    /** Adds website previews to Sync's image client as it is built. */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews.addTo(builder);
    }
}
