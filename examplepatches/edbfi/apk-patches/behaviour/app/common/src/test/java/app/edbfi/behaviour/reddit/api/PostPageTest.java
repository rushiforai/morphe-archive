// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.Test;

public class PostPageTest {
    private static final String INFO = "https://oauth.reddit.com/api/info.json?raw_json=1&id=t3_";
    private static final String URL = "https://oauth.reddit.com/api/info.json?id=t3_";

    private static String postId(String url) {
        PostPage page = PostPage.fromInfo(url);
        return page == null ? null : page.post;
    }

    @Test
    public void takesOnlyRequestsForOnePost() {
        assertEquals("1xnx8tw", postId(INFO + "1xnx8tw"));
        assertEquals("1xnx8tw", postId("https://oauth.reddit.com/api/info.json?id=t3_1XNX8TW"));
        assertEquals("1xnx8tw", postId("https://www.reddit.com/api/info.json?id=t3_1xnx8tw"));
        // Several posts, comments and lookups by URL keep going to Reddit as the app sent them.
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_a%2Ct3_b"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_a,t3_b"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_a&id=t3_b"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t1_abc"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?url=https://i.redd.it/x.jpg"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_abc&url=x"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_../me"));
        assertNull(postId("https://oauth.reddit.com/api/info.json"));
        assertNull(postId("https://oauth.reddit.com/r/pics/api/info.json?id=t3_abc"));
        assertNull(postId("https://oauth.reddit.com/comments/abc.json"));
        assertNull(postId("not a url"));
        assertNull(postId(null));
    }

    @Test
    public void asksForThePostsPageOnTheAppsHost() {
        assertEquals("https://oauth.reddit.com/comments/abc.json?limit=1&raw_json=a%26b",
                PostPage.fromInfo(URL + "ABC&raw_json=a%26b&raw_json=2").url);
        assertEquals("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&raw_json=1",
                PostPage.fromInfo(INFO + "1xnx8tw").url);
        assertEquals("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1",
                PostPage.fromInfo("https://oauth.reddit.com/api/info.json?id=t3_1xnx8tw").url);
    }

    @Test
    public void answersWithThePagesListing() throws JSONException {
        JSONArray page = new JSONArray("[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"abc\"}}]}},"
                + "{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t1\",\"data\":{\"id\":\"c\"}}]}}]");
        assertSame(page.getJSONObject(0), PostPage.listing(page, "abc"));
    }

    @Test
    public void refusesAPageAboutAnotherPost() throws JSONException {
        for (String children : new String[] {
            "[{\"kind\":\"t3\",\"data\":{\"id\":\"other\"}}]",
            "[{\"kind\":\"t1\",\"data\":{\"id\":\"abc\"}}]",
            "[{\"kind\":\"t3\",\"data\":{\"id\":\"abc\"}},{\"kind\":\"t3\",\"data\":{\"id\":\"x\"}}]",
        }) {
            JSONArray page = new JSONArray("[{\"kind\":\"Listing\",\"data\":{\"children\":" + children + "}}]");
            try {
                PostPage.listing(page, "abc");
                fail("Accepted " + children);
            } catch (JSONException expected) {
                // The app reports the gallery as failed instead of showing another post.
            }
        }
    }

    @Test(expected = JSONException.class)
    public void rejectsAnEmptyPage() throws JSONException {
        PostPage.listing(new JSONArray(), "1xqmxz2");
    }

    // The host rule, the page's own URL, and edge URLs.

    @Test
    public void takesOnlyRedditHosts() {
        assertEquals("abc", postId("http://reddit.com/api/info.json?id=t3_abc"));
        assertEquals("abc", postId("https://OLD.Reddit.com/api/info?id=t3_abc"));
        assertEquals("abc", postId("HTTPS://api.reddit.com/api/info/?id=t3_abc"));
        assertNull(postId("ftp://oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(postId("redditisfun://oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(postId("https://notreddit.com/api/info.json?id=t3_abc"));
        assertNull(postId("https://reddit.com.example.org/api/info.json?id=t3_abc"));
        assertNull(postId("https://oauth.reddit.com:8443/api/info.json?id=t3_abc"));
        assertNull(postId("https://oauth.reddit.com:443/api/info.json?id=t3_abc"));
        assertNull(postId("https://user@oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(postId("/api/info.json?id=t3_abc"));
    }

    @Test
    public void readsTheEdgesOfTheAppsUrl() {
        assertEquals("abc", postId(URL + "abc#top"));
        assertEquals("abc", postId("https://oauth.reddit.com/api/info.json?id=T3_ABC"));
        assertEquals("abc", postId("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json="));
        assertEquals("https://oauth.reddit.com/comments/abc.json?limit=1&raw_json=",
                PostPage.fromInfo("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json=").url);
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id=t3_abc&"));
        assertNull(postId("https://oauth.reddit.com/api/info.json?id="));
        assertNull(postId(URL));
    }

    @Test
    public void readsThePostIdOfThePagesUrl() {
        assertEquals("1xnx8tw", PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&raw_json=1"));
        assertEquals("1xnx8tw", PostPage.pagePostId("https://www.reddit.com/comments/1xnx8tw.json?limit=1"));
        assertEquals("1xnx8tw", PostPage.pagePostId("http://reddit.com/comments/1xnx8tw.json?limit=1&raw_json="));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1#x"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?limit=2"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?raw_json=1&limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&sort=new"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&raw_json=1&raw_json=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1XNX8TW.json?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/r/pics/comments/1xnx8tw.json?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/1xnx8tw/title.json?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/comments/%31xnx8tw.json?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com/api/info.json?id=t3_1xnx8tw"));
        assertNull(PostPage.pagePostId("https://example.com/comments/1xnx8tw.json?limit=1"));
        assertNull(PostPage.pagePostId("https://oauth.reddit.com:443/comments/1xnx8tw.json?limit=1"));
        assertNull(PostPage.pagePostId("https://u@oauth.reddit.com/comments/1xnx8tw.json?limit=1"));
        assertNull(PostPage.pagePostId("not a url"));
        assertNull(PostPage.pagePostId(null));
    }

    @Test
    public void readsBackThePageItAskedFor() {
        for (String app : new String[] {
            INFO + "1xnx8tw",
            URL + "1XNX8TW",
            "https://www.reddit.com/api/info.json?raw_json=1&id=t3_1xnx8tw",
            "http://reddit.com/api/info?id=t3_1xnx8tw&raw_json=",
            "https://oauth.reddit.com/api/info.json?id=t3_1xnx8tw#top",
        }) {
            PostPage page = PostPage.fromInfo(app);
            assertEquals(app, "1xnx8tw", page.post);
            assertEquals(app, page.post, PostPage.pagePostId(page.url));
        }
    }
}
