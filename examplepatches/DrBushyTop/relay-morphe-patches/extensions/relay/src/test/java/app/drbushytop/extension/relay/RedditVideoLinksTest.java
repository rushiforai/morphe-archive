package app.drbushytop.extension.relay;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import reddit.news.oauth.reddit.model.RedditListing;
import reddit.news.oauth.reddit.model.RedditResponse;
import reddit.news.oauth.reddit.model.links.RedditLink;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RedditVideoLinksTest {
    private static RedditLink upload(String id, String url) {
        RedditLink post = new RedditLink();
        post.id = id;
        post.url = url;
        post.isVideo = true;
        return post;
    }

    private static RedditResponse results(Object... posts) {
        RedditListing listing = new RedditListing();
        listing.children = Arrays.asList(posts);
        RedditResponse response = new RedditResponse();
        response.data = listing;
        return response;
    }

    private static RedditLink crosspost(String id, RedditLink original) {
        RedditLink post = upload(id, original.url);
        post.isVideo = false;
        post.crossposts = new ArrayList<>();
        post.crossposts.add(original);
        return post;
    }

    @Test
    public void backUsesTheOriginalUploadEvenWhenACrosspostRanksHigher() {
        String url = "https://v.redd.it/sqnrt52csvai1";
        RedditLink original = upload("1yy20ae", url);
        RedditLink crosspost = crosspost("other", original);
        RedditLink link = upload("link", url);
        link.isVideo = false;
        assertNull(RedditVideoLinks.postId(results(link), "sqnrt52csvai1"));
        assertEquals("1yy20ae", RedditVideoLinks.postId(
                results(crosspost, link, upload("partial", url + "z"), original), "sqnrt52csvai1"));
    }

    @Test
    public void findsTheOriginalWhenOnlyCrosspostsRemainInSearch() {
        RedditLink original = upload("1yy20ae", "https://v.redd.it/sqnrt52csvai1");
        RedditResponse hits = results(crosspost("1yy7jqw", original), crosspost("1yy56pv", original),
                crosspost("1yy2bmn", original), crosspost("1yy481q", original));
        assertEquals("1yy20ae", RedditVideoLinks.postId(hits, "sqnrt52csvai1"));
    }

    @Test
    public void neverUsesACrosspostsOwnIdOrGuessesBetweenParents() {
        RedditLink first = crosspost("one", upload("parent1", "https://v.redd.it/abc"));
        RedditLink second = crosspost("two", upload("parent2", "https://v.redd.it/abc"));
        assertNull(RedditVideoLinks.postId(results(first, second), "abc"));
        first.isVideo = true;
        first.crossposts.get(0).url = "https://v.redd.it/other";
        assertNull(RedditVideoLinks.postId(results(first), "abc"));
    }

    @Test
    public void skipsMissingUnrelatedAndAmbiguousThreads() {
        assertNull(RedditVideoLinks.postId(null, "abc"));
        assertNull(RedditVideoLinks.postId(new RedditResponse(), "abc"));
        assertNull(RedditVideoLinks.postId(results(), "abc"));
        assertNull(RedditVideoLinks.postId(results(null, upload("id", "https://example.com/abc"),
                upload("../id", "https://v.redd.it/abc")), "abc"));
        assertNull(RedditVideoLinks.postId(results(upload("one", "https://v.redd.it/abc"),
                upload("two", "https://vcf.redd.it/abc/")), "abc"));
    }

    @Test
    public void directLinkAndRedditRedirectOpenTheSameVideo() {
        String video = "https://v.redd.it/sqnrt52csvai1";
        assertEquals(video, RedditVideoLinks.videoUrl(video));
        assertEquals(video, RedditVideoLinks.videoUrl("https://www.reddit.com/video/sqnrt52csvai1"));
        assertEquals(video, RedditVideoLinks.videoUrl("https://reddit.com/video/sqnrt52csvai1/?share_id=x#t"));
        assertEquals("https://vcf.redd.it/aB12", RedditVideoLinks.videoUrl("http://vcf.redd.it/aB12/"));
    }

    @Test
    public void leavesOtherRoutesToRelay() {
        for (String link : new String[] {
                null, "", "https://v.redd.it/", "https://www.reddit.com/video/",
                "https://redd.it/abc", "https://www.reddit.com/r/video/comments/abc",
                "https://www.reddit.com/r/test/s/abc", "https://www.reddit.com/link/abc/video/def/player",
                "https://v.redd.it/abc/DASH_720.mp4", "https://v.redd.it/abc%2Fdef",
                "https://v.redd.it.example.com/abc", "https://v.redd.it@evil.example/abc",
                "https://evil.example/?url=https://v.redd.it/abc", "ftp://v.redd.it/abc"
        }) {
            assertNull(link, RedditVideoLinks.videoUrl(link));
        }
    }
}
