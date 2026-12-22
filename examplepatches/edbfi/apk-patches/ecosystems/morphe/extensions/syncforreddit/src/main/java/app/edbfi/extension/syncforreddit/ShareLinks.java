// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.Context;
import app.edbfi.runtime.syncforreddit.links.ShareLinkOpener;

/**
 * Opens Reddit share links through {@link ShareLinkOpener}, giving it Sync's own link opener, whose call
 * FixSLinksPatch.kt writes. Reseam's {@code ShareLinks.java} does the same: change both.
 */
public final class ShareLinks {
    private static final ShareLinkOpener.Opener OPENER = (activity, url) -> openResolved(activity, url);

    private ShareLinks() {}

    /** Called first by Sync's link router: {@link ShareLinkOpener#open}. */
    public static boolean open(Context context, String link, String userAgent) {
        return ShareLinkOpener.open(OPENER, context, link, userAgent);
    }

    /** Sync's own link opener, empty as built: FixSLinksPatch.kt makes it call Sync's. */
    private static void openResolved(Context context, String url) {}
}
