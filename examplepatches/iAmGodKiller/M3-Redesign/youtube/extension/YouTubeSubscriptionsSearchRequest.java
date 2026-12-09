package app.morphe.extension.youtube.patches.fullscreen;

import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;

/**
 * Fetches and searches YouTube's Subscriptions feed (FEsubscriptions) and All Subscribed Channels
 * (FEchannels) via InnerTube's youtubei/v1/browse endpoint with continuation pagination and
 * 5-minute session caching, mirroring official Morphe's PlaylistSearchRequest & ChannelSearchRequest.
 */
final class YouTubeSubscriptionsSearchRequest {

    private static final String BROWSE_ENDPOINT =
            "https://youtubei.googleapis.com/youtubei/v1/browse?prettyPrint=false";
    private static final int CLIENT_ID = 3;
    private static final String CLIENT_NAME = "ANDROID";
    private static final String CLIENT_VERSION = "21.49.124";
    private static final String PACKAGE_NAME = "com.google.android.youtube";

    private static final String BROWSE_ID_SUBSCRIPTIONS = "FEsubscriptions";
    private static final String BROWSE_ID_CHANNELS = "FEchannels";

    private static final int CONNECTION_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final long CACHE_MILLISECONDS = 5 * 60 * 1000L;

    private static int resolveMaxPages() {
        return Math.max(2, Math.min(15, YouTubeAddonSettings.SUBS_SEARCH_MAX_PAGES.get()));
    }

    private static final ExecutorService SEARCH_EXECUTOR = Executors.newCachedThreadPool();

    private static final Object CACHE_LOCK = new Object();
    @Nullable private static CachedFeed<VideoResult> cachedVideos;
    @Nullable private static CachedFeed<ChannelResult> cachedChannels;

    static final class VideoResult {
        @NonNull final String videoId;
        @NonNull final String title;
        @NonNull final String channelName;
        @NonNull final String channelId;
        @NonNull final String metadata;
        @NonNull final String thumbnailUrl;
        final boolean isShorts;
        final boolean isLive;
        @NonNull final String searchText;

        VideoResult(
                @NonNull String videoId,
                @NonNull String title,
                @NonNull String channelName,
                @NonNull String channelId,
                @NonNull String metadata,
                @NonNull String thumbnailUrl,
                boolean isShorts,
                boolean isLive
        ) {
            this.videoId = videoId;
            this.title = title;
            this.channelName = channelName;
            this.channelId = channelId;
            this.metadata = metadata;
            this.thumbnailUrl = thumbnailUrl.isEmpty()
                    ? "https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg"
                    : thumbnailUrl;
            this.isShorts = isShorts;
            this.isLive = isLive;
            this.searchText = normalizeForMatch(title + "\n" + channelName + "\n" + metadata);
        }
    }

    static final class ChannelResult {
        @NonNull final String channelId;
        @NonNull final String name;
        @NonNull final String handle;
        @NonNull final String subtitle;
        @NonNull final String avatarUrl;
        @NonNull final String searchText;

        ChannelResult(
                @NonNull String channelId,
                @NonNull String name,
                @NonNull String handle,
                @NonNull String subtitle,
                @NonNull String avatarUrl
        ) {
            this.channelId = channelId;
            this.name = name;
            this.handle = handle;
            this.subtitle = subtitle;
            this.avatarUrl = avatarUrl;
            this.searchText = normalizeForMatch(name + "\n" + handle + "\n" + subtitle);
        }
    }

    interface VideosCallback {
        void onVideos(@Nullable List<VideoResult> matches, boolean isComplete);
    }

    interface ChannelsCallback {
        void onChannels(@Nullable List<ChannelResult> matches, boolean isComplete);
    }

    private static final class CachedFeed<T> {
        final String authKey;
        final List<T> items;
        final long fetchedAtMs;

        CachedFeed(String authKey, List<T> items, long fetchedAtMs) {
            this.authKey = authKey;
            this.items = items;
            this.fetchedAtMs = fetchedAtMs;
        }
    }

    private YouTubeSubscriptionsSearchRequest() {
    }

    static void clearSessionCache() {
        synchronized (CACHE_LOCK) {
            cachedVideos = null;
            cachedChannels = null;
        }
    }

