// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.tenor.TenorImages;

/**
 * Thumbnails for Tenor links in comments and posts, which the app loaded from its developer's image server. The shared
 * runtime's {@link TenorImages} answers them; this is its switch, which {@link ImageServer#build} reads.
 */
public final class Tenor {
    private Tenor() {}

    /** Turned on by the "Fix Tenor previews" patch. */
    public static boolean isEnabled() {
        return false;
    }
}
