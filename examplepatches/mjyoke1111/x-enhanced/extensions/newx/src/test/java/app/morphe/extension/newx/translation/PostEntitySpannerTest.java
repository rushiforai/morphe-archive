package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Guards clickable entity re-spanning (mentions, hashtags, cashtags, URLs, code-point indices). */
public final class PostEntitySpannerTest {

    @Test
    public void scansMentionsHashtagsCashtagsAndExplicitUrlsWithExactCodePointOffsets() {
        String text = "Check out @elonmusk on #AI and $TSLA at https://example.com/news!";
        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(text, null);

        assertEquals(1, parsed.mentions.size());
        PostEntitySpanner.MentionSpan mention = parsed.mentions.get(0);
        assertEquals("elonmusk", mention.screenName);
        assertNull(mention.userId);
        assertEquals("@elonmusk", sliceByCodePoints(text, mention.startIdx, mention.endIdx));

        assertEquals(1, parsed.hashtags.size());
        PostEntitySpanner.HashtagSpan hashtag = parsed.hashtags.get(0);
        assertEquals("AI", hashtag.text);
        assertEquals("#AI", sliceByCodePoints(text, hashtag.startIdx, hashtag.endIdx));

        assertEquals(1, parsed.cashtags.size());
        PostEntitySpanner.CashtagSpan cashtag = parsed.cashtags.get(0);
        assertEquals("TSLA", cashtag.text);
        assertNull(cashtag.smartTagData);
        assertEquals("$TSLA", sliceByCodePoints(text, cashtag.startIdx, cashtag.endIdx));

        assertEquals(1, parsed.urls.size());
        PostEntitySpanner.UrlSpan url = parsed.urls.get(0);
        assertEquals("https://example.com/news", url.url);
        assertEquals("https://example.com/news", url.expandedUrl);
        assertEquals("https://example.com/news", sliceByCodePoints(text, url.startIdx, url.endIdx));
    }

    @Test
    public void preservesOriginalMetadataForDisplayUrlsMentionsAndCashtags() {
        Object fakeUserId = "USER_ID_42";
        Object fakeSmartTag = "SMART_NVDA";
        List<PostEntitySpanner.UrlMeta> urls = Collections.singletonList(
                new PostEntitySpanner.UrlMeta(
                        "github.com/foo/bar",
                        "https://github.com/foo/bar",
                        "https://t.co/xyz123"
                )
        );
        Map<String, Object> mentionIds = new HashMap<>();
        mentionIds.put("elonmusk", fakeUserId);
        Map<String, Object> cashtagData = new HashMap<>();
        cashtagData.put("nvda", fakeSmartTag);

        PostEntitySpanner.OriginalMetadata meta =
                new PostEntitySpanner.OriginalMetadata(urls, mentionIds, cashtagData);
        String translated = "See GitHub.com/foo/bar by @ElonMusk about $NVDA.";

        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(translated, meta);

        assertEquals(1, parsed.urls.size());
        PostEntitySpanner.UrlSpan url = parsed.urls.get(0);
        assertEquals("github.com/foo/bar", url.displayUrl);
        assertEquals("https://github.com/foo/bar", url.expandedUrl);
        assertEquals("https://t.co/xyz123", url.url);
        assertEquals("GitHub.com/foo/bar", sliceByCodePoints(translated, url.startIdx, url.endIdx));

        assertEquals(1, parsed.mentions.size());
        assertEquals("ElonMusk", parsed.mentions.get(0).screenName);
        assertEquals(fakeUserId, parsed.mentions.get(0).userId);

        assertEquals(1, parsed.cashtags.size());
        assertEquals("NVDA", parsed.cashtags.get(0).text);
        assertEquals(fakeSmartTag, parsed.cashtags.get(0).smartTagData);
        assertEquals("$NVDA", sliceByCodePoints(translated, parsed.cashtags.get(0).startIdx, parsed.cashtags.get(0).endIdx));
    }