    /**
     * Searches subscription feed videos (FEsubscriptions), streaming matching pages as they arrive.
     * Falls back seamlessly to locally indexed Litho protobuf items if unauthenticated or offline.
     */
    static void fetchVideos(
            @NonNull String query,
            @NonNull Map<String, String> authHeaders,
            @NonNull YouTubeSubscriptionsSearchIndex localFallbackIndex,
            @NonNull BooleanSupplier isCancelled,
            @NonNull VideosCallback callback
    ) {
        SEARCH_EXECUTOR.execute(() -> {
            try {
                List<String> queryWords = normalizedWords(query);
                if (queryWords.isEmpty()) {
                    callback.onVideos(Collections.emptyList(), true);
                    return;
                }

                String authKey = buildAuthKey(authHeaders);
                List<VideoResult> cached = getValidCachedVideos(authKey);
                if (cached != null) {
                    callback.onVideos(filterVideos(cached, queryWords), true);
                    return;
                }

                // Collect local protobuf-indexed matches as immediate fallback if needed.
                List<VideoResult> localMatches = convertLocalVideos(localFallbackIndex, queryWords);

                if (authKey.isEmpty()) {
                    callback.onVideos(localMatches, true);
                    return;
                }

                LinkedHashMap<String, VideoResult> allById = new LinkedHashMap<>();
                List<VideoResult> streamedMatches = new ArrayList<>();
                Set<String> seenContinuations = new HashSet<>();

                String continuation = null;
                boolean firstPageOk = false;
                boolean complete = true;

                final int maxPages = resolveMaxPages();
                final boolean includeShorts = YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS.get();

                for (int page = 0; page < maxPages; page++) {
                    if (isCancelled.getAsBoolean()) {
                        return;
                    }
                    byte[] body = continuation == null
                            ? buildBrowseBody(BROWSE_ID_SUBSCRIPTIONS)
                            : buildContinuationBody(continuation);

                    JSONObject response = postBrowseJson(body, authHeaders);
                    if (response == null) {
                        if (page == 0) {
                            complete = false;
                        }
                        break;
                    }
                    firstPageOk = true;

                    List<VideoResult> pageVideos = new ArrayList<>();
                    List<String> nextTokens = new ArrayList<>();
                    collectVideosAndContinuations(response, pageVideos, nextTokens);

                    boolean addedMatchOnPage = false;
                    for (int i = 0; i < pageVideos.size(); i++) {
                        VideoResult v = pageVideos.get(i);
                        if (!allById.containsKey(v.videoId)) {
                            allById.put(v.videoId, v);
                            if ((includeShorts || !v.isShorts)
                                    && matchesAllWords(v.searchText, queryWords)) {
                                streamedMatches.add(v);
                                addedMatchOnPage = true;
                            }
                        }
                    }

                    if (addedMatchOnPage && !isCancelled.getAsBoolean()) {
                        callback.onVideos(new ArrayList<>(streamedMatches), false);
                    }

                    String next = pickUnseenToken(nextTokens, seenContinuations);
                    if (next == null) {
                        break;
                    }
                    seenContinuations.add(next);
                    continuation = next;
                }

                if (isCancelled.getAsBoolean()) {
                    return;
                }

                if (!firstPageOk) {
                    if (!localMatches.isEmpty()) {
                        callback.onVideos(localMatches, true);
                    } else {
                        callback.onVideos(null, true);
                    }
                    return;
                }

                // Merge any locally indexed matches that weren't in the fetched pages.
                for (int i = 0; i < localMatches.size(); i++) {
                    VideoResult local = localMatches.get(i);
                    if (!allById.containsKey(local.videoId)) {
                        allById.put(local.videoId, local);
                        streamedMatches.add(local);
                    }
                }

                if (complete && !allById.isEmpty()) {
                    synchronized (CACHE_LOCK) {
                        cachedVideos = new CachedFeed<>(
                                authKey,
                                new ArrayList<>(allById.values()),
                                System.currentTimeMillis()
                        );
                    }
                }

                callback.onVideos(streamedMatches, true);
            } catch (RuntimeException e) {
                Logger.printException(() -> "Subscriptions video search failure", e);
                callback.onVideos(null, true);
            }
        });
    }

