/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.profile;

import app.mix.extension.syncforreddit.media.preview.PostPreviews;
import app.mix.extension.syncforreddit.restore.ArchiveMedia;
import app.mix.extension.syncforreddit.oauth.AccessTokens;
import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;
import app.mix.extension.syncforreddit.restore.RemovalIndicator;
import app.mix.extension.syncforreddit.restore.UndeleteSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

import android.content.Context;
import android.os.SystemClock;
import android.net.Uri;
import android.util.Log;

import app.mix.extension.syncforreddit.shared.RedditListings;
import app.mix.extension.syncforreddit.shared.SortOption;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import app.mix.extension.reddit.ArcticShiftApi;
import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.reddit.ArcticShiftRateLimit;
import app.mix.extension.shared.requests.Requester;

@SuppressWarnings("unused")
public final class ProfileFeedMerger {
    private static final String REDDIT_URL = "https://oauth.reddit.com/";
    private static final String LOG_TAG = "MixProfileFeed";
    private static final int ARCHIVE_LIMIT = 100;
    private static final int NATIVE_PAGE_LIMIT = 25;
    private static final int MAX_SEEN_IDS = 1200;
    private static final String END = "mix_end";
    private static final int MAX_POST_METADATA_CACHE = 1000;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;

    /** Reddit was never asked, which happens when signed out. */
    static final int NATIVE_NOT_ASKED = 0;
    static final int NATIVE_UNREACHABLE = -1;
    static final int NATIVE_LOADED = 200;

    static final String FAILED_ARCHIVE_BODY = "{\"data\":[],\"mix_archive_failed\":true}";

    private static final ExecutorService networkExecutor = Executors.newFixedThreadPool(2);
    // Native prefetch already runs on networkExecutor and must not wait on its own pool.
    private static final ExecutorService overviewExecutor = Executors.newFixedThreadPool(2);
    static final ExecutorService archiveExecutor = Executors.newCachedThreadPool();
    private static final Map<String, Future<List<Thing>>> archiveRequests = new HashMap<>();
    private static final Map<String, FeedState> states = new HashMap<>();
    private static final Map<String, JSONObject> postMetadataCache = new LinkedHashMap<>();
    private ProfileFeedMerger() {
    }

    public static String rewriteUrl(String originalUrl, String key, String after,
                                    String access, String sort) {
        if (!UndeleteSettings.unhideProfileFeed()
                || key == null || !key.toLowerCase(Locale.ROOT).startsWith("user###")) {
            return originalUrl;
        }
        String[] parts = key.split("###");
        if (parts.length < 3) {
            return originalUrl;
        }
        String tab = parts[1];
        String name = parts[2];
        if ("null".equals(after) && HiddenFeed.ended(name, tab)) {
            return archiveSearchUrl("t3", name, null) + "&" + END + "=1";
        }
        String hidden = HiddenFeed.url(name, tab, after);
        if (hidden != null) return hidden;
        // Only by date is it known where an archived row belongs among Reddit's.
        if (!isSupportedTab(tab) || !UndeleteSettings.mergeIntoNew()
                || !"new".equals(SortOption.profile(access, sort).name)) return originalUrl;

        String stateKey = tab.toLowerCase(Locale.ROOT);
        Long before;
        boolean buffered;
        synchronized (ProfileFeedMerger.class) {
            String userKey = name.toLowerCase(Locale.ROOT);
            FeedState state = stateFor(userKey);
            boolean fresh = after == null || after.isEmpty() || "null".equals(after);
            boolean changed = state.key != null && !state.key.equals(stateKey);
            // Sync sends the literal "null" when it retries past a page that ended the feed. Restarting
            // from the top would hand it only posts it already shows.
            if ("null".equals(after) && !changed && state.key != null) {
                return archiveSearchUrl("t3", name, null) + "&" + END + "=1";
            }
            if (fresh || changed) {
                state.resetPaging();
            }
            state.key = stateKey;
            state.tab = tab;
            String kind = "Comments".equalsIgnoreCase(tab) ? "t1" : "t3";
            before = "t1".equals(kind) ? state.oldestCommentCreatedUtc : state.oldestPostCreatedUtc;
            buffered = state.hasArchive(kind) || state.archiveExhausted.contains(kind);
        }
        if (!buffered && ArcticShiftRateLimit.isThrottled()) return originalUrl;
        String kind = "Comments".equalsIgnoreCase(tab) ? "t1" : "t3";
        String url = archiveSearchUrl(kind, name, before);
        return buffered ? url + "&mix_cached=" + encode(after) : url;
    }

