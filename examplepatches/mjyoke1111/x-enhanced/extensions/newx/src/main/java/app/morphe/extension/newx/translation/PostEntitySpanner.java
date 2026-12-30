package app.morphe.extension.newx.translation;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Re-spans clickable entities ({@code @mentions}, {@code #hashtags}, {@code $cashtags}, and URLs)
 * on translated post text into X's native {@code PostEntityList} model, preserving original
 * metadata ({@code userId}, {@code expandedUrl}, {@code url}, {@code smartTagData}) wherever
 * matched. All indices are computed as clamped, non-overlapping Unicode code-point offsets matching
 * X's {@code TextEntity} contract so Compose {@code AnnotatedString} rendering never throws.
 */
public final class PostEntitySpanner {
    static volatile FlatEntitySpannerForTest flatEntitySpannerForTest;

    private static final int PRIORITY_EXPLICIT_URL = 5;
    private static final int PRIORITY_DISPLAY_URL = 4;
    private static final int PRIORITY_MENTION = 3;
    private static final int PRIORITY_CASHTAG = 2;
    private static final int PRIORITY_HASHTAG = 1;

    private static final Pattern EXPLICIT_URL_PATTERN = Pattern.compile(
            "https?://[^\\s<>\"'`\\u3000\\u3001\\u3002\\u300C-\\u3011\\uFF01-\\uFF0F\\uFF1A-\\uFF20]+"
    );
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([A-Za-z0-9_]{1,15})");
    private static final Pattern CASHTAG_PATTERN = Pattern.compile("\\$([A-Za-z][A-Za-z0-9_.]{0,9})");
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("[#＃]([\\p{L}\\p{M}\\p{N}_]+)");

    private PostEntitySpanner() {
    }

    /**
     * Scans {@code translatedText} and builds a typed {@code PostEntityList}, preserving entity
     * metadata from {@code originalPostModel} (including NotePost entities). Always fails soft to
     * an empty {@code PostEntityList} on any error so translation itself never fails.
     */
    public static Object buildEntityList(@Nullable String translatedText, @Nullable Object originalPostModel) {
        try {
            Object originalEntityList = PostTranslator.readOriginalEntityList(originalPostModel);
            return respanEntityList(translatedText, originalEntityList);
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to build translated post entities; falling back to empty", throwable);
            return createEmptyPostEntityList();
        }
    }

    /**
     * Scans {@code translatedText} and builds a typed {@code PostEntityList}, preserving entity
     * metadata from {@code originalEntityList}. Always fails soft to an empty
     * {@code PostEntityList}.
     */
    public static Object respanEntityList(@Nullable String translatedText, @Nullable Object originalEntityList) {
        try {
            if (translatedText == null || translatedText.isEmpty()) {
                return createEmptyPostEntityList();
            }
            OriginalMetadata metadata = extractOriginalMetadata(originalEntityList);
            ParsedEntities parsed = scan(translatedText, metadata);
            if (parsed.isEmpty()) {
                return createEmptyPostEntityList();
            }

            List<Object> mentions = new ArrayList<>(parsed.mentions.size());
            for (MentionSpan span : parsed.mentions) {
                mentions.add(createMentionEntity(span.userId, span.startIdx, span.endIdx, span.screenName));
            }
            List<Object> urls = new ArrayList<>(parsed.urls.size());
            for (UrlSpan span : parsed.urls) {
                urls.add(createUrlEntity(span.displayUrl, span.expandedUrl, span.url, span.startIdx, span.endIdx));
            }
            List<Object> hashtags = new ArrayList<>(parsed.hashtags.size());
            for (HashtagSpan span : parsed.hashtags) {
                hashtags.add(createHashtagEntity(span.text, span.startIdx, span.endIdx));
            }
            List<Object> cashtags = new ArrayList<>(parsed.cashtags.size());
            for (CashtagSpan span : parsed.cashtags) {
                cashtags.add(createCashtagEntity(span.text, span.startIdx, span.endIdx, span.smartTagData));
            }
            return createPostEntityList(mentions, urls, hashtags, cashtags);
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to re-span translated post entities; falling back to empty", throwable);
            return createEmptyPostEntityList();
        }
    }

    /**
     * Scans {@code translatedText} and builds a flat {@code List<TextEntity>} suitable for X's
     * immersive video player text composable. Always fails soft to an empty list on any error.
     */
    public static List<?> respanFlatEntities(
            @Nullable String translatedText,
            @Nullable List<?> originalFlatEntities
    ) {
        if (translatedText == null || translatedText.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            FlatEntitySpannerForTest testSpanner = flatEntitySpannerForTest;
            if (testSpanner != null) {
                List<?> built = testSpanner.respan(translatedText, originalFlatEntities);
                return built != null ? built : Collections.emptyList();
            }
            Object postEntityList = respanEntityList(translatedText, null);
            if (postEntityList == null) {
                return Collections.emptyList();
            }
            List<?> all = readAllEntities(postEntityList);
            return all != null ? all : Collections.emptyList();
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to re-span flat post entities; falling back to empty", throwable);
            return Collections.emptyList();
        }
    }

    static Object createEmptyPostEntityList() {
        return createPostEntityList(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }

    private static OriginalMetadata extractOriginalMetadata(@Nullable Object originalEntityList) {
        if (originalEntityList == null) return OriginalMetadata.EMPTY;
        List<UrlMeta> urls = new ArrayList<>();
        Map<String, Object> mentionUserIds = new HashMap<>();
        Map<String, Object> cashtagSmartData = new HashMap<>();

        List<?> rawUrls = readUrlEntities(originalEntityList);
        if (rawUrls != null) {
            for (Object item : rawUrls) {
                if (item == null) continue;
                String displayUrl = readUrlDisplayUrl(item);
                String expandedUrl = readUrlExpandedUrl(item);
                String shortUrl = readUrlShortUrl(item);
                if (displayUrl != null && !displayUrl.isEmpty()
                        && expandedUrl != null && !expandedUrl.isEmpty()
                        && shortUrl != null && !shortUrl.isEmpty()) {
                    urls.add(new UrlMeta(displayUrl, expandedUrl, shortUrl));
                }
            }
        }

        List<?> rawMentions = readMentionEntities(originalEntityList);
        if (rawMentions != null) {
            for (Object item : rawMentions) {
                if (item == null) continue;
                String screenName = stripLeadingPrefix(readMentionScreenName(item), '@');
                Object userId = readMentionUserId(item);
                if (screenName != null && !screenName.isEmpty() && userId != null) {
                    mentionUserIds.putIfAbsent(screenName.toLowerCase(Locale.ROOT), userId);
                }
            }
        }

        List<?> rawCashtags = readCashtagEntities(originalEntityList);
        if (rawCashtags != null) {
            for (Object item : rawCashtags) {
                if (item == null) continue;
                String text = stripLeadingPrefix(readCashtagText(item), '$');
                Object smartTagData = readCashtagSmartTagData(item);
                if (text != null && !text.isEmpty() && smartTagData != null) {
                    cashtagSmartData.putIfAbsent(text.toLowerCase(Locale.ROOT), smartTagData);
                }
            }
        }

        return new OriginalMetadata(urls, mentionUserIds, cashtagSmartData);
    }

    /**
     * Pure-JVM entity scanner producing clamped, non-overlapping Unicode code-point spans sorted
     * ascending by {@code startIdx}.
     */
    static ParsedEntities scan(@Nullable String text, @Nullable OriginalMetadata metadata) {
        if (text == null || text.isEmpty()) return ParsedEntities.EMPTY;
        OriginalMetadata meta = metadata != null ? metadata : OriginalMetadata.EMPTY;

        int len = text.length();
        int[] cpAtChar = buildCodePointIndexTable(text);
        int maxCp = cpAtChar[len];
        if (maxCp <= 0) return ParsedEntities.EMPTY;

        List<Candidate> candidates = new ArrayList<>();

        // 1. Explicit https?:// URLs.
        Matcher urlMatcher = EXPLICIT_URL_PATTERN.matcher(text);
        while (urlMatcher.find()) {
            int charStart = urlMatcher.start();
            int charEnd = trimUrlEnd(text, charStart, urlMatcher.end());
            if (charEnd <= charStart + 8) continue; // Shorter than "http://a"
            String matched = text.substring(charStart, charEnd);
            UrlMeta matchedMeta = meta.findForExplicitUrl(matched);
            String displayUrl = matchedMeta != null ? matchedMeta.displayUrl : matched;
            String expandedUrl = matchedMeta != null ? matchedMeta.expandedUrl : matched;
            String shortUrl = matchedMeta != null ? matchedMeta.url : matched;
            addCandidate(
                    candidates,
                    CandidateKind.URL,
                    PRIORITY_EXPLICIT_URL,
                    cpAtChar[charStart],
                    cpAtChar[charEnd],
                    maxCp,
                    new UrlSpan(displayUrl, expandedUrl, shortUrl, cpAtChar[charStart], cpAtChar[charEnd])
            );
        }

        // 2. Original displayUrls (visibleText replaces t.co short URLs with displayUrl).
        if (!meta.orderedUrls.isEmpty()) {
            String lowerText = text.toLowerCase(Locale.ROOT);
            for (UrlMeta urlMeta : meta.orderedUrls) {
                String needle = urlMeta.displayUrl;
                if (needle.length() < 3) continue;
                String lowerNeedle = needle.toLowerCase(Locale.ROOT);
                int from = 0;
                while (from <= len - lowerNeedle.length()) {
                    int idx = lowerText.indexOf(lowerNeedle, from);
                    if (idx < 0) break;
                    int end = idx + lowerNeedle.length();
                    if (hasDisplayUrlBoundaries(text, idx, end)) {
                        int startCp = cpAtChar[idx];
                        int endCp = cpAtChar[end];
                        addCandidate(
                                candidates,
                                CandidateKind.URL,
                                PRIORITY_DISPLAY_URL,
                                startCp,
                                endCp,
                                maxCp,
                                new UrlSpan(urlMeta.displayUrl, urlMeta.expandedUrl, urlMeta.url, startCp, endCp)
                        );
                    }
                    from = end;
                }
            }
        }

        // 3. @mentions.
        Matcher mentionMatcher = MENTION_PATTERN.matcher(text);
        while (mentionMatcher.find()) {
            int charStart = mentionMatcher.start();
            int charEnd = mentionMatcher.end();
            if (charStart > 0 && isMentionLeadingDisallowed(text.charAt(charStart - 1))) continue;
            if (charEnd < len && isAsciiHandleChar(text.charAt(charEnd))) continue;
            String screenName = mentionMatcher.group(1);
            if (screenName == null || screenName.isEmpty()) continue;
            Object userId = meta.mentionUserIdsLower.get(screenName.toLowerCase(Locale.ROOT));
            int startCp = cpAtChar[charStart];
            int endCp = cpAtChar[charEnd];
            addCandidate(
                    candidates,
                    CandidateKind.MENTION,
                    PRIORITY_MENTION,
                    startCp,
                    endCp,
                    maxCp,
                    new MentionSpan(screenName, startCp, endCp, userId)
            );
        }

        // 4. $cashtags.
        Matcher cashtagMatcher = CASHTAG_PATTERN.matcher(text);
        while (cashtagMatcher.find()) {
            int charStart = cashtagMatcher.start();
            int charEnd = cashtagMatcher.end();
            while (charEnd > charStart + 1 && text.charAt(charEnd - 1) == '.') {
                charEnd--;
            }
            if (charEnd <= charStart + 1) continue;
            if (charStart > 0 && isCashtagLeadingDisallowed(text.charAt(charStart - 1))) continue;
            if (charEnd < len && isAsciiHandleChar(text.charAt(charEnd))) continue;
            String symbol = text.substring(charStart + 1, charEnd);
            if (symbol.isEmpty()) continue;
            Object smartData = meta.cashtagSmartDataLower.get(symbol.toLowerCase(Locale.ROOT));
            int startCp = cpAtChar[charStart];
            int endCp = cpAtChar[charEnd];
            addCandidate(
                    candidates,
                    CandidateKind.CASHTAG,
                    PRIORITY_CASHTAG,
                    startCp,
                    endCp,
                    maxCp,
                    new CashtagSpan(symbol, startCp, endCp, smartData)
            );
        }

        // 5. #hashtags (Unicode letters/digits/underscore; requires at least one Unicode letter).
        Matcher hashtagMatcher = HASHTAG_PATTERN.matcher(text);
        while (hashtagMatcher.find()) {
            int charStart = hashtagMatcher.start();
            int charEnd = hashtagMatcher.end();
            if (charStart > 0 && isHashtagLeadingDisallowed(text.charAt(charStart - 1))) continue;
            String tag = hashtagMatcher.group(1);
            if (tag == null || tag.isEmpty() || !containsUnicodeLetter(tag)) continue;
            int startCp = cpAtChar[charStart];
            int endCp = cpAtChar[charEnd];
            addCandidate(
                    candidates,
                    CandidateKind.HASHTAG,
                    PRIORITY_HASHTAG,
                    startCp,
                    endCp,
                    maxCp,
                    new HashtagSpan(tag, startCp, endCp)
            );
        }

        if (candidates.isEmpty()) return ParsedEntities.EMPTY;

        // Resolve overlaps deterministically: higher priority wins, then longer span, then earlier start.
        candidates.sort((left, right) -> {
            int byPriority = Integer.compare(right.priority, left.priority);
            if (byPriority != 0) return byPriority;
            int byLength = Integer.compare(right.endCp - right.startCp, left.endCp - left.startCp);
            if (byLength != 0) return byLength;
            return Integer.compare(left.startCp, right.startCp);
        });

        List<Candidate> accepted = new ArrayList<>(candidates.size());
        for (Candidate candidate : candidates) {
            if (!overlapsAny(candidate, accepted)) {
                accepted.add(candidate);
            }
        }

        List<MentionSpan> mentions = new ArrayList<>();
        List<UrlSpan> urls = new ArrayList<>();
        List<HashtagSpan> hashtags = new ArrayList<>();
        List<CashtagSpan> cashtags = new ArrayList<>();

        accepted.sort(Comparator.comparingInt(c -> c.startCp));
        for (Candidate item : accepted) {
            switch (item.kind) {
                case MENTION:
                    mentions.add((MentionSpan) item.payload);
                    break;
                case URL:
                    urls.add((UrlSpan) item.payload);
                    break;
                case HASHTAG:
                    hashtags.add((HashtagSpan) item.payload);
                    break;
                case CASHTAG:
                    cashtags.add((CashtagSpan) item.payload);
                    break;
            }
        }
        return new ParsedEntities(mentions, urls, hashtags, cashtags);
    }

    private static void addCandidate(
            List<Candidate> out,
            CandidateKind kind,
            int priority,
            int rawStartCp,
            int rawEndCp,
            int maxCp,
            Object payload
    ) {
        int startCp = Math.max(0, Math.min(rawStartCp, maxCp));
        int endCp = Math.max(startCp, Math.min(rawEndCp, maxCp));
        if (startCp >= endCp) return;
        out.add(new Candidate(kind, priority, startCp, endCp, payload));
    }

    private static boolean overlapsAny(Candidate candidate, List<Candidate> accepted) {
        for (Candidate existing : accepted) {
            if (candidate.startCp < existing.endCp && existing.startCp < candidate.endCp) {
                return true;
            }
        }
        return false;
    }

    private static int[] buildCodePointIndexTable(String text) {
        int len = text.length();
        int[] table = new int[len + 1];
        int cp = 0;
        for (int i = 0; i < len; ) {
            table[i] = cp;
            int step = Character.charCount(text.codePointAt(i));
            if (step == 2 && i + 1 < len) {
                table[i + 1] = cp;
            }
            cp++;
            i += step;
        }
        table[len] = cp;
        return table;
    }

    private static int trimUrlEnd(String text, int start, int end) {
        int cursor = end;
        while (cursor > start) {
            char last = text.charAt(cursor - 1);
            if (last == ')') {
                int openCount = countChar(text, start, cursor, '(');
                int closeCount = countChar(text, start, cursor, ')');
                if (closeCount > openCount) {
                    cursor--;
                    continue;
                }
                break;
            }
            if (isTrailingUrlPunctuation(last)) {
                cursor--;
                continue;
            }
            break;
        }
        return cursor;
    }

    private static int countChar(String text, int start, int end, char needle) {
        int count = 0;
        for (int i = start; i < end; i++) {
            if (text.charAt(i) == needle) count++;
        }
        return count;
    }

    private static boolean isTrailingUrlPunctuation(char c) {
        return c == '.' || c == ',' || c == ';' || c == ':' || c == '!' || c == '?'
                || c == ']' || c == '}' || c == '\'' || c == '"' || c == '…'
                || c == '。' || c == '、' || c == '，' || c == '！' || c == '？'
                || c == '）' || c == '】' || c == '」' || c == '》';
    }

    private static boolean hasDisplayUrlBoundaries(String text, int start, int end) {
        if (start > 0) {
            char prev = text.charAt(start - 1);
            if (isAsciiAlphaNum(prev) || prev == '_' || prev == '/' || prev == '@' || prev == '.') {
                return false;
            }
        }
        if (end < text.length()) {
            char next = text.charAt(end);
            if (isAsciiAlphaNum(next) || next == '_' || next == '/' || next == '-') {
                return false;
            }
        }
        return true;
    }

    private static boolean isMentionLeadingDisallowed(char c) {
        return isAsciiHandleChar(c) || c == '@';
    }

    private static boolean isCashtagLeadingDisallowed(char c) {
        return isAsciiHandleChar(c) || c == '$';
    }

    private static boolean isHashtagLeadingDisallowed(char c) {
        return isAsciiHandleChar(c) || c == '&' || c == '#' || c == '＃';
    }

    private static boolean isAsciiHandleChar(char c) {
        return isAsciiAlphaNum(c) || c == '_';
    }

    private static boolean isAsciiAlphaNum(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    private static boolean containsUnicodeLetter(String value) {
        for (int i = 0; i < value.length(); ) {
            int cp = value.codePointAt(i);
            if (Character.isLetter(cp)) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    @Nullable
    private static String stripLeadingPrefix(@Nullable String value, char prefix) {
        if (value == null || value.isEmpty()) return value;
        return value.charAt(0) == prefix ? value.substring(1) : value;
    }

    private static String stripScheme(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://")) return url.substring(8);
        if (lower.startsWith("http://")) return url.substring(7);
        return url;
    }

    // Patch-time bridges replaced by TranslatorPatch with typed reads/constructors of X's text entity models.
    private static List<?> readMentionEntities(Object entityList) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static List<?> readUrlEntities(Object entityList) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static List<?> readCashtagEntities(Object entityList) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static String readMentionScreenName(Object mentionEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    @Nullable
    private static Object readMentionUserId(Object mentionEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static String readUrlDisplayUrl(Object urlEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static String readUrlExpandedUrl(Object urlEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static String readUrlShortUrl(Object urlEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static String readCashtagText(Object cashtagEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    @Nullable
    private static Object readCashtagSmartTagData(Object cashtagEntity) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static Object createMentionEntity(@Nullable Object userId, int startIdx, int endIdx, String screenName) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static Object createHashtagEntity(String text, int startIdx, int endIdx) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static Object createCashtagEntity(String text, int startIdx, int endIdx, @Nullable Object smartTagData) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static Object createUrlEntity(
            String displayUrl,
            String expandedUrl,
            String url,
            int startIdx,
            int endIdx
    ) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static Object createPostEntityList(
            List<?> mentions,
            List<?> urls,
            List<?> hashtags,
            List<?> cashtags
    ) {
        throw new IllegalStateException("Unpatched entity spanner bridge");
    }

    private static List<?> readAllEntities(@Nullable Object postEntityList) {
        throw new IllegalStateException("Unpatched PostEntitySpanner.readAllEntities bridge");
    }

    @FunctionalInterface
    interface FlatEntitySpannerForTest {
        List<?> respan(String translatedText, @Nullable List<?> originalFlatEntities);
    }

    private enum CandidateKind {
        URL,
        MENTION,
        CASHTAG,
        HASHTAG,
    }

    private static final class Candidate {
        final CandidateKind kind;
        final int priority;
        final int startCp;
        final int endCp;
        final Object payload;

        Candidate(CandidateKind kind, int priority, int startCp, int endCp, Object payload) {
            this.kind = kind;
            this.priority = priority;
            this.startCp = startCp;
            this.endCp = endCp;
            this.payload = payload;
        }
    }

    static final class UrlMeta {
        final String displayUrl;
        final String expandedUrl;
        final String url;

        UrlMeta(String displayUrl, String expandedUrl, String url) {
            this.displayUrl = displayUrl;
            this.expandedUrl = expandedUrl;
            this.url = url;
        }
    }

    static final class OriginalMetadata {
        static final OriginalMetadata EMPTY = new OriginalMetadata(
                Collections.emptyList(),
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        final List<UrlMeta> orderedUrls;
        final Map<String, UrlMeta> urlsByShortLower;
        final Map<String, UrlMeta> urlsByExpandedLower;
        final Map<String, UrlMeta> urlsByDisplayLower;
        final Map<String, Object> mentionUserIdsLower;
        final Map<String, Object> cashtagSmartDataLower;

        OriginalMetadata(
                List<UrlMeta> urls,
                Map<String, Object> mentionUserIdsLower,
                Map<String, Object> cashtagSmartDataLower
        ) {
            List<UrlMeta> sorted = new ArrayList<>(urls);
            sorted.sort((left, right) -> Integer.compare(right.displayUrl.length(), left.displayUrl.length()));
            this.orderedUrls = Collections.unmodifiableList(sorted);
            Map<String, UrlMeta> byShort = new HashMap<>();
            Map<String, UrlMeta> byExpanded = new HashMap<>();
            Map<String, UrlMeta> byDisplay = new HashMap<>();
            for (UrlMeta meta : sorted) {
                byShort.putIfAbsent(meta.url.toLowerCase(Locale.ROOT), meta);
                byExpanded.putIfAbsent(meta.expandedUrl.toLowerCase(Locale.ROOT), meta);
                byDisplay.putIfAbsent(meta.displayUrl.toLowerCase(Locale.ROOT), meta);
            }
            this.urlsByShortLower = Collections.unmodifiableMap(byShort);
            this.urlsByExpandedLower = Collections.unmodifiableMap(byExpanded);
            this.urlsByDisplayLower = Collections.unmodifiableMap(byDisplay);
            this.mentionUserIdsLower = Collections.unmodifiableMap(new HashMap<>(mentionUserIdsLower));
            this.cashtagSmartDataLower = Collections.unmodifiableMap(new HashMap<>(cashtagSmartDataLower));
        }

        @Nullable
        UrlMeta findForExplicitUrl(String matchedUrl) {
            String lower = matchedUrl.toLowerCase(Locale.ROOT);
            UrlMeta meta = urlsByShortLower.get(lower);
            if (meta != null) return meta;
            meta = urlsByExpandedLower.get(lower);
            if (meta != null) return meta;
            String stripped = stripScheme(matchedUrl).toLowerCase(Locale.ROOT);
            return urlsByDisplayLower.get(stripped);
        }
    }

    static final class MentionSpan {
        final String screenName;
        final int startIdx;
        final int endIdx;
        @Nullable
        final Object userId;

        MentionSpan(String screenName, int startIdx, int endIdx, @Nullable Object userId) {
            this.screenName = screenName;
            this.startIdx = startIdx;
            this.endIdx = endIdx;
            this.userId = userId;
        }
    }

    static final class HashtagSpan {
        final String text;
        final int startIdx;
        final int endIdx;

        HashtagSpan(String text, int startIdx, int endIdx) {
            this.text = text;
            this.startIdx = startIdx;
            this.endIdx = endIdx;
        }
    }

    static final class CashtagSpan {
        final String text;
        final int startIdx;
        final int endIdx;
        @Nullable
        final Object smartTagData;

        CashtagSpan(String text, int startIdx, int endIdx, @Nullable Object smartTagData) {
            this.text = text;
            this.startIdx = startIdx;
            this.endIdx = endIdx;
            this.smartTagData = smartTagData;
        }
    }

    static final class UrlSpan {
        final String displayUrl;
        final String expandedUrl;
        final String url;
        final int startIdx;
        final int endIdx;

        UrlSpan(String displayUrl, String expandedUrl, String url, int startIdx, int endIdx) {
            this.displayUrl = displayUrl;
            this.expandedUrl = expandedUrl;
            this.url = url;
            this.startIdx = startIdx;
            this.endIdx = endIdx;
        }
    }

    static final class ParsedEntities {
        static final ParsedEntities EMPTY = new ParsedEntities(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );

        final List<MentionSpan> mentions;
        final List<UrlSpan> urls;
        final List<HashtagSpan> hashtags;
        final List<CashtagSpan> cashtags;

        ParsedEntities(
                List<MentionSpan> mentions,
                List<UrlSpan> urls,
                List<HashtagSpan> hashtags,
                List<CashtagSpan> cashtags
        ) {
            this.mentions = Collections.unmodifiableList(mentions);
            this.urls = Collections.unmodifiableList(urls);
            this.hashtags = Collections.unmodifiableList(hashtags);
            this.cashtags = Collections.unmodifiableList(cashtags);
        }

        boolean isEmpty() {
            return mentions.isEmpty() && urls.isEmpty() && hashtags.isEmpty() && cashtags.isEmpty();
        }
    }
}
