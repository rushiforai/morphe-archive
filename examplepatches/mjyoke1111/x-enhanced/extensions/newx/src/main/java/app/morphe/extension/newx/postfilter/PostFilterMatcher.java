package app.morphe.extension.newx.postfilter;

import androidx.annotation.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PostFilterMatcher {
    public static final int MEDIA_NONE = 0;
    public static final int MEDIA_IMAGE = 1;
    public static final int MEDIA_VIDEO = 1 << 1;
    public static final int MEDIA_GIF = 1 << 2;
    public static final int MEDIA_LINK_OR_CARD = 1 << 3;
    public static final int MEDIA_OTHER = 1 << 4;
    public static final int MEDIA_ANY_ATTACHMENT = MEDIA_IMAGE | MEDIA_VIDEO | MEDIA_GIF | MEDIA_OTHER;

    private static final Pattern INLINE_URL_PATTERN =
            Pattern.compile("(?i)\\bhttps?://[^\\s<>\"'\\)\\]]+");

    private PostFilterMatcher() {
    }

    public static String findMatchReason(
            @Nullable String postText,
            @Nullable String authorScreenName,
            @Nullable PostFilterRuleStore.Snapshot snapshot
    ) {
        return findMatchReason(postText, authorScreenName, null, null, snapshot);
    }

    public static String findMatchReason(
            @Nullable String postText,
            @Nullable String authorScreenName,
            @Nullable String authorDisplayName,
            @Nullable List<String> urls,
            @Nullable PostFilterRuleStore.Snapshot snapshot
    ) {
        if (snapshot == null || !snapshot.hasEnabledRules()) return null;
        int mediaFlags = snapshot.hasMediaFilterRules()
                ? computeMediaFlags(null, urls, postText, false)
                : MEDIA_NONE;
        long nowMs = snapshot.hasExpiringRules() ? System.currentTimeMillis() : 0L;
        return findMatchReason(
                postText,
                authorScreenName,
                authorDisplayName,
                urls,
                null,
                mediaFlags,
                null,
                null,
                nowMs,
                snapshot
        );
    }

    public static String findMatchReason(
            @Nullable String postText,
            @Nullable String authorScreenName,
            @Nullable String authorDisplayName,
            @Nullable List<String> urls,
            @Nullable List<String> hashtags,
            int mediaFlags,
            @Nullable String postLang,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            long nowMs,
            @Nullable PostFilterRuleStore.Snapshot snapshot
    ) {
        if (snapshot == null || !snapshot.hasEnabledRules()) return null;

        // 1. Fast-path Aho-Corasick checks for plain permanent ALL-scope substring rules.
        if (postText != null && !postText.isEmpty()) {
            PhraseMatcher content = snapshot.contentMatcher();
            if (!content.isEmpty() && content.matches(PostFilterRule.normalize(postText))) {
                return "KEYWORD_MAIN_TEXT";
            }
        }

        if (authorScreenName != null && !authorScreenName.isEmpty()) {
            PhraseMatcher usernames = snapshot.usernameMatcher();
            if (!usernames.isEmpty()
                    && usernames.matches(PostFilterRule.normalizeUsername(authorScreenName))) {
                return "KEYWORD_USERNAME";
            }
        }

        if (authorDisplayName != null && !authorDisplayName.isEmpty()) {
            PhraseMatcher displayNames = snapshot.displayNameMatcher();
            if (!displayNames.isEmpty()
                    && displayNames.matches(PostFilterRule.normalize(authorDisplayName))) {
                return "KEYWORD_DISPLAY_NAME";
            }
        }

        List<String> urlCandidates = null;
        PhraseMatcher urlMatcher = snapshot.urlMatcher();
        if (!urlMatcher.isEmpty()) {
            urlCandidates = collectUrlCandidates(urls, postText);
            for (String candidate : urlCandidates) {
                if (urlMatcher.matches(PostFilterRule.normalize(candidate))) {
                    return "KEYWORD_URL";
                }
            }
        }

        List<String> hashtagCandidates = null;
        PhraseMatcher hashtagMatcher = snapshot.hashtagMatcher();
        if (!hashtagMatcher.isEmpty()) {
            hashtagCandidates = collectHashtagCandidates(hashtags, postText);
            for (String candidate : hashtagCandidates) {
                if (hashtagMatcher.matches(PostFilterRule.normalizeHashtag(candidate))) {
                    return "KEYWORD_HASHTAG";
                }
            }
        }

        // 2. Per-rule evaluation for regex, whole-word, case-sensitive, expiring, media, language, and timeline-scoped rules.
        List<PostFilterRule> advancedRules = snapshot.advancedRules();
        if (advancedRules.isEmpty()) return null;

        for (PostFilterRule rule : advancedRules) {
            if (rule.isExpired(nowMs)) continue;
            if (!rule.matchesTimelineScope(timelineScope)) continue;
            if (!rule.matchesMediaFilter(mediaFlags)) continue;
            if (!rule.matchesLanguage(postLang)) continue;

            if (rule.isStandaloneFilter()) {
                return rule.hasMediaFilter() ? "MEDIA_FILTER" : "LANGUAGE_FILTER";
            }

            if (rule.matchesContent()
                    && postText != null
                    && !postText.isEmpty()
                    && rule.matchesCandidate(postText, false)) {
                return "KEYWORD_MAIN_TEXT";
            }
            if (rule.matchesUsernames()
                    && authorScreenName != null
                    && !authorScreenName.isEmpty()
                    && rule.matchesCandidate(authorScreenName, true)) {
                return "KEYWORD_USERNAME";
            }
            if (rule.matchesDisplayNames()
                    && authorDisplayName != null
                    && !authorDisplayName.isEmpty()
                    && rule.matchesCandidate(authorDisplayName, false)) {
                return "KEYWORD_DISPLAY_NAME";
            }
            if (rule.matchesUrls()) {
                if (urlCandidates == null) {
                    urlCandidates = collectUrlCandidates(urls, postText);
                }
                for (String candidate : urlCandidates) {
                    if (rule.matchesCandidate(candidate, false)) {
                        return "KEYWORD_URL";
                    }
                }
            }
            if (rule.matchesHashtags()) {
                if (hashtagCandidates == null) {
                    hashtagCandidates = collectHashtagCandidates(hashtags, postText);
                }
                for (String candidate : hashtagCandidates) {
                    if (rule.matchesHashtagCandidate(candidate)) {
                        return "KEYWORD_HASHTAG";
                    }
                }
            }
        }

        return null;
    }

    public static String findMatchReason(
            @Nullable String postText,
            @Nullable PostFilterRuleStore.Snapshot snapshot
    ) {
        return findMatchReason(postText, null, null, null, snapshot);
    }

    public static String normalize(String value) {
        return PostFilterRule.normalize(value);
    }

    public static int computeMediaFlags(
            @Nullable Iterable<?> mediaItems,
            @Nullable List<String> explicitUrls,
            @Nullable String postText,
            boolean hasLegacyCard
    ) {
        int flags = MEDIA_NONE;
        if (mediaItems != null) {
            for (Object item : mediaItems) {
                if (item != null) {
                    flags |= classifyMediaItem(item);
                }
            }
        }
        boolean hasVisualMedia = (flags & MEDIA_ANY_ATTACHMENT) != 0;
        if (hasLegacyCard
                || (explicitUrls != null && !explicitUrls.isEmpty())
                || hasExternalInlineUrl(postText, hasVisualMedia)) {
            flags |= MEDIA_LINK_OR_CARD;
        }
        return flags;
    }

    public static int classifyMediaItem(@Nullable Object mediaItem) {
        if (mediaItem == null) return MEDIA_NONE;
        String className = mediaItem.getClass().getSimpleName();
        int fromClass = classifyMediaDescriptor(className);
        if (fromClass != MEDIA_NONE) return fromClass;
        int fromString = classifyMediaDescriptor(mediaItem.toString());
        if (fromString != MEDIA_NONE) return fromString;
        return MEDIA_OTHER;
    }

    public static boolean hasExternalInlineUrl(@Nullable String postText, boolean hasVisualMedia) {
        if (postText == null || postText.isEmpty() || postText.indexOf("://") < 0) {
            return false;
        }
        Matcher matcher = INLINE_URL_PATTERN.matcher(postText);
        while (matcher.find()) {
            String rawUrl = matcher.group();
            if (!hasVisualMedia) return true;
            String host = extractHost(rawUrl);
            if (host == null
                    || (!host.equalsIgnoreCase("t.co")
                    && !host.equalsIgnoreCase("pic.x.com")
                    && !host.equalsIgnoreCase("pic.twitter.com"))) {
                return true;
            }
        }
        return false;
    }

    private static int classifyMediaDescriptor(@Nullable String raw) {
        if (raw == null || raw.isEmpty()) return MEDIA_NONE;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return MEDIA_NONE;
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("mediacontentgif")) return MEDIA_GIF;
        if (lower.startsWith("mediacontentvideo")) return MEDIA_VIDEO;
        if (lower.startsWith("mediacontentimage")) return MEDIA_IMAGE;
        if (lower.contains("mediacontentgif")
                || lower.contains("animated_gif")
                || lower.contains("tweet_video")
                || lower.contains("gif")) {
            return MEDIA_GIF;
        }
        if (lower.contains("mediacontentvideo") || lower.contains("video")) {
            return MEDIA_VIDEO;
        }
        if (lower.contains("mediacontentimage")
                || lower.contains("image")
                || lower.contains("photo")) {
            return MEDIA_IMAGE;
        }
        return MEDIA_NONE;
    }

    private static List<String> collectUrlCandidates(@Nullable List<String> explicitUrls, @Nullable String postText) {
        List<String> result = new ArrayList<>();
        if (explicitUrls != null) {
            for (String url : explicitUrls) {
                addUrlAndHost(result, url);
            }
        }
        if (postText != null && !postText.isEmpty() && postText.indexOf("://") >= 0) {
            Matcher matcher = INLINE_URL_PATTERN.matcher(postText);
            while (matcher.find()) {
                addUrlAndHost(result, matcher.group());
            }
        }
        return result;
    }

    private static void addUrlAndHost(List<String> out, @Nullable String rawUrl) {
        if (rawUrl == null) return;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return;
        out.add(trimmed);
        String host = extractHost(trimmed);
        if (host != null && !host.isEmpty()) {
            out.add(host);
            if (host.regionMatches(true, 0, "www.", 0, 4) && host.length() > 4) {
                out.add(host.substring(4));
            }
        }
    }

    @Nullable
    private static String extractHost(String rawUrl) {
        try {
            URI uri = new URI(rawUrl.contains("://") ? rawUrl : "https://" + rawUrl);
            String host = uri.getHost();
            return (host == null || host.isEmpty()) ? null : host;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static List<String> collectHashtagCandidates(
            @Nullable List<String> explicitHashtags,
            @Nullable String postText
    ) {
        List<String> result = new ArrayList<>();
        if (explicitHashtags != null) {
            for (String tag : explicitHashtags) {
                if (tag == null) continue;
                String stripped = PostFilterRule.stripLeadingHash(tag);
                if (!stripped.isEmpty()) result.add(stripped);
            }
        }
        if (postText != null && !postText.isEmpty() && postText.indexOf('#') >= 0) {
            collectInlineHashtags(result, postText);
        }
        return result;
    }

    private static void collectInlineHashtags(List<String> out, String text) {
        int len = text.length();
        int i = 0;
        while (i < len) {
            int hash = text.indexOf('#', i);
            if (hash < 0 || hash + 1 >= len) break;
            if (hash == 0 || isHashtagBoundaryBefore(text.charAt(hash - 1))) {
                int start = hash + 1;
                int end = start;
                while (end < len && isHashtagChar(text.charAt(end))) {
                    end++;
                }
                if (end > start) {
                    out.add(text.substring(start, end));
                    i = end;
                    continue;
                }
            }
            i = hash + 1;
        }
    }

    private static boolean isHashtagBoundaryBefore(char c) {
        if (Character.isLetterOrDigit(c)) return false;
        return c != '_'
                && c != '/'
                && c != '.'
                && c != ':'
                && c != '?'
                && c != '='
                && c != '&'
                && c != '-';
    }

    private static boolean isHashtagChar(char c) {
        if (Character.isLetterOrDigit(c) || c == '_') return true;
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }
}
