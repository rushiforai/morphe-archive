package app.cleanplaats.extension;

import android.util.Log;

import com.horizon.android.feature.search.search.api.LrpItemsRequest;
import com.horizon.android.feature.search.search.api.LrpSearchRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kotlin.Result;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.CoroutineSingletons;
import kotlin.coroutines.jvm.internal.ContinuationImpl;

/**
 * Loads several pages of search results at once.
 *
 * The app asks for one page at a time. When the first pages are full of ads that takes a full round trip to
 * the server for each of them. Here the pages after such a page are requested together, and the app gets
 * them from here when it asks for them.
 */
@SuppressWarnings("unused")
public final class PageLoader {
    private static final String TAG = "Cleanplaats";

    /** How many pages to request ahead. */
    private static final int PAGES_AHEAD = 4;
    /** Don't show results that were requested longer ago than this. */
    private static final long MAX_AGE_NANOS = 60_000_000_000L;

    /** Pages that were requested ahead for the current search. Also the lock for the fields below. */
    private static final Map<Integer, Page> PAGES = new HashMap<>();
    private static Object api;
    private static LrpItemsRequest current;

    /** Replaces the app's own request for a page of search results. */
    public static Object fetch(Object searchApi, LrpItemsRequest request, Continuation<Object> caller) {
        Page page = null;
        try {
            LrpSearchRequest search = request.getSearchRequest();
            // Without listings it is only a request for the number of results, for the filter screen.
            if (search.getShowListings()) {
                synchronized (PAGES) {
                    // The server counts pages from 1.
                    if (search.getPage() <= 1 || current == null || !withPage(request, 0).equals(withPage(current, 0))) {
                        PAGES.clear();
                    }
                    api = searchApi;
                    current = request;
                    page = PAGES.remove(search.getPage());
                }
                if (page != null && System.nanoTime() - page.requestedAt > MAX_AGE_NANOS) page = null;
            }
        } catch (Throwable e) {
            Log.w(TAG, "Could not look up the page", e);
            page = null;
        }
        return page == null ? send(searchApi, request, caller) : page.await(caller, searchApi, request);
    }

    /**
     * Requests the pages after the current one.
     *
     * @param found    The number of results of the search.
     * @param maxPages The highest number of pages that is still wanted.
     */
    static void loadAhead(int found, int maxPages) {
        List<Page> started = new ArrayList<>();
        Object searchApi;
        synchronized (PAGES) {
            if (current == null) return;
            searchApi = api;
            LrpSearchRequest search = current.getSearchRequest();
            int page = search.getPage();
            int lastPage = (int) Math.ceil(found / (double) search.getSize());
            int until = Math.min(lastPage, page + Math.min(PAGES_AHEAD, maxPages));
            for (int next = page + 1; next <= until; next++) {
                if (PAGES.containsKey(next)) continue;
                Page ahead = new Page(withPage(current, next));
                PAGES.put(next, ahead);
                started.add(ahead);
            }
        }
        for (Page page : started) {
            try {
                Object response = send(searchApi, page.request, page);
                if (response != CoroutineSingletons.COROUTINE_SUSPENDED) page.resumeWith(response);
            } catch (Throwable e) {
                page.resumeWith(new Result.Failure(e));
            }
        }
    }

    /** The patch replaces this: return api.f(request, caller), the app's request to the server. */
    private static Object send(Object api, LrpItemsRequest request, Continuation<Object> caller) { return null; }

    /** The patch replaces this: return response.b, the results, or null if the server gave an error. */
    private static Object body(Object response) { return null; }

    private static boolean succeeded(Object response) {
        try {
            return !(response instanceof Result.Failure) && body(response) != null;
        } catch (Throwable e) {
            return false;
        }
    }

    private static void resume(Continuation<Object> caller, Object response) {
        // Continue on the thread the app wants, not on the network thread.
        Continuation<Object> target = caller instanceof ContinuationImpl ? ((ContinuationImpl) caller).intercepted() : caller;
        target.resumeWith(response);
    }

    private static LrpItemsRequest withPage(LrpItemsRequest request, int page) {
        LrpSearchRequest s = request.getSearchRequest();
        // The free tiles in the last row depend on what is on the screen, and are unknown for later pages.
        return request.copy(request.getSupportedTypes(), s.copy(s.getSize(), page, s.getShowListings(),
                s.getShowSimilarItems(), s.getSortBy(), s.getSortOrder(), s.getQ(), s.getSearchOnTitleAndDescription(),
                s.getAllowCorrection(), s.getCategoryId(), s.getCategoryIds(), s.getSellerId(), s.getAttributesById(),
                s.getRangeAttributes(), s.getImageEmbedding(), s.getLanguages(), s.getLatitude(), s.getLongitude(),
                s.getPostcode(), s.getDistanceInMeter(), s.getStartDateFrom(), s.getSavedSearchId(), 0,
                s.getLrpDisclaimerDismissTime(), s.getDismissedShippingPromotionId(), s.getDismissedGenAiPromotionId(),
                s.getSupportsReservedFlag()));
    }

    /** A page that was requested ahead. Receives the response, and passes it on when the app asks for it. */
    private static final class Page implements Continuation<Object> {
        final LrpItemsRequest request;
        final long requestedAt = System.nanoTime();
        private boolean done;
        private Object response;
        private Continuation<Object> caller;
        private Object api;
        private LrpItemsRequest callerRequest;

        Page(LrpItemsRequest request) {
            this.request = request;
        }

        @Override
        public CoroutineContext getContext() {
            return EmptyCoroutineContext.INSTANCE;
        }

        @Override
        public void resumeWith(Object result) {
            synchronized (this) {
                if (done) return;
                done = true;
                response = result;
                if (caller == null) return;
            }
            if (succeeded(result)) {
                resume(caller, result);
                return;
            }
            // Let the app do the request itself. If that fails too, it shows its own error.
            Object retry;
            try {
                retry = send(api, callerRequest, caller);
            } catch (Throwable e) {
                retry = new Result.Failure(e);
            }
            if (retry != CoroutineSingletons.COROUTINE_SUSPENDED) resume(caller, retry);
        }

        Object await(Continuation<Object> caller, Object api, LrpItemsRequest callerRequest) {
            synchronized (this) {
                if (!done) {
                    this.caller = caller;
                    this.api = api;
                    this.callerRequest = callerRequest;
                    return CoroutineSingletons.COROUTINE_SUSPENDED;
                }
            }
            return succeeded(response) ? response : send(api, callerRequest, caller);
        }
    }
}
