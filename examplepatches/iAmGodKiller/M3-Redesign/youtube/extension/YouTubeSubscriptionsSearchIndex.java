package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thread-safe Subscriptions search index and wire-format Litho Element protobuf extractor.
 *
 * Indexes subscribed channels (UC... channel IDs, names, @handles) and subscription feed videos
 * (11-char videoIds, titles, channel names, metadata, Shorts/Live tags) strictly without
 * reflection, persisting a bounded LRU cache in SharedPreferences so searches work immediately
 * across sessions.
 */
final class YouTubeSubscriptionsSearchIndex {

    private static final String PREFS_NAME = "morphe_yt_subs_search_index";
    private static final String KEY_CHANNELS_JSON = "channels_v1";
    private static final String KEY_VIDEOS_JSON = "videos_v1";
    private static final String KEY_RECENT_QUERIES_JSON = "recent_queries_v1";

    static final int FILTER_ALL = 0;
    static final int FILTER_VIDEOS = 1;
    static final int FILTER_CHANNELS = 2;

    private static final int MAX_CHANNELS = 400;
    private static final int MAX_VIDEOS = 400;
    private static final int MAX_RECENT_QUERIES = 12;
    private static final int MAX_PROTO_DEPTH = 10;
    private static final int MAX_PROTO_NODES = 1200;
    private static final long PERSIST_DEBOUNCE_MS = 2500L;

    private static final byte[] MARKER_YTIMG = "ytimg.com/vi".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_YT3_GGPHT = "yt3.ggpht.com".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_YT3_GUSER = "yt3.googleusercontent.com".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_CHANNEL_PREFIX = "UC".getBytes(StandardCharsets.US_ASCII);

    private static final Set<String> NOISE_EXACT = new HashSet<>();

    static {
        String[] noise = {
                "all", "today", "videos", "shorts", "live", "posts", "continue watching",
                "unwatched", "manage", "subscribed", "subscribe", "unsubscribe", "notifications",
                "share", "download", "save", "watch later", "add to queue", "play next in queue",
                "hide", "report", "not interested", "action menu", "more options", "more actions",
                "most relevant", "new activity", "a-z", "subscriptions", "home", "you", "library",
                "trending", "music", "gaming", "news", "sports", "podcasts", "play", "watch",
                "save to playlist", "save to watch later", "go to channel", "new", "upcoming",
                "premiere", "members only", "mix", "playlist", "channel", "play video", "cancel",
                "dismiss", "undo", "retry", "reload", "settings", "feedback", "help"
        };
        for (int i = 0; i < noise.length; i++) {
            NOISE_EXACT.add(noise[i]);
        }
    }

    static final class ChannelEntry {
        @NonNull final String channelId;
        @NonNull final String name;
        @NonNull final String handle;
        @NonNull final String subtitle;
        final long lastSeenMs;

        ChannelEntry(
                @NonNull String channelId,
                @NonNull String name,
                @NonNull String handle,
                @NonNull String subtitle,
                long lastSeenMs
        ) {
            this.channelId = channelId;
            this.name = name;
            this.handle = handle;
            this.subtitle = subtitle;
            this.lastSeenMs = lastSeenMs;
        }
    }

    static final class VideoEntry {
        @NonNull final String videoId;
        @NonNull final String title;
        @NonNull final String channelName;
        @NonNull final String channelId;
        @NonNull final String metadata;
        final boolean isShorts;
        final boolean isLive;
        final long lastSeenMs;

        VideoEntry(
                @NonNull String videoId,
                @NonNull String title,
                @NonNull String channelName,
                @NonNull String channelId,
                @NonNull String metadata,
                boolean isShorts,
                boolean isLive,
                long lastSeenMs
        ) {
            this.videoId = videoId;
            this.title = title;
            this.channelName = channelName;
            this.channelId = channelId;
            this.metadata = metadata;
            this.isShorts = isShorts;
            this.isLive = isLive;
            this.lastSeenMs = lastSeenMs;
        }
    }

    static final class SearchResultItem {
        static final int TYPE_CHANNEL = 1;
        static final int TYPE_VIDEO = 2;
        static final int TYPE_RECENT_QUERY = 3;
        static final int TYPE_YOUTUBE_FALLBACK = 4;
        static final int TYPE_SECTION_HEADER = 5;

        final int type;
        @Nullable final ChannelEntry channel;
        @Nullable final VideoEntry video;
        @NonNull final String text;
        final int score;
        final long sortTimestamp;

        SearchResultItem(
                int type,
                @Nullable ChannelEntry channel,
                @Nullable VideoEntry video,
                @NonNull String text,
                int score,
                long sortTimestamp
        ) {
            this.type = type;
            this.channel = channel;
            this.video = video;
            this.text = text;
            this.score = score;
            this.sortTimestamp = sortTimestamp;
        }
    }

    static final class SearchSnapshot {
        final List<SearchResultItem> items;
        final int matchedVideoCount;
        final int matchedChannelCount;
        final int totalVideoCount;
        final int totalChannelCount;

        SearchSnapshot(
                List<SearchResultItem> items,
                int matchedVideoCount,
                int matchedChannelCount,
                int totalVideoCount,
                int totalChannelCount
        ) {
            this.items = items;
            this.matchedVideoCount = matchedVideoCount;
            this.matchedChannelCount = matchedChannelCount;
            this.totalVideoCount = totalVideoCount;
            this.totalChannelCount = totalChannelCount;
        }
    }

    private static final class ExtractedProto {
        @Nullable String videoId;
        @Nullable String channelId;
        @Nullable String channelHandle;
        boolean hasChannelAvatar;
        boolean isShorts;
        boolean isLive;
        final List<String> strings = new ArrayList<>(12);
        int nodesVisited;
    }

    private final Object lock = new Object();
    private final LinkedHashMap<String, ChannelEntry> channelsById = new LinkedHashMap<>();
    private final LinkedHashMap<String, VideoEntry> videosById = new LinkedHashMap<>();
    private final List<String> recentQueries = new ArrayList<>();

    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    @Nullable private volatile Context appContext;
    private volatile boolean loadedFromDisk = false;
    private volatile boolean persistScheduled = false;

    private final Runnable persistTask = new Runnable() {
        @Override
        public void run() {
            persistScheduled = false;
            final Context ctx = appContext;
            if (ctx == null) {
                return;
            }
            ioExecutor.execute(() -> saveToPrefsNow(ctx));
        }
    };

