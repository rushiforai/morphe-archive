/*
 * Fork addition: the "Cards with comment and save buttons" layout of the "Feed card layout" setting.
 * The card model itself is changed in FeedCardLayoutPatch, and FeedCardTopCorners rounds the top of its cards.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ResourceUtils;

@SuppressWarnings("unused")
final class FeedCardWatchLaterLayout {

    /**
     * @return Icons of the like, liked (both not shown by this layout), comment, save and saved buttons,
     * or null to keep the icons of the other layouts. The save button has the clock of the
     * "Save to Watch later" item of the menus, and a check mark while the video is saved.
     */
    @Nullable
    static String[] getIcons() {
        final String like;
        final String liked;
        if (hasDrawable("yt_delhi_thumbs_up_not_filled_24dp") && hasDrawable("yt_delhi_thumbs_up_filled_24dp")) {
            like = "yt_delhi_thumbs_up_not_filled_24dp";
            liked = "yt_delhi_thumbs_up_filled_24dp";
        } else {
            like = "yt_outline_thumb_up_black_24";
            liked = "yt_fill_thumb_up_black_24";
        }
        final String comment = hasDrawable("yt_delhi_comment_24dp")
                ? "yt_delhi_comment_24dp" : "yt_outline_message_bubble_left_black_24";
        if (!hasDrawable("yt_outline_clock_black_24") || !hasDrawable("yt_outline_check_black_24")) {
            return null;
        }
        return new String[]{like, liked, comment, "yt_outline_clock_black_24", "yt_outline_check_black_24"};
    }

    private static boolean hasDrawable(String name) {
        return ResourceUtils.getDrawableIdentifier(name) != 0;
    }
}
