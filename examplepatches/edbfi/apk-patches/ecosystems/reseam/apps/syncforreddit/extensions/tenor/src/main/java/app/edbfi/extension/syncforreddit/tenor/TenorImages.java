// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.tenor;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** Fix Tenor previews' part of Sync's image client: the shared runtime's {@code TenorImages}. */
public final class TenorImages {
    private TenorImages() {}

    /** Adds Tenor previews to Sync's image client as it is built, on both of its paths (with and without DNS over HTTPS). */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        app.edbfi.runtime.syncforreddit.tenor.TenorImages.addTo(builder);
    }
}