    void ensureLoaded(@Nullable Context context) {
        if (context == null) {
            return;
        }
        final Context app = context.getApplicationContext();
        if (app == null) {
            return;
        }
        appContext = app;
        if (loadedFromDisk) {
            return;
        }
        synchronized (lock) {
            if (loadedFromDisk) {
                return;
            }
            loadedFromDisk = true;
        }
        ioExecutor.execute(() -> loadFromPrefsNow(app));
    }

    void clear() {
        synchronized (lock) {
            channelsById.clear();
            videosById.clear();
        }
        schedulePersist();
    }

    /**
     * Parses a raw Litho Element protobuf captured while the user is on the Subscriptions tab.
     */
    void ingestElementProtoBytes(@NonNull byte[] bytes) {
        if (bytes.length < 24 || bytes.length > 131072) {
            return;
        }
        boolean mayContainVideo = indexOfBytes(bytes, MARKER_YTIMG) >= 0;
        boolean mayContainChannel = indexOfBytes(bytes, MARKER_YT3_GGPHT) >= 0
                || indexOfBytes(bytes, MARKER_YT3_GUSER) >= 0
                || indexOfBytes(bytes, MARKER_CHANNEL_PREFIX) >= 0;
        if (!mayContainVideo && !mayContainChannel) {
            return;
        }

        ExtractedProto extracted = new ExtractedProto();
        parseProtoMessage(bytes, 0, bytes.length, 0, extracted);

        long now = System.currentTimeMillis();
        boolean changed = false;

        if (extracted.videoId != null) {
            changed = recordExtractedVideo(extracted, now);
        } else if (extracted.channelId != null) {
            changed = recordExtractedChannel(extracted, now);
        }

        if (changed) {
            schedulePersist();
        }
    }

    /**
     * Supplements the index from publicly visible accessibility descriptions or TextViews
     * currently displayed on the Subscriptions tab (e.g. matching a known channel name or
     * enriching an existing channel entry).
     */
    void enrichFromAccessibilityText(@Nullable String rawText) {
        if (rawText == null) {
            return;
        }
        String cleaned = cleanDisplayText(rawText);
        if (cleaned.length() < 2 || cleaned.length() > 260) {
            return;
        }
        if (cleaned.contains(" - Go to channel - ")) {
            ParsedA11yVideo parsed = parseAccessibilityVideoDescription(cleaned);
            if (parsed != null && !parsed.channelName.isEmpty()) {
                updateChannelNameHint(parsed.channelName, parsed.title);
            }
        }
    }

    private void updateChannelNameHint(@NonNull String channelName, @NonNull String videoTitle) {
        if (channelName.isEmpty() || videoTitle.isEmpty()) {
            return;
        }
        boolean changed = false;
        long now = System.currentTimeMillis();
        synchronized (lock) {
            for (Map.Entry<String, VideoEntry> e : videosById.entrySet()) {
                VideoEntry v = e.getValue();
                if (v.channelName.isEmpty() && v.title.equalsIgnoreCase(videoTitle)) {
                    videosById.put(
                            v.videoId,
                            new VideoEntry(
                                    v.videoId,
                                    v.title,
                                    channelName,
                                    v.channelId,
                                    v.metadata,
                                    v.isShorts,
                                    v.isLive,
                                    now
                            )
                    );
                    changed = true;
                    break;
                }
            }
        }
        if (changed) {
            schedulePersist();
        }
    }

    void addRecentQuery(@Nullable String rawQuery) {
        if (rawQuery == null) {
            return;
        }
        String q = rawQuery.trim();
        if (q.length() < 2 || q.length() > 80) {
            return;
        }
        synchronized (lock) {
            for (Iterator<String> it = recentQueries.iterator(); it.hasNext(); ) {
                if (it.next().equalsIgnoreCase(q)) {
                    it.remove();
                }
            }
            recentQueries.add(0, q);
            while (recentQueries.size() > MAX_RECENT_QUERIES) {
                recentQueries.remove(recentQueries.size() - 1);
            }
        }
        schedulePersist();
    }

    void removeRecentQuery(@NonNull String query) {
        boolean removed = false;
        synchronized (lock) {
            for (Iterator<String> it = recentQueries.iterator(); it.hasNext(); ) {
                if (it.next().equalsIgnoreCase(query)) {
                    it.remove();
                    removed = true;
                }
            }
        }
        if (removed) {
            schedulePersist();
        }
    }

    void clearIndex() {
        synchronized (lock) {
            channelsById.clear();
            videosById.clear();
            recentQueries.clear();
        }
        final Context ctx = appContext;
        if (ctx != null) {
            ioExecutor.execute(() -> {
                try {
                    SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    prefs.edit().clear().apply();
                } catch (RuntimeException e) {
                    Logger.printException(() -> "Failed to clear Subscriptions search index", e);
                }
            });
        }
    }

    int countVideosForChannel(@NonNull ChannelEntry channel) {
        String id = channel.channelId;
        String nameLower = channel.name.toLowerCase(Locale.ROOT);
        int count = 0;
        synchronized (lock) {
            for (VideoEntry v : videosById.values()) {
                if ((!id.isEmpty() && id.equals(v.channelId))
                        || (!nameLower.isEmpty() && v.channelName.toLowerCase(Locale.ROOT).equals(nameLower))) {
                    count++;
                }
            }
        }
        return count;
    }

