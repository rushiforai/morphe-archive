// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.tenor.TenorImages;
import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** Fix Tenor previews' part of Sync's image client: the shared runtime's {@link TenorImages}. */
public final class Tenor {
    private Tenor() {}

    /** Adds Tenor previews to Sync's image client as it is built: {@link TenorImages#addTo}. */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        TenorImages.addTo(builder, Volley::client);
    }
}
