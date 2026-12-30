package app.morphe.extension.newx.postfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class PostFilterMatcherTest {
    @Test
    public void normalizeUsesNfkcAndLocaleRoot() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            assertEquals("fullwidth", PostFilterMatcher.normalize("ＦＵＬＬＷＩＤＴＨ"));
            assertEquals("i", PostFilterMatcher.normalize("I"));
            assertEquals(
                    PostFilterMatcher.normalize("é"),
                    PostFilterMatcher.normalize("e\u0301")
            );
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    public void matchesNormalizedMainText() {
        assertEquals("KEYWORD_MAIN_TEXT", reason("Contains ＢＬＯＣＫＥＤ phrase", contentRule("blocked")));
    }

    @Test
    public void doesNotMatchUnrelatedMainText() {
        assertNull(reason("safe post", contentRule("blocked")));
    }

    @Test
    public void disabledRuleDoesNotMatch() {
        PostFilterRule disabled = new PostFilterRule("1", "blocked", true, false, false);
        assertNull(reason("blocked", disabled));
    }

    @Test
    public void usernameOnlyRuleDoesNotMatchMainText() {
        PostFilterRule username = new PostFilterRule("1", "blocked", false, true, true);
        assertNull(reason("blocked", username));
    }

    @Test
    public void nullTextOrSnapshotDoesNotMatch() {
        assertNull(PostFilterMatcher.findMatchReason(null, snapshot(contentRule("blocked"))));
        assertNull(PostFilterMatcher.findMatchReason("blocked", null));
    }

    @Test
    public void matchesUsernameScopeAuthorScreenName() {
        assertEquals(
                "KEYWORD_USERNAME",
                reason("clean body", "@rezero", usernameRule("rezero"))
        );
    }

    @Test
    public void contentScopeDoesNotMatchAuthorScreenName() {
        assertNull(reason("clean body", "@rezero", contentRule("rezero")));
    }

    @Test
    public void usernameScopeDoesNotMatchCleanBody() {
        assertNull(reason("clean body", "@someone", usernameRule("rezero")));
    }

    @Test
    public void matchesMainTextWhenAuthorDoesNotMatch() {
        assertEquals(
                "KEYWORD_MAIN_TEXT",
                reason("rezero is blocked", "@someone", contentRule("rezero"))
        );
    }

    @Test
    public void nullAuthorWithUsernameRuleDoesNotMatch() {
        assertNull(reason("clean body", null, usernameRule("rezero")));
    }

    @Test
    public void legacyOverloadIgnoresUsernameScope() {
        assertNull(PostFilterMatcher.findMatchReason("rezero", snapshot(usernameRule("rezero"))));
        assertEquals(
                "KEYWORD_MAIN_TEXT",
                PostFilterMatcher.findMatchReason("has rezero", snapshot(contentRule("rezero")))
        );
    }

    @Test
    public void usernameRuleStripsLeadingAtSign() {
        PostFilterRule rule = new PostFilterRule("u1", "@SpAmBoT", false, true, true);
        assertEquals("spambot", rule.getNormalizedPhrase());
        assertEquals("spambot", rule.getNormalizedUsernamePhrase());
        assertEquals("KEYWORD_USERNAME", reason("clean", "spambot", rule));
        assertEquals("KEYWORD_USERNAME", reason("clean", "@spambot", rule));
        assertNull(reason("clean", "otherbot", rule));
    }

    @Test
    public void wholeWordAndCaseSensitiveMatchingWorkAccurately() {
        PostFilterRule wholeWord = new PostFilterRule(
                "w1", "cat", true, false, false, false,
                PostFilterRule.MatchMode.WHOLE_WORD, false, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", reason("A cat sat here", wholeWord));
        assertNull(reason("A caterpillar walked by", wholeWord));

        PostFilterRule caseSensitive = new PostFilterRule(
                "c1", "BTC", true, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, true, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", reason("Buy BTC now", caseSensitive));
        assertNull(reason("Buy btc now", caseSensitive));
    }

    @Test
    public void regexMatchingWorksWithCaseSensitivity() {
        PostFilterRule regexInsensitive = new PostFilterRule(
                "r1", "\\b(?:promo|giveaway)\\s+#?\\d+", true, false, false, false,
                PostFilterRule.MatchMode.REGEX, false, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", reason("Huge GIVEAWAY #42 today!", regexInsensitive));
        assertNull(reason("Huge giveaway soon!", regexInsensitive));

        PostFilterRule regexSensitive = new PostFilterRule(
                "r2", "^URGENT:", true, false, false, false,
                PostFilterRule.MatchMode.REGEX, true, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", reason("URGENT: read this", regexSensitive));
        assertNull(reason("urgent: read this", regexSensitive));
    }

    @Test
    public void matchesDisplayNameAndUrlDomainScopes() {
        PostFilterRule displayRule = new PostFilterRule(
                "d1", "Crypto Signals", false, false, true, false,
                PostFilterRule.MatchMode.SUBSTRING, false, true
        );
        assertEquals(
                "KEYWORD_DISPLAY_NAME",
                PostFilterMatcher.findMatchReason(
                        "clean text",
                        "cleanhandle",
                        "VIP Crypto Signals Daily",
                        null,
                        snapshot(displayRule)
                )
        );
        assertNull(PostFilterMatcher.findMatchReason(
                "Crypto Signals in body",
                "cleanhandle",
                "Normal Name",
                null,
                snapshot(displayRule)
        ));

        PostFilterRule urlRule = new PostFilterRule(
                "url1", "spamdomain.example", false, false, false, true,
                PostFilterRule.MatchMode.SUBSTRING, false, true
        );
        assertEquals(
                "KEYWORD_URL",
                PostFilterMatcher.findMatchReason(
                        "check this out",
                        "cleanhandle",
                        "Normal Name",
                        List.of("https://www.spamdomain.example/promo?x=1"),
                        snapshot(urlRule)
                )
        );
        assertEquals(
                "KEYWORD_URL",
                PostFilterMatcher.findMatchReason(
                        "visit https://spamdomain.example/deal now",
                        "cleanhandle",
                        "Normal Name",
                        null,
                        snapshot(urlRule)
                )
        );
        assertNull(PostFilterMatcher.findMatchReason(
                "no links here",
                "cleanhandle",
                "Normal Name",
                List.of("https://safe.example/article"),
                snapshot(urlRule)
        ));
    }

    @Test
    public void ahoMatcherBinarySearchHandlesManyUnsortedPhrases() {
        PhraseMatcher matcher = PhraseMatcher.of(Arrays.asList(
                "zebra", "apple", "mango", "apricot", "banana", "cherry", "alpha", "omega", "日本語"
        ));
        assertTrue(matcher.matches("contains apricot inside"));
        assertTrue(matcher.matches("prefix 日本語 suffix"));
        assertFalse(matcher.matches("unrelated words only"));
    }

    @Test
    public void matchesAllSevenMediaFilterModesIncludingStandaloneRules() {
        int imageFlags = PostFilterMatcher.computeMediaFlags(
                List.of("MediaContentImage(mediaId=1, imageUrl=https://pbs.twimg.com/media/a.jpg)"),
                null,
                "photo post https://t.co/abc123",
                false
        );
        int videoFlags = PostFilterMatcher.computeMediaFlags(
                List.of("MediaContentVideo(mediaId=2, previewImage=MediaContentImage(mediaId=9))"),
                null,
                "video post https://t.co/vid123",
                false
        );
        int gifFlags = PostFilterMatcher.computeMediaFlags(
                List.of("MediaContentGif(mediaId=3, variants=[MediaVariant(url=https://video.twimg.com/tweet_video/x.mp4)])"),
                null,
                "gif post",
                false
        );
        int tweetVideoGifFlags = PostFilterMatcher.computeMediaFlags(
                List.of("https://video.twimg.com/tweet_video/abc.mp4"),
                null,
                null,
                false
        );
        int linkFlags = PostFilterMatcher.computeMediaFlags(
                null,
                List.of("https://example.com/article"),
                "read this",
                false
        );
        int cardFlags = PostFilterMatcher.computeMediaFlags(null, null, "check card", true);
        int textOnlyFlags = PostFilterMatcher.computeMediaFlags(null, null, "plain text post", false);

        // Image with X t.co suffix must NOT falsely count as LINKS_OR_CARDS.
        assertEquals(PostFilterMatcher.MEDIA_IMAGE, imageFlags);
        assertEquals(PostFilterMatcher.MEDIA_VIDEO, videoFlags);
        assertEquals(PostFilterMatcher.MEDIA_GIF, gifFlags);
        assertEquals(PostFilterMatcher.MEDIA_GIF, tweetVideoGifFlags);
        assertEquals(PostFilterMatcher.MEDIA_LINK_OR_CARD, linkFlags);
        assertEquals(PostFilterMatcher.MEDIA_LINK_OR_CARD, cardFlags);
        assertEquals(PostFilterMatcher.MEDIA_NONE, textOnlyFlags);

        // Standalone media rules (empty phrase)
        PostFilterRule imagesOnly = standaloneMediaRule("m-img", PostFilterRule.MediaFilter.IMAGES);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, imageFlags, null, null, 0L, imagesOnly));
        assertNull(matchV3("hi", null, null, null, null, videoFlags, null, null, 0L, imagesOnly));
        assertNull(matchV3("hi", null, null, null, null, textOnlyFlags, null, null, 0L, imagesOnly));

        PostFilterRule videosOnly = standaloneMediaRule("m-vid", PostFilterRule.MediaFilter.VIDEOS);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, videoFlags, null, null, 0L, videosOnly));
        assertNull(matchV3("hi", null, null, null, null, gifFlags, null, null, 0L, videosOnly));
        assertNull(matchV3("hi", null, null, null, null, imageFlags, null, null, 0L, videosOnly));

        PostFilterRule gifsOnly = standaloneMediaRule("m-gif", PostFilterRule.MediaFilter.GIFS);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, gifFlags, null, null, 0L, gifsOnly));
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, tweetVideoGifFlags, null, null, 0L, gifsOnly));
        assertNull(matchV3("hi", null, null, null, null, videoFlags, null, null, 0L, gifsOnly));

        PostFilterRule linksOrCards = standaloneMediaRule("m-link", PostFilterRule.MediaFilter.LINKS_OR_CARDS);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, linkFlags, null, null, 0L, linksOrCards));
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, cardFlags, null, null, 0L, linksOrCards));
        assertNull(matchV3("hi", null, null, null, null, imageFlags, null, null, 0L, linksOrCards));
        assertNull(matchV3("hi", null, null, null, null, textOnlyFlags, null, null, 0L, linksOrCards));

        PostFilterRule textOnly = standaloneMediaRule("m-txt", PostFilterRule.MediaFilter.TEXT_ONLY);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, textOnlyFlags, null, null, 0L, textOnly));
        assertNull(matchV3("hi", null, null, null, null, imageFlags, null, null, 0L, textOnly));
        assertNull(matchV3("hi", null, null, null, null, linkFlags, null, null, 0L, textOnly));

        PostFilterRule hasAnyMedia = standaloneMediaRule("m-any-media", PostFilterRule.MediaFilter.HAS_ANY_MEDIA);
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, imageFlags, null, null, 0L, hasAnyMedia));
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, videoFlags, null, null, 0L, hasAnyMedia));
        assertEquals("MEDIA_FILTER", matchV3("hi", null, null, null, null, gifFlags, null, null, 0L, hasAnyMedia));
        assertNull(matchV3("hi", null, null, null, null, linkFlags, null, null, 0L, hasAnyMedia));
        assertNull(matchV3("hi", null, null, null, null, textOnlyFlags, null, null, 0L, hasAnyMedia));

        // Combined keyword + media filter requires BOTH conditions.
        PostFilterRule promoVideos = new PostFilterRule(
                "m-combo", "promo", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.VIDEOS, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("huge promo now", null, null, null, null, videoFlags, null, null, 0L, promoVideos));
        assertNull(matchV3("huge promo now", null, null, null, null, textOnlyFlags, null, null, 0L, promoVideos));
        assertNull(matchV3("normal clip", null, null, null, null, videoFlags, null, null, 0L, promoVideos));

        // MediaFilter.ANY matches regardless of media flags.
        PostFilterRule anyMedia = contentRule("promo");
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("promo", null, null, null, null, textOnlyFlags, null, null, 0L, anyMedia));
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("promo", null, null, null, null, videoFlags, null, null, 0L, anyMedia));
    }

    @Test
    public void matchesHashtagsWithAndWithoutLeadingHashAndRespectsBoundaries() {
        PostFilterRule withHash = new PostFilterRule(
                "h1", "#Crypto", false, false, false, false, true,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        PostFilterRule withoutHash = new PostFilterRule(
                "h2", "giveaway", false, false, false, false, true,
                PostFilterRule.MatchMode.WHOLE_WORD, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        PostFilterRule caseSensitiveHash = new PostFilterRule(
                "h3", "#BTC", false, false, false, false, true,
                PostFilterRule.MatchMode.SUBSTRING, true,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );

        assertEquals("KEYWORD_HASHTAG", matchV3("Big #crypto news!", null, null, null, null, 0, null, null, 0L, withHash));
        assertEquals("KEYWORD_HASHTAG", matchV3("Big #CRYPTO news!", null, null, null, null, 0, null, null, 0L, withHash));
        // Plain body word without '#' and URL fragments must NOT trigger hashtag-only rule.
        assertNull(matchV3("Big crypto news!", null, null, null, null, 0, null, null, 0L, withHash));
        assertNull(matchV3("Read https://example.com/page#crypto", null, null, null, null, 0, null, null, 0L, withHash));
        // Explicit hashtag entity list matches even without '#' in post text.
        assertEquals("KEYWORD_HASHTAG", matchV3("clean text", null, null, null, List.of("Crypto"), 0, null, null, 0L, withHash));

        assertEquals("KEYWORD_HASHTAG", matchV3("Enter #giveaway now", null, null, null, null, 0, null, null, 0L, withoutHash));
        assertNull(matchV3("Enter #giveaway2026 now", null, null, null, null, 0, null, null, 0L, withoutHash));

        assertEquals("KEYWORD_HASHTAG", matchV3("Buy #BTC", null, null, null, null, 0, null, null, 0L, caseSensitiveHash));
        assertNull(matchV3("Buy #btc", null, null, null, null, 0, null, null, 0L, caseSensitiveHash));
    }

    @Test
    public void matchesLanguageFilterPositiveListAndNegation() {
        PostFilterRule jaKo = new PostFilterRule(
                "l1", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "ja, ko", 0L, true
        );
        assertEquals("LANGUAGE_FILTER", matchV3("こんにちは", null, null, null, null, 0, "ja", null, 0L, jaKo));
        assertEquals("LANGUAGE_FILTER", matchV3("こんにちは", null, null, null, null, 0, "ja-JP", null, 0L, jaKo));
        assertEquals("LANGUAGE_FILTER", matchV3("안녕하세요", null, null, null, null, 0, "KO", null, 0L, jaKo));
        assertNull(matchV3("hello", null, null, null, null, 0, "en", null, 0L, jaKo));
        assertNull(matchV3("unknown", null, null, null, null, 0, null, null, 0L, jaKo));

        PostFilterRule notEnglish = new PostFilterRule(
                "l2", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "!en", 0L, true
        );
        assertEquals("LANGUAGE_FILTER", matchV3("bonjour", null, null, null, null, 0, "fr", null, 0L, notEnglish));
        assertEquals("LANGUAGE_FILTER", matchV3("こんにちは", null, null, null, null, 0, "ja", null, 0L, notEnglish));
        assertNull(matchV3("hello", null, null, null, null, 0, "en", null, 0L, notEnglish));
        assertNull(matchV3("hello", null, null, null, null, 0, "en-US", null, 0L, notEnglish));
        // Unknown/undetermined language fails open on negation rules.
        assertNull(matchV3("emoji", null, null, null, null, 0, null, null, 0L, notEnglish));
        assertNull(matchV3("emoji", null, null, null, null, 0, "und", null, 0L, notEnglish));

        // Combined phrase + language rule requires both.
        PostFilterRule jaPromo = new PostFilterRule(
                "l3", "promo", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "ja", 0L, true
        );
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("promo テスト", null, null, null, null, 0, "ja", null, 0L, jaPromo));
        assertNull(matchV3("promo test", null, null, null, null, 0, "en", null, 0L, jaPromo));
    }

    @Test
    public void matchesPerTimelineScopeAndHandlesUnknownContext() {
        PostFilterRule allRule = new PostFilterRule(
                "t-all", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        PostFilterRule forYouRule = new PostFilterRule(
                "t-fy", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.FOR_YOU, "", 0L, true
        );
        PostFilterRule followingRule = new PostFilterRule(
                "t-fol", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.FOLLOWING, "", 0L, true
        );
        PostFilterRule repliesRule = new PostFilterRule(
                "t-rep", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.REPLIES, "", 0L, true
        );
        PostFilterRule searchRule = new PostFilterRule(
                "t-srch", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.SEARCH, "", 0L, true
        );

        // ALL matches every scope including unknown (null).
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, null, 0L, allRule));
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.FOR_YOU, 0L, allRule));
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.SEARCH, 0L, allRule));

        // Specific scopes only match their own scope and never match null (unknown).
        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.FOR_YOU, 0L, forYouRule));
        assertNull(matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.FOLLOWING, 0L, forYouRule));
        assertNull(matchV3("big spoiler", null, null, null, null, 0, null, null, 0L, forYouRule));

        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.FOLLOWING, 0L, followingRule));
        assertNull(matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.FOR_YOU, 0L, followingRule));

        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.REPLIES, 0L, repliesRule));
        assertNull(matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.SEARCH, 0L, repliesRule));

        assertEquals("KEYWORD_MAIN_TEXT", matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.SEARCH, 0L, searchRule));
        assertNull(matchV3("big spoiler", null, null, null, null, 0, null, PostFilterRule.TimelineScope.REPLIES, 0L, searchRule));
    }

    @Test
    public void skipsExpiredRulesAutomatically() {
        long expiry = 5_000_000L;
        PostFilterRule expiringRule = new PostFilterRule(
                "exp1", "episode", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", expiry, true
        );
        assertFalse(expiringRule.isExpired(expiry - 1L));
        assertTrue(expiringRule.isExpired(expiry));
        assertTrue(expiringRule.isExpired(expiry + 1L));

        assertEquals("KEYWORD_MAIN_TEXT", matchV3("episode 5", null, null, null, null, 0, null, null, expiry - 1L, expiringRule));
        assertNull(matchV3("episode 5", null, null, null, null, 0, null, null, expiry, expiringRule));
        assertNull(matchV3("episode 5", null, null, null, null, 0, null, null, expiry + 10_000L, expiringRule));
    }

    private static PostFilterRule standaloneMediaRule(String id, PostFilterRule.MediaFilter mediaFilter) {
        return new PostFilterRule(
                id, "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                mediaFilter, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
    }

    private static String matchV3(
            String text,
            String screenName,
            String displayName,
            List<String> urls,
            List<String> hashtags,
            int mediaFlags,
            String lang,
            PostFilterRule.TimelineScope scope,
            long nowMs,
            PostFilterRule rule
    ) {
        return PostFilterMatcher.findMatchReason(
                text, screenName, displayName, urls, hashtags, mediaFlags, lang, scope, nowMs, snapshot(rule)
        );
    }

    private static String reason(String text, String authorScreenName, PostFilterRule rule) {
        return PostFilterMatcher.findMatchReason(text, authorScreenName, snapshot(rule));
    }

    private static String reason(String text, PostFilterRule rule) {
        return PostFilterMatcher.findMatchReason(text, snapshot(rule));
    }

    private static PostFilterRuleStore.Snapshot snapshot(PostFilterRule rule) {
        return PostFilterRuleStore.snapshotOf(List.of(rule));
    }

    private static PostFilterRule contentRule(String phrase) {
        return new PostFilterRule("content-" + phrase, phrase, true, false, true);
    }

    private static PostFilterRule usernameRule(String phrase) {
        return new PostFilterRule("username-" + phrase, phrase, false, true, true);
    }
}