    @NonNull
    SearchSnapshot search(@Nullable String rawQuery, int filterMode) {
        String query = rawQuery != null ? rawQuery.trim() : "";
        List<ChannelEntry> channelList;
        List<VideoEntry> videoList;
        List<String> recentCopy;

        synchronized (lock) {
            channelList = new ArrayList<>(channelsById.values());
            videoList = new ArrayList<>(videosById.values());
            recentCopy = new ArrayList<>(recentQueries);
        }

        int totalVideos = videoList.size();
        int totalChannels = channelList.size();

        if (query.isEmpty()) {
            return buildBrowseSnapshot(channelList, videoList, recentCopy, filterMode, totalVideos, totalChannels);
        }

        String[] tokens = tokenizeQuery(query);
        if (tokens.length == 0) {
            return buildBrowseSnapshot(channelList, videoList, recentCopy, filterMode, totalVideos, totalChannels);
        }

        List<SearchResultItem> matchedChannels = new ArrayList<>();
        for (int i = 0; i < channelList.size(); i++) {
            ChannelEntry ch = channelList.get(i);
            int score = scoreChannel(ch, query, tokens);
            if (score > 0) {
                matchedChannels.add(new SearchResultItem(
                        SearchResultItem.TYPE_CHANNEL, ch, null, ch.name, score, ch.lastSeenMs
                ));
            }
        }

        List<SearchResultItem> matchedVideos = new ArrayList<>();
        for (int i = 0; i < videoList.size(); i++) {
            VideoEntry v = videoList.get(i);
            int score = scoreVideo(v, query, tokens);
            if (score > 0) {
                matchedVideos.add(new SearchResultItem(
                        SearchResultItem.TYPE_VIDEO, null, v, v.title, score, v.lastSeenMs
                ));
            }
        }

        Comparator<SearchResultItem> rankComparator = (a, b) -> {
            int cmp = Integer.compare(b.score, a.score);
            if (cmp != 0) {
                return cmp;
            }
            return Long.compare(b.sortTimestamp, a.sortTimestamp);
        };
        Collections.sort(matchedChannels, rankComparator);
        Collections.sort(matchedVideos, rankComparator);

        List<SearchResultItem> combined = new ArrayList<>(
                matchedChannels.size() + matchedVideos.size() + 3
        );
        if (filterMode == FILTER_ALL) {
            if (!matchedChannels.isEmpty()) {
                combined.add(new SearchResultItem(
                        SearchResultItem.TYPE_SECTION_HEADER, null, null,
                        "Channels (" + matchedChannels.size() + ")", 0, 0L
                ));
                int channelCap = Math.min(matchedChannels.size(), 12);
                for (int i = 0; i < channelCap; i++) {
                    combined.add(matchedChannels.get(i));
                }
            }
            if (!matchedVideos.isEmpty()) {
                combined.add(new SearchResultItem(
                        SearchResultItem.TYPE_SECTION_HEADER, null, null,
                        "Videos (" + matchedVideos.size() + ")", 0, 0L
                ));
                combined.addAll(matchedVideos);
            }
        } else if (filterMode == FILTER_CHANNELS) {
            combined.addAll(matchedChannels);
        } else {
            combined.addAll(matchedVideos);
        }

        combined.add(new SearchResultItem(
                SearchResultItem.TYPE_YOUTUBE_FALLBACK, null, null, query, 0, 0L
        ));

        return new SearchSnapshot(
                combined,
                matchedVideos.size(),
                matchedChannels.size(),
                totalVideos,
                totalChannels
        );
    }

    private SearchSnapshot buildBrowseSnapshot(
            List<ChannelEntry> channelList,
            List<VideoEntry> videoList,
            List<String> recentCopy,
            int filterMode,
            int totalVideos,
            int totalChannels
    ) {
        Collections.sort(channelList, (a, b) -> Long.compare(b.lastSeenMs, a.lastSeenMs));
        Collections.sort(videoList, (a, b) -> Long.compare(b.lastSeenMs, a.lastSeenMs));

        List<SearchResultItem> out = new ArrayList<>();
        if (!recentCopy.isEmpty() && filterMode == FILTER_ALL) {
            out.add(new SearchResultItem(
                    SearchResultItem.TYPE_SECTION_HEADER, null, null, "Recent searches", 0, 0L
            ));
            int recentCap = Math.min(recentCopy.size(), 5);
            for (int i = 0; i < recentCap; i++) {
                out.add(new SearchResultItem(
                        SearchResultItem.TYPE_RECENT_QUERY, null, null, recentCopy.get(i), 0, 0L
                ));
            }
        }

        if (filterMode == FILTER_CHANNELS) {
            for (int i = 0; i < channelList.size(); i++) {
                ChannelEntry ch = channelList.get(i);
                out.add(new SearchResultItem(
                        SearchResultItem.TYPE_CHANNEL, ch, null, ch.name, 0, ch.lastSeenMs
                ));
            }
        } else if (filterMode == FILTER_VIDEOS) {
            for (int i = 0; i < videoList.size(); i++) {
                VideoEntry v = videoList.get(i);
                out.add(new SearchResultItem(
                        SearchResultItem.TYPE_VIDEO, null, v, v.title, 0, v.lastSeenMs
                ));
            }
        } else {
            if (!channelList.isEmpty()) {
                out.add(new SearchResultItem(
                        SearchResultItem.TYPE_SECTION_HEADER, null, null,
                        "Subscribed channels (" + totalChannels + ")", 0, 0L
                ));
                int cap = Math.min(channelList.size(), 8);
                for (int i = 0; i < cap; i++) {
                    ChannelEntry ch = channelList.get(i);
                    out.add(new SearchResultItem(
                            SearchResultItem.TYPE_CHANNEL, ch, null, ch.name, 0, ch.lastSeenMs
                    ));
                }
            }
            if (!videoList.isEmpty()) {
                out.add(new SearchResultItem(
                        SearchResultItem.TYPE_SECTION_HEADER, null, null,
                        "Recent subscription videos (" + totalVideos + ")", 0, 0L
                ));
                int cap = Math.min(videoList.size(), 40);
                for (int i = 0; i < cap; i++) {
                    VideoEntry v = videoList.get(i);
                    out.add(new SearchResultItem(
                            SearchResultItem.TYPE_VIDEO, null, v, v.title, 0, v.lastSeenMs
                    ));
                }
            }
        }

        return new SearchSnapshot(out, totalVideos, totalChannels, totalVideos, totalChannels);
    }

    // -------------------------------------------------------------------------
    // Query scoring (deterministic, multi-token, case-insensitive)
    // -------------------------------------------------------------------------

    private static String[] tokenizeQuery(@NonNull String query) {
        String lower = query.toLowerCase(Locale.ROOT).trim();
        if (lower.isEmpty()) {
            return new String[0];
        }
        String[] raw = lower.split("\\s+");
        List<String> valid = new ArrayList<>(raw.length);
        for (int i = 0; i < raw.length; i++) {
            if (!raw[i].isEmpty()) {
                valid.add(raw[i]);
            }
        }
        return valid.toArray(new String[0]);
    }

