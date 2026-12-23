// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.gfycat;

import android.database.Cursor;
import org.json.JSONObject;

/**
 * What Sync shows for a Gfycat link, whose site shut down in 2023: a plain link, or Reddit's own preview of it. Sync
 * takes one for a video whose preview is a thumbs.gfycat.com poster or the link itself, both Gfycat links, so neither
 * is a preview. A refresh keeps a saved post's type when the new one is a plain link's, and its preview when there is no
 * new one, so posts saved before the patch are corrected as they are read.
 */
public final class GfycatPreviews {
    /** Sync's own check for a Gfycat link, through the call the patches give each edition's extension. */
    public interface Links {
        /** Whether the link's host ends in gfycat.com and it isn't one of the site's four homepage forms. */
        boolean isGfycat(String link);
    }

    // Sync's post types. Its parser makes a plain link with a Reddit preview the last.
    static final int LINK = 3;
    static final int VIDEO = 4;
    static final int LINK_WITH_PREVIEW = 9;

    private static final String NAME = "gfycat";

    private GfycatPreviews() {}

    /** Whether a link in a comment or post gets a preview after it, for one Sync {@code shows}. */
    public static boolean showsPreview(Links sync, String link, boolean shows) {
        return shows && !isGfycat(sync, link);
    }

    /**
     * The type to parse a post's media as. Sync parses a plain link with Reddit's preview when it has one and without
     * any otherwise. It checks the link with entities decoded, which can't change the host.
     */
    public static int parsedType(Links sync, JSONObject post, int type) {
        return post != null && isGfycat(sync, post.optString("url")) ? LINK : type;
    }

    /**
     * The type in {@code column} of the post list's row, which picks the post's holder. Only the types Sync gives a
     * holder with an image need correcting here.
     */
    public static int rowType(Links sync, Cursor row, int column) {
        int type = row.getInt(column);
        if (type != VIDEO && type != LINK_WITH_PREVIEW) return type;
        if (!isGfycat(sync, text(row, "raw_url"))) return type;
        return linkType(sync, text(row, "preview_url"));
    }

    /** The type of a post read from a saved row, given its link and saved preview. */
    public static int type(Links sync, int type, String link, String preview) {
        return mayBeGfycat(type) && isGfycat(sync, link) ? linkType(sync, preview) : type;
    }

    /** The preview of a post read from a saved row, or null for a Gfycat post saved with one of Sync's own. */
    public static String preview(Links sync, int type, String link, String preview) {
        return mayBeGfycat(type) && isGfycat(sync, preview) && isGfycat(sync, link) ? null : preview;
    }

    private static int linkType(Links sync, String preview) {
        return preview == null || preview.isEmpty() || isGfycat(sync, preview) ? LINK : LINK_WITH_PREVIEW;
    }

    /**
     * Whether Sync saves Gfycat posts with this type. Marking a post as a spoiler in Sync makes it a plain link and
     * leaves its preview.
     */
    private static boolean mayBeGfycat(int type) {
        return type == LINK || type == VIDEO || type == LINK_WITH_PREVIEW;
    }

    /**
     * Sync's check, asked only about links that could pass it: it parses the link as a URI, and the post list reads
     * every post's type and preview many times on the main thread. Sync completes a host without a dot, so "gfycat"
     * alone passes too.
     */
    private static boolean isGfycat(Links sync, String link) {
        if (link == null) return false;
        for (int at = 0, last = link.length() - NAME.length(); at <= last; at++) {
            char first = link.charAt(at);
            if ((first == 'g' || first == 'G') && link.regionMatches(true, at, NAME, 0, NAME.length())) return sync.isGfycat(link);
        }
        return false;
    }

    private static String text(Cursor row, String name) {
        int column = row.getColumnIndex(name);
        return column < 0 ? null : row.getString(column);
    }
}
