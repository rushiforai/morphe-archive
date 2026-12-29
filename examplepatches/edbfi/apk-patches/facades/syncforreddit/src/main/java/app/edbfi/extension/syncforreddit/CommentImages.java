// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.net.Uri;
import android.widget.TextView;
import app.reseam.runtime.Export;
import org.json.JSONObject;

/**
 * Gives Sync the sizes of images uploaded to comments, so that it draws them as it does a text post's.
 * {@code app.edbfi.behaviour.syncforreddit.media.CommentImages} holds the rules.
 */
public final class CommentImages {
    private CommentImages() {}

    /** Called with a comment's JSON and the HTML Sync made of its text, before it saves that. */
    @Export
    public static String addSizes(JSONObject comment, String html) {
        return app.edbfi.behaviour.syncforreddit.media.CommentImages.addSizes(comment, html);
    }

    /** Called with all HTML Sync is about to show, and its options for that, if any. */
    @Export
    public static String show(Object options, String html) {
        return app.edbfi.behaviour.syncforreddit.media.CommentImages.show(html, options != null && imageWidth(options) > 0 && showsPreviews());
    }

    /** Called in place of {@link Uri#getQueryParameter} for the width of an image Sync is about to draw. */
    @Export
    public static String drawnWidth(Uri link, String name) {
        return app.edbfi.behaviour.syncforreddit.media.CommentImages.drawnWidth(
                link.getQueryParameter(app.edbfi.behaviour.syncforreddit.media.CommentImages.DRAWN_WIDTH), link.getQueryParameter(name));
    }

    /**
     * Called in place of {@link TextView#isLaidOut} once an image has loaded, to drop that condition for the redraw: a
     * text Sync took off the screen and put back isn't "laid out" until its layout changes, and its image stayed blank.
     * Sync has asked whether the text is attached by then, so this holds.
     */
    @Export
    public static boolean canRedraw(TextView text) {
        return text.isAttachedToWindow();
    }

    /** The width the options give images, 0 where Sync shows links alone: the patch makes this read it. */
    @Export
    private static native int imageWidth(Object options);

    /** Sync's "Inline image previews" setting: the patch makes this read it. */
    @Export
    private static native boolean showsPreviews();
}