    private static int scoreChannel(
            @NonNull ChannelEntry channel,
            @NonNull String fullQuery,
            @NonNull String[] tokens
    ) {
        String nameLower = channel.name.toLowerCase(Locale.ROOT);
        String handleLower = channel.handle.toLowerCase(Locale.ROOT);
        String handleNoAt = handleLower.startsWith("@") ? handleLower.substring(1) : handleLower;
        String subLower = channel.subtitle.toLowerCase(Locale.ROOT);
        String qLower = fullQuery.toLowerCase(Locale.ROOT);

        int total = 0;
        for (int i = 0; i < tokens.length; i++) {
            String tok = tokens[i];
            int tokenBest = 0;
            tokenBest = Math.max(tokenBest, scoreFieldToken(nameLower, tok, 45, 30, 20));
            if (!handleLower.isEmpty()) {
                tokenBest = Math.max(tokenBest, scoreFieldToken(handleLower, tok, 42, 28, 18));
                tokenBest = Math.max(tokenBest, scoreFieldToken(handleNoAt, tok, 40, 26, 16));
            }
            if (!subLower.isEmpty()) {
                tokenBest = Math.max(tokenBest, scoreFieldToken(subLower, tok, 12, 10, 6));
            }
            if (tokenBest == 0) {
                return 0;
            }
            total += tokenBest;
        }

        if (nameLower.equals(qLower) || handleLower.equals(qLower) || handleNoAt.equals(qLower)) {
            total += 100;
        } else if (nameLower.startsWith(qLower) || handleNoAt.startsWith(qLower)) {
            total += 50;
        }
        return total;
    }

    private static int scoreVideo(
            @NonNull VideoEntry video,
            @NonNull String fullQuery,
            @NonNull String[] tokens
    ) {
        String titleLower = video.title.toLowerCase(Locale.ROOT);
        String channelLower = video.channelName.toLowerCase(Locale.ROOT);
        String metaLower = video.metadata.toLowerCase(Locale.ROOT);
        String qLower = fullQuery.toLowerCase(Locale.ROOT);

        int total = 0;
        for (int i = 0; i < tokens.length; i++) {
            String tok = tokens[i];
            int tokenBest = 0;
            tokenBest = Math.max(tokenBest, scoreFieldToken(titleLower, tok, 40, 28, 18));
            if (!channelLower.isEmpty()) {
                tokenBest = Math.max(tokenBest, scoreFieldToken(channelLower, tok, 38, 26, 17));
            }
            if (!metaLower.isEmpty()) {
                tokenBest = Math.max(tokenBest, scoreFieldToken(metaLower, tok, 12, 9, 6));
            }
            if (tokenBest == 0) {
                return 0;
            }
            total += tokenBest;
        }

        if (titleLower.equals(qLower) || channelLower.equals(qLower)) {
            total += 90;
        } else if (titleLower.contains(qLower)) {
            total += 35;
        } else if (!channelLower.isEmpty() && channelLower.startsWith(qLower)) {
            total += 32;
        }
        return total;
    }

    private static int scoreFieldToken(
            @NonNull String fieldLower,
            @NonNull String token,
            int prefixBonus,
            int wordBoundaryBonus,
            int substringBonus
    ) {
        if (fieldLower.isEmpty()) {
            return 0;
        }
        int idx = fieldLower.indexOf(token);
        if (idx < 0) {
            return 0;
        }
        if (idx == 0) {
            return prefixBonus;
        }
        char prev = fieldLower.charAt(idx - 1);
        if (!Character.isLetterOrDigit(prev)) {
            return wordBoundaryBonus;
        }
        return substringBonus;
    }

    // -------------------------------------------------------------------------
    // Extracted proto -> ChannelEntry / VideoEntry mapping
    // -------------------------------------------------------------------------

    private boolean recordExtractedVideo(@NonNull ExtractedProto ext, long now) {
        String videoId = ext.videoId;
        if (videoId == null) {
            return false;
        }

        String title = "";
        String channelName = "";
        String metadata = "";

        // First check for YouTube's structured accessibility label which cleanly bundles title + channel + meta.
        for (int i = 0; i < ext.strings.size(); i++) {
            String s = ext.strings.get(i);
            if (s.contains(" - Go to channel - ")) {
                ParsedA11yVideo parsed = parseAccessibilityVideoDescription(s);
                if (parsed != null) {
                    title = parsed.title;
                    channelName = parsed.channelName;
                    metadata = parsed.metadata;
                    break;
                }
            }
        }

        // Fall back to classifying individual string fields from the Element protobuf.
        if (title.isEmpty()) {
            List<String> primaryCandidates = new ArrayList<>();
            List<String> metaCandidates = new ArrayList<>();
            for (int i = 0; i < ext.strings.size(); i++) {
                String s = ext.strings.get(i);
                if (isDurationString(s)) {
                    continue;
                }
                if (isMetadataByline(s)) {
                    metaCandidates.add(s);
                } else {
                    primaryCandidates.add(s);
                }
            }

            if (!primaryCandidates.isEmpty()) {
                title = primaryCandidates.get(0);
            }
            if (!metaCandidates.isEmpty()) {
                String byline = metaCandidates.get(0);
                String[] parts = splitBulletParts(byline);
                if (parts.length >= 2 && !looksLikeViewOrTimeSegment(parts[0])) {
                    channelName = parts[0];
                    metadata = joinBulletParts(parts, 1);
                } else {
                    metadata = byline;
                }
            }
            if (channelName.isEmpty() && primaryCandidates.size() >= 2) {
                for (int i = 1; i < primaryCandidates.size(); i++) {
                    String candidate = primaryCandidates.get(i);
                    if (!candidate.equalsIgnoreCase(title)
                            && candidate.length() >= 2
                            && candidate.length() <= 64
                            && !looksLikeViewOrTimeSegment(candidate)) {
                        channelName = candidate;
                        break;
                    }
                }
            }
        }

        title = cleanDisplayText(title);
        channelName = cleanChannelDisplayName(channelName);
        metadata = cleanDisplayText(metadata);

        if (title.length() < 2) {
            return false;
        }

        String channelId = ext.channelId != null ? ext.channelId : "";
        boolean changed = false;

        synchronized (lock) {
            VideoEntry existing = videosById.get(videoId);
            String finalChannelName = !channelName.isEmpty()
                    ? channelName
                    : (existing != null ? existing.channelName : "");
            String finalChannelId = !channelId.isEmpty()
                    ? channelId
                    : (existing != null ? existing.channelId : "");
            String finalMetadata = !metadata.isEmpty()
                    ? metadata
                    : (existing != null ? existing.metadata : "");

            if (finalChannelName.isEmpty() && !finalChannelId.isEmpty()) {
                ChannelEntry knownCh = channelsById.get(finalChannelId);
                if (knownCh != null) {
                    finalChannelName = knownCh.name;
                }
            }

            VideoEntry updated = new VideoEntry(
                    videoId,
                    title,
                    finalChannelName,
                    finalChannelId,
                    finalMetadata,
                    ext.isShorts || (existing != null && existing.isShorts),
                    ext.isLive || (existing != null && existing.isLive),
                    now
            );
            videosById.remove(videoId);
            videosById.put(videoId, updated);
            trimOldest(videosById, MAX_VIDEOS);
            changed = true;

            if (!finalChannelId.isEmpty() && !finalChannelName.isEmpty()) {
                upsertChannelLocked(
                        finalChannelId,
                        finalChannelName,
                        ext.channelHandle != null ? ext.channelHandle : "",
                        "",
                        now
                );
            }
        }

        return changed;
    }

