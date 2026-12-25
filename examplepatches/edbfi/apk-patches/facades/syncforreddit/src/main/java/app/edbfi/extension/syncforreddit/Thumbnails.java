// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.reseam.runtime.Export;

/** Reddit escapes {@code &} as {@code &amp;} in listing thumbnail URLs, which then answer 403. */
public final class Thumbnails {
    private Thumbnails() {}

    /** The thumbnail URL Sync reads from a listing, decoded. */
    @Export
    public static String decode(String url) {
        return url.replace("&amp;", "&");
    }
}
