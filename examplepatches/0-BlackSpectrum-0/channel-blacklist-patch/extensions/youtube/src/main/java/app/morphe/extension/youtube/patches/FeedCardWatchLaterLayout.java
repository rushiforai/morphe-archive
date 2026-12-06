/*
 * Fork addition: the "Cards with like and dislike counts and the comment and save to Watch later buttons"
 * layout of the "Feed card layout" setting. The card model itself is built in FeedCardLayoutPatch.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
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

    /**
     * If the three dot button is removed from the cards, which gives the channel, the views and the date
     * the room of the button. The long press menu of the "Feed video actions" patch then runs the command
     * of the removed button, see {@link #isMenuRemoved()}. Set to false to keep the three dot button.
     */
    static final boolean MENU_BUTTON_HIDDEN = true;

    /**
     * If the like and dislike counts are shown (they need Return YouTube Dislike). The layout has no like and
     * dislike buttons: the counts are plain texts in the row of the comment and save buttons.
     */
    static final boolean SHOW_COUNTS = true;

    /**
     * Set to true to put a thumb symbol before each count, to tell the like count from the dislike count.
     * With false (the default) the row shows only the two numbers, the like count first.
     */
    static final boolean COUNT_SYMBOLS = false;

    /** Commands of the menus of the videos of the cards, whose menu button was removed. */
    private static final int MAX_MENUS = 500;
    private static final Map<String, byte[]> menuCommands = Collections.synchronizedMap(
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
                    return size() > MAX_MENUS;
                }
            });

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
     * @return If the cards of the layout have no three dot button. The button is kept if the long press menu
     * is off, because the long press is the way to the menu of a card without the button.
     */
    static boolean isMenuRemoved() {
        return MENU_BUTTON_HIDDEN && FeedVideoActionsPatch.isPatchIncluded()
                && Settings.FEED_LONG_PRESS_MENU.get();
    }

    /**
     * Remembers the menu command of a video whose card has no menu button.
     */
    static void rememberMenu(String videoId, byte[] menuCommand) {
        menuCommands.put(videoId, menuCommand);
    }

    /**
     * @return The command that opens the menu of the video of a card without a menu button, or null.
     */
    @Nullable
    static byte[] getMenu(String videoId) {
        return menuCommands.get(videoId);
    }

    /**
     * @return Icons of the like, liked (not used by this layout), comment, save and saved buttons,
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

    /**
     * @return The text of the like count of a card, or null if there is no count.
     */
    @Nullable
    static String likeLabel(@Nullable String count) {
        return count == null ? null : (COUNT_SYMBOLS ? "\uD83D\uDC4D " : "") + count;
    }

    /**
     * @return The text of the dislike count of a card, or null if there is no count.
     */
    @Nullable
    static String dislikeLabel(@Nullable String count) {
        return count == null ? null : (COUNT_SYMBOLS ? "\uD83D\uDC4E " : "") + count;
    }

    private static boolean hasDrawable(String name) {
        return ResourceUtils.getDrawableIdentifier(name) != 0;
    }

    /**
     * Like and dislike counts, from Return YouTube Dislike with the cache of the player.
     * A video that is not fetched yet is fetched in the background, without the counts of this card.
     */
    static Counts getCounts(String videoId) {
        try {
            if (!SHOW_COUNTS || !Settings.RYD_ENABLED.get() || ReturnYouTubeDislikeAPI.isApiCallsPaused()) {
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
