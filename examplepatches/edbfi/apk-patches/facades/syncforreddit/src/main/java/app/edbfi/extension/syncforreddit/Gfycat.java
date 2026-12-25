// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.gfycat.GfycatPreviews;
import app.reseam.runtime.Export;
import org.json.JSONObject;

/** Hides Gfycat's previews through {@link GfycatPreviews}, giving it Sync's own check for a Gfycat link. */
public final class Gfycat {
    private static final GfycatPreviews.Links SYNC = link -> isGfycat(link);

    private Gfycat() {}

    /** {@link GfycatPreviews#showsPreview}, asked before Sync adds a preview after a link. */
    @Export
    public static boolean showsPreview(String link, boolean shows) {
        return GfycatPreviews.showsPreview(SYNC, link, shows);
    }

    /** {@link GfycatPreviews#parsedType}, asked before Sync parses a post's media. */
    @Export
    public static int parsedType(JSONObject post, int type) {
        return GfycatPreviews.parsedType(SYNC, post, type);
    }

    /** Sync's own check: the patch makes it call Sync's. */
    @Export
    private static native boolean isGfycat(String link);
}
