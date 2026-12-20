package app.variablenine.archive.gql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Where a tap on a link post may lead: to a web address, and to nothing else. */
public class PostsAddressTest {

    @Test
    public void webAddressesAreKept() {
        assertEquals("https://example.com/a?b=1&c=2", Posts.address("https://example.com/a?b=1&amp;c=2"));
        assertEquals("http://example.com/", Posts.address("  http://example.com/ "));
        assertEquals("HTTPS://EXAMPLE.COM/A", Posts.address("HTTPS://EXAMPLE.COM/A"));
        assertEquals("https://example.com/%E2%9C%93?q=a+b#c", Posts.address("https://example.com/%E2%9C%93?q=a+b#c"));
    }

    @Test
    public void placesOnRedditAreWrittenOutInFull() {
        // A post that passes on another post names it by its place on Reddit.
        assertEquals("https://www.reddit.com/r/test/comments/abc/words/", Posts.address("/r/test/comments/abc/words/"));
        assertEquals("https://www.reddit.com/user/someone/comments/abc/", Posts.address("/user/someone/comments/abc/"));
        assertEquals("https://www.reddit.com/u/someone", Posts.address("/u/someone"));
    }

    @Test
    public void aPostsOwnPlaceIsTakenOnlyAsAPathOnReddit() {
        assertEquals("https://www.reddit.com/r/test/comments/abc/words/", Posts.place(" /r/test/comments/abc/words/ "));
        assertEquals("https://www.reddit.com/user/someone/comments/abc/", Posts.place("/user/someone/comments/abc/"));
        // Whatever else the archive stores there leads nowhere.
        assertNull(Posts.place("https://evil.example/r/test/comments/abc/"));
        assertNull(Posts.place("//evil.example/r/test"));
        assertNull(Posts.place("r/test/comments/abc/"));
        assertNull(Posts.place(""));
        assertNull(Posts.place(null));
    }

    @Test
    public void theSiteIsReadOffTheAddress() {
        assertEquals("example.com", Posts.site("https://example.com/a?b=1"));
        assertEquals("example.com", Posts.site("https://www.example.com"));
        assertEquals("example.com", Posts.site("HTTPS://WWW.EXAMPLE.COM/A"));
        assertEquals("example.com", Posts.site("http://example.com:8080/x"));
        assertEquals("sub.example.co.uk", Posts.site("https://sub.example.co.uk/"));
        // A name in front of the site is not the site.
        assertEquals("evil.example", Posts.site("https://trusted.example@evil.example/"));
        assertEquals("evil.example", Posts.site("https://trusted.example:443@evil.example:8443/x"));
        assertEquals("evil.example", Posts.site("https://a@trusted.example@evil.example/x"));
        // An @ further on is part of the page's address.
        assertEquals("example.com", Posts.site("https://example.com/@someone"));
        assertEquals("example.com", Posts.site("https://example.com?to=x@evil.example"));
        assertEquals("example.com", Posts.site("https://example.com#@evil.example"));
        assertEquals("[2001:db8::1]", Posts.site("http://[2001:db8::1]:8080/x"));
        assertEquals("[2001:db8::1]", Posts.site("http://[2001:db8::1]/x"));
        assertEquals("192.0.2.7", Posts.site("http://192.0.2.7:81/"));
    }

    @Test
    public void everythingElseIsNoAddress() {
        String[] refused = {
                "javascript:alert(1)",
                "intent://scan/#Intent;scheme=zxing;end",
                "content://com.reddit.frontpage/x",
                "file:///data/data/com.reddit.frontpage/shared_prefs/x.xml",
                "reddit://reddit/r/test",
                "market://details?id=x",
                "data:text/html,hello",
                "ftp://example.com/x",
                "//example.com/x",
                "/x/y",
                "example.com",
                "https://",
                "http://",
                "https://example.com/a b",
                "https://example.com/a\nb",
                "https://example.com/a\tb",
                "https://example.com/\"onload=\"x",
                "https://example.com/<script>",
                "https://example.com/a\\b",
                "https://example.com/\u007f",
                "",
                "   ",
        };
        for (String stored : refused) assertNull(stored, Posts.address(stored));
        assertNull(Posts.address(null));
        StringBuilder longUrl = new StringBuilder("https://example.com/");
        while (longUrl.length() <= 2_000) longUrl.append('a');
        assertNull(Posts.address(longUrl.toString()));
    }
}
