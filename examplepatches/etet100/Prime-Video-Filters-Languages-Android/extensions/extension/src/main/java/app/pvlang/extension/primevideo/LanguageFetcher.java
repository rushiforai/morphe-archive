package app.pvlang.extension.primevideo;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fetches language data for tiles that are not in the cache.
 * <p>
 * Uses app code: {@code CachingDetailPageContentFetcher.getInstance().fetchDetailPageDataSync(...)}
 * (the older detail page path, returns a DetailPageModel with a HeaderModel). The result is stored under the tile's ASIN.
 * <p>
 * LIFO queue (most recently drawn tiles first), 2 worker threads, deduplication,
 * after a failure a retry happens no sooner than {@link #RETRY_AFTER_MILLIS}.
 */
final class LanguageFetcher {

    private static final String TAG = "PVLang";
    private static final int WORKERS = 2;
    private static final int MAX_QUEUE = 60;
    private static final long RETRY_AFTER_MILLIS = 60L * 60 * 1000;

    private static final String LAUNCH_REQUEST_BUILDER = "com.amazon.avod.detailpage.data.core.DetailPageLaunchRequest$Builder";
    private static final String DETAIL_PAGE_TYPE = "com.amazon.avod.detailpage.data.core.DetailPageLaunchRequest$DetailPageType";
    private static final String CONTENT_FETCHER = "com.amazon.avod.detailpage.data.core.CachingDetailPageContentFetcher";
    private static final String FETCH_TYPE = "com.amazon.avod.detailpage.data.core.metrics.DetailPageFetchType";
    private static final String FETCH_TYPE_VALUE = "PREFETCH_FROM_SEARCH_RESULTS";

    /** Job: ASIN + the tile's view model (to read the content type and link). */
    private static final class Job {
        final String asin;
        final Object viewModel;

        Job(String asin, Object viewModel) {
            this.asin = asin;
            this.viewModel = viewModel;
        }
    }

    private static final LinkedBlockingDeque<Job> QUEUE = new LinkedBlockingDeque<>();
    /** asin -> time of the last attempt (in progress or failed). */
    private static final Map<String, Long> ATTEMPTS = new ConcurrentHashMap<>();
    private static final AtomicBoolean STARTED = new AtomicBoolean();

    static final AtomicInteger FETCHED = new AtomicInteger();
    static final AtomicInteger FAILED = new AtomicInteger();
    /** Fetches that resolved the availability (included / paid) of a tile. */
    static final AtomicInteger ACCESS_FETCHED = new AtomicInteger();

    private LanguageFetcher() {
    }

    /** Called from the UI thread (tile composition) – must be cheap. */
    static void enqueue(String asin, Object viewModel) {
        if (asin == null || asin.isEmpty()) return;
        long now = System.currentTimeMillis();
        Long last = ATTEMPTS.get(asin);
        if (last != null && now - last < RETRY_AFTER_MILLIS) return;
        ATTEMPTS.put(asin, now);

        QUEUE.offerFirst(new Job(asin, viewModel));
        while (QUEUE.size() > MAX_QUEUE) {
            Job dropped = QUEUE.pollLast();
            if (dropped != null) ATTEMPTS.remove(dropped.asin); // allow re-adding once it becomes visible again
        }
        startWorkers();
    }

    /** Language changed: allow fetching every title again. */
    static void resetAttempts() {
        QUEUE.clear();
        ATTEMPTS.clear();
    }

    static int pending() {
        return QUEUE.size();
    }

    private static void startWorkers() {
        if (!STARTED.compareAndSet(false, true)) return;
        for (int i = 0; i < WORKERS; i++) {
            Thread thread = new Thread(LanguageFetcher::workLoop, "PVLang-fetch-" + i);
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.start();
        }
    }

    private static void workLoop() {
        while (true) {
            Job job;
            try {
                job = QUEUE.takeFirst();
            } catch (InterruptedException e) {
                return;
            }
            try {
                LanguageBadges.LangInfo info = fetch(job);
                if (info != null) {
                    LanguageBadges.storeFetched(job.asin, info);
                    FETCHED.incrementAndGet();
                } else {
                    FAILED.incrementAndGet();
                }
            } catch (Throwable t) {
                FAILED.incrementAndGet();
                Log.w(TAG, "fetch " + job.asin + " failed: " + t);
                LanguageBadges.reportFetchError(t);
            }
        }
    }

    private static LanguageBadges.LangInfo fetch(Job job) throws Exception {
        Context context = LanguageBadges.context();
        if (context == null) return null;

        Object model = Reflect.call(job.viewModel, "getModel");
        Object contentType = model == null ? null : Reflect.call(model, "getContentType");
        Object detailPageType = detailPageType(model);
        if (detailPageType == null) return null; // e.g. live events / channels – skipped

        Class<?> builderClass = Class.forName(LAUNCH_REQUEST_BUILDER);
        Object builder = builderClass.getConstructor().newInstance();
        Reflect.call(builder, "setIsPrefetch", true);
        Reflect.call(builder, "setAsin", job.asin);
        if (contentType != null) Reflect.call(builder, "setContentType", contentType);
        Reflect.call(builder, "setDetailPageType", detailPageType);
        Object request = Reflect.call(builder, "build");

        @SuppressWarnings({"unchecked", "rawtypes"})
        Object fetchType = Enum.valueOf((Class) Class.forName(FETCH_TYPE), FETCH_TYPE_VALUE);
        Object fetcher = Class.forName(CONTENT_FETCHER).getMethod("getInstance").invoke(null);
        Object detailPageModel = Reflect.call(fetcher, "fetchDetailPageDataSync", request, context, fetchType);
        if (detailPageModel == null) return null;
        Object headerModel = Reflect.call(detailPageModel, "getHeaderModel");
        if (headerModel == null) return null;
        int access = LanguageBadges.entitlementFromHeader(headerModel);
        TileIcons.setEntitlement(job.asin, access);
        if (access != TileIcons.UNKNOWN) ACCESS_FETCHED.incrementAndGet();
        LanguageBadges.LangInfo info = LanguageBadges.infoFromHeader(headerModel);
        // Language data may already be cached (the fetch was only for availability) – keep the cached entry.
        if (info == null) info = LanguageBadges.cached(job.asin);
        if (access != TileIcons.UNKNOWN) scheduleRefresh();
        return info;
    }

    /** Detail page type from the tile's link (LinkToAsinBasedAction.getDetailPageType()); VOD only. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object detailPageType(Object model) throws Exception {
        Class enumClass = Class.forName(DETAIL_PAGE_TYPE);
        Object vod = Enum.valueOf(enumClass, "VOD");
        if (model == null) return vod;
        Object linkOptional = Reflect.callOrNull(model, "getLinkAction");
        Object link = linkOptional == null ? null : Reflect.callOrNull(linkOptional, "orNull");
        if (link == null) return vod;
        Object type = Reflect.callOrNull(link, "getDetailPageType");
        if (type == null) return vod;
        return vod.equals(type) ? vod : null;
    }

    // region Tile refresh (Compose state)

    private static volatile Object refreshState;
    private static final AtomicBoolean REFRESH_SCHEDULED = new AtomicBoolean();
    private static final AtomicInteger REFRESH_COUNTER = new AtomicInteger();

    /**
     * Reads a global MutableState during tile composition – Compose records the read
     * and redraws the tile when the value changes.
     */
    static void readRefreshState() {
        try {
            Object state = refreshState();
            if (state != null) Reflect.call(state, "getValue");
        } catch (Throwable ignored) {
        }
    }

    /** Changes the state value (delayed, batched) on the main thread. */
    static void scheduleRefresh() {
        if (!REFRESH_SCHEDULED.compareAndSet(false, true)) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            REFRESH_SCHEDULED.set(false);
            try {
                Object state = refreshState();
                if (state != null) Reflect.call(state, "setValue", REFRESH_COUNTER.incrementAndGet());
            } catch (Throwable t) {
                Log.w(TAG, "refresh failed: " + t);
            }
        }, 400);
    }

    /** Changes the state value right away (user action: tile button, list or filter change). */
    static void refreshNow() {
        Runnable bump = () -> {
            try {
                Object state = refreshState();
                if (state != null) Reflect.call(state, "setValue", REFRESH_COUNTER.incrementAndGet());
            } catch (Throwable t) {
                Log.w(TAG, "refresh failed: " + t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) bump.run();
        else new Handler(Looper.getMainLooper()).post(bump);
    }

    private static Object refreshState() throws Exception {
        Object state = refreshState;
        if (state != null) return state;
        synchronized (LanguageFetcher.class) {
            if (refreshState == null) {
                // androidx.compose.runtime.Updater.mutableStateOf$default(Object) -> ParcelableSnapshotMutableState
                Method factory = Class.forName("androidx.compose.runtime.Updater")
                        .getMethod("mutableStateOf$default", Object.class);
                refreshState = factory.invoke(null, 0);
            }
            return refreshState;
        }
    }

    // endregion
}
