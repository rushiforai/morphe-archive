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
import android.content.SharedPreferences;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.mix.extension.reddit.ArcticShiftApi;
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

    private static final ExecutorService networkExecutor = Executors.newFixedThreadPool(2);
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
        if (!isSupportedTab(tab)) return originalUrl;

        SortOption option = SortOption.profile(access, sort);
        String stateKey = tab.toLowerCase(Locale.ROOT) + '|' + option.stateKey();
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
            state.fresh = fresh || changed;
            state.key = stateKey;
            state.tab = tab;
            state.sort = option.name;
            state.time = option.time;
            String kind = "Comments".equalsIgnoreCase(tab) ? "t1" : "t3";
            before = "t1".equals(kind) ? state.oldestCommentCreatedUtc : state.oldestPostCreatedUtc;
            buffered = "new".equals(state.sort)
                    && (state.hasArchive(kind) || state.archiveExhausted.contains(kind));
        }
        if (!buffered && ArcticShiftRateLimit.isThrottled()) return originalUrl;
        String kind = "Comments".equalsIgnoreCase(tab) ? "t1" : "t3";
        String url = archiveSearchUrl(kind, name, before);
        return buffered ? url + "&mix_cached=" + encode(after) : url;
    }

    public static void prefetch(Context context, String url, String basicAuth,
                                String userAgent) {
        if (!UndeleteSettings.unhideProfileFeed() || !isArchiveUrl(url) || isEndRequest(url)) {
            return;
        }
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
            FeedSnapshot snapshot = new FeedSnapshot(state, url);
            state.prefetchedNative = networkExecutor.submit(
                    () -> fetchNative(context, name, snapshot, basicAuth, userAgent));
            if ("Overview".equalsIgnoreCase(state.tab)
                    && (!"new".equals(state.sort)
                    || !state.hasArchive("t1") && !state.archiveExhausted.contains("t1"))) {
                String commentsUrl = archiveSearchUrl(
                        "t1", name, state.oldestCommentCreatedUtc);
                state.prefetchedComments = networkExecutor.submit(
                        () -> fetchArchiveComments(commentsUrl, userAgent));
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
            if (!UndeleteSettings.unhideProfileFeed()) markNativeProfileItems(url, body);
            return body;
        }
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
            List<Thing> archiveThings = unhide
                    && !isBufferedArchiveRequest(url)
                    ? parseArchiveThings(body, primaryKind) : new ArrayList<>();
            int postsFetched = "t3".equals(primaryKind) && !isBufferedArchiveRequest(url)
                    ? archiveThings.size() : -1;
            int commentsFetched = "t1".equals(primaryKind) && !isBufferedArchiveRequest(url)
                    ? archiveThings.size() : -1;
            // Counted above as fetched, so paging still follows the archive's own pages.
            for (java.util.Iterator<Thing> it = archiveThings.iterator(); it.hasNext(); ) {
                Thing thing = it.next();
                if ("t3".equals(thing.kind) && RemovalIndicator.lossy(thing.data)) it.remove();
            }
            if (unhide && "Overview".equalsIgnoreCase(snapshot.tab) && "t3".equals(primaryKind)) {
                if (snapshot.prefetchedComments != null) {
                    List<Thing> comments = awaitArchiveComments(snapshot, name, userAgent);
                    commentsFetched = comments.size();
                    archiveThings.addAll(comments);
                }
            } else if (unhide && "t1".equals(primaryKind)) {
                enrichComments(archiveThings, userAgent);
            }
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
            if (!UndeleteSettings.unhideProfileFeed()) return nativeListing(nativePage);
            String listing = "new".equals(snapshot.sort)
                    ? buildBufferedListing(userKey, snapshot, archiveThings, postsFetched, commentsFetched, nativePage)
                    : buildListing(userKey, snapshot, archiveThings, nativePage);
            if ("t3".equals(primaryKind)) {
                Set<String> nativeIds = new HashSet<>();
                if (nativePage != null) {
                    for (Thing thing : nativePage.things) nativeIds.add(thing.key());
                }
                for (Thing thing : archiveThings) {
                    if ("t3".equals(thing.kind) && !nativeIds.contains(thing.key())) {
                        ArchiveMedia.schedule(thing.data, userAgent);
                    }
                }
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

    private static void markNativeProfileItems(String url, String body) {
        String path = Uri.parse(url).getPath();
        if (path == null || !path.startsWith("/user/")) return;
        try {
            JSONArray children = new JSONObject(body).getJSONObject("data").getJSONArray("children");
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

    private static List<Thing> fetchArchiveComments(String url, String userAgent) {
        try {
            List<Thing> comments = parseArchiveThings(ArcticShiftApi.get(url, userAgent), "t1");
            enrichComments(comments, userAgent);
            return comments;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Archive comments request failed at " + Uri.parse(url).getPath(), error);
            return new ArrayList<>();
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

    private static void enrichComments(List<Thing> things, String userAgent) {
        Set<String> linkIds = new LinkedHashSet<>();
        for (Thing thing : things) {
            if ("t1".equals(thing.kind)) {
                String id = stripPrefix(thing.data.optString("link_id"));
                if (!id.isEmpty()) {
                    linkIds.add(id);
                }
            }
        }
        if (linkIds.isEmpty()) {
            return;
        }

        Map<String, JSONObject> postsById = new HashMap<>();
        synchronized (ProfileFeedMerger.class) {
            for (String id : linkIds) {
                JSONObject cached = postMetadataCache.get(id);
                if (cached != null) {
                    postsById.put(id, cached);
                }
            }
        }
        linkIds.removeAll(postsById.keySet());
        if (!linkIds.isEmpty() && !ArcticShiftRateLimit.isThrottled()) {
            List<Thing> linkedPosts;
            try {
                linkedPosts = parseArchiveThings(ArcticShiftApi.postsByIds(linkIds,
                        "id,title,author,url,subreddit", userAgent), "t3");
            } catch (Exception error) {
                Log.w(LOG_TAG, "Archive post metadata lookup failed for " + linkIds.size() + " IDs", error);
                linkedPosts = new ArrayList<>();
            }
            synchronized (ProfileFeedMerger.class) {
                for (Thing post : linkedPosts) {
                    String id = post.data.optString("id");
                    postsById.put(id, post.data);
                    postMetadataCache.put(id, post.data);
                }
                while (postMetadataCache.size() > MAX_POST_METADATA_CACHE) {
                    String oldest = postMetadataCache.keySet().iterator().next();
                    postMetadataCache.remove(oldest);
                }
            }
        }
        for (Thing thing : things) {
            if (!"t1".equals(thing.kind)) {
                continue;
            }
            JSONObject post = postsById.get(stripPrefix(thing.data.optString("link_id")));
            if (post == null) {
                continue;
            }
            copyIfPresent(post, "title", thing.data, "link_title");
            copyIfPresent(post, "author", thing.data, "link_author");
            copyIfPresent(post, "url", thing.data, "link_url");
            String subreddit = post.optString("subreddit");
            String postId = post.optString("id");
            if (!subreddit.isEmpty() && !postId.isEmpty()) {
                put(thing.data, "link_permalink", "/r/" + subreddit + "/comments/" + postId);
            }
        }
    }

    private static void copyIfPresent(JSONObject source, String sourceKey,
                                      JSONObject target, String targetKey) {
        if (source.has(sourceKey) && !source.isNull(sourceKey)) {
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
        if ("new".equals(state.sort) && state.pendingNative >= NATIVE_PAGE_LIMIT) {
            return new NativePage(new ArrayList<>(), new HashMap<>(state.nativeAfter));
        }
        try {
            if (basicAuth == null || basicAuth.isEmpty()
                    || (OAuthClientSettings.enabled() && !OAuthClientSettings.isConfigured())) {
                Log.w(LOG_TAG, "Native request has no configured client");
                return null;
            }
            SharedPreferences prefs = SyncPreferences.global();
            String refreshToken = prefs.getString("refresh_token", null);
            if (refreshToken == null || refreshToken.isEmpty()) {
                Log.w(LOG_TAG, "Native request has no refresh token");
                return null;
            }
            String accessToken = AccessTokens.get(basicAuth, refreshToken, userAgent);
            if (accessToken == null) {
                Log.w(LOG_TAG, "Native access token unavailable");
                return null;
            }
            OAuthClientSettings.rememberRefreshToken(refreshToken);
            String tab = state.tab.toLowerCase(Locale.ROOT);
            if ("overview".equals(tab)) {
                // Reddit rejects /user/<name>/overview.json for other users with 403,
                // so an overview is assembled from the public submissions and comments listings,
                // each paged with its own cursor.
                List<Thing> combined = new ArrayList<>();
                Map<String, String> cursors = new HashMap<>();
                for (String listing : new String[] {"submitted", "comments"}) {
                    if (state.nativeStarted.contains(listing)
                            && state.nativeAfter.get(listing) == null) {
                        cursors.put(listing, null);
                        continue;
                    }
                    NativePage page = requestListing(
                            accessToken, userAgent, name, listing, state, state.nativeAfter.get(listing));
                    if (page == null) continue;
                    combined.addAll(page.things);
                    cursors.put(listing, page.cursors.get(listing));
                }
                return cursors.isEmpty() ? null : new NativePage(combined, cursors);
            }
            NativePage page = state.nativeStarted.contains(tab)
                    && state.nativeAfter.get(tab) == null
                    ? new NativePage(new ArrayList<>(), Collections.singletonMap(tab, null))
                    : requestListing(accessToken, userAgent, name, tab, state,
                            state.nativeAfter.get(tab));
            if (page == null) return null;
            if (OAuthClientSettings.enabled() && !basicAuth.equals(OAuthClientSettings.basicAuthorization())) {
                return null;
            }
            return page;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Native " + state.tab + " failed", error);
            return null;
        }
    }

    private static NativePage requestListing(String accessToken, String userAgent, String name,
                                             String tab, FeedSnapshot state, String after) {
        try {
            StringBuilder url = new StringBuilder(REDDIT_URL)
                    .append("user/").append(encode(name)).append('/')
                    .append(tab).append(".json?limit=")
                    .append("new".equals(state.sort) ? NATIVE_PAGE_LIMIT : ARCHIVE_LIMIT)
                    .append("&sr_detail=true")
                    .append("&sort=").append(encode(state.sort));
            if (state.time != null) {
                url.append("&t=").append(encode(state.time));
            }
            if (after != null) {
                url.append("&after=").append(encode(after));
            }

            HttpURLConnection connection =
                    (HttpURLConnection) new URL(url.toString()).openConnection();
            connection.setRequestMethod("GET");
            configureConnection(connection, userAgent);
            connection.setRequestProperty("Authorization", "bearer " + accessToken);
            int status = connection.getResponseCode();
            if (status != 200) {
                Log.w(LOG_TAG, "Native " + tab + " HTTP " + status);
                connection.disconnect();
                return null;
            }

            JSONObject data = new JSONObject(Requester.parseStringAndDisconnect(connection))
                    .optJSONObject("data");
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
            Log.i(LOG_TAG, "Cancelled native " + tab + " request");
            return null;
        } catch (Exception error) {
            Log.w(LOG_TAG, "Native " + tab + " request failed", error);
            return null;
        }
    }

    private static String buildBufferedListing(String userKey, FeedSnapshot snapshot,
                                                List<Thing> fetchedArchive, int postsFetched,
                                                int commentsFetched, NativePage nativePage) throws Exception {
        JSONArray children = new JSONArray();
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
                    if (!UndeleteSettings.allows(thing.reason(), "user:" + userKey)) {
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
                after = thing.fullName();
                if (children.length() == NATIVE_PAGE_LIMIT) break;
            }
            state.archive.removeAll(consumed);
            state.nativePending.removeAll(consumed);
            trimSeen(state.seen);
            boolean archiveMore = "Comments".equalsIgnoreCase(state.tab)
                    ? state.hasArchive("t1") || !state.archiveExhausted.contains("t1")
                    : "Submitted".equalsIgnoreCase(state.tab)
                    ? state.hasArchive("t3") || !state.archiveExhausted.contains("t3")
                    : !state.archive.isEmpty() || !state.archiveExhausted.contains("t3")
                    || !state.archiveExhausted.contains("t1");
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
        return RedditListings.listing(children, mayContinue ? after : null).toString();
    }

    private static String buildListing(String userKey, FeedSnapshot state,
                                       List<Thing> archiveThings,
                                       NativePage nativePage) throws Exception {
        List<Thing> nativeThings = nativePage == null
                ? new ArrayList<>() : nativePage.things;
        Map<String, Integer> nativeRanks = new HashMap<>();
        Map<String, Thing> byId = new LinkedHashMap<>();
        for (int i = 0; i < nativeThings.size(); i++) {
            Thing thing = nativeThings.get(i);
            String key = thing.key();
            if (key != null) {
                nativeRanks.put(key, i);
                byId.put(key, thing);
            }
        }

        long oldestPost = Long.MAX_VALUE;
        long oldestComment = Long.MAX_VALUE;
        int postCount = 0;
        int commentCount = 0;
        for (Thing thing : archiveThings) {
            String key = thing.key();
            if (key != null && !byId.containsKey(key)) {
                byId.put(key, thing);
            }
            long created = createdUtc(thing.data);
            if ("t1".equals(thing.kind)) {
                commentCount++;
                if (created > 0L && created < oldestComment) {
                    oldestComment = created;
                }
            } else {
                postCount++;
                if (created > 0L && created < oldestPost) {
                    oldestPost = created;
                }
            }
        }

        List<Thing> ordered = new ArrayList<>(byId.values());
        if ("new".equals(state.sort)) {
            Collections.sort(ordered, (left, right) -> Long.compare(
                    createdUtc(right.data), createdUtc(left.data)));
        } else {
            Collections.sort(ordered, (left, right) -> compareRanked(
                    left, right, state.sort, nativeRanks));
        }

        long cutoff = cutoff(state.sort, state.time);
        String feedKey = "user:" + userKey;
        JSONArray children = new JSONArray();
        String appAfter = null;
        synchronized (ProfileFeedMerger.class) {
            FeedState liveState = stateFor(userKey);
            if (liveState.generation != state.generation) {
                Log.i(LOG_TAG, "Discarding stale " + state.tab + " page");
                return RedditListings.listing(children, null).toString();
            }
            if (state.fresh) {
                liveState.seen.clear();
            }

            for (Thing thing : ordered) {
                if (cutoff > 0L && createdUtc(thing.data) < cutoff) {
                    continue;
                }
                String key = thing.key();
                if (key == null || liveState.seen.contains(key)) {
                    continue;
                }
                if (thing.archive) {
                    if (!UndeleteSettings.unhideProfileFeed()
                            || !UndeleteSettings.allows(thing.reason(), feedKey)) {
                        continue;
                    }
                    RemovalIndicator.markArchive(thing.id());
                } else {
                    RemovalIndicator.markLive(thing.id());
                }
                liveState.seen.add(key);
                JSONObject child = new JSONObject();
                child.put("kind", thing.kind);
                child.put("data", thing.data);
                children.put(child);
                appAfter = thing.fullName();
            }
            if (oldestPost != Long.MAX_VALUE) {
                liveState.oldestPostCreatedUtc = oldestPost;
            }
            if (oldestComment != Long.MAX_VALUE) {
                liveState.oldestCommentCreatedUtc = oldestComment;
            }
            if (nativePage != null) {
                liveState.nativeAfter.putAll(nativePage.cursors);
            }
            trimSeen(liveState.seen);
        }

        boolean postsMayContinue = postCount >= ARCHIVE_LIMIT
                && (cutoff == 0L || oldestPost >= cutoff);
        boolean commentsMayContinue = commentCount >= ARCHIVE_LIMIT
                && (cutoff == 0L || oldestComment >= cutoff);
        boolean archiveMayContinue;
        if ("Submitted".equalsIgnoreCase(state.tab)) {
            archiveMayContinue = postsMayContinue;
        } else if ("Comments".equalsIgnoreCase(state.tab)) {
            archiveMayContinue = commentsMayContinue;
        } else {
            archiveMayContinue = postsMayContinue || commentsMayContinue;
        }
        boolean nativeMayContinue = nativePage != null && nativePage.mayContinue();
        JSONObject data = new JSONObject();
        data.put("after", appAfter != null && (archiveMayContinue || nativeMayContinue)
                ? appAfter : "null");
        data.put("children", children);
        JSONObject listing = new JSONObject();
        listing.put("kind", "Listing");
        listing.put("data", data);
        return listing.toString();
    }

    private static void trimSeen(Set<String> seen) {
        while (seen.size() > MAX_SEEN_IDS) seen.remove(seen.iterator().next());
    }

    private static int compareRanked(Thing left, Thing right, String sort,
                                     Map<String, Integer> nativeRanks) {
        Integer leftRank = nativeRanks.get(left.key());
        Integer rightRank = nativeRanks.get(right.key());
        if (leftRank != null && rightRank != null) {
            return Integer.compare(leftRank, rightRank);
        }
        if (leftRank != null) {
            return -1;
        }
        if (rightRank != null) {
            return 1;
        }

        int comparison = 0;
        if ("top".equals(sort)) {
            comparison = Long.compare(
                    right.data.optLong("score", 0L), left.data.optLong("score", 0L));
        } else if ("hot".equals(sort)) {
            comparison = Double.compare(hotRank(right.data), hotRank(left.data));
        } else if ("controversial".equals(sort)) {
            comparison = Double.compare(
                    controversialRank(right.data), controversialRank(left.data));
        }
        return comparison != 0 ? comparison : Long.compare(
                createdUtc(right.data), createdUtc(left.data));
    }

    private static double hotRank(JSONObject value) {
        long score = value.optLong("score", 0L);
        double order = Math.log10(Math.max(Math.abs(score), 1L));
        return Math.signum(score) * order + createdUtc(value) / 45000.0;
    }

    private static double controversialRank(JSONObject value) {
        if (value.optInt("controversiality", 0) > 0) {
            return Double.MAX_VALUE / 2.0 + Math.abs(value.optLong("score", 0L));
        }
        double ratio = value.optDouble("upvote_ratio", 0.5);
        long score = Math.abs(value.optLong("score", 0L));
        double distance = Math.abs(2.0 * ratio - 1.0);
        double estimatedVotes = distance > 0.01 ? score / distance : score;
        double balance = Math.min(ratio, 1.0 - ratio) / Math.max(ratio, 1.0 - ratio);
        return estimatedVotes * balance + value.optLong("num_comments", 0L);
    }

    private static long cutoff(String sort, String time) {
        if (time == null || "all".equals(time)
                || !("top".equals(sort) || "controversial".equals(sort))) {
            return 0L;
        }
        long seconds;
        switch (time) {
            case "hour":
                seconds = 3600L;
                break;
            case "day":
                seconds = 86400L;
                break;
            case "week":
                seconds = 604800L;
                break;
            case "month":
                seconds = 2592000L;
                break;
            case "year":
                seconds = 31536000L;
                break;
            default:
                return 0L;
        }
        return System.currentTimeMillis() / 1000L - seconds;
    }

    private static String archiveSearchUrl(String kind, String name, Long before) {
        return ArcticShiftApi.searchUrl(kind, name, before, ARCHIVE_LIMIT);
    }

    private static boolean isSupportedTab(String tab) {
        return "Overview".equalsIgnoreCase(tab)
                || "Submitted".equalsIgnoreCase(tab)
                || "Comments".equalsIgnoreCase(tab);
    }

    private static long createdUtc(JSONObject value) {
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
                return new ArrayList<>();
            } catch (Exception error) {
                Log.w(LOG_TAG, "Prefetched archive comments failed", error);
                return new ArrayList<>();
            }
        }
        return fetchArchiveComments(
                archiveSearchUrl("t1", name, snapshot.oldestCommentCreatedUtc), userAgent);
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
        boolean fresh;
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
        String sort = "new";
        String time;
        Long oldestPostCreatedUtc;
        Long oldestCommentCreatedUtc;
        final Map<String, String> nativeAfter = new HashMap<>();
        String prefetchUrl;
        Future<List<Thing>> prefetchedComments;
        Future<NativePage> prefetchedNative;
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
            if (prefetchedComments != null) {
                prefetchedComments.cancel(true);
            }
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
        final String sort;
        final String time;
        final Long oldestCommentCreatedUtc;
        final Map<String, String> nativeAfter = new HashMap<>();
        final Future<List<Thing>> prefetchedComments;
        final Future<NativePage> prefetchedNative;
        final boolean fresh;
        final Set<String> nativeStarted = new HashSet<>();
        final int pendingNative;

        FeedSnapshot(FeedState state, String url) {
            generation = state.generation;
            tab = state.tab;
            sort = state.sort;
            time = state.time;
            oldestCommentCreatedUtc = state.oldestCommentCreatedUtc;
            nativeAfter.putAll(state.nativeAfter);
            nativeStarted.addAll(state.nativeStarted);
            pendingNative = state.nativePending.size();
            fresh = state.fresh;
            boolean matchesPrefetch = url.equals(state.prefetchUrl);
            prefetchedComments = matchesPrefetch ? state.prefetchedComments : null;
            prefetchedNative = matchesPrefetch ? state.prefetchedNative : null;
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class Thing {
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
    private static final class NativePage {
        final List<Thing> things;
        final Map<String, String> cursors;

        NativePage(List<Thing> things, Map<String, String> cursors) {
            this.things = things;
            this.cursors = cursors;
        }

        boolean mayContinue() {
            for (String cursor : cursors.values()) {
                if (cursor != null) return true;
            }
            return false;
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