    /**
     * Searches subscribed channels (FEchannels) with pagination and 5-minute session caching.
     */
    static void fetchChannels(
            @NonNull String query,
            @NonNull Map<String, String> authHeaders,
            @NonNull YouTubeSubscriptionsSearchIndex localFallbackIndex,
            @NonNull BooleanSupplier isCancelled,
            @NonNull ChannelsCallback callback
    ) {
        SEARCH_EXECUTOR.execute(() -> {
            try {
                List<String> queryWords = normalizedWords(query);
                if (queryWords.isEmpty()) {
                    callback.onChannels(Collections.emptyList(), true);
                    return;
                }

                String authKey = buildAuthKey(authHeaders);
                List<ChannelResult> cached = getValidCachedChannels(authKey);
                if (cached != null) {
                    callback.onChannels(filterChannels(cached, queryWords), true);
                    return;
                }

                List<ChannelResult> localMatches = convertLocalChannels(localFallbackIndex, queryWords);

                if (authKey.isEmpty()) {
                    callback.onChannels(localMatches, true);
                    return;
                }

                LinkedHashMap<String, ChannelResult> allById = new LinkedHashMap<>();
                List<ChannelResult> streamedMatches = new ArrayList<>();
                Set<String> seenContinuations = new HashSet<>();

                String continuation = null;
                boolean firstPageOk = false;

                final int maxChannelPages = resolveMaxPages();
                for (int page = 0; page < maxChannelPages; page++) {
                    if (isCancelled.getAsBoolean()) {
                        return;
                    }
                    byte[] body = continuation == null
                            ? buildBrowseBody(BROWSE_ID_CHANNELS)
                            : buildContinuationBody(continuation);

                    JSONObject response = postBrowseJson(body, authHeaders);
                    if (response == null) {
                        break;
                    }
                    firstPageOk = true;

                    List<ChannelResult> pageChannels = new ArrayList<>();
                    List<String> nextTokens = new ArrayList<>();
                    collectChannelsAndContinuations(response, pageChannels, nextTokens);

                    boolean addedMatchOnPage = false;
                    for (int i = 0; i < pageChannels.size(); i++) {
                        ChannelResult ch = pageChannels.get(i);
                        if (!allById.containsKey(ch.channelId)) {
                            allById.put(ch.channelId, ch);
                            if (matchesAllWords(ch.searchText, queryWords)) {
                                streamedMatches.add(ch);
                                addedMatchOnPage = true;
                            }
                        }
                    }

                    if (addedMatchOnPage && !isCancelled.getAsBoolean()) {
                        callback.onChannels(new ArrayList<>(streamedMatches), false);
                    }

                    String next = pickUnseenToken(nextTokens, seenContinuations);
                    if (next == null) {
                        break;
                    }
                    seenContinuations.add(next);
                    continuation = next;
                }

                if (isCancelled.getAsBoolean()) {
                    return;
                }

                if (!firstPageOk) {
                    if (!localMatches.isEmpty()) {
                        callback.onChannels(localMatches, true);
                    } else {
                        callback.onChannels(null, true);
                    }
                    return;
                }

                for (int i = 0; i < localMatches.size(); i++) {
                    ChannelResult local = localMatches.get(i);
                    if (!allById.containsKey(local.channelId)) {
                        allById.put(local.channelId, local);
                        streamedMatches.add(local);
                    }
                }

                if (!allById.isEmpty()) {
                    synchronized (CACHE_LOCK) {
                        cachedChannels = new CachedFeed<>(
                                authKey,
                                new ArrayList<>(allById.values()),
                                System.currentTimeMillis()
                        );
                    }
                }

                callback.onChannels(streamedMatches, true);
            } catch (RuntimeException e) {
                Logger.printException(() -> "Subscriptions channel search failure", e);
                callback.onChannels(null, true);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Normalized word matching (mirrors official ChannelUploadsRequest)
    // -------------------------------------------------------------------------

    @NonNull
    static List<String> normalizedWords(@Nullable String query) {
        if (query == null) {
            return Collections.emptyList();
        }
        String norm = normalizeForMatch(query);
        if (norm.isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = norm.split("\\s+");
        List<String> out = new ArrayList<>(parts.length);
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                out.add(parts[i]);
            }
        }
        return out;
    }

    @NonNull
    static String normalizeForMatch(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            int type = Character.getType(c);
            if (type != Character.NON_SPACING_MARK
                    && type != Character.COMBINING_SPACING_MARK
                    && type != Character.ENCLOSING_MARK) {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString().trim();
    }

    static boolean matchesAllWords(@NonNull String normalizedHaystack, @NonNull List<String> normalizedQueryWords) {
        if (normalizedQueryWords.isEmpty()) {
            return false;
        }
        for (int i = 0; i < normalizedQueryWords.size(); i++) {
            if (!normalizedHaystack.contains(normalizedQueryWords.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static List<VideoResult> filterVideos(List<VideoResult> videos, List<String> words) {
        boolean includeShorts = YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS.get();
        List<VideoResult> out = new ArrayList<>();
        for (int i = 0; i < videos.size(); i++) {
            VideoResult v = videos.get(i);
            if (!includeShorts && v.isShorts) {
                continue;
            }
            if (matchesAllWords(v.searchText, words)) {
                out.add(v);
            }
        }
        return out;
    }

    private static List<ChannelResult> filterChannels(List<ChannelResult> channels, List<String> words) {
        List<ChannelResult> out = new ArrayList<>();
        for (int i = 0; i < channels.size(); i++) {
            ChannelResult ch = channels.get(i);
            if (matchesAllWords(ch.searchText, words)) {
                out.add(ch);
            }
        }
        return out;
    }

    private static List<VideoResult> convertLocalVideos(
            @NonNull YouTubeSubscriptionsSearchIndex index,
            @NonNull List<String> words
    ) {
        boolean includeShorts = YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS.get();
        YouTubeSubscriptionsSearchIndex.SearchSnapshot snap =
                index.search("", YouTubeSubscriptionsSearchIndex.FILTER_VIDEOS);
        List<VideoResult> out = new ArrayList<>();
        for (int i = 0; i < snap.items.size(); i++) {
            YouTubeSubscriptionsSearchIndex.VideoEntry v = snap.items.get(i).video;
            if (v == null || (!includeShorts && v.isShorts)) {
                continue;
            }
            StringBuilder meta = new StringBuilder();
            appendMetadata(meta, v.channelName);
            appendMetadata(meta, v.metadata);
            VideoResult vr = new VideoResult(
                    v.videoId,
                    v.title,
                    v.channelName,
                    v.channelId,
                    meta.toString(),
                    "https://i.ytimg.com/vi/" + v.videoId + "/hqdefault.jpg",
                    v.isShorts,
                    v.isLive
            );
            if (matchesAllWords(vr.searchText, words)) {
                out.add(vr);
            }
        }
        return out;
    }

    private static List<ChannelResult> convertLocalChannels(
            @NonNull YouTubeSubscriptionsSearchIndex index,
            @NonNull List<String> words
    ) {
        YouTubeSubscriptionsSearchIndex.SearchSnapshot snap =
                index.search("", YouTubeSubscriptionsSearchIndex.FILTER_CHANNELS);
        List<ChannelResult> out = new ArrayList<>();
        for (int i = 0; i < snap.items.size(); i++) {
            YouTubeSubscriptionsSearchIndex.ChannelEntry ch = snap.items.get(i).channel;
            if (ch == null) {
                continue;
            }
            ChannelResult cr = new ChannelResult(
                    ch.channelId,
                    ch.name,
                    ch.handle,
                    ch.subtitle,
                    ""
            );
            if (matchesAllWords(cr.searchText, words)) {
                out.add(cr);
            }
        }
        return out;
    }

    // -------------------------------------------------------------------------
    // InnerTube HTTP transport
    // -------------------------------------------------------------------------

    @Nullable
    private static JSONObject postBrowseJson(@NonNull byte[] body, @NonNull Map<String, String> authHeaders) {
        if (body.length == 0) {
            return null;
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(BROWSE_ENDPOINT).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", buildUserAgent());
            conn.setRequestProperty("X-YouTube-Client-Name", String.valueOf(CLIENT_ID));
            conn.setRequestProperty("X-YouTube-Client-Version", CLIENT_VERSION);
            conn.setRequestProperty("X-GOOG-API-FORMAT-VERSION", "2");
            conn.setUseCaches(false);
            conn.setDoOutput(true);
            conn.setConnectTimeout(CONNECTION_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);

            for (Map.Entry<String, String> entry : authHeaders.entrySet()) {
                String value = entry.getValue();
                if (value != null && !value.isEmpty()) {
                    conn.setRequestProperty(entry.getKey(), value);
                }
            }

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }

            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                Logger.printDebug(() -> "InnerTube browse returned HTTP " + code);
                return null;
            }

            StringBuilder sb = new StringBuilder(16384);
            try (InputStream is = conn.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                char[] buf = new char[8192];
                int read;
                while ((read = reader.read(buf)) != -1) {
                    sb.append(buf, 0, read);
                }
            }
            return new JSONObject(sb.toString());
        } catch (IOException | JSONException | RuntimeException e) {
            Logger.printException(() -> "InnerTube browse request failed", e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static byte[] buildBrowseBody(@NonNull String browseId) {
        try {
            JSONObject body = new JSONObject();
            body.put("context", buildAndroidContext());
            body.put("browseId", browseId);
            return body.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException e) {
            Logger.printException(() -> "Failed building browse request JSON", e);
            return new byte[0];
        }
    }

    private static byte[] buildContinuationBody(@NonNull String continuation) {
        try {
            JSONObject body = new JSONObject();
            body.put("context", buildAndroidContext());
            body.put("continuation", continuation);
            return body.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException e) {
            Logger.printException(() -> "Failed building continuation JSON", e);
            return new byte[0];
        }
    }

    private static JSONObject buildAndroidContext() throws JSONException {
        Locale locale = Locale.getDefault();
        JSONObject client = new JSONObject();
        client.put("clientName", CLIENT_NAME);
        client.put("clientVersion", CLIENT_VERSION);
        client.put("androidSdkVersion", Build.VERSION.SDK_INT);
        client.put("hl", locale.getLanguage());
        client.put("gl", locale.getCountry());
        JSONObject ctx = new JSONObject();
        ctx.put("client", client);
        return ctx;
    }

    private static String buildUserAgent() {
        return String.format(
                Locale.US,
                "%s/%s (Linux; U; Android %s; %s; %s Build/%s)",
                PACKAGE_NAME,
                CLIENT_VERSION,
                Build.VERSION.RELEASE,
                Locale.getDefault(),
                Build.MODEL,
                Build.ID
        );
    }

    private static String buildAuthKey(@NonNull Map<String, String> authHeaders) {
        String auth = authHeaders.get("Authorization");
        String visitor = authHeaders.get("X-Goog-Visitor-Id");
        String pageId = authHeaders.get("X-Goog-PageId");
        if (auth == null || auth.isEmpty()) {
            return "";
        }
        return auth + "|" + (visitor != null ? visitor : "") + "|" + (pageId != null ? pageId : "");
    }

    @Nullable
    private static List<VideoResult> getValidCachedVideos(@NonNull String authKey) {
        if (authKey.isEmpty()) {
            return null;
        }
        synchronized (CACHE_LOCK) {
            if (cachedVideos != null
                    && cachedVideos.authKey.equals(authKey)
                    && System.currentTimeMillis() - cachedVideos.fetchedAtMs < CACHE_MILLISECONDS) {
                return cachedVideos.items;
            }
        }
        return null;
    }

    @Nullable
    private static List<ChannelResult> getValidCachedChannels(@NonNull String authKey) {
        if (authKey.isEmpty()) {
            return null;
        }
        synchronized (CACHE_LOCK) {
            if (cachedChannels != null
                    && cachedChannels.authKey.equals(authKey)
                    && System.currentTimeMillis() - cachedChannels.fetchedAtMs < CACHE_MILLISECONDS) {
                return cachedChannels.items;
            }
        }
        return null;
    }

    @Nullable
    private static String pickUnseenToken(@NonNull List<String> tokens, @NonNull Set<String> seen) {
        for (int i = 0; i < tokens.size(); i++) {
            String t = tokens.get(i);
            if (t != null && !t.isEmpty() && !seen.contains(t)) {
                return t;
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Recursive InnerTube JSON parsers (FEsubscriptions videos & FEchannels)
    // -------------------------------------------------------------------------

    static void collectVideosAndContinuations(
            @Nullable Object node,
            @NonNull List<VideoResult> outVideos,
            @NonNull List<String> outContinuations
    ) {
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectVideosAndContinuations(arr.opt(i), outVideos, outContinuations);
            }
            return;
        }
        if (!(node instanceof JSONObject)) {
            return;
        }
        JSONObject obj = (JSONObject) node;

        // Continuation tokens
        extractContinuationTokens(obj, outContinuations);

        // Classic video renderers
        JSONObject classicVideo = firstNonNull(
                obj.optJSONObject("videoWithContextRenderer"),
                obj.optJSONObject("videoRenderer"),
                obj.optJSONObject("compactVideoRenderer"),
                obj.optJSONObject("gridVideoRenderer")
        );
        if (classicVideo != null) {
            VideoResult vr = parseClassicVideoRenderer(classicVideo);
            if (vr != null) {
                outVideos.add(vr);
            }
            return;
        }

        // Classic Shorts renderer
        JSONObject reelItem = obj.optJSONObject("reelItemRenderer");
        if (reelItem != null) {
            VideoResult vr = parseReelItemRenderer(reelItem);
            if (vr != null) {
                outVideos.add(vr);
            }
            return;
        }

        // Modern lockupViewModel (YouTube Android 20.x+ Subscriptions feed)
        JSONObject lockup = obj.optJSONObject("lockupViewModel");
        if (lockup != null) {
            VideoResult vr = parseLockupViewModel(lockup);
            if (vr != null) {
                outVideos.add(vr);
            }
            return;
        }

        // Modern shortsLockupViewModel
        JSONObject shortsLockup = obj.optJSONObject("shortsLockupViewModel");
        if (shortsLockup != null) {
            VideoResult vr = parseShortsLockupViewModel(shortsLockup);
            if (vr != null) {
                outVideos.add(vr);
            }
            return;
        }

        JSONArray names = obj.names();
        if (names == null) {
            return;
        }
        for (int i = 0; i < names.length(); i++) {
            String key = names.optString(i);
            if (key == null || key.equals("trackingParams") || key.equals("responseContext")) {
                continue;
            }
            collectVideosAndContinuations(obj.opt(key), outVideos, outContinuations);
        }
    }

    static void collectChannelsAndContinuations(
            @Nullable Object node,
            @NonNull List<ChannelResult> outChannels,
            @NonNull List<String> outContinuations
    ) {
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectChannelsAndContinuations(arr.opt(i), outChannels, outContinuations);
            }
            return;
        }
        if (!(node instanceof JSONObject)) {
            return;
        }
        JSONObject obj = (JSONObject) node;

        extractContinuationTokens(obj, outContinuations);

        JSONObject channelRenderer = firstNonNull(
                obj.optJSONObject("channelListItemRenderer"),
                obj.optJSONObject("channelRenderer"),
                obj.optJSONObject("gridChannelRenderer")
        );
        if (channelRenderer != null) {
            ChannelResult cr = parseClassicChannelRenderer(channelRenderer);
            if (cr != null) {
                outChannels.add(cr);
            }
            return;
        }

        JSONObject listItemVm = obj.optJSONObject("listItemViewModel");
        if (listItemVm != null) {
            ChannelResult cr = parseChannelListItemViewModel(listItemVm);
            if (cr != null) {
                outChannels.add(cr);
                return;
            }
        }

        JSONArray names = obj.names();
        if (names == null) {
            return;
        }
        for (int i = 0; i < names.length(); i++) {
            String key = names.optString(i);
            if (key == null || key.equals("trackingParams") || key.equals("responseContext")) {
                continue;
            }
            collectChannelsAndContinuations(obj.opt(key), outChannels, outContinuations);
        }
    }

    private static void extractContinuationTokens(@NonNull JSONObject obj, @NonNull List<String> outTokens) {
        JSONObject contCmd = obj.optJSONObject("continuationCommand");
        if (contCmd != null) {
            String token = contCmd.optString("token", "");
            if (!token.isEmpty()) {
                outTokens.add(token);
            }
        }
        JSONObject nextCont = obj.optJSONObject("nextContinuationData");
        if (nextCont != null) {
            String token = nextCont.optString("continuation", "");
            if (!token.isEmpty()) {
                outTokens.add(token);
            }
        }
    }

    @Nullable
    private static VideoResult parseClassicVideoRenderer(@NonNull JSONObject v) {
        String videoId = v.optString("videoId", "");
        String title = parseText(firstNonNull(v.optJSONObject("headline"), v.optJSONObject("title")));
        if (!YouTubeSubscriptionsSearchIndex.isValidVideoId(videoId) || title.isEmpty()) {
            return null;
        }

        String channelName = parseText(firstNonNull(
                v.optJSONObject("shortBylineText"),
                v.optJSONObject("ownerText"),
                v.optJSONObject("longBylineText")
        ));
        String channelId = extractBrowseId(firstNonNull(
                v.optJSONObject("shortBylineText"),
                v.optJSONObject("ownerText"),
                v.optJSONObject("channelThumbnail")
        ));

        String lengthText = parseText(v.optJSONObject("lengthText"));
        String viewsText = parseText(firstNonNull(
                v.optJSONObject("shortViewCountText"),
                v.optJSONObject("viewCountText")
        ));
        String publishedText = parseText(v.optJSONObject("publishedTimeText"));

        StringBuilder meta = new StringBuilder();
        appendMetadata(meta, lengthText);
        appendMetadata(meta, channelName);
        appendMetadata(meta, viewsText);
        appendMetadata(meta, publishedText);

        boolean isLive = lengthText.isEmpty()
                && (viewsText.toLowerCase(Locale.ROOT).contains("watching")
                || hasLiveBadge(v.optJSONArray("badges")));
        String thumb = extractWidestThumbnail(v.optJSONObject("thumbnail"));

        return new VideoResult(videoId, title, channelName, channelId, meta.toString(), thumb, false, isLive);
    }

    @Nullable
    private static VideoResult parseReelItemRenderer(@NonNull JSONObject r) {
        String videoId = r.optString("videoId", "");
        String title = parseText(r.optJSONObject("headline"));
        if (!YouTubeSubscriptionsSearchIndex.isValidVideoId(videoId) || title.isEmpty()) {
            return null;
        }
        String views = parseText(r.optJSONObject("viewCountText"));
        StringBuilder meta = new StringBuilder("Shorts");
        appendMetadata(meta, views);
        String thumb = extractWidestThumbnail(r.optJSONObject("thumbnail"));
        return new VideoResult(videoId, title, "", "", meta.toString(), thumb, true, false);
    }

    @Nullable
    private static VideoResult parseLockupViewModel(@NonNull JSONObject lockup) {
        String contentId = lockup.optString("contentId", "");
        if (!YouTubeSubscriptionsSearchIndex.isValidVideoId(contentId)) {
            return null;
        }
        String contentType = lockup.optString("contentType", "");
        if (contentType.contains("PLAYLIST")) {
            return null;
        }

        JSONObject metaObj = lockup.optJSONObject("metadata");
        JSONObject lockupMeta = metaObj != null ? metaObj.optJSONObject("lockupMetadataViewModel") : null;
        if (lockupMeta == null) {
            return null;
        }
        JSONObject titleObj = lockupMeta.optJSONObject("title");
        String title = titleObj != null ? titleObj.optString("content", "").trim() : "";
        if (title.isEmpty()) {
            return null;
        }

        List<String> metaParts = new ArrayList<>();
        JSONObject cmWrapper = lockupMeta.optJSONObject("metadata");
        JSONObject cmVm = cmWrapper != null ? cmWrapper.optJSONObject("contentMetadataViewModel") : null;
        JSONArray rows = cmVm != null ? cmVm.optJSONArray("metadataRows") : null;
        if (rows != null) {
            for (int r = 0; r < rows.length(); r++) {
                JSONObject row = rows.optJSONObject(r);
                JSONArray parts = row != null ? row.optJSONArray("metadataParts") : null;
                if (parts == null) {
                    continue;
                }
                for (int p = 0; p < parts.length(); p++) {
                    JSONObject part = parts.optJSONObject(p);
                    JSONObject txt = part != null ? part.optJSONObject("text") : null;
                    String val = txt != null ? txt.optString("content", "").trim() : "";
                    if (!val.isEmpty()) {
                        metaParts.add(val);
                    }
                }
            }
        }

        String channelName = !metaParts.isEmpty() ? metaParts.get(0) : "";
        String channelId = extractBrowseId(lockupMeta.optJSONObject("image"));

        String duration = extractLockupDuration(lockup.optJSONObject("contentImage"));
        String thumb = extractLockupThumbnail(lockup.optJSONObject("contentImage"));

        StringBuilder meta = new StringBuilder();
        appendMetadata(meta, duration);
        for (int i = 0; i < metaParts.size(); i++) {
            appendMetadata(meta, metaParts.get(i));
        }
        boolean isLive = "LIVE".equalsIgnoreCase(duration)
                || meta.toString().toLowerCase(Locale.ROOT).contains("watching");

        return new VideoResult(contentId, title, channelName, channelId, meta.toString(), thumb, false, isLive);
    }

    @Nullable
    private static VideoResult parseShortsLockupViewModel(@NonNull JSONObject s) {
        String videoId = "";
        JSONObject onTap = s.optJSONObject("onTap");
        JSONObject cmd = onTap != null ? onTap.optJSONObject("innertubeCommand") : null;
        JSONObject reelEp = cmd != null ? cmd.optJSONObject("reelWatchEndpoint") : null;
        if (reelEp != null) {
            videoId = reelEp.optString("videoId", "");
        }
        JSONObject overlay = s.optJSONObject("overlayMetadata");
        JSONObject primary = overlay != null ? overlay.optJSONObject("primaryText") : null;
        JSONObject secondary = overlay != null ? overlay.optJSONObject("secondaryText") : null;
        String title = primary != null ? primary.optString("content", "").trim() : "";
        String views = secondary != null ? secondary.optString("content", "").trim() : "";
        if (!YouTubeSubscriptionsSearchIndex.isValidVideoId(videoId) || title.isEmpty()) {
            return null;
        }
        StringBuilder meta = new StringBuilder("Shorts");
        appendMetadata(meta, views);
        String thumb = extractSourcesThumbnail(s.optJSONObject("thumbnail"));
        return new VideoResult(videoId, title, "", "", meta.toString(), thumb, true, false);
    }

    @Nullable
    private static ChannelResult parseClassicChannelRenderer(@NonNull JSONObject ch) {
        String channelId = ch.optString("channelId", "");
        if (!YouTubeSubscriptionsSearchIndex.isValidChannelId(channelId)) {
            channelId = extractBrowseId(ch.optJSONObject("navigationEndpoint"));
        }
        String name = parseText(ch.optJSONObject("title"));
        if (!YouTubeSubscriptionsSearchIndex.isValidChannelId(channelId) || name.isEmpty()) {
            return null;
        }
        String subCount = parseText(ch.optJSONObject("subscriberCountText"));
        String videoCount = parseText(ch.optJSONObject("videoCountText"));
        String handle = "";
        JSONObject nav = ch.optJSONObject("navigationEndpoint");
        JSONObject browse = nav != null ? nav.optJSONObject("browseEndpoint") : null;
        if (browse != null) {
            String canonical = browse.optString("canonicalBaseUrl", "");
            if (canonical.startsWith("/@")) {
                handle = canonical.substring(1);
            }
        }
        StringBuilder subtitle = new StringBuilder();
        appendMetadata(subtitle, handle);
        appendMetadata(subtitle, subCount);
        appendMetadata(subtitle, videoCount);
        String avatar = extractWidestThumbnail(ch.optJSONObject("thumbnail"));
        return new ChannelResult(channelId, name, handle, subtitle.toString(), avatar);
    }

    @Nullable
    private static ChannelResult parseChannelListItemViewModel(@NonNull JSONObject vm) {
        String channelId = extractBrowseId(vm.optJSONObject("rendererContext"));
        if (!YouTubeSubscriptionsSearchIndex.isValidChannelId(channelId)) {
            return null;
        }
        JSONObject titleObj = vm.optJSONObject("title");
        String name = titleObj != null ? titleObj.optString("content", "").trim() : "";
        if (name.isEmpty()) {
            return null;
        }
        JSONObject subObj = vm.optJSONObject("subtitle");
        String subtitle = subObj != null ? subObj.optString("content", "").trim() : "";
        String handle = subtitle.startsWith("@") ? subtitle.split("\\s+")[0] : "";
        String avatar = extractSourcesThumbnail(vm.optJSONObject("leadingImage"));
        return new ChannelResult(channelId, name, handle, subtitle, avatar);
    }

    private static String extractLockupDuration(@Nullable JSONObject contentImage) {
        if (contentImage == null) {
            return "";
        }
        JSONObject tvm = contentImage.optJSONObject("thumbnailViewModel");
        JSONArray overlays = tvm != null ? tvm.optJSONArray("overlays") : null;
        if (overlays == null) {
            return "";
        }
        for (int i = 0; i < overlays.length(); i++) {
            JSONObject ov = overlays.optJSONObject(i);
            JSONObject badgeOv = ov != null ? ov.optJSONObject("thumbnailOverlayBadgeViewModel") : null;
            JSONArray badges = badgeOv != null ? badgeOv.optJSONArray("thumbnailBadges") : null;
            if (badges == null) {
                continue;
            }
            for (int b = 0; b < badges.length(); b++) {
                JSONObject badgeWrap = badges.optJSONObject(b);
                JSONObject badge = badgeWrap != null ? badgeWrap.optJSONObject("thumbnailBadgeViewModel") : null;
                if (badge != null) {
                    String text = badge.optString("text", "").trim();
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            }
        }
        return "";
    }

    private static String extractLockupThumbnail(@Nullable JSONObject contentImage) {
        if (contentImage == null) {
            return "";
        }
        JSONObject tvm = contentImage.optJSONObject("thumbnailViewModel");
        return tvm != null ? extractSourcesThumbnail(tvm.optJSONObject("image")) : "";
    }

    private static String extractSourcesThumbnail(@Nullable JSONObject container) {
        if (container == null) {
            return "";
        }
        JSONArray sources = container.optJSONArray("sources");
        if (sources == null) {
            JSONObject avatar = container.optJSONObject("avatarViewModel");
            if (avatar == null) {
                JSONObject decorated = container.optJSONObject("decoratedAvatarViewModel");
                JSONObject innerAvatar = decorated != null ? decorated.optJSONObject("avatar") : null;
                avatar = innerAvatar != null ? innerAvatar.optJSONObject("avatarViewModel") : null;
            }
            JSONObject img = avatar != null ? avatar.optJSONObject("image") : null;
            sources = img != null ? img.optJSONArray("sources") : null;
        }
        if (sources == null) {
            return "";
        }
        String best = "";
        for (int i = 0; i < sources.length(); i++) {
            JSONObject src = sources.optJSONObject(i);
            if (src == null) {
                continue;
            }
            String url = src.optString("url", "");
            int width = src.optInt("width", 0);
            if (!url.isEmpty() && (best.isEmpty() || width <= 360)) {
                best = normalizeUrl(url);
            }
        }
        return best;
    }

    private static String extractWidestThumbnail(@Nullable JSONObject thumbnailObj) {
        if (thumbnailObj == null) {
            return "";
        }
        JSONArray thumbnails = thumbnailObj.optJSONArray("thumbnails");
        if (thumbnails == null) {
            return "";
        }
        String best = "";
        for (int i = 0; i < thumbnails.length(); i++) {
            JSONObject entry = thumbnails.optJSONObject(i);
            if (entry != null) {
                String url = entry.optString("url", "");
                int w = entry.optInt("width", 0);
                if (!url.isEmpty() && (best.isEmpty() || w <= 360)) {
                    best = normalizeUrl(url);
                }
            }
        }
        return best;
    }

    private static String normalizeUrl(@NonNull String url) {
        if (url.startsWith("//")) {
            return "https:" + url;
        }
        return url;
    }

    private static String extractBrowseId(@Nullable Object node) {
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                String found = extractBrowseId(arr.opt(i));
                if (!found.isEmpty()) {
                    return found;
                }
            }
            return "";
        }
        if (!(node instanceof JSONObject)) {
            return "";
        }
        JSONObject obj = (JSONObject) node;
        String direct = obj.optString("browseId", "");
        if (YouTubeSubscriptionsSearchIndex.isValidChannelId(direct)) {
            return direct;
        }
        JSONArray names = obj.names();
        if (names == null) {
            return "";
        }
        for (int i = 0; i < names.length(); i++) {
            String key = names.optString(i);
            if (key == null) {
                continue;
            }
            String found = extractBrowseId(obj.opt(key));
            if (!found.isEmpty()) {
                return found;
            }
        }
        return "";
    }

    private static boolean hasLiveBadge(@Nullable JSONArray badges) {
        if (badges == null) {
            return false;
        }
        for (int i = 0; i < badges.length(); i++) {
            JSONObject b = badges.optJSONObject(i);
            if (b != null && b.toString().contains("LIVE")) {
                return true;
            }
        }
        return false;
    }

    private static String parseText(@Nullable JSONObject text) {
        if (text == null) {
            return "";
        }
        String simple = text.optString("simpleText", "");
        if (!simple.isEmpty()) {
            return simple;
        }
        JSONArray runs = text.optJSONArray("runs");
        if (runs == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < runs.length(); i++) {
            JSONObject run = runs.optJSONObject(i);
            if (run != null) {
                sb.append(run.optString("text", ""));
            }
        }
        return sb.toString().trim();
    }

    private static void appendMetadata(@NonNull StringBuilder sb, @Nullable String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append("  •  ");
        }
        sb.append(value);
    }

    @Nullable
    private static JSONObject firstNonNull(@Nullable JSONObject... candidates) {
        for (int i = 0; i < candidates.length; i++) {
            if (candidates[i] != null) {
                return candidates[i];
            }
        }
        return null;
    }
}
