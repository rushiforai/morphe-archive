/*
 * Fork addition: the "Cards with like and dislike counts and the comment and save to Watch later buttons"
 * layout of the "Feed card layout" setting. The card model itself is built in FeedCardLayoutPatch.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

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
     * The two counts are one text, like "L:1.2K/D:200". Set to false to drop the "L:" and "D:" and show
     * only the numbers, like "1.2K/200".
     */
    static final boolean COUNT_LABELS = true;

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
     * Longest wait of one card for its counts. The cards of a list are converted one after another, so the
     * waits of all cards together are limited too: {@link #WAIT_BUDGET_MILLIS} in every
     * {@link #WAIT_WINDOW_MILLIS}. The cards after the budget get their counts from the cache, or without
     * counts, and their fetches go on in the background, so they have the counts the next time the list loads.
     * Raise the budget to get the counts of more cards at once, at the price of a slower start of the list.
     */
    private static final long MAX_WAIT_MILLIS = 1500;
    private static final long WAIT_BUDGET_MILLIS = 4000;
    private static final long WAIT_WINDOW_MILLIS = 10_000;

    private static final AtomicLong waitedInWindow = new AtomicLong();
    private static volatile long windowStart;

    /**
     * Counts of the videos that were fetched, kept longer than the 7 minutes of the cache of Return YouTube
     * Dislike, so a video that shows up again (a refresh of the Home feed, another tab) has its counts at once
     * and costs no request. The counts of a video change slowly, so they are good for an hour.
     */
    private static final int MAX_CACHED_COUNTS = 2000;
    private static final long CACHED_COUNTS_MILLIS = 60 * 60 * 1000;
    private static final Map<String, CachedCounts> countsCache = Collections.synchronizedMap(
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedCounts> eldest) {
                    return size() > MAX_CACHED_COUNTS;
                }
            });

    private static final class CachedCounts {
        final Counts counts;
        final long time = System.currentTimeMillis();

        CachedCounts(Counts counts) {
            this.counts = counts;
        }
    }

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
     * @return The one text of the like and the dislike count of a card, such as "L:1.2K/D:200", or null if
     * there is no count. The counts are not separate texts, so nothing is left between them.
     */
    @Nullable
    static String countsLabel(Counts counts) {
        if (counts.like == null && counts.dislike == null) {
            return null;
        }
        StringBuilder label = new StringBuilder();
        if (counts.like != null) {
            label.append(COUNT_LABELS ? "L:" : "").append(counts.like);
        }
        if (counts.dislike != null) {
            if (label.length() > 0) {
                label.append('/');
            }
            label.append(COUNT_LABELS ? "D:" : "").append(counts.dislike);
        }
        return label.toString();
    }

    private static boolean hasDrawable(String name) {
        return ResourceUtils.getDrawableIdentifier(name) != 0;
    }

    /**
     * Like and dislike counts, from the cache of this class, or from Return YouTube Dislike with the cache of
     * the player. A video that is not fetched yet is fetched, and the card waits for it as long as the budget
     * of the waits allows.
     */
    static Counts getCounts(String videoId) {
        try {
            if (!SHOW_COUNTS || !Settings.RYD_ENABLED.get()) {
                return new Counts(null, null);
            }
            CachedCounts cached = countsCache.get(videoId);
            if (cached != null) {
                if (System.currentTimeMillis() - cached.time < CACHED_COUNTS_MILLIS) {
                    return cached.counts;
                }
                countsCache.remove(videoId);
            }
            if (ReturnYouTubeDislikeAPI.isApiCallsPaused()) {
                return new Counts(null, null);
            }
            ReturnYouTubeDislike fetch = ReturnYouTubeDislike.getFetchForVideoId(videoId);
            if (!fetch.fetchCompleted()) {
                final long wait = Utils.isCurrentlyOnMainThread() ? 0 : takeWait();
                if (wait > 0) {
                    final long start = System.currentTimeMillis();
                    RYDVoteData data = fetch.getFetchData(wait);
                    waitedInWindow.addAndGet(System.currentTimeMillis() - start);
                    if (data != null) {
                        return remember(videoId, data);
                    }
                }
                if (!fetch.fetchCompleted()) {
                    // The fetch goes on, and its counts are kept when it completes.
                    Utils.runOnBackgroundThread(() -> {
                        RYDVoteData data = fetch.getFetchData(15_000);
                        if (data != null) {
                            remember(videoId, data);
                        }
                    });
                    return new Counts(null, null);
                }
            }
            RYDVoteData data = fetch.getFetchData(0);
            return data == null ? new Counts(null, null) : remember(videoId, data);
        } catch (Exception ex) {
            Logger.printException(() -> "getCounts failure", ex);
            return new Counts(null, null);
        }
    }

    private static Counts remember(String videoId, RYDVoteData data) {
        Counts counts = new Counts(ReturnYouTubeDislike.formatLikeCount(data.getLikeCount()),
                ReturnYouTubeDislike.formatLikeCount(data.getDislikeCount()));
        countsCache.put(videoId, new CachedCounts(counts));
        return counts;
    }

    /**
     * @return How long this card may wait for its counts, 0 if the budget of the waits of the window is spent.
     */
    private static long takeWait() {
        final long now = System.currentTimeMillis();
        if (now - windowStart > WAIT_WINDOW_MILLIS) {
            windowStart = now;
            waitedInWindow.set(0);
        }
        return Math.max(0, Math.min(MAX_WAIT_MILLIS, WAIT_BUDGET_MILLIS - waitedInWindow.get()));
    }
}
