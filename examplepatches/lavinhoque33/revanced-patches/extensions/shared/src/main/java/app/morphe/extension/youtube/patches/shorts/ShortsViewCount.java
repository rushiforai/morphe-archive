/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 *
 * Ported from Morphe, https://github.com/MorpheApp/morphe-patches/pull/6558
 */

package app.morphe.extension.youtube.patches.shorts;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Map;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.requests.ShortsViewCountRequest;
import app.morphe.extension.youtube.returnyoutubedislike.ReturnYouTubeDislike;

/**
 * The view count of a Short, shortened the same way as the other counts (such as 28M), fetched once and kept
 * for the Shorts that were seen last. Main thread only.
 */
final class ShortsViewCount {
    /** The count is being fetched. It is empty so the label of the button has no text yet. */
    static final String LOADING = "";
    /** The Short has no view count. */
    static final String UNAVAILABLE = "unavailable";

    private static final int CACHE_SIZE = 100;
    /** The footer of a page has far fewer views, so a limit only stops a runaway tree. */
    private static final int MAX_FOOTER_VIEWS = 300;

    /** A request that failed is tried again after this long. */
    private static final long RETRY_DELAY_MILLISECONDS = 10 * 1000;

    /** Formatted counts by video id, or one of the two values above. */
    private static final Map<String, String> counts = Utils.createSizeRestrictedMap(CACHE_SIZE);
    /** When a video whose request failed is fetched again, by video id. */
    private static final Map<String, Long> retryTimes = Utils.createSizeRestrictedMap(CACHE_SIZE);

    private ShortsViewCount() {
    }

    /**
     * Called for each frame, so the count is fetched and formatted only once.
     * A request that failed is not the answer that the Short has no view count, so it is tried again after a delay.
     *
     * @param onFetched Called on the main thread when the request ended.
     * @return The formatted view count of the video, {@link #LOADING} while it is fetched or waits to be fetched
     * again, or {@link #UNAVAILABLE} if the Short has no view count.
     */
    static String get(String videoId, Runnable onFetched) {
        String viewCount = counts.get(videoId);
        if (viewCount != null) return viewCount;

        Long retryTime = retryTimes.get(videoId);
        if (retryTime != null && SystemClock.uptimeMillis() < retryTime) return LOADING;

        counts.put(videoId, LOADING);
        Utils.runOnBackgroundThread(() -> {
            Long count = ShortsViewCountRequest.fetch(videoId);

            Utils.runOnMainThread(() -> {
                if (count == null) {
                    counts.remove(videoId);
                    retryTimes.put(videoId, SystemClock.uptimeMillis() + RETRY_DELAY_MILLISECONDS);
                } else {
                    retryTimes.remove(videoId);
                    counts.put(videoId, count == ShortsViewCountRequest.NOT_AVAILABLE
                            ? UNAVAILABLE
                            : ReturnYouTubeDislike.formatLikeCount(count));
                }
                onFetched.run();
            });
        });
        return LOADING;
    }

    /**
     * Tries a Short that has no count, or that could not be fetched, again, which is done each time the Short
     * is shown.
     */
    static void retryIfUnavailable(String videoId) {
        counts.remove(videoId, UNAVAILABLE);
        retryTimes.remove(videoId);
    }

    /**
     * The views and the text of the footer of a page change when the page shows another Short, with the
     * description of the action buttons that tell the like and comment counts, and the title.
     *
     * @return A hash of the visible views of the footer, their descriptions and texts.
     */
    static int getFooterKey(View footer) {
        return hashViews(footer, 1, new int[]{MAX_FOOTER_VIEWS});
    }

    private static int hashViews(View view, int key, int[] remaining) {
        if (remaining[0]-- <= 0 || view.getVisibility() != View.VISIBLE) return key;

        key = 31 * key + System.identityHashCode(view);

        CharSequence description = view.getContentDescription();
        key = 31 * key + (description == null ? 0 : description.toString().hashCode());

        if (view instanceof TextView text) {
            key = 31 * key + text.getText().toString().hashCode();
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0, count = group.getChildCount(); index < count; index++) {
                key = hashViews(group.getChildAt(index), key, remaining);
            }
        }
        return key;
    }
}
