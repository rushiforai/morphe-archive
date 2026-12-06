// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.medialinks;

import android.util.Log;
import app.reseam.runtime.Export;

/**
 * Unwraps Reddit's media viewer links, {@code reddit.com/media?url=<image URL>}, which rif opens as a post.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the rules.
 */
public final class MediaLinks {
    private static final String TAG = "edbfi";

    private MediaLinks() {}

    /** Called first by rif's in-app link opener. Returns the wrapped image URL, or the link unchanged. Never throws. */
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
