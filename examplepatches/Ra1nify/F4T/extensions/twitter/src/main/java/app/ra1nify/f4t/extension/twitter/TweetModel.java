package app.ra1nify.f4t.extension.twitter;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reflective view over one host timeline item.
 *
 * The host item wraps the actual post object (its {@code postResult} field, exposed
 * through the shared post interface with {@code getText}/{@code getId} accessors).
 * Fields are resolved by interface methods first and by toString labels second, so a
 * single host update degrades individual fields instead of failing the whole card.
 */
public final class TweetModel {

    public String entryId = "";
    public String text = "";
    public boolean isNotification;
    public String notificationId = "";
    public String notificationMessage = "";
    public String notificationContext = "";
    public String notificationIcon = "";
    public String notificationUrl = "";
    public long notificationTimestampMs;
    public long tweetId;
    public long parentTweetId;
    public long createdAtMs;
    public String authorName = "";
    public String authorHandle = "";
    public String authorId = "";
    public String avatarUrl = "";
    public final List<String> mediaUrls = new ArrayList<>();
    public final List<MediaItem> mediaItems = new ArrayList<>();
    public String translatedText = "";
    public String translatedFromLang = "";
    public String previewUrl = "";
    public String previewTitle = "";
    public String previewDescription = "";
    public String previewImageUrl = "";
    public String articleRestId = "";
    public String articleTitle = "";
    public String articlePreviewText = "";
    public String articleCoverUrl = "";
    public String communityNoteId = "";
    public String communityNoteTitle = "";
    public String communityNoteShortTitle = "";
    public String communityNoteSubtitle = "";
    public String communityNoteUrl = "";
    public String communityNoteStyle = "";
    public String translatedCommunityNote = "";
    public String translatedCommunityNoteLang = "";
    public String notInterestedFeedbackEncoded = "";
    public String notInterestedFeedbackUrl = "";
    public String notInterestedFeedbackMetadata = "";
    public String retweeterName = "";
    public String retweeterHandle = "";
    public boolean pinned;
    public TweetModel quoted;
    public long replyCount = -1;
    public long retweetCount = -1;
    public long likeCount = -1;
    public long viewCount = -1;
    public boolean promoted;
    public boolean liked;
    public boolean retweeted;
    public boolean bookmarked;
    public boolean authorVerified;
    public boolean authorProtected;
    public boolean sensitive;
    public boolean sensitiveRevealed;
    public long followingCount = -1;
    public long followersCount = -1;
    public String authorBannerUrl = "";
    public String authorDescription = "";
    public String authorJoined = "";
    public String authorWebsite = "";
    public Poll poll;

