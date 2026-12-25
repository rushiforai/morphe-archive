// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.gfycat;

import org.json.JSONObject;

/**
 * What Sync shows for a Gfycat link, whose site shut down in 2023: a plain link, or Reddit's own preview of it. Sync
 * takes one for a video whose preview is a thumbs.gfycat.com poster or the link itself. Posts it saved that way before
 * the patch stay so until it deletes them, two days after their listing last loaded.
 */
public final class GfycatPreviews {
    /** Sync's own check for a Gfycat link, through the facade's call that the patches fill in. */
    public interface Links {
        /** Whether the link's host ends in gfycat.com and it isn't one of the site's four homepage forms. */
        boolean isGfycat(String link);
    }

    // Sync's type of a plain link. Its parser makes one with a Reddit preview type 9.
    static final int LINK = 3;

    private GfycatPreviews() {}

    /** Whether a link in a comment or post gets a preview after it, for one Sync {@code shows}. */
    public static boolean showsPreview(Links sync, String link, boolean shows) {
        return shows && !sync.isGfycat(link);
    }

    /**
     * The type to parse a post's media as. Sync parses a plain link with Reddit's preview when it has one and without
     * any otherwise. It checks the link with entities decoded, which can't change the host.
     */
    public static int parsedType(Links sync, JSONObject post, int type) {
        return post != null && sync.isGfycat(post.optString("url")) ? LINK : type;
    }
}
