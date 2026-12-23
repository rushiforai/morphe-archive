// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.database.Cursor;
import app.edbfi.runtime.syncforreddit.gfycat.GfycatPreviews;
import org.json.JSONObject;

/**
 * Hides Gfycat's previews through {@link GfycatPreviews}, giving it Sync's own check for a Gfycat link, whose call
 * HideGfycatPreviewsPatch.kt writes. Reseam's {@code Gfycat.java} does the same: change both.
 */
public final class Gfycat {
    private static final GfycatPreviews.Links SYNC = link -> isGfycat(link);

    private Gfycat() {}

    /** {@link GfycatPreviews#showsPreview}, asked before Sync adds a preview after a link. */
    public static boolean showsPreview(String link, boolean shows) {
        return GfycatPreviews.showsPreview(SYNC, link, shows);
    }

    /** {@link GfycatPreviews#parsedType}, asked before Sync parses a post's media. */
    public static int parsedType(JSONObject post, int type) {
        return GfycatPreviews.parsedType(SYNC, post, type);
    }

    /** {@link GfycatPreviews#rowType}, in place of the post list's {@code row.getInt(column)}. */
    public static int rowType(Cursor row, int column) {
        return GfycatPreviews.rowType(SYNC, row, column);
    }

    /** {@link GfycatPreviews#type}, for the post model's type getter. */
    public static int type(int type, String link, String preview) {
        return GfycatPreviews.type(SYNC, type, link, preview);
    }

    /** {@link GfycatPreviews#preview}, for the post model's preview getter. */
    public static String preview(int type, String link, String preview) {
        return GfycatPreviews.preview(SYNC, type, link, preview);
    }

    /** Sync's own check, false as built: HideGfycatPreviewsPatch.kt makes it call Sync's. */
    private static boolean isGfycat(String link) {
        return false;
    }
}
