// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.sharelinks;

import android.content.Context;
import app.edbfi.runtime.syncforreddit.links.ShareLinkOpener;
import app.reseam.runtime.Export;

/**
 * Opens Reddit share links through {@link ShareLinkOpener}, giving it Sync's own link opener, whose call
 * FixShareLinksPatch.kt writes. Morphe's {@code ShareLinks.java} does the same: change both.
 */
public final class ShareLinks {
    private static final ShareLinkOpener.Opener OPENER = (activity, url) -> openResolved(activity, url);

    private ShareLinks() {}

    /** Called first by Sync's link router: {@link ShareLinkOpener#open}. */
    @Export
    public static boolean resolve(Context context, String link, String userAgent) {
        return ShareLinkOpener.open(OPENER, context, link, userAgent);
    }

    /** Sync's own link opener: FixShareLinksPatch.kt writes its body. */
    @Export
    private static native void openResolved(Context context, String url);
}