    public TweetModel() {
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Field[]> FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Method> METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final Method MISSING_METHOD;

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getDeclaredMethod("hashCode");
        } catch (Throwable ignored) {
        }
        MISSING_METHOD = sentinel;
    }

    private static final int VARIANT_CACHE_LIMIT = 200;
    private static final java.util.Map<String, java.util.Map<String, String>> VARIANTS_BY_URL =
            new java.util.LinkedHashMap<String, java.util.Map<String, String>>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(
                        java.util.Map.Entry<String, java.util.Map<String, String>> eldest) {
                    return size() > VARIANT_CACHE_LIMIT;
                }
            };

    private static synchronized void rememberVariants(String url,
                                                     java.util.Map<String, String> variants) {
        if (url == null || url.isEmpty() || variants == null || variants.isEmpty()) return;
        VARIANTS_BY_URL.put(url, new java.util.LinkedHashMap<>(variants));
    }

    /** Quality tier -> url for a playback url seen earlier in this process. */
    static synchronized java.util.Map<String, String> variantsForUrl(String url) {
        if (url == null || url.isEmpty()) return java.util.Collections.emptyMap();
        java.util.Map<String, String> found = VARIANTS_BY_URL.get(url);
        if (found == null || found.isEmpty()) return java.util.Collections.emptyMap();
        return new java.util.LinkedHashMap<>(found);
    }

    /** Clears cached playback variant maps (called on account switch or logout). */
    static synchronized void clearVariantsCache() {
        VARIANTS_BY_URL.clear();
    }

    public static final class MediaItem {
        public final String previewUrl;
        public final String kind;
        public final String playbackUrl;
        public final long durationMs;
        public final float aspectRatio;
        public String altText = "";
        public final java.util.Map<String, String> variants = new java.util.LinkedHashMap<>();

        public MediaItem(String previewUrl, String kind, String playbackUrl,
                         long durationMs, float aspectRatio) {
            this(previewUrl, kind, playbackUrl, durationMs, aspectRatio, null);
        }

        public MediaItem(String previewUrl, String kind, String playbackUrl,
                         long durationMs, float aspectRatio,
                         java.util.Map<String, String> variants) {
            this.previewUrl = previewUrl != null ? previewUrl : "";
            this.kind = kind != null && !kind.isEmpty() ? kind : "image";
            this.playbackUrl = playbackUrl != null ? playbackUrl : "";
            this.durationMs = durationMs;
            this.aspectRatio = aspectRatio;
            if (variants != null) {
                for (java.util.Map.Entry<String, String> entry : variants.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null
                            && !entry.getValue().isEmpty()) {
                        this.variants.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            if (!this.playbackUrl.isEmpty() && !this.variants.isEmpty()) {
                rememberVariants(this.playbackUrl, this.variants);
            }
        }
    }

    public static final class PollChoice {
        public final String label;
        public final long votes;

        public PollChoice(String label, long votes) {
            this.label = label;
            this.votes = Math.max(0L, votes);
        }
    }

    public static final class Poll {
        public final List<PollChoice> choices = new ArrayList<>();
        public int selectedIndex = -1;
        public boolean ended;
        public long endTimeMs;
        public String cardUri = "";
        public String cardName = "";

        public Poll() {
        }

        public long totalVotes() {
            long sum = 0;
            for (PollChoice c : choices) sum += c.votes;
            return sum;
        }

        boolean showResults() {
            return ended || selectedIndex >= 0;
        }

        long maxVotes() {
            long best = 0;
            for (PollChoice c : choices) {
                if (c.votes > best) best = c.votes;
            }
            return best;
        }
    }



    static TweetModel fromItem(Object item) {
        if (item instanceof TweetModel) return (TweetModel) item;
        TweetModel model = new TweetModel();
        if (item == null) return model;
        try {
            Object entry = invokeNoArg(item, "a");
            if (entry instanceof String) model.entryId = (String) entry;
            Object post = findPostResult(item);
            if (post != null) {
                fillFromPost(model, post, 0);
            }
            model.promoted = readPromoted(item);
            return model;
        } catch (Throwable ignored) {
            return model;
        }
    }

    private static void fillFromPost(TweetModel model, Object post, int depth) {
        String text = invokeString(post, "getText");
        if (!text.isEmpty()) model.text = text;
        if (model.tweetId == 0) model.tweetId = extractTweetId(post);
        if (model.createdAtMs == 0) model.createdAtMs = extractCreatedAt(post);
        if (model.mediaUrls.isEmpty()) {
            collectHostMediaItems(model, post);
            if (model.mediaUrls.isEmpty()) collectMedia(post, model.mediaUrls);
        }
        if (model.authorHandle.isEmpty()) fillAuthor(model, post);
        Object quotedPost = depth == 0 ? findQuotedPost(post) : null;
        if (depth == 0 && model.quoted == null && quotedPost != null && quotedPost != post) {
            TweetModel quoted = new TweetModel();
            fillFromPost(quoted, quotedPost, depth + 1);
            if (!quoted.text.isEmpty()) model.quoted = quoted;
        }
        String all = collectToStrings(post, quotedPost);
        if (!model.text.isEmpty() && model.text.contains("t.co/")) {
            long quotedId = model.quoted != null ? model.quoted.tweetId : 0L;
            model.text = expandTcoUrls(
                    model.text, all, !model.mediaUrls.isEmpty(), quotedId);
        }
        if (model.replyCount < 0) {
            model.replyCount = extractCountAny(all, "replyCount", "reply_count");
        }
        if (model.retweetCount < 0) {
            model.retweetCount = extractCountAny(all, "retweetCount", "repostCount", "retweet_count");
        }
        if (model.likeCount < 0) {
            model.likeCount = extractCountAny(all, "favoriteCount", "likeCount",
                    "favorite_count", "like_count");
        }
        if (model.viewCount < 0) {
            model.viewCount = extractCountAny(all, "viewCount", "impressionCount",
                    "view_count", "impressions");
        }
        try {
            // Host counts ride on inline action objects: actionType=X, count=N.
            if (model.replyCount < 0) {
                model.replyCount = extractInlineCount(all, "Reply");
            }
            if (model.retweetCount < 0) {
                model.retweetCount = extractInlineCount(all, "Retweet");
            }
            if (model.likeCount < 0) {
                model.likeCount = extractInlineCount(all, "Favorite");
            }
            if (model.viewCount < 0) {
                model.viewCount = extractInlineCount(all, "ViewCount");
            }
            if (model.replyCount < 0) {
                model.replyCount = extractCountFragment(all, "(?i)repl\\w*");
            }
            if (model.retweetCount < 0) {
                model.retweetCount = extractCountFragment(all, "(?i)(retweet|repost)\\w*");
            }
            if (model.likeCount < 0) {
                model.likeCount = extractCountFragment(all, "(?i)(favorite|favourite|like)\\w*");
            }
            if (model.viewCount < 0) {
                model.viewCount = extractCountFragment(all, "(?i)(view|impression)\\w*");
            }
            if (model.createdAtMs == 0) {
                model.createdAtMs = extractDateFromText(all);
            }
        } catch (Throwable ignored) {
        }
        if (!model.sensitive) {
            int sIdx = all.indexOf("sensitiveMediaWarning=");
            if (sIdx >= 0) {
                String rest = all.substring(sIdx + "sensitiveMediaWarning=".length());
                if (!rest.startsWith("null")) model.sensitive = true;
            }
        }
        if (model.translatedText.isEmpty()) {
            String translated = extractLabel(all, "translatedText");
            if (!translated.isEmpty() && !"null".equals(translated)) {
                model.translatedText = translated;
            }
        }
        if (model.translatedFromLang.isEmpty()) {
            String lang = extractLabel(all, "translatedFromLanguage");
            if (lang.isEmpty()) lang = extractLabel(all, "sourceLanguage");
            if (!lang.isEmpty() && !"null".equals(lang)) {
                model.translatedFromLang = lang;
            }
        }
        if (depth == 0) {
            fillCardData(model, all);
        }
        if (depth == 0 && model.previewUrl.isEmpty() && model.mediaUrls.isEmpty()) {
            String preview = extractPreviewUrl(model.text);
            if (!preview.isEmpty()) model.previewUrl = preview;
        }
        if (depth == 0) {
            if (all.contains("pinned=true") || all.contains("isPinned=true")
                    || all.contains("is_pinned=true")) {
                model.pinned = true;
            }
            if (model.retweeterName.isEmpty()) {
                String retweeter = extractLabel(all, "retweeterName");
                if (retweeter.isEmpty()) retweeter = extractLabel(all, "retweetedByName");
                if (!retweeter.isEmpty() && !"null".equals(retweeter)) {
                    model.retweeterName = retweeter;
                }
                String retweeterHandle = extractLabel(all, "retweeterHandle");
                if (retweeterHandle.isEmpty()) {
                    retweeterHandle = extractLabel(all, "retweetedByScreenName");
                }
                if (!retweeterHandle.isEmpty() && !"null".equals(retweeterHandle)) {
                    model.retweeterHandle = retweeterHandle;
                }
            }
        }
        if (model.poll == null && (all.contains("choice1_label")
                || all.contains("PollChoice(") || all.contains("pollChoice"))) {
            model.poll = extractPoll(all);
        }
        if (depth == 0) {
            if (all.contains("isFavorited=true") || all.contains("favorited=true")
                    || all.contains("isLiked=true")) {
                model.liked = true;
            }
            if (all.contains("isReposted=true") || all.contains("isRetweeted=true")
                    || all.contains("retweeted=true")) {
                model.retweeted = true;
            }
            if (all.contains("isBookmarked=true") || all.contains("bookmarked=true")) {
                model.bookmarked = true;
            }
        }
    }

    private static Object findPostResult(Object item) {
        Object byField = getFieldValue(item, "a");
        if (hasUsableText(byField)) return byField;
        for (Object value : fieldValues(item)) {
            Object unwrapped = unwrapToPost(value, 0);
            if (unwrapped != null) return unwrapped;
        }
        return byField != null ? byField : item;
    }

    /** Descends holder/module fields (e.g. List of module items) to a usable post. */
    private static Object unwrapToPost(Object value, int depth) {
        if (value == null || depth > 3) return null;
        if (hasUsableText(value)) return value;
        if (value instanceof Iterable) {
            for (Object element : (Iterable<?>) value) {
                Object found = unwrapToPost(element, depth + 1);
                if (found != null) return found;
            }
            return null;
        }
        for (Object fieldValue : fieldValues(value)) {
            Object found = unwrapToPost(fieldValue, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static Object findQuotedPost(Object post) {
        long ownId = extractTweetId(post);
        String ownText = invokeString(post, "getText");
        for (Object value : fieldValues(post)) {
            if (value == null || value == post || !hasUsableText(value)) continue;
            String candidateText = invokeString(value, "getText");
            if (!ownText.isEmpty() && ownText.equals(candidateText)) continue;
            long candidateId = extractTweetId(value);
            if (ownId > 0 && candidateId == ownId) continue;
            if (candidateText.isEmpty()) continue;
            return value;
        }
        return null;
    }

    void setMediaItems(List<MediaItem> items) {
        mediaItems.clear();
        mediaUrls.clear();
        if (items == null) return;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (MediaItem item : items) {
            if (item == null || item.previewUrl.isEmpty()) continue;
            if (!seen.add(item.previewUrl)) continue;
            mediaItems.add(item);
            mediaUrls.add(item.previewUrl);
        }
    }

    MediaItem mediaItemAt(int index) {
        if (index < 0 || index >= mediaUrls.size() || index >= mediaItems.size()) {
            return null;
        }
        MediaItem item = mediaItems.get(index);
        if (item == null || !item.previewUrl.equals(mediaUrls.get(index))) return null;
        return item;
    }

    String mediaKind(int index) {
        MediaItem item = mediaItemAt(index);
        if (item != null) {
            if (!"image".equals(item.kind) && item.playbackUrl.isEmpty()) return "image";
            return item.kind;
        }
        if (index < 0 || index >= mediaUrls.size()) return "image";
        return inferMediaKind(mediaUrls.get(index));
    }

    String mediaPlaybackUrl(int index) {
        MediaItem item = mediaItemAt(index);
        if (item != null && !item.playbackUrl.isEmpty()) return item.playbackUrl;
        if (index < 0 || index >= mediaUrls.size()) return "";
        return mediaUrls.get(index);
    }

    String mediaOpenUrl(int index) {
        MediaItem item = mediaItemAt(index);
        if (item != null) {
            if (!"image".equals(item.kind) && !item.playbackUrl.isEmpty()) {
                return item.playbackUrl;
            }
            return item.previewUrl;
        }
        if (index < 0 || index >= mediaUrls.size()) return "";
        String url = mediaUrls.get(index);
        String kind = inferMediaKind(url);
        if (!"image".equals(kind) && url.startsWith("http")) return url;
        return url;
    }

    long mediaDurationMs(int index) {
        MediaItem item = mediaItemAt(index);
        return item != null ? item.durationMs : -1L;
    }

    float mediaAspectRatio(int index) {
        MediaItem item = mediaItemAt(index);
        return item != null ? item.aspectRatio : 0f;
    }

    String mediaAltText(int index) {
        MediaItem item = mediaItemAt(index);
        return (item != null && item.altText != null) ? item.altText : "";
    }

    static String inferMediaKind(String url) {
        return MediaResolver.toWireKind(MediaResolver.classifyUrl(url));
    }

    /** True only for URLs VideoView may play; excludes image thumbnails such as tweet_video_thumb. */
    static boolean isPlayableVideoUrl(String url) {
        return MediaResolver.isPlayableVideoUrl(url);
    }

    /** True for looping tweet_video mp4 or gif URLs, not pbs thumbnails. */
    static boolean isGifPlaybackUrl(String url) {
        return MediaResolver.isGifPlaybackUrl(url);
    }

    /**
     * Parses rich link-preview fields from a GraphQL card block or a host model dump:
     * title / description / thumbnail and the destination url when bindings expose them.
     */
    static void fillCardData(TweetModel model, String raw) {
        if (model == null || raw == null || raw.isEmpty()) return;
        int cardPos = raw.indexOf("card=");
        if (cardPos < 0) return;
        int eq = cardPos + "card=".length();
        if (raw.startsWith("null", eq)) return;
        int open = raw.indexOf('(', eq);
        if (open < 0) return;
        String cardBlock = balancedParen(raw, open);
        if (cardBlock.isEmpty()) return;

        java.util.LinkedHashMap<String, String> strings = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String, String> images = new java.util.LinkedHashMap<>();
        int parsed = parseCardBindings(cardBlock, "OnLegacyCardBinding(", strings, images);
        if (parsed == 0) {
            parsed = parseCardBindings(cardBlock, "Binding_value(", strings, images);
        }
        if (parsed == 0) {
            parsed = parseCardBindings(cardBlock, "CardBinding(", strings, images);
        }
        if (parsed == 0) return;

        String title = firstNonEmpty(strings, "title", "player_title", "summary");
        String description = firstNonEmpty(strings, "description", "summary_text", "player_description");
        String image = firstNonEmpty(images, "summary_photo_image_large",
                "summary_photo_image", "photo_image_full_size_large",
                "photo_image_full_size", "thumbnail_image_large", "thumbnail_image",
                "player_image_large", "player_image", "image_large", "image",
                "thumbnail_image_url");
        if (title.isEmpty() && description.isEmpty() && image.isEmpty()) return;
        model.previewTitle = title;
        model.previewDescription = description;
        model.previewImageUrl = image;

        String cardUrl = firstNonEmpty(strings, "card_url", "url", "player_url");
        if (cardUrl.isEmpty()) {
            Matcher direct = Pattern.compile(
                    "(?:ApiLegacyCard|Legacy|Legacy1)\\([^)]*?\\burl=(https?://[^,\\)\\]\\s]+)")
                    .matcher(cardBlock);
            if (direct.find()) cardUrl = direct.group(1);
        }
        if (!cardUrl.isEmpty() && (cardUrl.startsWith("http://") || cardUrl.startsWith("https://"))) {
            model.previewUrl = cleanCardUrl(cardUrl);
        }
    }

    private static int parseCardBindings(String cardBlock, String marker,
                                         java.util.Map<String, String> strings,
                                         java.util.Map<String, String> images) {
        int count = 0;
        int from = 0;
        while (from < cardBlock.length()) {
            int hit = cardBlock.indexOf(marker, from);
            if (hit < 0) break;
            int open = hit + marker.length() - 1;
            String entry = balancedParen(cardBlock, open);
            if (entry.isEmpty()) {
                from = open + 1;
                continue;
            }
            from = open + entry.length();
            Matcher keyMatcher = Pattern.compile("\\bkey=([^,\\)\\]]+)").matcher(entry);
            if (!keyMatcher.find()) continue;
            String key = cleanCardValue(keyMatcher.group(1)).toLowerCase(java.util.Locale.ROOT);
            if (key.isEmpty()) continue;
            count++;
            String stringValue = extractCardString(entry);
            if (!stringValue.isEmpty()) strings.put(key, stringValue);
            String imageValue = extractCardImage(entry);
            if (!imageValue.isEmpty()) images.put(key, imageValue);
        }
        return count;
    }

    private static String extractCardString(String entry) {
        int idx = entry.indexOf("string_value=");
        if (idx < 0) return "";
        int start = idx + "string_value=".length();
        int end = entry.length();
        String[] stops = {", image_value=", ", type=", ", user_value=", ", boolean_value=",
                ", integer_value=", ")"};
        for (String stop : stops) {
            int hit = entry.indexOf(stop, start);
            if (hit >= 0 && hit < end) end = hit;
        }
        return cleanCardValue(entry.substring(start, Math.max(start, end)));
    }

    private static String extractCardImage(String entry) {
        int idx = entry.indexOf("image_value=");
        if (idx < 0) return "";
        String window = entry.substring(idx, Math.min(entry.length(), idx + 420));
        Matcher m = Pattern.compile("(?:\\burl=|image_url=)(https?://[^,\\)\\]\\s]+)").matcher(window);
        if (m.find()) return cleanCardUrl(m.group(1));
        return "";
    }

    private static String firstNonEmpty(java.util.Map<String, String> map, String... keys) {
        for (String key : keys) {
            String value = map.get(key);
            if (value != null && !value.isEmpty()) return value;
        }
        return "";
    }

    private static String cleanCardValue(String value) {
        if (value == null) return "";
        String v = value.trim();
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
            v = v.substring(1, v.length() - 1).trim();
        }
        if ("null".equalsIgnoreCase(v)) return "";
        v = v.replace("&amp;", "&").replace("&lt;", "<")
                .replace("&gt;", ">").replace("&quot;", "\"")
                .replace("&#39;", "'");
        return v;
    }

    private static String cleanCardUrl(String url) {
        if (url == null) return "";
        String v = url.trim();
        while (!v.isEmpty() && (v.endsWith(",") || v.endsWith(")") || v.endsWith("]"))) {
            v = v.substring(0, v.length() - 1);
        }
        return "null".equals(v) ? "" : v;
    }

    private static String balancedParen(String raw, int openIndex) {
        if (raw == null || openIndex < 0 || openIndex >= raw.length()) return "";
        if (raw.charAt(openIndex) != '(') return "";
        int depth = 0;
        for (int i = openIndex; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') {
                depth--;
                if (depth == 0) return raw.substring(openIndex, i + 1);
            }
        }
        return raw.substring(openIndex);
    }

    static String extractPreviewUrl(String text) {
        if (text == null || text.isEmpty()) return "";
        Matcher matcher = Pattern.compile("https?://[^\\s<>\"']+").matcher(text);
        String found = "";
        int count = 0;
        while (matcher.find()) {
            String candidate = matcher.group();
            while (!candidate.isEmpty()
                    && ".,;:!?)]}".indexOf(candidate.charAt(candidate.length() - 1)) >= 0) {
                candidate = candidate.substring(0, candidate.length() - 1);
            }
            if (candidate.isEmpty()) continue;
            count++;
            if (found.isEmpty()) found = candidate;
        }
        if (count != 1 || found.isEmpty()) return "";
        String lower = found.toLowerCase(java.util.Locale.ROOT);
        int scheme = lower.indexOf("://");
        String host = scheme >= 0 ? lower.substring(scheme + 3) : lower;
        int slash = host.indexOf('/');
        if (slash >= 0) host = host.substring(0, slash);
        if (host.startsWith("www.")) host = host.substring(4);
        if (host.equals("youtube.com") || host.endsWith(".youtube.com")
                || host.equals("youtu.be") || host.endsWith(".youtu.be")) {
            return "";
        }
        return found;
    }

    private static String collectToStrings(Object post, Object excluded) {
        String rootStr = safeToString(post);
        if (excluded != null) {
            String exStr = safeToString(excluded);
            if (!exStr.isEmpty()) rootStr = rootStr.replace(exStr, "");
        }
        StringBuilder builder = new StringBuilder(rootStr);
        try {
            for (Object value : fieldValues(post)) {
                if (value == excluded) continue;
                if (value != null && !(value instanceof String) && !(value instanceof Number)) {
                    builder.append('\n').append(safeToString(value));
                }
                if (builder.length() > 20000) break;
            }
        } catch (Throwable ignored) {
        }
        return builder.toString();
    }

    private static long extractCountAny(String text, String... labels) {
        for (String label : labels) {
            long value = extractCount(text, label);
            if (value >= 0) return value;
        }
        return -1;
    }

    private static long extractInlineCount(String text, String actionType) {
        Matcher matcher = Pattern.compile(
                "actionType=" + actionType + "[^0-9]{0,24}count=(\\d{1,18})")
                .matcher(text);
        if (matcher.find()) {
            try {
                return Long.parseLong(matcher.group(1));
            } catch (Throwable ignored) {
            }
        }
        return -1;
    }

    private static long extractCountFragment(String text, String regex) {
        Matcher matcher = Pattern.compile(regex + "\\s*=\\s*(\\d{1,18})").matcher(text);
        while (matcher.find()) {
            try {
                return Long.parseLong(matcher.group(1));
            } catch (Throwable ignored) {
            }
        }
        return -1;
    }

    private static boolean hasUsableText(Object value) {
        return value != null && !invokeString(value, "getText").isEmpty();
    }

    private static void fillAuthor(TweetModel model, Object post) {
        Object author = invokeNoArg(post, "d");
        if (author == null) {
            for (Object value : fieldValues(post)) {
                if (value == null) continue;
                if (safeToString(value).startsWith("MinimalUser(")) {
                    author = value;
                    break;
                }
            }
        }
        if (author == null) {
            for (Object value : fieldValues(post)) {
                if (value == null) continue;
                String text = safeToString(value);
                if (text.contains("screenName=")) {
                    author = value;
                    break;
                }
            }
        }
        if (author == null) return;
        String text = safeToString(author);
        String handle = extractLabel(text, "screenName");
        if (!handle.isEmpty()) model.authorHandle = handle;
        String authorId = extractLabel(text, "id");
        if (!authorId.isEmpty() && !"null".equals(authorId)) {
            model.authorId = authorId;
        }
        String name = extractLabel(text, "name");
        if (!name.isEmpty()) model.authorName = name;
        String avatar = extractLabel(text, "profileImageUrlHttps");
        if (avatar.isEmpty()) avatar = extractLabel(text, "profileImageUrl");
        if (!avatar.isEmpty()) model.avatarUrl = avatar;
        String verifiedType = extractLabel(text, "verifiedType");
        if (!verifiedType.isEmpty() && !"NotVerified".equals(verifiedType)
                && !"null".equals(verifiedType)) {
            model.authorVerified = true;
        }
        if ("true".equals(extractLabel(text, "isProtected"))) {
            model.authorProtected = true;
        }
        if (model.followingCount < 0) {
            model.followingCount = extractInlineCount(text, "Counts");
            if (model.followingCount < 0) {
                model.followingCount = extractCountFragment(text, "(?i)following");
            }
        }
        if (model.followersCount < 0) {
            model.followersCount = extractCountFragment(text, "(?i)followers");
        }
        int bannerIdx = text.indexOf("profile_banners/");
        if (bannerIdx >= 0) {
            int start = text.lastIndexOf("http", bannerIdx);
            if (start >= 0) {
                int end = bannerIdx;
                while (end < text.length()) {
                    char ch = text.charAt(end);
                    if (ch == ',' || ch == ')' || ch == ']' || Character.isWhitespace(ch)) {
                        break;
                    }
                    end++;
                }
                model.authorBannerUrl = text.substring(start, end);
            }
        }
        String description = extractLabel(text, "profileDescription");
        if (!description.isEmpty()) model.authorDescription = description;
        if (model.authorHandle.isEmpty() || model.avatarUrl.isEmpty()) {
            fillAuthorFromFields(model, author);
        }
    }

    private static void fillAuthorFromFields(TweetModel model, Object author) {
        for (Field field : cachedFields(author.getClass())) {
            try {
                Object value = field.get(author);
                if (!(value instanceof String)) continue;
                String string = (String) value;
                if (model.avatarUrl.isEmpty() && string.startsWith("http")
                        && (string.contains("profile_images") || string.contains("profile"))) {
                    model.avatarUrl = string;
                }
                if (model.authorHandle.isEmpty() && string.matches("[A-Za-z0-9_]{2,30}")
                        && field.getName().contains("screen")) {
                    model.authorHandle = string;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectHostMediaItems(TweetModel model, Object post) {
        Object media = invokeNoArg(post, "c");
        if (!(media instanceof Iterable)) return;
        ArrayList<MediaItem> items = new ArrayList<>();
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        for (Object element : (Iterable<?>) media) {
            if (element == null) continue;
            MediaItem item = parseHostMediaRaw(safeToString(element));
            if (item == null || item.previewUrl.isEmpty()) continue;
            if (!seen.add(item.previewUrl)) continue;
            items.add(item);
        }
        if (!items.isEmpty()) model.setMediaItems(items);
    }

    private static MediaItem parseHostMediaRaw(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String kind;
        if (raw.startsWith("MediaContentGif(")) kind = "gif";
        else if (raw.startsWith("MediaContentVideo(")) kind = "video";
        else if (raw.startsWith("MediaContentImage(")) kind = "image";
        else return null;
        String preview = "gif".equals(kind)
                ? extractMediaFieldUrl(raw, "previewUrl=")
                : extractMediaFieldUrl(raw, "imageUrl=");
        if (preview.isEmpty()) preview = extractMediaFieldUrl(raw, "previewUrl=");
        if (preview.isEmpty()) preview = extractMediaFieldUrl(raw, "media_url_https=");
        if (preview.isEmpty()) preview = extractMediaFieldUrl(raw, "url=");
        if (preview.isEmpty()) return null;
        String playback = "image".equals(kind) ? "" : extractBestVariantUrl(raw);
        long duration = -1L;
        if ("video".equals(kind)) {
            Matcher dm = Pattern.compile("\\bdurationMillis=(\\d+)").matcher(raw);
            if (dm.find()) {
                try {
                    duration = Long.parseLong(dm.group(1));
                } catch (Throwable ignored) {
                }
            }
        }
        float ratio = extractHostAspectRatio(raw);
        return new MediaItem(preview, kind, playback, duration, ratio,
                extractVariantUrls(raw));
    }

    private static String extractMediaFieldUrl(String raw, String key) {
        int pos = raw.indexOf(key);
        if (pos < 0) return "";
        int start = pos + key.length();
        String rest = raw.substring(start, Math.min(raw.length(), start + 400));
        Matcher m = Pattern.compile("https?://[^,\\)\\]\\s\"']+").matcher(rest);
        if (m.find()) return cleanValue(m.group());
        return "";
    }

    private static String extractBestVariantUrl(String raw) {
        int variants = raw.indexOf("variants=[");
        if (variants < 0) return "";
        int open = raw.indexOf('[', variants);
        if (open < 0) return "";
        int depth = 0;
        int end = -1;
        for (int i = open; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        if (end <= open) return "";
        String body = raw.substring(open + 1, end);
        String bestMp4 = "";
        long bestRate = -1L;
        String fallback = "";
        Matcher pm = Pattern.compile("MediaVariant\\(([^\\)]*)\\)").matcher(body);
        while (pm.find()) {
            String block = pm.group(1);
            Matcher um = Pattern.compile("url=(https?://[^,\\)\\s]+)").matcher(block);
            if (!um.find()) continue;
            String url = cleanValue(um.group(1));
            if (url.isEmpty()) continue;
            if (fallback.isEmpty()) fallback = url;
            String lower = url.toLowerCase(java.util.Locale.ROOT);
            int q = lower.indexOf('?');
            String path = q >= 0 ? lower.substring(0, q) : lower;
            if (!path.endsWith(".mp4")) continue;
            long rate = 0L;
            Matcher rm = Pattern.compile("bitRate=(\\d+)").matcher(block);
            if (rm.find()) {
                try {
                    rate = Long.parseLong(rm.group(1));
                } catch (Throwable ignored) {
                }
            }
            if (bestRate < 0L || rate > bestRate) {
                bestRate = rate;
                bestMp4 = url;
            }
        }
        return !bestMp4.isEmpty() ? bestMp4 : fallback;
    }

    /**
     * Extracts the playable mp4 variants of a host media item, ordered by
     * bitrate descending and mapped to Harpy's best/normal/small tiers.
     */
    private static java.util.Map<String, String> extractVariantUrls(String raw) {
        java.util.Map<String, String> result = new java.util.LinkedHashMap<>();
        if (raw == null) return result;
        int variants = raw.indexOf("variants=[");
        if (variants < 0) return result;
        int open = raw.indexOf('[', variants);
        if (open < 0) return result;
        int depth = 0;
        int end = -1;
        for (int i = open; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        if (end <= open) return result;
        String body = raw.substring(open + 1, end);
        final java.util.List<String[]> entries = new java.util.ArrayList<>();
        Matcher pm = Pattern.compile("MediaVariant\\(([^\\)]*)\\)").matcher(body);
        while (pm.find()) {
            String block = pm.group(1);
            Matcher um = Pattern.compile("url=(https?://[^,\\)\\s]+)").matcher(block);
            if (!um.find()) continue;
            String url = cleanValue(um.group(1));
            if (url.isEmpty()) continue;
            long rate = 0L;
            Matcher rm = Pattern.compile("bitRate=(\\d+)").matcher(block);
            if (rm.find()) {
                try {
                    rate = Long.parseLong(rm.group(1));
                } catch (Throwable ignored) {
                }
            }
            if (rate <= 0L) continue;
            entries.add(new String[]{url, Long.toString(rate)});
        }
        java.util.Collections.sort(entries, new java.util.Comparator<String[]>() {
            @Override
            public int compare(String[] a, String[] b) {
                return Long.compare(Long.parseLong(b[1]), Long.parseLong(a[1]));
            }
        });
        String[] tiers = {"best", "normal", "small"};
        java.util.Set<String> seen = new java.util.HashSet<>();
        int tier = 0;
        for (String[] entry : entries) {
            if (tier >= tiers.length) break;
            if (!seen.add(entry[0])) continue;
            result.put(tiers[tier], entry[0]);
            tier++;
        }
        return result;
    }

    private static float extractHostAspectRatio(String raw) {
        float ratio = 0f;
        Matcher m = Pattern.compile(
                "AspectRatio\\([^\\)]*?\\bwidth=([0-9]+(?:\\.[0-9]+)?)[^\\)]*?\\bheight=([0-9]+(?:\\.[0-9]+)?)\\)")
                .matcher(raw);
        if (m.find()) {
            try {
                float w = Float.parseFloat(m.group(1));
                float h = Float.parseFloat(m.group(2));
                if (w > 0f && h > 0f) ratio = w / h;
            } catch (Throwable ignored) {
            }
        }
        if (ratio <= 0f) {
            Matcher wm = Pattern.compile("\\boriginalImgWidth=(\\d+)").matcher(raw);
            Matcher hm = Pattern.compile("\\boriginalImgHeight=(\\d+)").matcher(raw);
            if (wm.find() && hm.find()) {
                try {
                    long w = Long.parseLong(wm.group(1));
                    long h = Long.parseLong(hm.group(1));
                    if (w > 0L && h > 0L) ratio = (float) w / (float) h;
                } catch (Throwable ignored) {
                }
            }
        }
        if (ratio > 0f) {
            if (ratio < 0.2f) ratio = 0.2f;
            if (ratio > 5f) ratio = 5f;
        }
        return ratio;
    }

    private static void collectMedia(Object post, List<String> out) {
        Object media = invokeNoArg(post, "c");
        if (media instanceof Iterable) {
            for (Object element : (Iterable<?>) media) {
                collectUrls(element, out, Collections.newSetFromMap(new IdentityHashMap<>()), 0);
            }
        }
        if (out.isEmpty()) {
            // Fallback: media URLs also appear verbatim in the model toString tree.
            String all = safeToString(post);
            int from = 0;
            while (true) {
                int start = all.indexOf("https://pbs.twimg.com/", from);
                if (start < 0) break;
                int end = start;
                while (end < all.length()) {
                    char ch = all.charAt(end);
                    if (ch == ',' || ch == ')' || ch == ']' || ch == '"' || Character.isWhitespace(ch)) {
                        break;
                    }
                    end++;
                }
                String url = all.substring(start, end);
                if ((url.contains("/media/") || url.contains("/tweet_video/"))
                        && !out.contains(url)) {
                    out.add(url);
                }
                from = Math.max(end, start + 1);
            }
        }
        dedupeMediaVariants(out);
    }

    private static void dedupeMediaVariants(List<String> urls) {
        java.util.LinkedHashMap<String, String> byPath = new java.util.LinkedHashMap<>();
        for (String url : urls) {
            String path = url;
            int query = path.indexOf('?');
            if (query >= 0) path = path.substring(0, query);
            String existing = byPath.get(path);
            if (existing == null || variantRank(url) > variantRank(existing)) {
                byPath.put(path, url);
            }
        }
        urls.clear();
        urls.addAll(byPath.values());
    }

    private static int variantRank(String url) {
        if (url.contains("name=orig")) return 4;
        if (url.contains("name=large")) return 3;
        if (url.contains("name=medium")) return 2;
        if (url.contains("name=small")) return 1;
        if (url.contains("name=thumb")) return 0;
        return 2;
    }

    private static void collectUrls(Object value, List<String> out, Set<Object> seen, int depth) {
        if (value == null || depth > 3 || out.size() >= 8) return;
        if (value instanceof String) {
            String string = (String) value;
            if (looksLikeMedia(string) && !out.contains(string)) out.add(string);
            return;
        }
        if (!seen.add(value)) return;
        if (value instanceof Iterable) {
            for (Object element : (Iterable<?>) value) collectUrls(element, out, seen, depth + 1);
            return;
        }
        for (Object fieldValue : fieldValues(value)) {
            collectUrls(fieldValue, out, seen, depth + 1);
            if (out.size() >= 8) return;
        }
    }

    private static boolean looksLikeMedia(String value) {
        if (!value.startsWith("http")) return false;
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("profile_images") || lower.contains("avatar")) return false;
        return lower.contains("/media/") || lower.contains("/tweet_video/")
                || lower.contains("twimg.com")
                && (lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".webp")
                || lower.endsWith(".gif") || lower.endsWith(".mp4"));
    }

    private static long extractTweetId(Object post) {
        Object id = invokeNoArg(post, "getId");
        if (id != null) {
            for (Object value : fieldValues(id)) {
                if (value instanceof Number && ((Number) value).longValue() != 0) {
                    return ((Number) value).longValue();
                }
            }
            Matcher matcher = Pattern.compile("\\d{10,}").matcher(safeToString(id));
            if (matcher.find()) {
                try {
                    return Long.parseLong(matcher.group());
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }

    private static long extractCreatedAt(Object post) {
        Object instant = invokeNoArg(post, "b");
        long fromMethod = instantMillis(instant);
        if (fromMethod > 0) return fromMethod;
        for (Object value : fieldValues(post)) {
            long fromField = instantMillis(value);
            if (fromField > 0) return fromField;
        }
        return 0;
    }

    private static long extractDateFromText(String all) {
        String label = extractLabel(all, "createdAt");
        if (!label.isEmpty()) {
            long parsed = parseDateText(label);
            if (parsed > 0) return parsed;
        }
        Matcher iso = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}[^,\\s\\])]*")
                .matcher(all);
        if (iso.find()) {
            long parsed = parseDateText(iso.group());
            if (parsed > 0) return parsed;
        }
        return 0;
    }

    private static long parseDateText(String text) {
        String value = text.trim();
        try {
            return java.time.Instant.parse(value).toEpochMilli();
        } catch (Throwable ignored) {
        }
        try {
            return java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli();
        } catch (Throwable ignored) {
        }
        String[] formats = {
                "EEE MMM dd HH:mm:ss Z yyyy",
                "yyyy-MM-dd HH:mm:ss Z",
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss",
        };
        for (String format : formats) {
            try {
                java.text.SimpleDateFormat parser =
                        new java.text.SimpleDateFormat(format, java.util.Locale.US);
                if (format.contains("'T'") && !format.endsWith("Z")) {
                    parser.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                }
                java.util.Date parsed = parser.parse(value);
                if (parsed != null) return parsed.getTime();
            } catch (Throwable ignored) {
            }
        }
        try {
            long numeric = Long.parseLong(value);
            if (numeric > 100000000000L) return numeric;
            if (numeric > 1000000000L) return numeric * 1000L;
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static long instantMillis(Object instant) {
        if (instant == null) return 0;
        Object millis = invokeNoArg(instant, "toEpochMilliseconds");
        if (millis instanceof Number && ((Number) millis).longValue() > 0) {
            return ((Number) millis).longValue();
        }
        String text = safeToString(instant).trim();
        if (text.contains("T") && text.contains("-")) {
            try {
                return java.time.Instant.parse(text).toEpochMilli();
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static boolean readPromoted(Object item) {
        Object value = getFieldValue(item, "e");
        if (value != null) return true;
        String text = safeToString(item);
        int index = text.indexOf("promotedMetadata=");
        if (index < 0) return false;
        String rest = text.substring(index + "promotedMetadata=".length());
        return !rest.startsWith("null");
    }

    private static long extractCount(String text, String label) {
        String value = extractLabel(text, label);
        if (value.isEmpty()) return -1;
        try {
            return Long.parseLong(value.trim());
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Reads one {@code label=value} segment from a data-class style toString. */
    private static String extractLabel(String text, String label) {
        if (text == null || text.isEmpty()) return "";
        Matcher matcher = Pattern.compile(
                "(?<![A-Za-z0-9_])" + Pattern.quote(label) + "=([^,\\[\\]()]+)")
                .matcher(text);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    private static String invokeString(Object target, String name) {
        Object value = target != null ? invokeNoArg(target, name) : null;
        return value instanceof String ? (String) value : "";
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        Class<?> rootType = target.getClass();
        String key = rootType.getName() + "#" + name;
        Method cached = METHOD_CACHE.get(key);
        if (cached == MISSING_METHOD) return null;
        if (cached == null) {
            Class<?> type = rootType;
            while (type != null && cached == null) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    method.setAccessible(true);
                    cached = method;
                } catch (NoSuchMethodException ignored) {
                    type = type.getSuperclass();
                } catch (Throwable ignored) {
                    break;
                }
            }
            METHOD_CACHE.put(key, cached != null ? cached : MISSING_METHOD);
        }
        if (cached == null) return null;
        try {
            return cached.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getFieldValue(Object target, String name) {
        if (target == null) return null;
        for (Field field : cachedFields(target.getClass())) {
            if (field.getName().equals(name)) {
                try {
                    return field.get(target);
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Field[] cachedFields(Class<?> type) {
        Field[] cached = FIELD_CACHE.get(type);
        if (cached != null) return cached;
        ArrayList<Field> fields = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                } catch (Throwable ignored) {
                }
                fields.add(field);
            }
            current = current.getSuperclass();
        }
        Field[] array = fields.toArray(new Field[fields.size()]);
        FIELD_CACHE.put(type, array);
        return array;
    }

    private static List<Object> fieldValues(Object target) {
        ArrayList<Object> values = new ArrayList<>();
        if (target == null) return values;
        for (Field field : cachedFields(target.getClass())) {
            try {
                Object value = field.get(target);
                if (value != null) values.add(value);
            } catch (Throwable ignored) {
            }
        }
        return values;
    }

    private static String safeToString(Object value) {
        if (value == null) return "";
        try {
            String text = value.toString();
            return text != null ? text : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Tolerant dual-format poll parser: supports classic Twitter card bindings
     * (choice1_label..choice4_label + choiceN_count) and typed Kotlin PollChoice data classes.
     */
    private static Poll extractPoll(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        Poll poll = new Poll();

        // Format 1: classic card binding values (choice1_label .. choice4_label).
        for (int i = 1; i <= 4; i++) {
            String label = extractCardBinding(raw, "choice" + i + "_label");
            if (label.isEmpty()) continue;
            long count = parseLongOrZero(extractCardBinding(raw, "choice" + i + "_count"));
            poll.choices.add(new PollChoice(label, count));
        }

        // Format 2: typed PollChoice(label=..., count=...) data classes.
        if (poll.choices.size() < 2) {
            poll.choices.clear();
            Matcher m = Pattern.compile(
                    "PollChoice\\([^\\)]*?(?:label|text)=([^,\\)]+)(?:[^\\)]*?(?:count|votes)=(\\d+))?")
                    .matcher(raw);
            while (m.find() && poll.choices.size() < 4) {
                String label = cleanValue(m.group(1));
                if (label.isEmpty()) continue;
                long count = m.group(2) != null ? parseLongOrZero(m.group(2)) : 0L;
                poll.choices.add(new PollChoice(label, count));
            }
        }

        if (poll.choices.size() < 2) return null;

        String finalFlag = extractCardBinding(raw, "counts_are_final");
        poll.ended = "true".equalsIgnoreCase(finalFlag)
                || raw.contains("isFinal=true")
                || raw.contains("countsAreFinal=true");

        String selected = extractCardBinding(raw, "selected_choice");
        if (selected.isEmpty()) selected = extractSimplePollField(raw, "selectedChoice");
        if (!selected.isEmpty()) {
            try {
                int parsed = Integer.parseInt(selected.trim());
                int idx = parsed == 0 ? 0 : parsed - 1;
                if (idx >= 0 && idx < poll.choices.size()) poll.selectedIndex = idx;
            } catch (Throwable ignored) {
            }
        }

        String endUtc = extractCardBinding(raw, "end_datetime_utc");
        if (endUtc.isEmpty()) endUtc = extractSimplePollField(raw, "endTime");
        poll.endTimeMs = parsePollTimestamp(endUtc);
        if (poll.endTimeMs > 0 && poll.endTimeMs <= System.currentTimeMillis()) {
            poll.ended = true;
        }
        return poll;
    }

    private static String extractCardBinding(String raw, String key) {
        Matcher m = Pattern.compile(Pattern.quote(key)
                + "\\s*[=:]\\s*(?:StringValue\\(value=|BindingValue\\([^\\)]*value=)?([^,\\)\\]\\}]+)")
                .matcher(raw);
        if (!m.find()) return "";
        return cleanValue(m.group(1));
    }

    private static String extractSimplePollField(String raw, String key) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(key) + "=([^,\\)\\]]+)").matcher(raw);
        if (!m.find()) return "";
        return cleanValue(m.group(1));
    }

    private static String cleanValue(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return "null".equalsIgnoreCase(trimmed) ? "" : trimmed;
    }

    private static long parseLongOrZero(String raw) {
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static long parsePollTimestamp(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        if (raw.matches("\\d{10,13}")) {
            long v = parseLongOrZero(raw);
            return raw.length() == 10 ? v * 1000L : v;
        }
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        };
        for (String pattern : patterns) {
            try {
                java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat(
                        pattern, java.util.Locale.US);
                fmt.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                java.util.Date parsed = fmt.parse(raw);
                if (parsed != null) return parsed.getTime();
            } catch (Throwable ignored) {
            }
        }
        return parseDateText(raw);
    }
    /** Expands t.co links in host-object text using nearby expanded_url metadata. */
    private static String expandTcoUrls(String text, String rawBlock,
                                        boolean stripMediaLinks, long quotedTweetId) {
        if (text == null || text.isEmpty() || rawBlock == null || rawBlock.isEmpty()) {
            return text != null ? text : "";
        }
        if (!text.contains("t.co/")) return text;
        Map<String, String> replacements = new HashMap<>();
        Set<String> toStrip = new HashSet<>();
        Matcher m = Pattern.compile("url=(https?://t\\.co/[A-Za-z0-9]+)").matcher(rawBlock);
        while (m.find()) {
            String tco = m.group(1);
            int start = Math.max(0, m.start() - 200);
            int end = Math.min(rawBlock.length(), m.end() + 400);
            String window = rawBlock.substring(start, end);
            Matcher exp = Pattern.compile("expanded_?[uU]rl=(https?://[^,\\)\\]\\s]+)").matcher(window);
            if (exp.find()) {
                String expanded = exp.group(1);
                if (quotedTweetId > 0 && expanded.contains("/status/" + quotedTweetId)) {
                    toStrip.add(tco);
                } else if (stripMediaLinks && (expanded.contains("/photo/") || expanded.contains("/video/"))) {
                    toStrip.add(tco);
                } else {
                    replacements.put(tco, expanded);
                }
            }
        }
        String result = text;
        for (String s : toStrip) result = result.replace(s, "");
        for (Map.Entry<String, String> e : replacements.entrySet()) {
            result = result.replace(e.getKey(), e.getValue());
        }
        return result.trim();
    }

}
