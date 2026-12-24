// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.media.PostListings;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.io.InputStream;

/** Called where rif's loaders build their request for one post and parse the reply. */
public final class Galleries {
    private Galleries() {}

    @Export
    public static Uri pageUri(Uri app) {
        return PostListings.pageUri(app);
    }

    @Export
    public static InputStream listing(InputStream body, Uri request) throws IOException {
        return PostListings.read(body, request, false);
    }

    @Export
    public static InputStream galleryListing(InputStream body, Uri request) throws IOException {
        return PostListings.read(body, request, true);
    }
}
