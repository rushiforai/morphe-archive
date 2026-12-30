package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class CanonicalUrlResolverTest {
    private static final String POST =
            "ContextualPost(canonicalPost=CanonicalPost(id=2088451715343548553, " +
                    "text=https://t.co/8Llkkhl9JJ, " +
                    "entityList=PostEntityList(mentions=[], " +
                    "urls=[UrlEntity(displayUrl=pixiv.net/artworks/62233260, " +
                    "expandedUrl=https://www.pixiv.net/artworks/62233260, " +
                    "url=https://t.co/8Llkkhl9JJ)], media=[])))";

    @Test
    public void resolvesCardShortUrlFromPostEntity() {
        assertEquals(
                "https://www.pixiv.net/artworks/62233260",
                CanonicalUrlResolver.resolve(POST, "https://t.co/8Llkkhl9JJ")
        );
    }

    @Test
    public void preservesUnrelatedCardUrl() {
        assertEquals(
                "https://example.com/card",
                CanonicalUrlResolver.resolve(POST, "https://example.com/card")
        );
    }

    @Test
    public void nullInputIsPreserved() {
        assertNull(CanonicalUrlResolver.resolve(null, null));
    }

    @Test
    public void resolvesCardShortUrlInsideRepostedPost() {
        String repost =
                "ContextualPost(canonicalPost=CanonicalPost(id=1, text=RT @a: https://t.co/repost1, " +
                        "entityList=PostEntityList(mentions=[], urls=[], media=[])), " +
                        "rePostedPost=RePostedPost(canonicalPost=CanonicalPost(id=2, text=https://t.co/repost1, " +
                        "entityList=PostEntityList(mentions=[], " +
                        "urls=[UrlEntity(displayUrl=en.wikipedia.org/wiki/Rust_(lang), " +
                        "expandedUrl=https://en.wikipedia.org/wiki/Rust_(lang), " +
                        "url=https://t.co/repost1)], media=[])), quotedPost=null))";
        assertEquals(
                "https://en.wikipedia.org/wiki/Rust_(lang)",
                CanonicalUrlResolver.resolve(repost, "https://t.co/repost1")
        );
    }

    @Test
    public void usabilityGuardChecksNullBlankAndValidUrls() {
        assertFalse(CanonicalUrlResolver.isUsableUrl(null));
        assertFalse(CanonicalUrlResolver.isUsableUrl(""));
        assertFalse(CanonicalUrlResolver.isUsableUrl("   "));
        assertTrue(CanonicalUrlResolver.isUsableUrl("https://example.com/page"));
        assertTrue(CanonicalUrlResolver.isUsableUrl("http://example.com/page"));
    }
}