    private boolean recordExtractedChannel(@NonNull ExtractedProto ext, long now) {
        String channelId = ext.channelId;
        if (channelId == null) {
            return false;
        }

        String name = "";
        String subtitle = "";
        for (int i = 0; i < ext.strings.size(); i++) {
            String s = ext.strings.get(i);
            if (s.startsWith("@")) {
                continue;
            }
            if (looksLikeSubscriberOrVideoCount(s)) {
                if (subtitle.isEmpty()) {
                    subtitle = s;
                }
                continue;
            }
            if (name.isEmpty()) {
                String candidate = cleanChannelDisplayName(s);
                if (candidate.length() >= 2 && candidate.length() <= 70 && !isNoiseString(candidate)) {
                    name = candidate;
                }
            }
        }

        if (name.isEmpty() && ext.channelHandle != null && ext.channelHandle.length() >= 3) {
            name = ext.channelHandle.substring(1);
        }
        if (name.isEmpty()) {
            return false;
        }

        synchronized (lock) {
            upsertChannelLocked(
                    channelId,
                    name,
                    ext.channelHandle != null ? ext.channelHandle : "",
                    subtitle,
                    now
            );
        }
        return true;
    }

    private void upsertChannelLocked(
            @NonNull String channelId,
            @NonNull String name,
            @NonNull String handle,
            @NonNull String subtitle,
            long now
    ) {
        ChannelEntry existing = channelsById.get(channelId);
        String finalHandle = !handle.isEmpty() ? handle : (existing != null ? existing.handle : "");
        String finalSubtitle = !subtitle.isEmpty() ? subtitle : (existing != null ? existing.subtitle : "");
        ChannelEntry entry = new ChannelEntry(channelId, name, finalHandle, finalSubtitle, now);
        channelsById.remove(channelId);
        channelsById.put(channelId, entry);
        trimOldest(channelsById, MAX_CHANNELS);
    }

    private static <K, V> void trimOldest(LinkedHashMap<K, V> map, int maxEntries) {
        while (map.size() > maxEntries) {
            Iterator<K> it = map.keySet().iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
    }

    // -------------------------------------------------------------------------
    // Protobuf wire-format TLV parser (strictly bounded, zero reflection)
    // -------------------------------------------------------------------------

    private static void parseProtoMessage(
            @NonNull byte[] data,
            int offset,
            int end,
            int depth,
            @NonNull ExtractedProto out
    ) {
        if (depth > MAX_PROTO_DEPTH || out.nodesVisited >= MAX_PROTO_NODES) {
            return;
        }
        int pos = offset;
        while (pos < end && out.nodesVisited < MAX_PROTO_NODES) {
            out.nodesVisited++;
            long tag = readVarint(data, pos, end);
            if (tag < 0) {
                return;
            }
            pos = advanceVarint(data, pos, end);
            if (pos < 0 || pos > end) {
                return;
            }

            int fieldNumber = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x07L);
            if (fieldNumber <= 0) {
                return;
            }

            switch (wireType) {
                case 0: // Varint
                    pos = advanceVarint(data, pos, end);
                    if (pos < 0) {
                        return;
                    }
                    break;
                case 1: // 64-bit
                    pos += 8;
                    if (pos > end) {
                        return;
                    }
                    break;
                case 5: // 32-bit
                    pos += 4;
                    if (pos > end) {
                        return;
                    }
                    break;
                case 2: // Length-delimited (string or nested sub-message)
                    long lenLong = readVarint(data, pos, end);
                    if (lenLong < 0 || lenLong > (end - pos)) {
                        return;
                    }
                    pos = advanceVarint(data, pos, end);
                    if (pos < 0) {
                        return;
                    }
                    int len = (int) lenLong;
                    int fieldEnd = pos + len;
                    if (fieldEnd > end || len < 0) {
                        return;
                    }
                    if (len >= 2) {
                        if (len >= 6 && looksLikeExactProtoMessage(data, pos, fieldEnd)) {
                            parseProtoMessage(data, pos, fieldEnd, depth + 1, out);
                        } else if (isLikelyUtf8Text(data, pos, fieldEnd)) {
                            String text = new String(data, pos, len, StandardCharsets.UTF_8);
                            processTextField(text, out);
                        } else if (len >= 4) {
                            parseProtoMessage(data, pos, fieldEnd, depth + 1, out);
                        }
                    }
                    pos = fieldEnd;
                    break;
                default:
                    // Wire types 3/4 (deprecated groups) or 6/7 (invalid) — stop scanning this branch.
                    return;
            }
        }
    }

