/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3852
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 *
 * Modified by lavinhoque33, 2026-10-24: ported to the RVX fork (fork extension, version check and utility
 * packages; skipped with a warning before YouTube Music 9.15, where the Android Auto classes differ).
 */

package app.morphe.extension.music.patches.androidauto;

import static app.morphe.extension.music.patches.androidauto.AndroidAutoPatch.BACKGROUND_EXECUTOR;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPatch.createPlayableSearchResults;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPatch.mainHandler;

import android.support.v4.media.MediaBrowserCompat;

import androidx.annotation.Nullable;

import com.google.common.util.concurrent.ListenableFuture;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.music.patches.androidauto.AndroidAutoSearchResponseParser.SearchResult;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Supplies playable phone search results while retaining YTM's local Library search and caller checks.
 * Delays query submission by 250 ms so further typing can replace it.
 */
@SuppressWarnings("unused")
public final class AndroidAutoSearchPatch {
    /** Added to YTM's phone search client to select catalog or uploaded music. */
    public interface PhoneSearchClient {
        ListenableFuture<PhoneSearchResponse> patch_search(String query, boolean uploaded,
                                                          @Nullable String params, Executor executor);
    }

    /** Added to YTM's phone search response to read its results as protobuf bytes. */
    public interface PhoneSearchResponse {
        byte[] patch_responseBytes();
    }

    /** Added to YTM's Auto search request to read the query and return results. */
    public interface SearchRequest {
        @Nullable String patch_query();
        /** YTM reports null as a failed search; an empty list means success with no matches. */
        void patch_deliverSearchResults(@Nullable List<MediaBrowserCompat.MediaItem> playableResults);
    }

    private static final long TYPING_DELAY_MS = 250;
    @Nullable
    private static SearchLoad pendingSearch;
    private static final Map<SearchRequest, SearchCompletion> searchCompletions = new WeakHashMap<>();
    @Nullable
    private static PhoneSearchClient phoneSearchClient;
    private static volatile long serviceGeneration;

    private AndroidAutoSearchPatch() {}

    /** Injection point. Saves YTM's search client when its Android Auto service starts. */
    public static void setPhoneSearchClient(PhoneSearchClient client) {
        SearchLoad previous;
        synchronized (AndroidAutoSearchPatch.class) {
            phoneSearchClient = client;
            serviceGeneration++;
            previous = pendingSearch;
            pendingSearch = null;
        }
        if (previous != null) previous.takeDelivery();
    }

    /** Injection point before either path. A native local search runs even without a network. */
    public static void onSearchRequest(SearchRequest request) {
        SearchLoad previous;
        synchronized (AndroidAutoSearchPatch.class) {
            SearchCompletion completion = searchCompletions.computeIfAbsent(request, ignored -> new SearchCompletion());
            if (completion.claimed || completion.deadline != null) return;

            previous = pendingSearch;
            if (previous != null) {
                if (previous.query.equals(request.patch_query())) previous = null;
                else pendingSearch = null;
            }

            completion.startDeadline(request, false);
        }
        // Clearing the query can return through YTM's local-search path before handleSearch runs.
        if (previous != null) previous.finish(Collections.emptyList());
    }

    /** Injection point before YTM delivers results. Keeps late native callbacks from completing a request twice. */
    public static synchronized boolean onSearchResult(SearchRequest request) {
        SearchCompletion completion = searchCompletions.computeIfAbsent(request, ignored -> new SearchCompletion());
        if (completion.delivered) return false;
        completion.delivered = true;
        completion.claimed = true;
        completion.cancelDeadline();
        return true;
    }

    /** Guarded by AndroidAutoSearchPatch.class. Weak request keys outlive the timers to reject late callbacks. */
    private static final class SearchCompletion {
        boolean claimed;
        boolean delivered;
        boolean onlineDeadline;
        @Nullable
        AndroidAutoDeadline deadline;

        void startDeadline(SearchRequest request, boolean needsNetwork) {
            WeakReference<SearchRequest> reference = new WeakReference<>(request);
            long generation = serviceGeneration;
            Runnable expire = () -> {
                SearchRequest pending = reference.get();
                if (pending == null) return;
                synchronized (AndroidAutoSearchPatch.class) {
                    // An old local deadline may already have been dequeued when the online hook took over.
                    if (claimed || needsNetwork != onlineDeadline || generation != serviceGeneration) return;
                    claimed = true;
                    deadline = null;
                }
                try { pending.patch_deliverSearchResults(null); }
                catch (Exception ex) { Logger.printException(() -> "Could not finish Android Auto search", ex); }
            };
            onlineDeadline = needsNetwork;
            deadline = AndroidAutoRequestWait.create(needsNetwork, expire);
            deadline.start();
        }

        void cancelDeadline() {
            if (deadline != null) deadline.cancel();
            deadline = null;
        }
    }

    // Search submission and typing delay

