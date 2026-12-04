// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class PostPageTest {
    private static final String INFO = "https://oauth.reddit.com/api/info.json?raw_json=1&id=t3_";
    private static final String URL = "https://oauth.reddit.com/api/info.json?id=t3_";

    /** A post page as Reddit sends it: the post's listing, then its comments. */
    private static JSONArray page(String kind, String id) throws JSONException {
        JSONObject media = new JSONObject().put("abc", new JSONObject().put("status", "valid")
                .put("s", new JSONObject().put("u", "https://preview.redd.it/abc.jpg?width=640&amp;s=x")));
        JSONObject post = new JSONObject().put("kind", kind).put("data", new JSONObject().put("id", id)
                .put("media_metadata", media)
                .put("gallery_data", new JSONObject().put("items",
                        new JSONArray().put(new JSONObject().put("media_id", "abc")))));
        JSONObject listing = new JSONObject().put("kind", "Listing")
                .put("data", new JSONObject().put("children", new JSONArray().put(post)));
        JSONObject comments = new JSONObject().put("kind", "Listing")
                .put("data", new JSONObject().put("children", new JSONArray()));
        return new JSONArray().put(listing).put(comments);
    }

    // From Morphe rif's GalleriesTest.

    @Test
    public void takesOnlyRequestsForOnePost() {
        assertEquals("1xnx8tw", PostPage.postId(INFO + "1xnx8tw"));
        assertEquals("1xnx8tw", PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_1XNX8TW"));
        assertEquals("1xnx8tw", PostPage.postId("https://www.reddit.com/api/info.json?id=t3_1xnx8tw"));
        // Several posts, comments and lookups by URL keep going to Reddit as the app sent them.
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_a%2Ct3_b"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_a,t3_b"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_a&id=t3_b"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t1_abc"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?url=https://i.redd.it/x.jpg"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_abc&url=x"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_../me"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json"));
        assertNull(PostPage.postId("https://oauth.reddit.com/r/pics/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://oauth.reddit.com/comments/abc.json"));
        assertNull(PostPage.postId("not a url"));
        assertNull(PostPage.postId(null));
    }

    @Test
    public void asksForThePostsPageOnTheAppsHost() throws Exception {
        assertEquals("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&raw_json=1",
                PostPage.pageUrl(INFO + "1xnx8tw", "1xnx8tw"));
        assertEquals("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1",
                PostPage.pageUrl("https://oauth.reddit.com/api/info.json?id=t3_1xnx8tw", "1xnx8tw"));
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

    // From Morphe Sync's GalleriesTest.

    @Test
    public void readsThePostIdFromTheAppsUrl() {
        assertEquals("1xqmxz2", PostPage.postId(URL + "1xqmxz2"));
        assertEquals("1xqmxz2", PostPage.postId(URL + "1XQMXZ2"));
        assertNull(PostPage.postId(URL));
        assertNull(PostPage.postId(URL + "1xqmxz2,t3_other"));
        assertNull(PostPage.postId(URL + "../me"));
    }

    @Test
    public void asksForThePostsPage() throws Exception {
        assertEquals("https://oauth.reddit.com/comments/1xqmxz2.json?limit=1", PostPage.pageUrl(URL + "1xqmxz2", "1xqmxz2"));
    }

    @Test
    public void answersWithThePagesListingAsTheInfoEndpointWould() throws JSONException {
        JSONArray page = page("t3", "1xqmxz2");
        JSONObject listing = PostPage.listing(page, "1xqmxz2");
        assertSame(page.getJSONObject(0), listing);
        // What the app's gallery parser reads.
        JSONObject post = listing.getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("abc", post.getJSONObject("gallery_data").getJSONArray("items").getJSONObject(0).getString("media_id"));
        assertTrue(post.getJSONObject("media_metadata").getJSONObject("abc").has("s"));
    }

    @Test(expected = JSONException.class)
    public void rejectsAPageAboutAnotherPost() throws JSONException {
        PostPage.listing(page("t3", "other"), "1xqmxz2");
    }

    @Test(expected = JSONException.class)
    public void rejectsAPageThatDoesNotStartWithAPost() throws JSONException {
        PostPage.listing(page("t1", "1xqmxz2"), "1xqmxz2");
    }

    @Test(expected = JSONException.class)
    public void rejectsAnEmptyPage() throws JSONException {
        PostPage.listing(new JSONArray(), "1xqmxz2");
    }

    // The host rule, the page's own URL, and edge URLs.

    @Test
    public void takesOnlyRedditHosts() {
        assertEquals("abc", PostPage.postId("http://reddit.com/api/info.json?id=t3_abc"));
        assertEquals("abc", PostPage.postId("https://OLD.Reddit.com/api/info?id=t3_abc"));
        assertEquals("abc", PostPage.postId("HTTPS://api.reddit.com/api/info/?id=t3_abc"));
        assertNull(PostPage.postId("ftp://oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("redditisfun://oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://notreddit.com/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://reddit.com.example.org/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://oauth.reddit.com:8443/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://oauth.reddit.com:443/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("https://user@oauth.reddit.com/api/info.json?id=t3_abc"));
        assertNull(PostPage.postId("/api/info.json?id=t3_abc"));
    }

    @Test
    public void readsTheEdgesOfTheAppsUrl() throws Exception {
        assertEquals("abc", PostPage.postId(URL + "abc#top"));
        assertEquals("abc", PostPage.postId("https://oauth.reddit.com/api/info.json?id=T3_ABC"));
        assertEquals("abc", PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json="));
        assertEquals("https://oauth.reddit.com/comments/abc.json?limit=1&raw_json=",
                PostPage.pageUrl("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json=", "abc"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_abc&raw_json"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id=t3_abc&"));
        assertNull(PostPage.postId("https://oauth.reddit.com/api/info.json?id="));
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
    public void readsBackThePageItAskedFor() throws Exception {
        for (String app : new String[] {
            INFO + "1xnx8tw",
            URL + "1XNX8TW",
            "https://www.reddit.com/api/info.json?raw_json=1&id=t3_1xnx8tw",
            "http://reddit.com/api/info?id=t3_1xnx8tw&raw_json=",
            "https://oauth.reddit.com/api/info.json?id=t3_1xnx8tw#top",
        }) {
            String post = PostPage.postId(app);
            assertEquals(app, "1xnx8tw", post);
            assertEquals(app, post, PostPage.pagePostId(PostPage.pageUrl(app, post)));
        }
    }
}