    public static void prefetch(Context context, String url, String basicAuth,
                                String userAgent) {
        if (!UndeleteSettings.unhideProfileFeed()) return;
        HiddenFeed.authorize(basicAuth, userAgent);
        if (!isArchiveUrl(url) || isEndRequest(url) || HiddenFeed.isUrl(url)) return;
        String name = queryAuthor(url);
        if (name == null) {
            return;
        }
        synchronized (ProfileFeedMerger.class) {
            FeedState state = states.get(name.toLowerCase(Locale.ROOT));
            if (state == null) {
                return;
            }
            state.cancelPrefetch();
            state.prefetchUrl = url;
            state.nativeStatus = new AtomicInteger(NATIVE_NOT_ASKED);
            FeedSnapshot snapshot = new FeedSnapshot(state, url);
            state.prefetchedNative = networkExecutor.submit(
                    () -> fetchNative(context, name, snapshot, basicAuth, userAgent));
            if ("Overview".equalsIgnoreCase(state.tab)
                    && !state.hasArchive("t1") && !state.archiveExhausted.contains("t1")) {
                String commentsUrl = archiveSearchUrl(
                        "t1", name, state.oldestCommentCreatedUtc);
                state.prefetchedComments = archiveExecutor.submit(
                        () -> fetchArchive(commentsUrl, "t1", userAgent, true));
            }
        }
    }

    static void dropLossy(List<Thing> things) {
        for (Iterator<Thing> it = things.iterator(); it.hasNext(); ) {
            Thing thing = it.next();
            if ("t3".equals(thing.kind) && RemovalIndicator.lossy(thing.data)) it.remove();
        }
    }

    static void scheduleMedia(List<Thing> archived, NativePage nativePage, String userAgent) {
        Set<String> nativeIds = new HashSet<>();
        if (nativePage != null) {
            for (Thing thing : nativePage.things) nativeIds.add(thing.key());
        }
        for (Thing thing : archived) {
            if ("t3".equals(thing.kind) && !nativeIds.contains(thing.key())) {
                ArchiveMedia.schedule(thing.data, userAgent);
            }
        }
    }

    public static boolean isArchiveUrl(String url) {
        return ArcticShiftApi.isArchiveUrl(url);
    }

    public static boolean isProfileArchiveRequest(String url) {
        if (!isArchiveUrl(url)) return false;
        Uri uri = Uri.parse(url);
        String path = uri.getPath();
        return "https".equals(uri.getScheme()) && queryAuthor(url) != null
                && ("/api/posts/search".equals(path) || "/api/comments/search".equals(path));
    }

    public static boolean isBufferedArchiveRequest(String url) {
        return isProfileArchiveRequest(url) && (Uri.parse(url).getQueryParameter("mix_cached") != null
                || isEndRequest(url));
    }

    private static boolean isEndRequest(String url) {
        return isArchiveUrl(url) && Uri.parse(url).getQueryParameter(END) != null;
    }

    public static Map<String, String> sanitizeHeaders(String url, Map<String, String> headers) {
        if (isArchiveUrl(url)) {
            headers.remove("Authorization");
        }
        return headers;
    }

    /** Waits for Reddit's own page and returns its HTTP status or one of the NATIVE values. */
    static int nativeStatus(String url) {
        String name = queryAuthor(url);
        if (name == null) return NATIVE_NOT_ASKED;
        String key = name.toLowerCase(Locale.ROOT);
        FeedSnapshot snapshot;
        synchronized (ProfileFeedMerger.class) {
            FeedState state = states.get(key);
            if (state == null) return NATIVE_NOT_ASKED;
            snapshot = new FeedSnapshot(state, url);
        }
        if (snapshot.prefetchedNative == null) return NATIVE_NOT_ASKED;
        if (awaitNative(snapshot.prefetchedNative) == null) return snapshot.nativeStatus.get();
        return isCurrentPage(key, snapshot.generation) ? NATIVE_LOADED : NATIVE_NOT_ASKED;
    }

