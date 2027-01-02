/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3684
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-10-24: renamed from VideoDetailsRequest, as the RVX extension
 * has an unrelated class of that name, and adapted to the RVX extension classes.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The exact publish date, view count, length, description and tags of videos, one request per video.
 * Shared by channel search and visible Shorts that do not include their duration in the feed.
 */
public final class ChannelSearchVideoDetailsRequest {

    public static final class VideoDetails {
        /** Seconds since the epoch. */
        public final long publishTimeSeconds;
        public final long viewCount;
        public final long lengthSeconds;
        /** Description and tags. */
        public final String text;

        private VideoDetails(long publishTimeSeconds, long viewCount, long lengthSeconds, String text) {
            this.publishTimeSeconds = publishTimeSeconds;
            this.viewCount = viewCount;
            this.lengthSeconds = lengthSeconds;
            this.text = text;
        }
    }

    /**
     * Descriptions can be long, and only need to be searched.
     */
    private static final int MAX_TEXT_LENGTH = 5000;

    /**
     * Each request is small, but a channel can have hundreds of results,
     * so only a few run at the same time.
     */
    private static final int MAX_PARALLEL_REQUESTS = 8;

    /**
     * Results refresh after this many videos, instead of after every one of them.
     */
    private static final int PROGRESS_INTERVAL = 25;

    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            MAX_PARALLEL_REQUESTS, MAX_PARALLEL_REQUESTS,
            10, TimeUnit.SECONDS, new LinkedBlockingQueue<>());

    static {
        executor.allowCoreThreadTimeOut(true);
    }

    private static final Map<String, VideoDetails> cache = Collections.synchronizedMap(
            Utils.createSizeRestrictedMap(1000));

    // A duration can be returned without a publish date. Such a response cannot satisfy channel search.
    private static final Map<String, Long> lengths = Collections.synchronizedMap(
            Utils.createSizeRestrictedMap(1000));

    public static long getLengthSeconds(String videoId) {
        VideoDetails details = get(videoId);
        return details == null ? lengths.getOrDefault(videoId, 0L) : details.lengthSeconds;
    }

    private record Caller(BooleanSupplier cancelled, Runnable finished) {}

    /** A search and several visible badges can wait for the same video. Guarded by itself. */
    private static final Map<String, List<Caller>> pending = new HashMap<>();

    public interface Callback {
        /**
         * Called on a background thread after some of the details arrived, and once
         * more when all of them did or the fetch was cancelled.
         */
        void onProgress(boolean isComplete);
    }

    private ChannelSearchVideoDetailsRequest() {
    }

    /**
     * @return The details, or null if they were not fetched yet or could not be fetched.
     */
    @Nullable
    public static VideoDetails get(String videoId) {
        return cache.get(videoId);
    }

    /**
     * Shares in-flight requests. Every caller completes only after all its videos are ready or cancelled.
     */
    public static void fetch(Collection<String> videoIds, BooleanSupplier isCancelled, Callback callback) {
        fetch(videoIds, isCancelled, callback, executor);
    }

    static void fetch(Collection<String> videoIds, BooleanSupplier isCancelled, Callback callback, Executor worker) {
        AtomicInteger remaining = new AtomicInteger(1);
        AtomicInteger done = new AtomicInteger();

        Caller caller = new Caller(isCancelled, () -> finishOne(remaining, done, callback));
        for (String videoId : videoIds) {
            synchronized (pending) {
                if (cache.containsKey(videoId)) continue;
                remaining.incrementAndGet();
                List<Caller> callers = pending.computeIfAbsent(videoId, key -> new ArrayList<>(1));
                callers.add(caller);
                if (callers.size() > 1) continue;
            }
            worker.execute(() -> fetchPending(videoId));
        }

        // The initial count keeps the callback from completing while tasks are still added.
        if (remaining.decrementAndGet() == 0) callback.onProgress(true);
    }

    private static void fetchPending(String videoId) {
        List<Caller> callers = null;
        try {
            synchronized (pending) {
                boolean wanted = false;
                for (Caller caller : pending.get(videoId)) {
                    if (!caller.cancelled.getAsBoolean()) {
                        wanted = true;
                        break;
                    }
                }
                // A new caller after cancellation must start its own request.
                if (!wanted) {
                    callers = pending.remove(videoId);
                    return;
                }
            }
            VideoDetails details = fetchDetails(videoId);
            if (details != null) cache.put(videoId, details);
        } finally {
            if (callers == null) {
                synchronized (pending) {
                    callers = pending.remove(videoId);
                }
            }
            for (Caller caller : callers) caller.finished.run();
        }
    }

    private static void finishOne(AtomicInteger remaining, AtomicInteger done, Callback callback) {
        if (remaining.decrementAndGet() == 0) {
            callback.onProgress(true);
        } else if (done.incrementAndGet() % PROGRESS_INTERVAL == 0) {
            callback.onProgress(false);
        }
    }

    @Nullable
    private static VideoDetails fetchDetails(String videoId) {
        Utils.verifyOffMainThread();

        try {
            JSONObject json = ChannelSearchRoutes.fetch(ChannelSearchRoutes.GET_VIDEO_DETAILS,
                    ChannelSearchRoutes.createVideoBody(videoId, Locale.US));
            if (json == null) {
                return null;
            }

            return parseDetails(videoId, json);
        } catch (Exception ex) {
            Logger.printException(() -> "Video details failed: " + videoId, ex);
        }
        return null;
    }

    @Nullable
    static VideoDetails parseDetails(String videoId, JSONObject json) {
        JSONObject videoDetails = json.optJSONObject("videoDetails");
        if (videoDetails == null) videoDetails = new JSONObject();
        long length = videoDetails.optLong("lengthSeconds");
        JSONObject microformat = json.optJSONObject("microformat");
        JSONObject renderer = microformat == null ? null : microformat.optJSONObject("playerMicroformatRenderer");
        String publishDate = renderer == null ? "" : renderer.optString("publishDate");
        if (publishDate.isEmpty()) {
            if (length > 0) lengths.put(videoId, length);
            return null;
        }
        final long publishTime;
        try {
            publishTime = OffsetDateTime.parse(publishDate).toEpochSecond();
        } catch (DateTimeParseException ignored) {
            // A date without an offset cannot sort uploads precisely, but the duration is independent.
            if (length > 0) lengths.put(videoId, length);
            return null;
        }

        StringBuilder text = new StringBuilder(videoDetails.optString("shortDescription"));
        JSONArray keywords = videoDetails.optJSONArray("keywords");
        if (keywords != null) {
            for (int i = 0; i < keywords.length(); i++) {
                text.append(' ').append(keywords.optString(i));
            }
        }
        if (text.length() > MAX_TEXT_LENGTH) text.setLength(MAX_TEXT_LENGTH);

        return new VideoDetails(publishTime, videoDetails.optLong("viewCount"), length, text.toString());
    }
}
