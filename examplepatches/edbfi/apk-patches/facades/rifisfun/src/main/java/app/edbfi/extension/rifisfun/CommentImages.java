// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.content.Context;
import android.widget.TextView;
import app.edbfi.runtime.rifisfun.media.CommentText;
import app.reseam.runtime.Export;

/** "Show images in comments", all in {@link CommentText}. */
public final class CommentImages {
    private CommentImages() {}

    /** Called in place of {@code TextView.setText} where rif puts a comment's body in its row: {@link CommentText#set}. */
    @Export
    public static void setText(TextView view, CharSequence text) {
        CommentText.set(view, text, () -> showsThumbnails(view.getContext()));
    }

    /** The patch makes this call rif's check of its "Show thumbnails" setting: always, on Wi-Fi or never. */
    @Export
    private static native boolean showsThumbnails(Context context);
}