    @Test
    public void computesCodePointIndicesAccuratelyWithEmojiSurrogatePairsAndCjk() {
        // Each emoji uses 2 UTF-16 chars (1 code point), while CJK chars use 1 UTF-16 char (1 code point).
        String text = "\uD83D\uDE80\uD83D\uDD25回复@dev_123 看#人工知能 和$BTC";
        int maxCp = text.codePointCount(0, text.length());

        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(text, null);

        assertEquals(1, parsed.mentions.size());
        PostEntitySpanner.MentionSpan mention = parsed.mentions.get(0);
        assertEquals("dev_123", mention.screenName);
        assertEquals("@dev_123", sliceByCodePoints(text, mention.startIdx, mention.endIdx));
        assertEquals(4, mention.startIdx); // 2 emojis + 2 Han chars = 4 code points (6 UTF-16 chars)
        assertTrue(mention.endIdx <= maxCp);

        assertEquals(1, parsed.hashtags.size());
        PostEntitySpanner.HashtagSpan hashtag = parsed.hashtags.get(0);
        assertEquals("人工知能", hashtag.text);
        assertEquals("#人工知能", sliceByCodePoints(text, hashtag.startIdx, hashtag.endIdx));
        assertTrue(hashtag.endIdx <= maxCp);

        assertEquals(1, parsed.cashtags.size());
        PostEntitySpanner.CashtagSpan cashtag = parsed.cashtags.get(0);
        assertEquals("BTC", cashtag.text);
        assertEquals("$BTC", sliceByCodePoints(text, cashtag.startIdx, cashtag.endIdx));
        assertTrue(cashtag.endIdx <= maxCp);
    }

    @Test
    public void resolvesOverlapsDeterministicallyAndSortsNonOverlappingSpansAscending() {
        String text = "Visit https://example.com/@user#section/$CASH then @alice and #news and $ETH";
        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(text, null);

        // URL wins over @user, #section, $CASH embedded inside the URL.
        assertEquals(1, parsed.urls.size());
        assertEquals("https://example.com/@user#section/$CASH", parsed.urls.get(0).url);

        assertEquals(1, parsed.mentions.size());
        assertEquals("alice", parsed.mentions.get(0).screenName);

        assertEquals(1, parsed.hashtags.size());
        assertEquals("news", parsed.hashtags.get(0).text);

        assertEquals(1, parsed.cashtags.size());
        assertEquals("ETH", parsed.cashtags.get(0).text);

        // Verify all combined spans are strictly clamped and non-overlapping.
        List<int[]> allRanges = new ArrayList<>();
        for (PostEntitySpanner.UrlSpan s : parsed.urls) allRanges.add(new int[]{s.startIdx, s.endIdx});
        for (PostEntitySpanner.MentionSpan s : parsed.mentions) allRanges.add(new int[]{s.startIdx, s.endIdx});
        for (PostEntitySpanner.HashtagSpan s : parsed.hashtags) allRanges.add(new int[]{s.startIdx, s.endIdx});
        for (PostEntitySpanner.CashtagSpan s : parsed.cashtags) allRanges.add(new int[]{s.startIdx, s.endIdx});
        allRanges.sort(Comparator.comparingInt(r -> r[0]));

        int maxCp = text.codePointCount(0, text.length());
        int prevEnd = 0;
        for (int[] range : allRanges) {
            assertTrue(range[0] >= prevEnd);
            assertTrue(range[0] < range[1]);
            assertTrue(range[1] <= maxCp);
            prevEnd = range[1];
        }
    }

    @Test
    public void rejectsEmailsNumericHashtagsAndOverlongHandles() {
        String text = "Contact test@gmail.com, issue #12345, entity &#39;, and @this_handle_is_over_15";
        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(text, null);

        assertTrue(parsed.mentions.isEmpty());
        assertTrue(parsed.hashtags.isEmpty());
        assertTrue(parsed.cashtags.isEmpty());
        assertTrue(parsed.urls.isEmpty());
    }

    @Test
    public void preservesBalancedParenthesesInUrlsWhileTrimmingOuterParens() {
        String text = "(See https://en.wikipedia.org/wiki/Java_(programming_language))";
        PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(text, null);

        assertEquals(1, parsed.urls.size());
        assertEquals(
                "https://en.wikipedia.org/wiki/Java_(programming_language)",
                parsed.urls.get(0).url
        );
    }

    @Test
    public void handlesNullAndEmptyTextCleanly() {
        assertTrue(PostEntitySpanner.scan(null, null).isEmpty());
        assertTrue(PostEntitySpanner.scan("", null).isEmpty());
    }

    private static String sliceByCodePoints(String text, int startCp, int endCp) {
        int startChar = text.offsetByCodePoints(0, startCp);
        int endChar = text.offsetByCodePoints(0, endCp);
        return text.substring(startChar, endChar);
    }
}
