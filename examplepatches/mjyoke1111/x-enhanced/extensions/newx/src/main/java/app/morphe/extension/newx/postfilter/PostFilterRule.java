package app.morphe.extension.newx.postfilter;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class PostFilterRule {
    public static final int MAX_REGEX_LENGTH = 256;
    public static final long EXPIRES_NEVER = 0L;

    private static final Pattern LANGUAGE_CODE_PATTERN =
            Pattern.compile("^[a-z]{2,3}(?:-[a-z0-9]{2,8})*$");

    public enum MatchMode {
        SUBSTRING,
        WHOLE_WORD,
        REGEX;

        public static MatchMode parse(@Nullable String raw) {
            if (raw == null || raw.isEmpty()) return SUBSTRING;
            for (MatchMode mode : values()) {
                if (mode.name().equalsIgnoreCase(raw)) return mode;
            }
            return SUBSTRING;
        }
    }

    public enum MediaFilter {
        ANY,
        IMAGES,
        VIDEOS,
        GIFS,
        LINKS_OR_CARDS,
        TEXT_ONLY,
        HAS_ANY_MEDIA;

        public static MediaFilter parse(@Nullable String raw) {
            if (raw == null || raw.isEmpty()) return ANY;
            for (MediaFilter value : values()) {
                if (value.name().equalsIgnoreCase(raw)) return value;
            }
            return ANY;
        }
    }

    public enum TimelineScope {
        ALL,
        FOR_YOU,
        FOLLOWING,
        REPLIES,
        SEARCH;

        public static TimelineScope parse(@Nullable String raw) {
            if (raw == null || raw.isEmpty()) return ALL;
            for (TimelineScope value : values()) {
                if (value.name().equalsIgnoreCase(raw)) return value;
            }
            return ALL;
        }
    }

    private final String id;
    private final String phrase;
    private final String normalizedPhrase;
    private final String normalizedUsernamePhrase;
    private final String normalizedHashtagPhrase;
    private final boolean matchContent;
    private final boolean matchUsernames;
    private final boolean matchDisplayNames;
    private final boolean matchUrls;
    private final boolean matchHashtags;
    private final MatchMode matchMode;
    private final boolean caseSensitive;
    private final MediaFilter mediaFilter;
    private final TimelineScope timelineScope;
    private final String languageFilter;
    private final String normalizedLanguageFilter;
    private final Set<String> includedLanguages;
    private final Set<String> excludedLanguages;
    private final long expiresAtMs;
    private final boolean enabled;
    @Nullable private final Pattern compiledRegex;

    public PostFilterRule(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean enabled
    ) {
        this(
                id,
                phrase,
                matchContent,
                matchUsernames,
                false,
                false,
                false,
                MatchMode.SUBSTRING,
                false,
                MediaFilter.ANY,
                TimelineScope.ALL,
                "",
                EXPIRES_NEVER,
                enabled
        );
    }

    public PostFilterRule(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            MatchMode matchMode,
            boolean caseSensitive,
            boolean enabled
    ) {
        this(
                id,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                false,
                matchMode,
                caseSensitive,
                MediaFilter.ANY,
                TimelineScope.ALL,
                "",
                EXPIRES_NEVER,
                enabled
        );
    }

    public PostFilterRule(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            MatchMode matchMode,
            boolean caseSensitive,
            @Nullable MediaFilter mediaFilter,
            @Nullable TimelineScope timelineScope,
            @Nullable String languageFilter,
            long expiresAtMs,
            boolean enabled
    ) {
        this.id = Objects.requireNonNull(id);
        this.phrase = phrase == null ? "" : phrase;
        this.matchContent = matchContent;
        this.matchUsernames = matchUsernames;
        this.matchDisplayNames = matchDisplayNames;
        this.matchUrls = matchUrls;
        this.matchHashtags = matchHashtags;
        this.matchMode = matchMode == null ? MatchMode.SUBSTRING : matchMode;
        this.caseSensitive = caseSensitive;
        this.mediaFilter = mediaFilter == null ? MediaFilter.ANY : mediaFilter;
        this.timelineScope = timelineScope == null ? TimelineScope.ALL : timelineScope;
        this.languageFilter = languageFilter == null ? "" : languageFilter.trim();
        ParsedLanguageFilter parsedLang = parseLanguageFilter(this.languageFilter);
        this.includedLanguages = parsedLang.included;
        this.excludedLanguages = parsedLang.excluded;
        this.normalizedLanguageFilter = parsedLang.canonicalKey;
        this.expiresAtMs = Math.max(EXPIRES_NEVER, expiresAtMs);
        this.enabled = enabled;

        String trimmedPhrase = this.phrase.trim();
        boolean usernameOnly = matchUsernames
                && !matchContent && !matchDisplayNames && !matchUrls && !matchHashtags;
        boolean hashtagOnly = matchHashtags
                && !matchContent && !matchUsernames && !matchDisplayNames && !matchUrls;

        if (trimmedPhrase.isEmpty()) {
            this.normalizedPhrase = "";
            this.normalizedUsernamePhrase = "";
            this.normalizedHashtagPhrase = "";
            this.compiledRegex = null;
        } else if (this.matchMode == MatchMode.REGEX) {
            this.normalizedPhrase = trimmedPhrase;
            this.normalizedUsernamePhrase = trimmedPhrase;
            this.normalizedHashtagPhrase = stripLeadingHash(trimmedPhrase);
            this.compiledRegex = compileRegex(this.normalizedPhrase, this.caseSensitive);
        } else {
            this.normalizedUsernamePhrase = normalizeUsername(this.phrase);
            this.normalizedHashtagPhrase = normalizeHashtag(this.phrase);
            if (usernameOnly) {
                this.normalizedPhrase = this.normalizedUsernamePhrase;
            } else if (hashtagOnly) {
                this.normalizedPhrase = this.normalizedHashtagPhrase;
            } else {
                this.normalizedPhrase = normalize(this.phrase);
            }
            this.compiledRegex = null;
        }
    }

    public String getId() {
        return id;
    }

    public String getPhrase() {
        return phrase;
    }

    public String getNormalizedPhrase() {
        return normalizedPhrase;
    }

    public String getNormalizedUsernamePhrase() {
        return normalizedUsernamePhrase;
    }

    public String getNormalizedHashtagPhrase() {
        return normalizedHashtagPhrase;
    }

    public boolean matchesContent() {
        return matchContent;
    }

    public boolean matchesUsernames() {
        return matchUsernames;
    }

    public boolean matchesDisplayNames() {
        return matchDisplayNames;
    }

    public boolean matchesUrls() {
        return matchUrls;
    }

    public boolean matchesHashtags() {
        return matchHashtags;
    }

    public boolean hasTextScope() {
        return matchContent || matchUsernames || matchDisplayNames || matchUrls || matchHashtags;
    }

    public boolean hasMediaFilter() {
        return mediaFilter != MediaFilter.ANY;
    }

    public boolean hasLanguageFilter() {
        return !includedLanguages.isEmpty() || !excludedLanguages.isEmpty();
    }

    public boolean hasStandaloneCriteria() {
        return hasMediaFilter() || hasLanguageFilter();
    }

    public boolean isStandaloneFilter() {
        return normalizedPhrase.isEmpty() && hasStandaloneCriteria();
    }

    public boolean hasAnyScope() {
        return hasTextScope() || hasStandaloneCriteria();
    }

    public MatchMode getMatchMode() {
        return matchMode;
    }

    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    public MediaFilter getMediaFilter() {
        return mediaFilter;
    }

    public TimelineScope getTimelineScope() {
        return timelineScope;
    }

    public String getLanguageFilter() {
        return languageFilter;
    }

    String getNormalizedLanguageFilter() {
        return normalizedLanguageFilter;
    }

    public long getExpiresAtMs() {
        return expiresAtMs;
    }

    public boolean isExpired(long nowMs) {
        return expiresAtMs > EXPIRES_NEVER && nowMs >= expiresAtMs;
    }

    public boolean isExpired() {
        return isExpired(System.currentTimeMillis());
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isFastPathSubstring() {
        return matchMode == MatchMode.SUBSTRING
                && !caseSensitive
                && !hasMediaFilter()
                && timelineScope == TimelineScope.ALL
                && !hasLanguageFilter()
                && expiresAtMs <= EXPIRES_NEVER
                && !normalizedPhrase.isEmpty();
    }

    public PostFilterRule withEnabled(boolean newEnabled) {
        return new PostFilterRule(
                id,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                matchHashtags,
                matchMode,
                caseSensitive,
                mediaFilter,
                timelineScope,
                languageFilter,
                expiresAtMs,
                newEnabled
        );
    }

    boolean matchesTimelineScope(@Nullable TimelineScope activeScope) {
        if (timelineScope == TimelineScope.ALL) return true;
        return timelineScope == activeScope;
    }

    boolean matchesMediaFilter(int mediaFlags) {
        return switch (mediaFilter) {
            case ANY -> true;
            case IMAGES -> (mediaFlags & PostFilterMatcher.MEDIA_IMAGE) != 0;
            case VIDEOS -> (mediaFlags & PostFilterMatcher.MEDIA_VIDEO) != 0;
            case GIFS -> (mediaFlags & PostFilterMatcher.MEDIA_GIF) != 0;
            case LINKS_OR_CARDS -> (mediaFlags & PostFilterMatcher.MEDIA_LINK_OR_CARD) != 0;
            case TEXT_ONLY -> mediaFlags == PostFilterMatcher.MEDIA_NONE;
            case HAS_ANY_MEDIA -> (mediaFlags & PostFilterMatcher.MEDIA_ANY_ATTACHMENT) != 0;
        };
    }

    boolean matchesLanguage(@Nullable String rawPostLang) {
        if (includedLanguages.isEmpty() && excludedLanguages.isEmpty()) {
            return true;
        }
        String lang = normalizeLanguageCode(rawPostLang);
        if (lang.isEmpty()) {
            return false;
        }
        if (!excludedLanguages.isEmpty()) {
            if (includedLanguages.isEmpty() && isUndeterminedLanguage(lang)) {
                return false;
            }
            for (String excluded : excludedLanguages) {
                if (languageCodeMatches(lang, excluded)) {
                    return false;
                }
            }
        }
        if (!includedLanguages.isEmpty()) {
            for (String included : includedLanguages) {
                if (languageCodeMatches(lang, included)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    /** Matches this rule against a raw candidate string (used for whole-word, regex, case-sensitive, and v3 conditional rules). */
    boolean matchesCandidate(@Nullable String rawCandidate, boolean isUsernameTarget) {
        if (rawCandidate == null || rawCandidate.isEmpty()) return false;
        String candidate = isUsernameTarget ? stripLeadingAt(rawCandidate) : rawCandidate;
        if (candidate.isEmpty()) return false;

        if (matchMode == MatchMode.REGEX) {
            return compiledRegex != null && compiledRegex.matcher(candidate).find();
        }

        String needle;
        String haystack;
        if (caseSensitive) {
            String trimmed = phrase.trim();
            needle = isUsernameTarget ? stripLeadingAt(trimmed) : trimmed;
            haystack = isAscii(candidate) ? candidate : Normalizer.normalize(candidate, Normalizer.Form.NFKC);
            if (!isAscii(needle)) {
                needle = Normalizer.normalize(needle, Normalizer.Form.NFKC);
            }
        } else {
            needle = isUsernameTarget ? normalizedUsernamePhrase : normalizedPhrase;
            haystack = normalize(candidate);
        }
        if (needle.isEmpty()) return false;

        if (matchMode == MatchMode.WHOLE_WORD) {
            return containsWholeWord(haystack, needle);
        }
        return haystack.contains(needle);
    }

    /** Matches this rule against a hashtag token (without leading '#'; optional leading '#' in rule input is stripped). */
    boolean matchesHashtagCandidate(@Nullable String rawTag) {
        if (rawTag == null || rawTag.isEmpty()) return false;
        String candidate = stripLeadingHash(rawTag);
        if (candidate.isEmpty()) return false;

        if (matchMode == MatchMode.REGEX) {
            if (compiledRegex == null) return false;
            if (compiledRegex.matcher(candidate).find()) return true;
            return normalizedPhrase.indexOf('#') >= 0
                    && compiledRegex.matcher("#" + candidate).find();
        }

        String needle;
        String haystack;
        if (caseSensitive) {
            needle = stripLeadingHash(phrase.trim());
            haystack = isAscii(candidate) ? candidate : Normalizer.normalize(candidate, Normalizer.Form.NFKC);
            if (!isAscii(needle)) {
                needle = Normalizer.normalize(needle, Normalizer.Form.NFKC);
            }
        } else {
            needle = normalizedHashtagPhrase;
            haystack = normalize(candidate);
        }
        if (needle.isEmpty()) return false;

        if (matchMode == MatchMode.WHOLE_WORD) {
            return containsWholeWord(haystack, needle);
        }
        return haystack.contains(needle);
    }

    private static boolean containsWholeWord(String haystack, String needle) {
        int needleLen = needle.length();
        int from = 0;
        while (from <= haystack.length() - needleLen) {
            int idx = haystack.indexOf(needle, from);
            if (idx < 0) return false;
            boolean startOk = idx == 0 || !isWordChar(haystack.charAt(idx - 1));
            int end = idx + needleLen;
            boolean endOk = end == haystack.length() || !isWordChar(haystack.charAt(end));
            if (startOk && endOk) return true;
            from = idx + 1;
        }
        return false;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    static Pattern compileRegex(String patternText, boolean caseSensitive) {
        if (patternText == null || patternText.isEmpty()) {
            throw new IllegalArgumentException("Regex pattern must not be empty");
        }
        if (patternText.length() > MAX_REGEX_LENGTH) {
            throw new IllegalArgumentException("Regex pattern exceeds max length " + MAX_REGEX_LENGTH);
        }
        int flags = Pattern.UNICODE_CASE;
        if (!caseSensitive) {
            flags |= Pattern.CASE_INSENSITIVE;
        }
        try {
            return Pattern.compile(patternText, flags);
        } catch (PatternSyntaxException exception) {
            throw new IllegalArgumentException("Invalid regex pattern: " + exception.getDescription(), exception);
        }
    }

    static boolean isValidLanguageFilterInput(@Nullable String raw) {
        if (raw == null || raw.trim().isEmpty()) return true;
        String[] parts = raw.split(",");
        int validCount = 0;
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) continue;
            if (token.startsWith("!")) {
                token = token.substring(1).trim();
            }
            String normalized = normalizeLanguageCode(token);
            if (!isValidLanguageCode(normalized)) {
                return false;
            }
            validCount++;
        }
        return validCount > 0;
    }

    public static boolean isValidLanguageCode(@Nullable String code) {
        if (code == null || code.isEmpty()) return false;
        return LANGUAGE_CODE_PATTERN.matcher(normalizeLanguageCode(code)).matches();
    }

    private static ParsedLanguageFilter parseLanguageFilter(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) {
            return ParsedLanguageFilter.EMPTY;
        }
        Set<String> included = new LinkedHashSet<>();
        Set<String> excluded = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String token = part.trim();
            if (token.isEmpty()) continue;
            boolean negated = token.startsWith("!");
            String body = negated ? token.substring(1).trim() : token;
            String normalized = normalizeLanguageCode(body);
            if (!isValidLanguageCode(normalized)) continue;
            if (negated) {
                excluded.add(normalized);
            } else {
                included.add(normalized);
            }
        }
        if (included.isEmpty() && excluded.isEmpty()) {
            return ParsedLanguageFilter.EMPTY;
        }
        List<String> canonicalTokens = new ArrayList<>(included.size() + excluded.size());
        for (String code : new TreeSet<>(included)) {
            canonicalTokens.add(code);
        }
        for (String code : new TreeSet<>(excluded)) {
            canonicalTokens.add("!" + code);
        }
        return new ParsedLanguageFilter(
                Collections.unmodifiableSet(included),
                Collections.unmodifiableSet(excluded),
                String.join(",", canonicalTokens)
        );
    }

    private static String normalizeLanguageCode(@Nullable String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        return trimmed.replace('_', '-').toLowerCase(Locale.ROOT);
    }

    private static boolean languageCodeMatches(String postLang, String ruleLang) {
        if (postLang.equals(ruleLang)) return true;
        return postLang.length() > ruleLang.length()
                && postLang.startsWith(ruleLang)
                && postLang.charAt(ruleLang.length()) == '-';
    }

    private static boolean isUndeterminedLanguage(String lang) {
        return "und".equals(lang)
                || "zxx".equals(lang)
                || "qme".equals(lang)
                || "qht".equals(lang)
                || "qam".equals(lang);
    }

    static String normalize(String value) {
        if (value == null) return "";
        // NFKC is the identity on pure-ASCII input, so skip the Normalizer there.
        if (isAscii(value)) return value.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    static String normalizeUsername(String value) {
        if (value == null) return "";
        return stripLeadingAt(normalize(value));
    }

    static String normalizeHashtag(String value) {
        if (value == null) return "";
        return stripLeadingHash(normalize(value));
    }

    static String stripLeadingAt(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        int start = 0;
        while (start < trimmed.length() && trimmed.charAt(start) == '@') {
            start++;
        }
        return start == 0 ? trimmed : trimmed.substring(start).trim();
    }

    static String stripLeadingHash(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        int start = 0;
        while (start < trimmed.length() && trimmed.charAt(start) == '#') {
            start++;
        }
        return start == 0 ? trimmed : trimmed.substring(start).trim();
    }

    private static boolean isAscii(String value) {
        for (int index = 0; index < value.length(); index++) {
            if (value.charAt(index) > 127) return false;
        }
        return true;
    }

    private static final class ParsedLanguageFilter {
        private static final ParsedLanguageFilter EMPTY =
                new ParsedLanguageFilter(Collections.emptySet(), Collections.emptySet(), "");

        private final Set<String> included;
        private final Set<String> excluded;
        private final String canonicalKey;

        private ParsedLanguageFilter(
                Set<String> included,
                Set<String> excluded,
                String canonicalKey
        ) {
            this.included = included;
            this.excluded = excluded;
            this.canonicalKey = canonicalKey;
        }
    }
}