    /**
     * Injection point after YTM's caller and local-search checks. Queues a phone search after typing stops.
     * @return true when the patch will deliver results; false to continue YTM's native search.
     */
    public static boolean handleSearch(SearchRequest request) {
        String query = request.patch_query();
        if (query == null || query.trim().isEmpty()) return false;

        SearchLoad load;
        SearchLoad previous;
        synchronized (AndroidAutoSearchPatch.class) {
            SearchCompletion completion = searchCompletions.computeIfAbsent(request, ignored -> new SearchCompletion());
            if (completion.claimed) return true;

            PhoneSearchClient client = phoneSearchClient;
            if (client == null) {
                if (!completion.onlineDeadline) {
                    completion.cancelDeadline();
                    completion.startDeadline(request, true);
                }
                return false;
            }

            completion.claimed = true;
            completion.cancelDeadline();

            previous = pendingSearch;
            if (previous != null && !previous.finished.get() && previous.query.equals(query)) {
                // Repeated queries keep the original deadline so they cannot prolong loading indefinitely.
                previous.requests.add(request);
                return true;
            }

            load = new SearchLoad(request, client, query);
            pendingSearch = load;
        }
        if (previous != null) previous.finish(Collections.emptyList());

        synchronized (AndroidAutoSearchPatch.class) {
            if (pendingSearch == load && !load.finished.get() && load.deadline.start()) {
                mainHandler.postDelayed(load.submit, TYPING_DELAY_MS);
            }
        }
        return true;
    }

    /** Identical queries share a pending load and its deadline; each caller completes once. */
    private static final class SearchLoad {
        final PhoneSearchClient client;
        final long generation = serviceGeneration;
        final String query;
        final AtomicBoolean finished = new AtomicBoolean();
        final CompletableFuture<List<SearchResult>> catalog = new CompletableFuture<>();
        final CompletableFuture<List<SearchResult>> uploads = new CompletableFuture<>();
        final List<ListenableFuture<PhoneSearchResponse>> pendingResponses = new ArrayList<>();
        final AndroidAutoDeadline deadline = AndroidAutoRequestWait.create(true, this::finishAvailableResults);
        final List<SearchRequest> requests = new ArrayList<>();
        final Runnable submit;

        SearchLoad(SearchRequest request, PhoneSearchClient client, String query) {
            this.client = client;
            this.query = query;
            requests.add(request);
            submit = () -> BACKGROUND_EXECUTOR.execute(this::start);
        }

        void start() {
            if (finished.get()) return;
            if (generation != serviceGeneration) {
                takeDelivery();
                return;
            }
            CompletableFuture.allOf(catalog, uploads).whenComplete((ignored, error) -> finishAvailableResults());
            CompletableFuture.anyOf(catalog, uploads).whenComplete((ignored, error) -> deadline.answerArrived());
            request(false, null, catalog);
            request(true, null, uploads);
        }

        void finishAvailableResults() {
            if (!takeDelivery()) return;

            List<SearchResult> available = availableResults();
            if (available == null) {
                postResults(null);
                return;
            }

            BACKGROUND_EXECUTOR.execute(() -> {
                List<MediaBrowserCompat.MediaItem> playableResults = null;
                try {
                    playableResults = createPlayableSearchResults(available);
                } catch (Exception ex) {
                    Logger.printException(() -> "Could not finish Android Auto search", ex);
                }
                postResults(playableResults);
            });
        }

        void finish(@Nullable List<MediaBrowserCompat.MediaItem> playableResults) {
            if (takeDelivery()) postResults(playableResults);
        }

        boolean takeDelivery() {
            if (!finished.compareAndSet(false, true)) return false;

            synchronized (AndroidAutoSearchPatch.class) {
                deadline.cancel();
                mainHandler.removeCallbacks(submit);
                if (pendingSearch == this) pendingSearch = null;
            }
            synchronized (pendingResponses) {
                for (var response : pendingResponses) response.cancel(true);
            }
            return true;
        }

        void postResults(@Nullable List<MediaBrowserCompat.MediaItem> playableResults) {
            Utils.runOnMainThread(() -> deliver(playableResults));
        }

        void deliver(@Nullable List<MediaBrowserCompat.MediaItem> playableResults) {
            if (generation != serviceGeneration) return;
            for (SearchRequest request : requests) {
                try {
                    request.patch_deliverSearchResults(playableResults);
                } catch (Exception ex) {
                    Logger.printException(() -> "Could not deliver Android Auto search results", ex);
                }
            }
        }

        private void request(boolean uploaded, @Nullable String params, CompletableFuture<List<SearchResult>> results) {
            if (finished.get()) return;
            try {
                var response = client.patch_search(query, uploaded, params, BACKGROUND_EXECUTOR);
                synchronized (pendingResponses) {
                    if (finished.get()) {
                        response.cancel(true);
                        return;
                    }
                    pendingResponses.add(response);
                }

                response.addListener(() -> {
                    if (finished.get()) return;
                    try {
                        byte[] bytes = response.get().patch_responseBytes();
                        String uploadParams = uploaded && params == null
                                ? AndroidAutoSearchResponseParser.uploadedSearchParams(bytes) : "";
                        // The first response supplies the Uploads tab; follow its parameters to load the results.
                        if (!uploadParams.isEmpty()) {
                            request(true, uploadParams, results);
                        } else {
                            results.complete(AndroidAutoSearchResponseParser.parseSearchResults(bytes, uploaded));
                        }
                    } catch (Exception ex) {
                        results.completeExceptionally(ex);
                    }
                }, BACKGROUND_EXECUTOR);
            } catch (Exception ex) {
                results.completeExceptionally(ex);
            }
        }

        /** Keeps catalog or upload results when the other request fails or exceeds the Auto deadline. */
        @Nullable
        List<SearchResult> availableResults() {
            List<SearchResult> combined = null;
            for (var response : List.of(catalog, uploads)) {
                if (!response.isDone() || response.isCancelled()) continue;
                try {
                    var results = response.getNow(null);
                    if (results == null) continue;
                    if (combined == null) combined = new ArrayList<>();
                    combined.addAll(results);
                } catch (Exception ex) {
                    Logger.printException(() -> "Could not read Android Auto search response", ex);
                }
            }
            return combined;
        }
    }

}
