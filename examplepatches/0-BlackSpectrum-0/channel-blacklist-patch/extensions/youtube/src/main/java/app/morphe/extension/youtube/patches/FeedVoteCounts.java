/*
 * Fork addition: the like and dislike counts of the "Like and dislike count" option of the
 * "Feed thumbnail likes" setting. This is the lookup that the fifth feed card layout used.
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
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.returnyoutubedislike.ReturnYouTubeDislike;
import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.returnyoutubedislike.requests.ReturnYouTubeDislikeAPI;

/**
 * Asks Return YouTube Dislike itself, and not through the fetch of the player: that fetch stops all requests
 * for 2 minutes after one failed request (even a video that Return YouTube Dislike does not know), and keeps
 * a failed request for 3 minutes. Here a video that fails or that has no data only affects itself.
 * The requests stop for 10 minutes if the service limits them, and for 1 minute after 3 failed requests in a row.
 * <p>
 * The counts are two numbers, likes and dislikes. {0, 0} means there is nothing to show: a video without
 * a like count shows no counts at all, as Return YouTube Dislike answers 0 and 0 for a video without data.
 */
final class FeedVoteCounts {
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

    private static final int MAX_CACHED_COUNTS = 2000;
    private static final long CACHED_COUNTS_MILLIS = 60 * 60 * 1000;
    private static final long NO_DATA_MILLIS = 5 * 60 * 1000;
    private static final long FAILED_MILLIS = 15 * 1000;
    /** Time before the badge of a failed video asks again. */
    static final long RETRY_DELAY_MILLIS = FAILED_MILLIS + 1000;

    private static final long[] NO_DATA = {0, 0};

    private static final class Entry {
        /** Null if the lookup failed. */
        @Nullable
        final long[] votes;
        final long expires;

        Entry(@Nullable long[] votes, long lifeMillis) {
            this.votes = votes;
            this.expires = System.currentTimeMillis() + lifeMillis;
        }
    }

    private static final Map<String, Entry> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, FeedVoteCounts.Entry> eldest) {
                    return size() > MAX_CACHED_COUNTS;
                }
            });

    /**
     * @return The counts that are known without a request, or null.
     */
    @Nullable
    static long[] cached(String videoId) {
        if (!VIDEO_ID.matcher(videoId).matches()) {
            return NO_DATA;
        }
        Entry entry = cache.get(videoId);
        if (entry != null && entry.votes != null && System.currentTimeMillis() < entry.expires) {
            return entry.votes;
        }
        // A video that was played already has its votes in the cache of the player.
        ReturnYouTubeDislike played = ReturnYouTubeDislike.getFetchForVideoIdOrNull(videoId);
        RYDVoteData data = played != null && played.fetchCompleted() ? played.getFetchData(0) : null;
        return data == null ? null : remember(videoId, data);
    }

    /**
     * Must run off the main thread.
     *
     * @return The counts of the video, or null if they could not be fetched.
     */
    @Nullable
    static long[] fetch(String videoId) {
        try {
            long[] votes = cached(videoId);
            if (votes != null) {
                return votes;
            }
            Entry entry = cache.get(videoId);
            if (entry != null && System.currentTimeMillis() < entry.expires) {
                return null; // Failed a moment ago.
            }
            if (System.currentTimeMillis() < pausedUntil || ReturnYouTubeDislikeAPI.isApiCallsPaused()) {
                return null;
            }
            RYDVoteData data = request(videoId);
            failuresInRow = 0;
            if (data != null) {
                return remember(videoId, data);
            }
            cache.put(videoId, new Entry(NO_DATA, NO_DATA_MILLIS));
            return NO_DATA;
        } catch (Exception ex) {
            Logger.printDebug(() -> "Counts lookup failed: " + videoId + " " + ex);
            if (++failuresInRow >= FAILURES_BEFORE_PAUSE) {
                failuresInRow = 0;
                pausedUntil = System.currentTimeMillis() + FAILURES_PAUSE_MILLIS;
            }
            cache.put(videoId, new Entry(null, FAILED_MILLIS));
            return null;
        }
    }

    /**
     * @return The votes of the video, or null if Return YouTube Dislike has no data for it.
     * @throws Exception If the request failed or the service limited the requests.
     */
    @Nullable
    private static RYDVoteData request(String videoId) throws Exception {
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

    private static long[] remember(String videoId, RYDVoteData data) {
        final long likes = data.getLikeCount();
        final long[] votes = likes > 0 ? new long[]{likes, data.getDislikeCount()} : NO_DATA;
        cache.put(videoId, new Entry(votes, votes == NO_DATA ? NO_DATA_MILLIS : CACHED_COUNTS_MILLIS));
        return votes;
    }
}
