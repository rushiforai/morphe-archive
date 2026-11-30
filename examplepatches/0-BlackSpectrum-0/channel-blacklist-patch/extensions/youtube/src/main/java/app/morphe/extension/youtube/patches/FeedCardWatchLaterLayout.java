/*
 * Fork addition: the "Cards with like, dislike and save to Watch later buttons" layout of the
 * "Feed card layout" setting. The card model itself is built in FeedCardLayoutPatch.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.returnyoutubedislike.ReturnYouTubeDislike;
import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.returnyoutubedislike.requests.ReturnYouTubeDislikeAPI;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
final class FeedCardWatchLaterLayout {

    /** Status of the like endpoint: like is 0 and no rating is 2. */
    static final int LIKE_STATUS_DISLIKE = 1;

    /**
     * If the menu button of the card is kept but drawn without an icon, so the card has no visible
     * three dot button and the long press menu of the "Feed video actions" patch still finds the button.
     * Set to false to keep the three dot button.
     */
    static final boolean MENU_BUTTON_HIDDEN = true;

    /**
     * Longest wait for the counts of one card. The cards are converted one after another, so the wait
     * is only used for the first cards of a list, and the counts of the other cards are fetched in the
     * background and shown the next time the list is loaded.
     */
    private static final long MAX_WAIT_MILLIS = 400;
    private static final int MAX_WAITING_CARDS = 8;
    private static final long WAIT_WINDOW_MILLIS = 15_000;

    private static final AtomicInteger waitsInWindow = new AtomicInteger();
    private static volatile long windowStart;

    static final class Counts {
        @Nullable
        final String like;
        @Nullable
        final String dislike;

        Counts(@Nullable String like, @Nullable String dislike) {
            this.like = like;
            this.dislike = dislike;
        }
    }

    /**
     * @return Icons of the like, liked, comment, save and saved buttons,
     * or null to keep the icons of the other layouts.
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
        // The clock is the icon of the Save to Watch later item of the menus, and the check mark shows the
        // video is saved.
        if (!hasDrawable("yt_outline_clock_black_24") || !hasDrawable("yt_outline_check_black_24")) {
            return null;
        }
        return new String[]{like, liked, comment, "yt_outline_clock_black_24", "yt_outline_check_black_24"};
    }

    static String getDislikeIcon() {
        return hasDrawable("yt_delhi_thumbs_down_not_filled_24dp")
                ? "yt_delhi_thumbs_down_not_filled_24dp" : "yt_outline_thumb_down_black_24";
    }

    private static boolean hasDrawable(String name) {
        return ResourceUtils.getDrawableIdentifier(name) != 0;
    }

    /**
     * Counts of the like and dislike buttons, from Return YouTube Dislike with the cache of the player.
     * A video that is not fetched yet is fetched in the background, without the counts of this card.
     */
    static Counts getCounts(String videoId) {
        try {
            if (!Settings.RYD_ENABLED.get() || ReturnYouTubeDislikeAPI.isApiCallsPaused()) {
                return new Counts(null, null);
            }
            ReturnYouTubeDislike fetch = ReturnYouTubeDislike.getFetchForVideoId(videoId);
            long wait = 0;
            if (!fetch.fetchCompleted() && !Utils.isCurrentlyOnMainThread() && takeWait()) {
                wait = MAX_WAIT_MILLIS;
            }
            RYDVoteData data = fetch.fetchCompleted() || wait > 0 ? fetch.getFetchData(wait) : null;
            if (data == null) {
                return new Counts(null, null);
            }
            return new Counts(ReturnYouTubeDislike.formatLikeCount(data.getLikeCount()),
                    ReturnYouTubeDislike.formatLikeCount(data.getDislikeCount()));
        } catch (Exception ex) {
            Logger.printException(() -> "getCounts failure", ex);
            return new Counts(null, null);
        }
    }

    private static boolean takeWait() {
        final long now = System.currentTimeMillis();
        if (now - windowStart > WAIT_WINDOW_MILLIS) {
            windowStart = now;
            waitsInWindow.set(0);
        }
        return waitsInWindow.incrementAndGet() <= MAX_WAITING_CARDS;
    }
}