    /**
     * Verifies whether a length-delimited slice parses cleanly from start to end as a valid
     * nested protobuf message containing at least one length-delimited sub-field. Prevents
     * nested messages whose tag/length bytes happen to be printable ASCII from masking inner fields.
     */
    private static boolean looksLikeExactProtoMessage(@NonNull byte[] data, int start, int end) {
        int pos = start;
        int fieldCount = 0;
        boolean hasLengthDelimited = false;
        while (pos < end && fieldCount < 64) {
            long tag = readVarint(data, pos, end);
            if (tag <= 0) {
                return false;
            }
            pos = advanceVarint(data, pos, end);
            if (pos < 0 || pos > end) {
                return false;
            }
            int fieldNum = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x07L);
            if (fieldNum <= 0 || fieldNum > 536870911) {
                return false;
            }
            fieldCount++;
            switch (wireType) {
                case 0:
                    pos = advanceVarint(data, pos, end);
                    if (pos < 0 || pos > end) {
                        return false;
                    }
                    break;
                case 1:
                    pos += 8;
                    if (pos > end) {
                        return false;
                    }
                    break;
                case 5:
                    pos += 4;
                    if (pos > end) {
                        return false;
                    }
                    break;
                case 2:
                    long lenLong = readVarint(data, pos, end);
                    if (lenLong < 0 || lenLong > (end - pos)) {
                        return false;
                    }
                    pos = advanceVarint(data, pos, end);
                    if (pos < 0) {
                        return false;
                    }
                    pos += (int) lenLong;
                    if (pos > end) {
                        return false;
                    }
                    hasLengthDelimited = true;
                    break;
                default:
                    return false;
            }
        }
        return pos == end && fieldCount > 0 && hasLengthDelimited;
    }

    private static void processTextField(@NonNull String raw, @NonNull ExtractedProto out) {
        String s = raw.trim();
        if (s.isEmpty()) {
            return;
        }

        if (out.videoId == null) {
            String vid = extractVideoIdFromUrl(s);
            if (vid != null) {
                out.videoId = vid;
            }
        }

        if (out.channelId == null && isValidChannelId(s)) {
            out.channelId = s;
            return;
        }

        if (out.channelHandle == null && isValidHandle(s)) {
            out.channelHandle = s;
            return;
        }

        if (s.contains("yt3.ggpht.com") || s.contains("yt3.googleusercontent.com")) {
            out.hasChannelAvatar = true;
            return;
        }

        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.contains("shorts_lockup")
                || lower.contains("reel_watch")
                || lower.contains("reel_item")
                || lower.contains("/shorts/")) {
            out.isShorts = true;
        }
        if ("live".equals(lower) || (lower.contains("watching") && containsDigit(s))) {
            out.isLive = true;
        }

        if (isHumanReadableCandidate(s) && out.strings.size() < 24) {
            String cleaned = cleanDisplayText(s);
            if (!cleaned.isEmpty() && !out.strings.contains(cleaned)) {
                out.strings.add(cleaned);
            }
        }
    }

    @Nullable
    static String extractVideoIdFromUrl(@NonNull String text) {
        String[] markers = {
                "ytimg.com/vi/",
                "ytimg.com/vi_webp/",
                "youtube.com/watch?v=",
                "youtube.com/shorts/",
                "youtu.be/"
        };
        for (int i = 0; i < markers.length; i++) {
            int idx = text.indexOf(markers[i]);
            if (idx >= 0) {
                int start = idx + markers[i].length();
                if (start + 11 <= text.length()) {
                    String candidate = text.substring(start, start + 11);
                    if (isValidVideoId(candidate)) {
                        if (start + 11 == text.length() || !isBase64UrlChar(text.charAt(start + 11))) {
                            return candidate;
                        }
                    }
                }
            }
        }
        return null;
    }

    static boolean isValidVideoId(@Nullable String s) {
        if (s == null || s.length() != 11) {
            return false;
        }
        for (int i = 0; i < 11; i++) {
            if (!isBase64UrlChar(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    static boolean isValidChannelId(@Nullable String s) {
        if (s == null || s.length() != 24 || !s.startsWith("UC")) {
            return false;
        }
        for (int i = 2; i < 24; i++) {
            if (!isBase64UrlChar(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidHandle(@NonNull String s) {
        int len = s.length();
        if (len < 3 || len > 32 || s.charAt(0) != '@') {
            return false;
        }
        for (int i = 1; i < len; i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-' || c == '.';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBase64UrlChar(char c) {
        return (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9')
                || c == '_' || c == '-';
    }

    private static boolean isHumanReadableCandidate(@NonNull String s) {
        int len = s.length();
        if (len < 2 || len > 240) {
            return false;
        }
        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("//")
                || lower.startsWith("youtube://")
                || lower.startsWith("vnd.")
                || (s.startsWith("FE") && !s.contains(" ") && len <= 28)
                || lower.endsWith(".eml")
                || lower.endsWith(".png")
                || lower.endsWith(".webp")
                || lower.endsWith(".jpg")
                || lower.endsWith(".svg")
                || lower.contains(".eml|")
                || lower.contains("yt_outline_")
                || lower.contains("yt_fill_")
                || lower.contains("youtube_sans")
                || lower.contains("roboto")
                || lower.contains("sans-serif")
                || lower.startsWith("type.googleapis.com/")
                || lower.startsWith("com.google.")
                || lower.startsWith("#")) {
            return false;
        }

        // Reject internal snake_case identifiers and opaque base64 tokens with no spaces.
        if (!s.contains(" ")) {
            int underscores = 0;
            for (int i = 0; i < len; i++) {
                if (s.charAt(i) == '_') {
                    underscores++;
                }
            }
            if (underscores >= 2
                    || (underscores == 1 && (lower.startsWith("yt_")
                    || lower.startsWith("eml_")
                    || lower.startsWith("ic_")
                    || lower.startsWith("feed_")
                    || lower.startsWith("reel_")
                    || lower.startsWith("shorts_")
                    || lower.startsWith("video_")
                    || lower.startsWith("channel_")
                    || lower.startsWith("browse_")))) {
                return false;
            }
            if (len >= 22 && isMostlyTokenChars(s)) {
                return false;
            }
        }

        if (isNoiseString(s)) {
            return false;
        }

        boolean hasLetter = false;
        for (int i = 0; i < len; i++) {
            if (Character.isLetter(s.charAt(i))) {
                hasLetter = true;
                break;
            }
        }
        return hasLetter;
    }

    private static boolean isMostlyTokenChars(@NonNull String s) {
        int tokenChars = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isBase64UrlChar(c) || c == '=' || c == '+' || c == '/' || c == ':') {
                tokenChars++;
            }
        }
        return tokenChars == s.length();
    }

    private static boolean isNoiseString(@NonNull String s) {
        String lower = s.toLowerCase(Locale.ROOT).trim();
        return NOISE_EXACT.contains(lower);
    }

    private static boolean isDurationString(@NonNull String s) {
        if (s.length() < 4 || s.length() > 10 || !s.contains(":")) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c < '0' || c > '9') && c != ':') {
                return false;
            }
        }
        return true;
    }

    private static boolean isMetadataByline(@NonNull String s) {
        if (s.contains(" • ") || s.contains(" · ")) {
            return true;
        }
        String lower = s.toLowerCase(Locale.ROOT);
        return (lower.contains(" views") || lower.contains(" ago") || lower.contains(" watching")
                || lower.startsWith("streamed ") || lower.startsWith("premiered "))
                && containsDigit(s);
    }

    private static boolean looksLikeViewOrTimeSegment(@NonNull String s) {
        String lower = s.toLowerCase(Locale.ROOT).trim();
        return lower.endsWith(" views")
                || lower.endsWith(" view")
                || lower.endsWith(" ago")
                || lower.endsWith(" watching")
                || lower.startsWith("streamed ")
                || lower.startsWith("premiered ")
                || lower.startsWith("scheduled ")
                || isDurationString(lower);
    }

    private static boolean looksLikeSubscriberOrVideoCount(@NonNull String s) {
        String lower = s.toLowerCase(Locale.ROOT);
        return (lower.contains("subscriber") || lower.contains(" videos") || lower.contains(" new"))
                && containsDigit(s);
    }

    private static boolean containsDigit(@NonNull String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                return true;
            }
        }
        return false;
    }

    private static String[] splitBulletParts(@NonNull String s) {
        String[] raw = s.split("[•·]");
        List<String> out = new ArrayList<>(raw.length);
        for (int i = 0; i < raw.length; i++) {
            String part = raw[i].trim();
            if (!part.isEmpty()) {
                out.add(part);
            }
        }
        return out.toArray(new String[0]);
    }

    private static String joinBulletParts(@NonNull String[] parts, int startIdx) {
        StringBuilder sb = new StringBuilder();
        for (int i = startIdx; i < parts.length; i++) {
            if (sb.length() > 0) {
                sb.append(" • ");
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    private static final class ParsedA11yVideo {
        final String title;
        final String channelName;
        final String metadata;

        ParsedA11yVideo(String title, String channelName, String metadata) {
            this.title = title;
            this.channelName = channelName;
            this.metadata = metadata;
        }
    }

    @Nullable
    private static ParsedA11yVideo parseAccessibilityVideoDescription(@NonNull String desc) {
        String marker = " - Go to channel - ";
        int idx = desc.indexOf(marker);
        if (idx <= 0) {
            return null;
        }
        String left = desc.substring(0, idx).trim();
        String right = desc.substring(idx + marker.length()).trim();

        // Strip trailing " - <duration>" from left portion if present.
        String title = left;
        int lastDash = left.lastIndexOf(" - ");
        if (lastDash > 0) {
            String tail = left.substring(lastDash + 3).toLowerCase(Locale.ROOT);
            if (tail.contains("second") || tail.contains("minute") || tail.contains("hour") || isDurationString(tail)) {
                title = left.substring(0, lastDash).trim();
            }
        }

        // Right portion: "<Channel> - <Views> - <Time> - play video"
        String[] rightParts = right.split(" - ");
        String channelName = rightParts.length > 0 ? rightParts[0].trim() : "";
        StringBuilder meta = new StringBuilder();
        for (int i = 1; i < rightParts.length; i++) {
            String part = rightParts[i].trim();
            if (part.isEmpty() || part.equalsIgnoreCase("play video")) {
                continue;
            }
            if (meta.length() > 0) {
                meta.append(" • ");
            }
            meta.append(part);
        }
        if (title.isEmpty()) {
            return null;
        }
        return new ParsedA11yVideo(title, channelName, meta.toString());
    }

    private static String cleanDisplayText(@NonNull String s) {
        return s.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s{2,}", " ").trim();
    }

    private static String cleanChannelDisplayName(@NonNull String raw) {
        String s = cleanDisplayText(raw);
        String[] suffixes = {
                ", new videos",
                ", new content",
                ", live",
                ", unwatched",
                " - Channel"
        };
        String lower = s.toLowerCase(Locale.ROOT);
        for (int i = 0; i < suffixes.length; i++) {
            if (lower.endsWith(suffixes[i])) {
                s = s.substring(0, s.length() - suffixes[i].length()).trim();
                lower = s.toLowerCase(Locale.ROOT);
            }
        }
        return s;
    }

    private static boolean isLikelyUtf8Text(@NonNull byte[] data, int start, int end) {
        int i = start;
        int printable = 0;
        int totalChars = 0;
        while (i < end) {
            int b = data[i] & 0xFF;
            if (b < 0x80) {
                if (b < 0x20 && b != '\t' && b != '\n' && b != '\r') {
                    return false;
                }
                if (b == 0x7F) {
                    return false;
                }
                printable++;
                totalChars++;
                i++;
            } else if ((b & 0xE0) == 0xC0) {
                if (i + 1 >= end || (data[i + 1] & 0xC0) != 0x80) {
                    return false;
                }
                printable++;
                totalChars++;
                i += 2;
            } else if ((b & 0xF0) == 0xE0) {
                if (i + 2 >= end || (data[i + 1] & 0xC0) != 0x80 || (data[i + 2] & 0xC0) != 0x80) {
                    return false;
                }
                printable++;
                totalChars++;
                i += 3;
            } else if ((b & 0xF8) == 0xF0) {
                if (i + 3 >= end
                        || (data[i + 1] & 0xC0) != 0x80
                        || (data[i + 2] & 0xC0) != 0x80
                        || (data[i + 3] & 0xC0) != 0x80) {
                    return false;
                }
                printable++;
                totalChars++;
                i += 4;
            } else {
                return false;
            }
        }
        return totalChars > 0 && printable == totalChars;
    }

    private static long readVarint(@NonNull byte[] data, int pos, int end) {
        long result = 0L;
        int shift = 0;
        int idx = pos;
        while (idx < end && shift < 64) {
            int b = data[idx++] & 0xFF;
            result |= ((long) (b & 0x7F)) << shift;
            if ((b & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        return -1L;
    }

    private static int advanceVarint(@NonNull byte[] data, int pos, int end) {
        int idx = pos;
        int count = 0;
        while (idx < end && count < 10) {
            int b = data[idx++] & 0xFF;
            count++;
            if ((b & 0x80) == 0) {
                return idx;
            }
        }
        return -1;
    }

    private static int indexOfBytes(@NonNull byte[] haystack, @NonNull byte[] needle) {
        int nLen = needle.length;
        int max = haystack.length - nLen;
        if (nLen == 0 || max < 0) {
            return -1;
        }
        byte first = needle[0];
        for (int i = 0; i <= max; i++) {
            if (haystack[i] != first) {
                continue;
            }
            boolean match = true;
            for (int j = 1; j < nLen; j++) {
                if (haystack[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return i;
            }
        }
        return -1;
    }

    // -------------------------------------------------------------------------
    // SharedPreferences JSON persistence (background executor, debounced)
    // -------------------------------------------------------------------------

    private void schedulePersist() {
        if (appContext == null || persistScheduled) {
            return;
        }
        persistScheduled = true;
        mainHandler.postDelayed(persistTask, PERSIST_DEBOUNCE_MS);
    }

    private void loadFromPrefsNow(@NonNull Context ctx) {
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String channelsJson = prefs.getString(KEY_CHANNELS_JSON, null);
            String videosJson = prefs.getString(KEY_VIDEOS_JSON, null);
            String recentJson = prefs.getString(KEY_RECENT_QUERIES_JSON, null);

            List<ChannelEntry> loadedChannels = new ArrayList<>();
            if (!TextUtils.isEmpty(channelsJson)) {
                JSONArray arr = new JSONArray(channelsJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    String id = o.optString("id", "");
                    String name = o.optString("name", "");
                    if (isValidChannelId(id) && !name.isEmpty()) {
                        loadedChannels.add(new ChannelEntry(
                                id,
                                name,
                                o.optString("handle", ""),
                                o.optString("sub", ""),
                                o.optLong("ts", 0L)
                        ));
                    }
                }
            }

            List<VideoEntry> loadedVideos = new ArrayList<>();
            if (!TextUtils.isEmpty(videosJson)) {
                JSONArray arr = new JSONArray(videosJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    String id = o.optString("id", "");
                    String title = o.optString("title", "");
                    if (isValidVideoId(id) && !title.isEmpty()) {
                        loadedVideos.add(new VideoEntry(
                                id,
                                title,
                                o.optString("ch", ""),
                                o.optString("cid", ""),
                                o.optString("meta", ""),
                                o.optBoolean("shorts", false),
                                o.optBoolean("live", false),
                                o.optLong("ts", 0L)
                        ));
                    }
                }
            }

            List<String> loadedRecent = new ArrayList<>();
            if (!TextUtils.isEmpty(recentJson)) {
                JSONArray arr = new JSONArray(recentJson);
                for (int i = 0; i < arr.length(); i++) {
                    String q = arr.optString(i, "").trim();
                    if (!q.isEmpty()) {
                        loadedRecent.add(q);
                    }
                }
            }

            synchronized (lock) {
                for (int i = 0; i < loadedChannels.size(); i++) {
                    ChannelEntry ch = loadedChannels.get(i);
                    if (!channelsById.containsKey(ch.channelId)) {
                        channelsById.put(ch.channelId, ch);
                    }
                }
                trimOldest(channelsById, MAX_CHANNELS);

                for (int i = 0; i < loadedVideos.size(); i++) {
                    VideoEntry v = loadedVideos.get(i);
                    if (!videosById.containsKey(v.videoId)) {
                        videosById.put(v.videoId, v);
                    }
                }
                trimOldest(videosById, MAX_VIDEOS);

                if (recentQueries.isEmpty()) {
                    recentQueries.addAll(loadedRecent);
                }
            }
        } catch (JSONException | RuntimeException e) {
            Logger.printException(() -> "Failed to load Subscriptions search index", e);
        }
    }

    private void saveToPrefsNow(@NonNull Context ctx) {
        List<ChannelEntry> chSnapshot;
        List<VideoEntry> vidSnapshot;
        List<String> recentSnapshot;
        synchronized (lock) {
            chSnapshot = new ArrayList<>(channelsById.values());
            vidSnapshot = new ArrayList<>(videosById.values());
            recentSnapshot = new ArrayList<>(recentQueries);
        }

        try {
            JSONArray chArr = new JSONArray();
            for (int i = 0; i < chSnapshot.size(); i++) {
                ChannelEntry ch = chSnapshot.get(i);
                JSONObject o = new JSONObject();
                o.put("id", ch.channelId);
                o.put("name", ch.name);
                if (!ch.handle.isEmpty()) {
                    o.put("handle", ch.handle);
                }
                if (!ch.subtitle.isEmpty()) {
                    o.put("sub", ch.subtitle);
                }
                o.put("ts", ch.lastSeenMs);
                chArr.put(o);
            }

            JSONArray vidArr = new JSONArray();
            for (int i = 0; i < vidSnapshot.size(); i++) {
                VideoEntry v = vidSnapshot.get(i);
                JSONObject o = new JSONObject();
                o.put("id", v.videoId);
                o.put("title", v.title);
                if (!v.channelName.isEmpty()) {
                    o.put("ch", v.channelName);
                }
                if (!v.channelId.isEmpty()) {
                    o.put("cid", v.channelId);
                }
                if (!v.metadata.isEmpty()) {
                    o.put("meta", v.metadata);
                }
                if (v.isShorts) {
                    o.put("shorts", true);
                }
                if (v.isLive) {
                    o.put("live", true);
                }
                o.put("ts", v.lastSeenMs);
                vidArr.put(o);
            }

            JSONArray recentArr = new JSONArray();
            for (int i = 0; i < recentSnapshot.size(); i++) {
                recentArr.put(recentSnapshot.get(i));
            }

            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit()
                    .putString(KEY_CHANNELS_JSON, chArr.toString())
                    .putString(KEY_VIDEOS_JSON, vidArr.toString())
                    .putString(KEY_RECENT_QUERIES_JSON, recentArr.toString())
                    .apply();
        } catch (JSONException | RuntimeException e) {
            Logger.printException(() -> "Failed to persist Subscriptions search index", e);
        }
    }
}
