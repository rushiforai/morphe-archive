// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.imageserver;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/**
 * The last of what patches add to Sync's image client: the shared runtime's {@code ImageServer}, which fails the image
 * server links no other part answered. Fix Imgur sends an album preview without a cover here too, and remembers its own
 * failed lookups: its no-cover link, Imgur.NO_COVER (shared/imgur) and COVER_PROXY in FixImgurPatch.kt start with the
 * runtime's ImageServer.PREFIX, so keep the three in step.
 */
public final class ImageServer {
    private ImageServer() {}

    /** Adds this to Sync's image client as it is built, after every other part. */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        app.edbfi.runtime.syncforreddit.imageserver.ImageServer.addTo(builder);
    }
}