    public static String merge(Context context, String url, String body,
                               String basicAuth, String userAgent) {
        if (body == null) return null;
        if (isEndRequest(url)) {
            try {
                return RedditListings.listing(new JSONArray(), null).toString();
            } catch (Exception error) {
                return null;
            }
        }
        if (!isArchiveUrl(url)) {
            markNativeProfileItems(url, body);
            return body;
        }
        if (HiddenFeed.isUrl(url)) return body;
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        try {
            String name = queryAuthor(url);
            if (name == null) {
                return UndeleteSettings.unhideProfileFeed() ? body : nativeListing(null);
            }
            String userKey = name.toLowerCase(Locale.ROOT);
            FeedSnapshot snapshot;
            synchronized (ProfileFeedMerger.class) {
                FeedState state = states.get(userKey);
                if (state == null) {
                    return UndeleteSettings.unhideProfileFeed() ? body : nativeListing(null);
                }
                snapshot = new FeedSnapshot(state, url);
            }

            boolean unhide = UndeleteSettings.unhideProfileFeed();
            String primaryKind = url.contains("/comments/") ? "t1" : "t3";
            Set<String> failedKinds = new HashSet<>();
            if (FAILED_ARCHIVE_BODY.equals(body)) failedKinds.add(primaryKind);
            List<Thing> archiveThings = unhide
                    && !isBufferedArchiveRequest(url)
                    ? parseArchiveThings(body, primaryKind) : new ArrayList<>();
            boolean fetched = !isBufferedArchiveRequest(url) && failedKinds.isEmpty();
            int postsFetched = "t3".equals(primaryKind) && fetched
                    ? archiveThings.size() : -1;
            int commentsFetched = "t1".equals(primaryKind) && fetched
                    ? archiveThings.size() : -1;
            // Counted above as fetched, so paging still follows the archive's own pages.
            dropLossy(archiveThings);
            if (unhide && "Overview".equalsIgnoreCase(snapshot.tab) && "t3".equals(primaryKind)) {
                if (snapshot.prefetchedComments != null) {
                    List<Thing> comments = awaitArchiveComments(snapshot, name, userAgent);
                    if (comments == null) {
                        failedKinds.add("t1");
                    } else {
                        commentsFetched = comments.size();
                        archiveThings.addAll(comments);
                    }
                }
            }
            long step = Diagnostics.traceElapsed(LOG_TAG, "profile archive merge input", started);
            NativePage nativePage = snapshot.prefetchedNative == null
                    ? fetchNative(context, name, snapshot, basicAuth, userAgent)
                    : awaitNative(snapshot.prefetchedNative);
            if (nativePage == null && snapshot.prefetchedNative != null
                    && snapshot.prefetchedNative.isCancelled()) {
                boolean current;
                synchronized (ProfileFeedMerger.class) {
                    current = stateFor(userKey).generation == snapshot.generation;
                }
                if (current) {
                    Log.i(LOG_TAG, "Retrying cancelled native " + snapshot.tab + " page");
                    nativePage = fetchNative(context, name, snapshot, basicAuth, userAgent);
                }
            }
            step = Diagnostics.traceElapsed(LOG_TAG, "profile native wait", step);
            if (!UndeleteSettings.unhideProfileFeed()) return nativeListing(nativePage);
            String listing = buildListing(userKey, snapshot, archiveThings, postsFetched, commentsFetched,
                    failedKinds, nativePage, userAgent);
            Diagnostics.traceElapsed(LOG_TAG, "profile build response", step);
            if ("t3".equals(primaryKind)) {
                scheduleMedia(archiveThings, nativePage, userAgent);
            }
            return listing;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Profile merge failed", error);
            if (!UndeleteSettings.unhideProfileFeed()) {
                try {
                    return RedditListings.listing(new JSONArray(), null).toString();
                } catch (Exception listingError) {
                    Log.w(LOG_TAG, "Cannot build empty native profile listing", listingError);
                    return null;
                }
            }
            return body;
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "profile merge total", started);
        }
    }

    private static String nativeListing(NativePage page) throws Exception {
        JSONArray children = new JSONArray();
        if (page != null) {
            for (Thing thing : page.things) {
                RemovalIndicator.markLive(thing.id());
                JSONObject child = new JSONObject();
                child.put("kind", thing.kind);
                child.put("data", thing.data);
                children.put(child);
            }
        }
        return RedditListings.listing(children, page == null ? null : page.primaryCursor()).toString();
    }

    /** The section whose first page the address asks Reddit for, if an empty answer means it is hidden. */
    static String nativeSection(Uri uri) {
        List<String> path = uri.getPathSegments();
        if (!UndeleteSettings.unhideProfileFeed() || !"oauth.reddit.com".equals(uri.getHost()) || path.size() != 3
                || !"user".equals(path.get(0)) || nullIfEmpty(uri.getQueryParameter("after")) != null) return null;
        // Nothing posted in a period says nothing about the rest of the profile.
        String sort = uri.getQueryParameter("sort");
        if (("top".equals(sort) || "controversial".equals(sort)) && !"all".equals(uri.getQueryParameter("t"))) {
            return null;
        }
        String section = path.get(2).replace(".json", "");
        return isSupportedTab(section) ? section : null;
    }

    private static void markNativeProfileItems(String url, String body) {
        String path = Uri.parse(url).getPath();
        if (path == null || !path.startsWith("/user/")) return;
        try {
            JSONObject root = new JSONObject(body);
            if (root.has(HiddenFeed.MARK)) return;
            JSONArray children = root.getJSONObject("data").getJSONArray("children");
            for (int i = 0; i < children.length(); i++) {
                JSONObject child = children.optJSONObject(i);
                if (child == null) continue;
                JSONObject data = child.optJSONObject("data");
                if (data != null) RemovalIndicator.markLive(data.optString("id"));
            }
        } catch (Exception error) {
            Log.w(LOG_TAG, "Cannot mark native profile items at " + Uri.parse(url).getPath(), error);
        }
    }

    /**
     * Joins a request for the same page that is still running. One that is no longer needed is left to
     * finish, since its answer is cached. A failure is the caller's to report.
     */
    static synchronized Future<List<Thing>> shareArchive(String url, String kind, String userAgent) {
        for (Iterator<Future<List<Thing>>> it = archiveRequests.values().iterator(); it.hasNext(); ) {
            if (it.next().isDone()) it.remove();
        }
        Future<List<Thing>> request = archiveRequests.get(url);
        if (request == null) {
            request = archiveExecutor.submit(() -> fetchArchive(url, kind, userAgent, false));
            archiveRequests.put(url, request);
        }
        return request;
    }

    private static List<Thing> fetchArchive(String url, String kind, String userAgent, boolean notify) {
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        try {
            JSONArray data = ArcticShiftApi.search(url, userAgent, notify);
            return data == null ? null : parseArchiveThings(data, kind);
        } catch (Exception error) {
            Log.w(LOG_TAG, "Archive request failed at " + Uri.parse(url).getPath(), error);
            return null;
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "profile archive fetch kind=" + kind, started);
        }
    }

    private static List<Thing> parseArchiveThings(String body, String kind) throws Exception {
        return parseArchiveThings(new JSONObject(body).optJSONArray("data"), kind);
    }

    private static List<Thing> parseArchiveThings(JSONArray data, String kind) throws Exception {
        List<Thing> things = new ArrayList<>();
        if (data == null) {
            return things;
        }
        for (int i = 0; i < data.length(); i++) {
            JSONObject value = data.optJSONObject(i);
            if (value == null) {
                continue;
            }
            keepValidMedia(value);
            if ("t1".equals(kind) && !value.has("name")) {
                value.put("name", "t1_" + value.optString("id"));
            }
            if ("t3".equals(kind)) {
                PostPreviews.ensure(value);
                ArchiveMedia.stripKnown(value);
            }
            things.add(new Thing(kind, value, true));
        }
        return things;
    }

    /**
     * Keeps a gallery's media the archive saved fully, so Sync shows it as a gallery like Reddit's copy.
     * The archive also keeps media still processing when it was saved, which Sync can't read.
     */
    private static void keepValidMedia(JSONObject post) throws JSONException {
        JSONObject media = post.optJSONObject("media_metadata");
        JSONObject valid = new JSONObject();
        if (media != null) {
            for (Iterator<String> ids = media.keys(); ids.hasNext(); ) {
                String id = ids.next();
                JSONObject item = media.optJSONObject(id);
                if (item != null && "valid".equals(item.optString("status")) && item.has("s")) valid.put(id, item);
            }
        }
        // A gallery lists only the media kept.
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (items != null) {
            JSONArray kept = new JSONArray();
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item != null && valid.has(item.optString("media_id"))) kept.put(item);
            }
            if (kept.length() == 0) post.remove("gallery_data");
            else gallery.put("items", kept);
        }
        if (media != null && valid.length() < media.length()) {
            Log.i(LOG_TAG, "Dropped " + (media.length() - valid.length()) + " of " + media.length() + " unprocessed archived media");
        }
        if (valid.length() == 0) post.remove("media_metadata");
        else post.put("media_metadata", valid);
    }

    /** Fills only missing context for archive comments that will be sent to Sync. */
    static void enrichComments(List<Thing> comments, List<Thing> archive, NativePage nativePage,
                               String userAgent) {
        if (comments.isEmpty()) return;
        Map<String, JSONObject> posts = new HashMap<>();
        for (Thing thing : archive) {
            if ("t3".equals(thing.kind)) posts.put(thing.id(), thing.data);
        }
        if (nativePage != null) {
            for (Thing thing : nativePage.things) {
                if ("t3".equals(thing.kind)) posts.put(thing.id(), thing.data);
            }
        }
        Set<String> missing = new LinkedHashSet<>();
        for (Thing thing : comments) {
            JSONObject comment = thing.data;
            String id = stripPrefix(comment.optString("link_id"));
            if (id.isEmpty()) continue;
            applyLinkMetadata(comment, posts.get(id), id);
            JSONObject cached;
            synchronized (ProfileFeedMerger.class) {
                cached = postMetadataCache.get(id);
            }
            applyLinkMetadata(comment, cached, id);
            if (cached == null && (missingField(comment, "link_title") || missingField(comment, "link_author")
                    || missingField(comment, "link_url") || missingField(comment, "link_permalink"))) {
                missing.add(id);
            }
        }
        boolean tracing = Diagnostics.tracing();
        if (tracing) Diagnostics.trace(LOG_TAG, "profile linked rows=" + comments.size()
                + " lookup=" + missing.size());
        if (missing.isEmpty() || ArcticShiftRateLimit.isThrottled()) return;

        long started = tracing ? SystemClock.elapsedRealtime() : 0;
        Map<String, JSONObject> fetched = new HashMap<>();
        try {
            JSONArray rows = ArcticShiftApi.postsByIds(missing, "id,title,author,url,subreddit", userAgent);
            for (int i = 0; rows != null && i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                if (row != null) fetched.put(row.optString("id"), row);
            }
        } catch (Exception error) {
            Log.w(LOG_TAG, "Archive post metadata lookup failed: " + error.getClass().getSimpleName());
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "profile linked post lookup", started);
        }
        synchronized (ProfileFeedMerger.class) {
            postMetadataCache.putAll(fetched);
            while (postMetadataCache.size() > MAX_POST_METADATA_CACHE) {
                String oldest = postMetadataCache.keySet().iterator().next();
                postMetadataCache.remove(oldest);
            }
        }
        for (Thing thing : comments) {
            String id = stripPrefix(thing.data.optString("link_id"));
            JSONObject post = fetched.get(id);
            if (post != null) applyLinkMetadata(thing.data, post, id);
        }
    }

    private static void applyLinkMetadata(JSONObject comment, JSONObject post, String id) {
        if (post != null) {
            copyIfMissing(post, "title", comment, "link_title");
            copyIfMissing(post, "author", comment, "link_author");
            copyIfMissing(post, "url", comment, "link_url");
        }
        if (missingField(comment, "link_permalink")) {
            String subreddit = comment.optString("subreddit");
            if (subreddit.isEmpty() && post != null) subreddit = post.optString("subreddit");
            if (!subreddit.isEmpty()) put(comment, "link_permalink", "/r/" + subreddit + "/comments/" + id);
        }
    }

    private static boolean missingField(JSONObject data, String key) {
        return data.isNull(key) || data.optString(key).isEmpty();
    }

    private static void copyIfMissing(JSONObject source, String sourceKey, JSONObject target, String targetKey) {
        if (missingField(target, targetKey) && !missingField(source, sourceKey)) {
            put(target, targetKey, source.opt(sourceKey));
        }
    }

    private static void put(JSONObject target, String key, Object value) {
        try {
            target.put(key, value);
        } catch (Exception error) {
            Log.w(LOG_TAG, "Cannot set profile metadata " + key, error);
        }
    }

    private static NativePage fetchNative(Context context, String name, FeedSnapshot state,
                                           String basicAuth, String userAgent) {
        if (state.pendingNative >= NATIVE_PAGE_LIMIT) {
            return new NativePage(new ArrayList<>(), new HashMap<>(state.nativeAfter));
        }
        try {
            String accessToken = accessToken(basicAuth, userAgent, state.nativeStatus);
            if (accessToken == null) return null;
            String tab = state.tab.toLowerCase(Locale.ROOT);
            NativePage page = "overview".equals(tab)
                    ? requestOverview(accessToken, userAgent, name, state)
                    : requestNativeTab(accessToken, userAgent, name, tab, state);
            if (page == null) return null;
            if (OAuthClientSettings.enabled() && !basicAuth.equals(OAuthClientSettings.basicAuthorization())) {
                return null;
            }
            return page;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception error) {
            state.nativeStatus.set(NATIVE_UNREACHABLE);
            Log.w(LOG_TAG, "Native " + state.tab + " failed", error);
            return null;
        }
    }

    /** The active account's token, or null without one, when the status tells whether Reddit was asked. */
    static String accessToken(String basicAuth, String userAgent, AtomicInteger status) {
        if (basicAuth == null || basicAuth.isEmpty()
                || (OAuthClientSettings.enabled() && !OAuthClientSettings.isConfigured())) {
            Log.w(LOG_TAG, "Native request has no configured client");
            return null;
        }
        String refreshToken = SyncPreferences.global().getString("refresh_token", null);
        if (refreshToken == null || refreshToken.isEmpty()) {
            Log.w(LOG_TAG, "Native request has no refresh token");
            return null;
        }
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        String accessToken = AccessTokens.get(basicAuth, refreshToken, userAgent);
        Diagnostics.traceElapsed(LOG_TAG, "profile native token", started);
        if (accessToken == null) {
            status.set(NATIVE_UNREACHABLE);
            Log.w(LOG_TAG, "Native access token unavailable");
            return null;
        }
        OAuthClientSettings.rememberRefreshToken(refreshToken);
        return accessToken;
    }

    private static NativePage requestOverview(String accessToken, String userAgent, String name,
                                              FeedSnapshot state) throws InterruptedException {
        // Reddit rejects other users' Overview requests. Its two public listings have separate cursors.
        String submitted = "submitted";
        String comments = "comments";
        boolean parallel = !nativeExhausted(state, submitted) && !nativeExhausted(state, comments);
        Future<NativePage> commentRequest = parallel ? overviewExecutor.submit(
                () -> requestNativeTab(accessToken, userAgent, name, comments, state)) : null;
        List<Thing> combined = new ArrayList<>();
        Map<String, String> cursors = new HashMap<>();
        try {
            addNativePage(combined, cursors, requestNativeTab(accessToken, userAgent, name, submitted, state));
            addNativePage(combined, cursors, commentRequest == null
                    ? requestNativeTab(accessToken, userAgent, name, comments, state) : commentRequest.get());
        } catch (ExecutionException failure) {
            Log.w(LOG_TAG, "Native comments failed", failure);
        } finally {
            if (commentRequest != null && !commentRequest.isDone()) commentRequest.cancel(true);
        }
        return cursors.isEmpty() ? null : new NativePage(combined, cursors);
    }

    private static void addNativePage(List<Thing> combined, Map<String, String> cursors, NativePage page) {
        if (page == null) return;
        combined.addAll(page.things);
        cursors.putAll(page.cursors);
    }

    private static boolean nativeExhausted(FeedSnapshot state, String tab) {
        return state.nativeStarted.contains(tab) && state.nativeAfter.get(tab) == null;
    }

    private static NativePage requestNativeTab(String accessToken, String userAgent, String name,
                                               String tab, FeedSnapshot state) {
        return nativeExhausted(state, tab)
                ? new NativePage(new ArrayList<>(), Collections.singletonMap(tab, null))
                : requestListing(accessToken, userAgent, name, tab, NATIVE_PAGE_LIMIT,
                        state.nativeAfter.get(tab), state.nativeStatus);
    }

    /** One page of a profile listing, newest first. Null when it failed, with the status set. */
    static NativePage requestListing(String accessToken, String userAgent, String name, String tab,
                                     int limit, String after, AtomicInteger nativeStatus) {
        try {
            StringBuilder url = new StringBuilder(REDDIT_URL)
                    .append("user/").append(encode(name)).append('/')
                    .append(tab).append(".json?limit=")
                    .append(limit)
                    .append("&sr_detail=true&sort=new");
            if (after != null) {
                url.append("&after=").append(encode(after));
            }

            HttpURLConnection connection =
                    (HttpURLConnection) new URL(url.toString()).openConnection();
            connection.setRequestMethod("GET");
            configureConnection(connection, userAgent);
            connection.setRequestProperty("Authorization", "bearer " + accessToken);
            boolean tracing = Diagnostics.tracing();
            long started = tracing ? SystemClock.elapsedRealtime() : 0;
            long connected = started;
            long headers = started;
            int status = 0;
            String body;
            try {
                if (tracing) {
                    connection.connect();
                    connected = SystemClock.elapsedRealtime();
                }
                status = connection.getResponseCode();
                if (tracing) headers = SystemClock.elapsedRealtime();
                if (status != 200) {
                    nativeStatus.set(status);
                    Log.w(LOG_TAG, "Native " + tab + " HTTP " + status);
                    return null;
                }
                body = Requester.parseString(connection);
            } finally {
                connection.disconnect();
                if (tracing) {
                    long now = SystemClock.elapsedRealtime();
                    Diagnostics.trace(LOG_TAG, "profile native " + tab
                            + " status=" + status + " connect=" + (connected - started)
                            + " headers=" + (headers < connected ? -1 : headers - connected)
                            + " body=" + (status == 200 ? now - headers : -1) + " ms=" + (now - started));
                }
            }

            JSONObject data = new JSONObject(body).optJSONObject("data");
            if (data == null) {
                return null;
            }
            List<Thing> things = new ArrayList<>();
            JSONArray children = data.optJSONArray("children");
            if (children != null) {
                for (int i = 0; i < children.length(); i++) {
                    JSONObject child = children.optJSONObject(i);
                    JSONObject value = child == null ? null : child.optJSONObject("data");
                    if (value != null) {
                        String kind = child.optString("kind", value.has("body") ? "t1" : "t3");
                        if ("t1".equals(kind) || "t3".equals(kind)) {
                            if ("t3".equals(kind)) PostPreviews.ensureMissingVideoPreview(value);
                            things.add(new Thing(kind, value, false));
                        }
                    }
                }
            }
            Map<String, String> cursors = new HashMap<>();
            cursors.put(tab, nullIfEmpty(data.optString("after")));
            Log.i(LOG_TAG, "Native " + tab + " items=" + things.size()
                    + " cursor=" + (cursors.get(tab) != null));
            return new NativePage(things, cursors);
        } catch (InterruptedIOException error) {
            nativeStatus.set(NATIVE_UNREACHABLE);
            Log.i(LOG_TAG, "Cancelled native " + tab + " request");
            return null;
        } catch (Exception error) {
            nativeStatus.set(NATIVE_UNREACHABLE);
            Log.w(LOG_TAG, "Native " + tab + " request failed", error);
            return null;
        }
    }

    private static String buildListing(String userKey, FeedSnapshot snapshot,
                                       List<Thing> fetchedArchive, int postsFetched,
                                       int commentsFetched, Set<String> failedKinds,
                                       NativePage nativePage, String userAgent) throws Exception {
        JSONArray children = new JSONArray();
        List<Thing> displayedComments = new ArrayList<>();
        String after = null;
        boolean mayContinue;
        synchronized (ProfileFeedMerger.class) {
            FeedState state = stateFor(userKey);
            if (state.generation != snapshot.generation) {
                Log.i(LOG_TAG, "Discarding stale " + snapshot.tab + " page");
                return RedditListings.listing(children, null).toString();
            }
            for (String kind : new String[] {"t3", "t1"}) {
                int count = "t3".equals(kind) ? postsFetched : commentsFetched;
                if (count >= 0 && count < ARCHIVE_LIMIT) state.archiveExhausted.add(kind);
            }
            for (Thing thing : fetchedArchive) {
                state.archive.add(thing);
                long created = createdUtc(thing.data);
                if (created == 0L) continue;
                if ("t1".equals(thing.kind)) {
                    if (state.oldestCommentCreatedUtc == null
                            || created < state.oldestCommentCreatedUtc) {
                        state.oldestCommentCreatedUtc = created;
                    }
                } else if (state.oldestPostCreatedUtc == null
                        || created < state.oldestPostCreatedUtc) {
                    state.oldestPostCreatedUtc = created;
                }
            }
            if (nativePage != null) {
                state.nativeAfter.putAll(nativePage.cursors);
                state.nativeStarted.addAll(nativePage.cursors.keySet());
                for (Thing thing : nativePage.things) {
                    state.nativePending.add(thing);
                    String listing = "t1".equals(thing.kind) ? "comments" : "submitted";
                    long created = createdUtc(thing.data);
                    if (created > 0L) {
                        Long oldest = state.nativeOldest.get(listing);
                        if (oldest == null || created < oldest) {
                            state.nativeOldest.put(listing, created);
                        }
                    }
                }
            }
            Map<String, Thing> candidates = new LinkedHashMap<>();
            for (Thing thing : state.nativePending) {
                if (thing.key() != null) candidates.put(thing.key(), thing);
            }
            for (Iterator<Thing> it = state.archive.iterator(); it.hasNext();) {
                Thing thing = it.next();
                if (state.seen.contains(thing.key()) || candidates.containsKey(thing.key())) {
                    it.remove();
                } else if (thing.key() != null) {
                    candidates.put(thing.key(), thing);
                }
            }
            List<Thing> ordered = new ArrayList<>(candidates.values());
            Collections.sort(ordered, (left, right) -> Long.compare(
                    createdUtc(right.data), createdUtc(left.data)));
            Set<Thing> consumed = new HashSet<>();
            for (Thing thing : ordered) {
                String key = thing.key();
                if (state.seen.contains(key)) {
                    consumed.add(thing);
                    continue;
                }
                if (thing.archive) {
                    String listing = "t1".equals(thing.kind) ? "comments" : "submitted";
                    boolean started = state.nativeStarted.contains(listing);
                    Long oldest = state.nativeOldest.get(listing);
                    boolean covered = started && (state.nativeAfter.get(listing) == null
                            || oldest != null && createdUtc(thing.data) >= oldest);
                    if (nativePage != null && started && !covered) continue;
                    if (!thing.allowed("user:" + userKey)) {
                        consumed.add(thing);
                        continue;
                    }
                    if (covered) RemovalIndicator.markArchive(thing.id());
                } else {
                    RemovalIndicator.markLive(thing.id());
                }
                state.seen.add(key);
                consumed.add(thing);
                JSONObject child = new JSONObject();
                child.put("kind", thing.kind);
                child.put("data", thing.data);
                children.put(child);
                if (thing.archive && "t1".equals(thing.kind)) displayedComments.add(thing);
                after = thing.fullName();
                if (children.length() >= NATIVE_PAGE_LIMIT) break;
            }
            state.archive.removeAll(consumed);
            state.nativePending.removeAll(consumed);
            trimSeen(state.seen);
            // A failed kind can't promise another page, or an outage would page through empty ones forever.
            boolean morePosts = state.hasArchive("t3")
                    || !state.archiveExhausted.contains("t3") && !failedKinds.contains("t3");
            boolean moreComments = state.hasArchive("t1")
                    || !state.archiveExhausted.contains("t1") && !failedKinds.contains("t1");
            boolean archiveMore = "Comments".equalsIgnoreCase(state.tab) ? moreComments
                    : "Submitted".equalsIgnoreCase(state.tab) ? morePosts : morePosts || moreComments;
            mayContinue = archiveMore || !state.nativePending.isEmpty();
            if (nativePage != null) {
                for (String cursor : state.nativeAfter.values()) {
                    if (cursor != null) mayContinue = true;
                }
            }
            if (after == null && mayContinue) after = "mix_" + ++state.page;
            Log.i(LOG_TAG, "Merged " + state.tab + " archive=" + fetchedArchive.size()
                    + " native=" + (nativePage == null ? -1 : nativePage.things.size())
                    + " shown=" + children.length() + " more=" + mayContinue);
        }
        enrichComments(displayedComments, fetchedArchive, nativePage, userAgent);
        if (!isCurrentPage(userKey, snapshot.generation)) return RedditListings.listing(new JSONArray(), null).toString();
        return RedditListings.listing(children, mayContinue ? after : null).toString();
    }

    /** A profile tab or sort can change while the final rows are being enriched. */
    private static synchronized boolean isCurrentPage(String userKey, long generation) {
        FeedState state = states.get(userKey);
        return state != null && state.generation == generation;
    }

    private static void trimSeen(Set<String> seen) {
        while (seen.size() > MAX_SEEN_IDS) seen.remove(seen.iterator().next());
    }

    private static String archiveSearchUrl(String kind, String name, Long before) {
        return ArcticShiftApi.searchUrl(kind, name, before, ARCHIVE_LIMIT);
    }

    private static boolean isSupportedTab(String tab) {
        return "Overview".equalsIgnoreCase(tab)
                || "Submitted".equalsIgnoreCase(tab)
                || "Comments".equalsIgnoreCase(tab);
    }

    static long createdUtc(JSONObject value) {
        return value.optLong("created_utc", 0L);
    }

    private static FeedState stateFor(String key) {
        FeedState state = states.get(key);
        if (state == null) {
            state = new FeedState();
            states.put(key, state);
        }
        return state;
    }

    private static String queryAuthor(String url) {
        return nullIfEmpty(Uri.parse(url).getQueryParameter("author"));
    }

    private static String stripPrefix(String id) {
        int separator = id.indexOf('_');
        return separator >= 0 ? id.substring(separator + 1) : id;
    }

    private static List<Thing> awaitArchiveComments(FeedSnapshot snapshot, String name,
                                                     String userAgent) {
        if (snapshot.prefetchedComments != null) {
            try {
                return snapshot.prefetchedComments.get();
            } catch (CancellationException error) {
                Log.i(LOG_TAG, "Cancelled prefetched archive comments");
                return null;
            } catch (Exception error) {
                Log.w(LOG_TAG, "Prefetched archive comments failed", error);
                return null;
            }
        }
        return fetchArchive(
                archiveSearchUrl("t1", name, snapshot.oldestCommentCreatedUtc), "t1", userAgent, true);
    }

    private static NativePage awaitNative(Future<NativePage> request) {
        try {
            return request.get();
        } catch (CancellationException error) {
            Log.i(LOG_TAG, "Cancelled prefetched native page");
            return null;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Prefetched native page failed", error);
            return null;
        }
    }

    private static void configureConnection(HttpURLConnection connection, String userAgent) {
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        if (userAgent != null && !userAgent.isEmpty()) {
            connection.setRequestProperty("User-Agent", userAgent);
        }
    }

    private static String nullIfEmpty(String value) {
        return value == null || value.isEmpty() || "null".equals(value) ? null : value;
    }

    private static String encode(String value) {
        return Uri.encode(value);
    }

    private static final class FeedState {
        String key;
        long generation;
        final List<Thing> archive = new ArrayList<>();
        final List<Thing> nativePending = new ArrayList<>();
        final Set<String> archiveExhausted = new HashSet<>();
        final Map<String, Long> nativeOldest = new HashMap<>();
        int page;
        final Set<String> nativeStarted = new HashSet<>();

        boolean hasArchive(String kind) {
            for (Thing thing : archive) {
                if (kind.equals(thing.kind)) return true;
            }
            return false;
        }
        String tab;
        Long oldestPostCreatedUtc;
        Long oldestCommentCreatedUtc;
        final Map<String, String> nativeAfter = new HashMap<>();
        String prefetchUrl;
        Future<List<Thing>> prefetchedComments;
        Future<NativePage> prefetchedNative;
        AtomicInteger nativeStatus = new AtomicInteger(NATIVE_NOT_ASKED);
        final Set<String> seen = new LinkedHashSet<>();

        void resetPaging() {
            generation++;
            oldestPostCreatedUtc = null;
            oldestCommentCreatedUtc = null;
            nativeAfter.clear();
            nativeOldest.clear();
            nativeStarted.clear();
            archive.clear();
            archiveExhausted.clear();
            nativePending.clear();
            page = 0;
            cancelPrefetch();
            seen.clear();
        }

        void cancelPrefetch() {
            if (prefetchedNative != null) {
                prefetchedNative.cancel(true);
            }
            prefetchUrl = null;
            prefetchedComments = null;
            prefetchedNative = null;
        }
    }

    private static final class FeedSnapshot {
        final long generation;
        final String tab;
        final Long oldestCommentCreatedUtc;
        final Map<String, String> nativeAfter = new HashMap<>();
        final Future<List<Thing>> prefetchedComments;
        final Future<NativePage> prefetchedNative;
        final AtomicInteger nativeStatus;
        final Set<String> nativeStarted = new HashSet<>();
        final int pendingNative;

        FeedSnapshot(FeedState state, String url) {
            generation = state.generation;
            tab = state.tab;
            oldestCommentCreatedUtc = state.oldestCommentCreatedUtc;
            nativeAfter.putAll(state.nativeAfter);
            nativeStarted.addAll(state.nativeStarted);
            pendingNative = state.nativePending.size();
            boolean matchesPrefetch = url.equals(state.prefetchUrl);
            prefetchedComments = matchesPrefetch ? state.prefetchedComments : null;
            prefetchedNative = matchesPrefetch ? state.prefetchedNative : null;
            nativeStatus = state.nativeStatus;
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    static final class Thing {
        final String kind;
        final JSONObject data;
        final boolean archive;

        Thing(String kind, JSONObject data, boolean archive) {
            this.kind = kind;
            this.data = data;
            this.archive = archive;
        }

        String id() {
            return data.optString("id");
        }

        String key() {
            String id = id();
            return id.isEmpty() ? null : kind + ':' + id;
        }

        /** Whether the filter of the profile, else the one for posts or comments, shows it. */
        boolean allowed(String feed) {
            return "t1".equals(kind) ? UndeleteSettings.allowsProfileComment(reason(), feed)
                    : UndeleteSettings.allows(reason(), feed);
        }

        String fullName() {
            String id = data.optString("id");
            return id.isEmpty() ? null : kind + '_' + id;
        }

        /** The archive copy rarely records a removal, so one learned by opening the item counts too. */
        String reason() {
            String reason = RemovalIndicator.reason(data, "t3".equals(kind));
            return reason != null ? reason : RemovalIndicator.rememberedReason(id());
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    static final class NativePage {
        final List<Thing> things;
        final Map<String, String> cursors;

        NativePage(List<Thing> things, Map<String, String> cursors) {
            this.things = things;
            this.cursors = cursors;
        }

        /** The cursor for a listing that follows one tab, used where only one is being served. */
        String primaryCursor() {
            for (String cursor : cursors.values()) {
                if (cursor != null) return cursor;
            }
            return null;
        }
    }
}
