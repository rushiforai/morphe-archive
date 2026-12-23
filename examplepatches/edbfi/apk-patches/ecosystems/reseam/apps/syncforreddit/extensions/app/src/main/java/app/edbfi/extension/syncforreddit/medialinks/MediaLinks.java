// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.medialinks;

import android.util.Log;
import app.reseam.runtime.Export;

/**
 * Unwraps Reddit's media viewer links ({@code reddit.com/media?url=<image or video URL>}) and video player links
 * ({@code reddit.com/link/<id>/video/<media ID>/player}), which Sync opens in a browser tab or fails to load as
 * media.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the rules.
 */
public final class MediaLinks {
    private static final String TAG = "edbfi";

    private MediaLinks() {}

    /** Called first by Sync's link router. Returns the image or video URL, or the link unchanged. Never throws. */
    @Export
    public static String unwrap(String url) {
        try {
            return app.edbfi.behaviour.reddit.links.MediaLinks.unwrap(url);
        } catch (RuntimeException error) {
            Log.w(TAG, "Fix media links failed", error);
            return url;
        }
    }
}
