/*
 * Fork addition: the "Cards with like and dislike counts, comment and save buttons" layout of the
 * "Feed card layout" setting. The card model itself is changed in FeedCardLayoutPatch.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.requests.Requester;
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
     * dislike buttons: the counts are one plain text in the row of the comment and save buttons.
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
     * How long the cards of one load of a list wait for their counts. The elements of a feed are converted on the
     * main thread, so a card can only wait a little, or the feed would freeze: up to
     * {@link #MAIN_MAX_WAIT_MILLIS} for one card, and {@link #MAIN_WAIT_DEADLINE_MILLIS} for all the cards of a load.
     * Off the main thread the waits are {@link #MAX_WAIT_MILLIS} and {@link #WAIT_DEADLINE_MILLIS}.
     * The cards of a load share one deadline, counted from the first wait of the load. The cards after the deadline
     * get their counts from the cache, or no counts, and their lookups go on in the background, so they have the
     * counts the next time the list loads. A new load starts when no card waited for {@link #LOAD_GAP_MILLIS},
     * or after {@link #LOAD_MAX_MILLIS}.
     * Raise the deadline to get the counts of more cards at once, at the price of a slower start of the list.
     */
    private static final long MAIN_MAX_WAIT_MILLIS = 600;
    private static final long MAIN_WAIT_DEADLINE_MILLIS = 2500;
    private static final long MAX_WAIT_MILLIS = 3000;
    private static final long WAIT_DEADLINE_MILLIS = 5000;
    private static final long LOAD_GAP_MILLIS = 2000;
    private static final long LOAD_MAX_MILLIS = 15_000;

    private static long loadStart;
    private static long lastWait;

    /**
     * The counts are asked from Return YouTube Dislike by this class, and not through the player's fetch of
     * the extension: that fetch stops all requests for 2 minutes after one failed request (even a video that
     * Return YouTube Dislike does not know), and keeps a failed request for 3 minutes, so one bad answer left
     * the other cards of the list without counts and a refresh did not ask again. Here a video that fails
     * or that has no data only affects itself. The requests stop for 10 minutes if the service limits them,
     * as the extension does, and for 1 minute after 3 failed requests in a row.
     */
    private static final String VOTES_URL = "https://returnyoutubedislikeapi.com/votes?videoId=";
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final int HTTP_NOT_FOUND = 404;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_RATE_LIMIT = 429;
    private static final long RATE_LIMIT_PAUSE_MILLIS = 10 * 60 * 1000;
    private static final long FAILURES_PAUSE_MILLIS = 60 * 1000;
    private static final int FAILURES_BEFORE_PAUSE = 3;
    private static volatile long pausedUntil;
    private static volatile int failuresInRow;

    /**
     * Counts of the videos that were looked up. Counts that are known are kept for an hour, so a video that
     * shows up again (a refresh of the Home feed, another tab) has its counts at once and costs no request.
     * A video without data is not asked again for 5 minutes, and a lookup that failed for 15 seconds.
     */
    private static final int MAX_CACHED_COUNTS = 2000;
    private static final long CACHED_COUNTS_MILLIS = 60 * 60 * 1000;
    private static final long NO_DATA_MILLIS = 5 * 60 * 1000;
    private static final long FAILED_MILLIS = 15 * 1000;
    private static final Map<String, CachedCounts> countsCache = Collections.synchronizedMap(
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedCounts> eldest) {
                    return size() > MAX_CACHED_COUNTS;
                }
            });

    /** Lookups that are running, so the cards of one video wait for the same request. */
    private static final Map<String, Future<Counts>> lookups = new ConcurrentHashMap<>();

    private static final Counts UNKNOWN = new Counts(null, null);

    private static final class CachedCounts {
        final Counts counts;
        final long expires;

        CachedCounts(Counts counts, long lifeMillis) {
            this.counts = counts;
            this.expires = System.currentTimeMillis() + lifeMillis;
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

    /**
     * @return The one text of the like and the dislike count of a card, such as "L:1.2K/D:200", or "L:1.2K"
     * if the dislike count is not known, or null if there is no count. The counts are not separate texts,
     * so nothing is left between them.
     */
    @Nullable
    static String countsLabel(Counts counts) {
        if (counts.like == null) {
            return null;
        }
        StringBuilder label = new StringBuilder();
        label.append(COUNT_LABELS ? "L:" : "").append(counts.like);
        if (counts.dislike != null) {
            label.append('/').append(COUNT_LABELS ? "D:" : "").append(counts.dislike);
        }
        return label.toString();
    }

    /**
     * Like and dislike counts, from the cache of this class, or from Return YouTube Dislike. A video that is
     * not looked up yet is looked up, and the card waits for it as long as the deadline of the load allows.
     * The like count is the one that counts: without it (no data, a count of 0, a failed lookup) there are no
     * counts at all, never a "0", and the dislike count is left out if it is not known.
     */
    static Counts getCounts(String videoId) {
        try {
            if (!SHOW_COUNTS || !Settings.RYD_ENABLED.get() || !VIDEO_ID.matcher(videoId).matches()) {
                return UNKNOWN;
            }
            CachedCounts cached = countsCache.get(videoId);
            if (cached != null) {
                if (System.currentTimeMillis() < cached.expires) {
                    return cached.counts;
                }
                countsCache.remove(videoId);
            }

            Future<Counts> lookup = lookups.get(videoId);
            if (lookup == null) {
                // A video that was played already has its votes in the cache of the player.
                ReturnYouTubeDislike played = ReturnYouTubeDislike.getFetchForVideoIdOrNull(videoId);
                RYDVoteData playedData = played != null && played.fetchCompleted() ? played.getFetchData(0) : null;
                if (playedData != null) {
                    return remember(videoId, toCounts(playedData));
                }
                if (isPaused()) {
                    return UNKNOWN;
                }
                if (lookups.size() > 300) {
                    lookups.values().removeIf(Future::isDone);
                }
                lookup = lookups.computeIfAbsent(videoId,
                        id -> Utils.submitOnBackgroundThread(() -> lookup(id)));
            }

            if (lookup.isDone()) {
                lookups.remove(videoId, lookup);
                return lookup.get();
            }
            final long wait = takeWait(Utils.isCurrentlyOnMainThread());
            if (wait > 0) {
                try {
                    return lookup.get(wait, TimeUnit.MILLISECONDS);
                } catch (TimeoutException ex) {
                    // The lookup goes on, and its counts are kept when it completes.
                }
            }
            return UNKNOWN;
        } catch (Exception ex) {
            Logger.printException(() -> "getCounts failure", ex);
            return UNKNOWN;
        }
    }

    /**
     * Runs off the main thread. Keeps its result in the cache, so the card that waited for it too long
     * has it the next time.
     */
    private static Counts lookup(String videoId) {
        try {
            RYDVoteData data = fetchVotes(videoId);
            failuresInRow = 0;
            return remember(videoId, data == null ? UNKNOWN : toCounts(data));
        } catch (Exception ex) {
            Logger.printDebug(() -> "Counts lookup failed: " + videoId + " " + ex);
            if (++failuresInRow >= FAILURES_BEFORE_PAUSE) {
                failuresInRow = 0;
                pausedUntil = System.currentTimeMillis() + FAILURES_PAUSE_MILLIS;
            }
            countsCache.put(videoId, new CachedCounts(UNKNOWN, FAILED_MILLIS));
            return UNKNOWN;
        }
    }

    /**
     * @return The votes of the video, or null if Return YouTube Dislike has no data for it.
     * @throws Exception If the request failed or the service limited the requests.
     */
    @Nullable
    private static RYDVoteData fetchVotes(String videoId) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(VOTES_URL + videoId).openConnection();
        try {
            connection.setRequestProperty("Accept", "application/json");
            connection.setUseCaches(false);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(6000);
            final int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                return new RYDVoteData(new JSONObject(Requester.parseString(connection)));
            }
            if (responseCode == HTTP_NOT_FOUND || responseCode == HTTP_BAD_REQUEST) {
                return null;
            }
            if (responseCode == HTTP_RATE_LIMIT) {
                pausedUntil = System.currentTimeMillis() + RATE_LIMIT_PAUSE_MILLIS;
            }
            throw new IOException("Status code " + responseCode);
        } finally {
            connection.disconnect();
        }
    }

    private static boolean isPaused() {
        return System.currentTimeMillis() < pausedUntil || ReturnYouTubeDislikeAPI.isApiCallsPaused();
    }

    /**
     * @return The counts of the votes: without a like count there are no counts, as RYD answers 0 and 0 for
     * a video it has no data for, and the dislike count is left out if it is 0.
     */
    private static Counts toCounts(RYDVoteData data) {
        final long likes = data.getLikeCount();
        final long dislikes = data.getDislikeCount();
        if (likes <= 0) {
            return UNKNOWN;
        }
        return new Counts(ReturnYouTubeDislike.formatLikeCount(likes),
                dislikes > 0 ? ReturnYouTubeDislike.formatLikeCount(dislikes) : null);
    }

    private static Counts remember(String videoId, Counts counts) {
        countsCache.put(videoId, new CachedCounts(counts,
                counts == UNKNOWN ? NO_DATA_MILLIS : CACHED_COUNTS_MILLIS));
        return counts;
    }

    /**
     * @return How long this card may wait for its counts, 0 if the deadline of the load is over.
     */
    private static synchronized long takeWait(boolean mainThread) {
        final long now = System.currentTimeMillis();
        if (now - lastWait > LOAD_GAP_MILLIS || now - loadStart > LOAD_MAX_MILLIS) {
            loadStart = now;
        }
        lastWait = now;
        return Math.max(0, Math.min(mainThread ? MAIN_MAX_WAIT_MILLIS : MAX_WAIT_MILLIS,
                loadStart + (mainThread ? MAIN_WAIT_DEADLINE_MILLIS : WAIT_DEADLINE_MILLIS) - now));
    }
}
