// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.Context;
import app.edbfi.runtime.syncforreddit.links.LateLink;
import app.edbfi.runtime.syncforreddit.links.ShareLinkOpener;
import app.reseam.runtime.Export;

/**
 * Opens Reddit share links through {@link ShareLinkOpener}, giving it Sync's own link opener.
 */
public final class ShareLinks {
    private static final LateLink.Opener OPENER = (activity, url) -> openResolved(activity, url);

    private ShareLinks() {}

    /** Called first by Sync's link router: {@link ShareLinkOpener#open}. */
    @Export
    public static boolean open(Context context, String link, String userAgent) {
        return ShareLinkOpener.open(OPENER, Volley::client, context, link, userAgent);
    }

    /** Sync's own link opener: the patch makes it call Sync's. */
    @Export
    private static native void openResolved(Context context, String url);
}
