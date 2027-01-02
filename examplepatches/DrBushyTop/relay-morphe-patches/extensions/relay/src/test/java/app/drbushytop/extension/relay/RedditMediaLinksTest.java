package app.drbushytop.extension.relay;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import reddit.news.oauth.reddit.model.RedditListing;
import reddit.news.oauth.reddit.model.RedditResponse;
import reddit.news.oauth.reddit.model.links.RedditLink;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RedditMediaLinksTest {
    private static final String PREVIEW = "https://preview.redd.it/8425fulwj3bi1.jpeg"
            + "?auto=webp&s=89bbf73d232c254fd0b9f5e2e0f8350d402ffe50";

    @Test
    public void preservesSignedPreviewThroughTheMediaRedirect() {
        assertEquals(PREVIEW, RedditMediaLinks.imageUrl(PREVIEW));
        assertEquals(PREVIEW, RedditMediaLinks.imageUrl("https://www.reddit.com/media?url="
                + "https%3A%2F%2Fpreview.redd.it%2F8425fulwj3bi1.jpeg%3Fauto%3Dwebp"
                + "%26s%3D89bbf73d232c254fd0b9f5e2e0f8350d402ffe50"));
        assertEquals("https://i.redd.it/abc.png?s=a%2Bb", RedditMediaLinks.imageUrl(
                "https://reddit.com/media/?foo=1&url=https%3A%2F%2Fi.redd.it%2Fabc.png%3Fs%3Da%252Bb&bar=2"));
    }

    @Test
    public void backMatchesPreviewToOriginalImageByUploadId() {
        String id = RedditMediaLinks.mediaId(PREVIEW, false);
        assertEquals("8425fulwj3bi1", id);
        assertEquals(id, RedditMediaLinks.mediaId(
                "https://preview.redd.it/demo-panic-v0-8425fulwj3bi1.webp?width=640&format=pjpg", false));
        RedditLink original = link("1yyulok", "https://i.redd.it/8425fulwj3bi1.jpeg");
        RedditResponse hits = results(crosspost("repost", original), original,
                link("partial", "https://i.redd.it/8425fulwj3bi1z.jpeg"),
                video("video", "https://v.redd.it/8425fulwj3bi1"),
                link("other", "https://example.com/8425fulwj3bi1.jpeg"));
        assertEquals("1yyulok", RedditMediaLinks.postId(hits, id, false));
        assertNull(RedditMediaLinks.postId(results(original, link("duplicate", PREVIEW)), id, false));
    }

    @Test
    public void leavesUnrelatedAndMalformedImageLinksAlone() {
        for (String link : new String[] {
                null, "", "https://www.reddit.com/r/ProgrammerHumor/comments/1yyulok/demopanic/",
                "https://i.redd.it/abc.jpg?format=mp4",
                "https://preview.redd.it.evil.example/abc.jpg", "https://preview.redd.it@evil.example/abc.jpg",
                "https://www.reddit.com/media?url=https%3A%2F%2Fevil.example%2Fabc.jpeg",
                "https://www.reddit.com/media?url=%zz", "https://www.reddit.com/media?url=a&url=" + PREVIEW,
                "https://example.com/media?url=" + PREVIEW, "https://www.reddit.com/media?other=" + PREVIEW,
                "https://preview.redd.it/abc%2Fdef.jpg", "https://i.redd.it/abc.jpg/def", "ftp://i.redd.it/abc.jpg"
        }) {
            assertNull(link, RedditMediaLinks.imageUrl(link));
        }
    }

    private static RedditLink link(String id, String url) {
        RedditLink post = new RedditLink();
        post.id = id;
        post.url = url;
        return post;
    }

    private static RedditLink video(String id, String url) {
        RedditLink post = link(id, url);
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
        RedditLink post = link(id, original.url);
        post.crossposts = new ArrayList<>();
        post.crossposts.add(original);
        return post;
    }

    @Test
    public void backUsesTheOriginalUploadEvenWhenACrosspostRanksHigher() {
        String url = "https://v.redd.it/sqnrt52csvai1";
        RedditLink original = video("1yy20ae", url);
        RedditLink crosspost = crosspost("other", original);
        RedditLink reference = link("link", url);
        assertNull(RedditMediaLinks.postId(results(reference), "sqnrt52csvai1", true));
        assertEquals("1yy20ae", RedditMediaLinks.postId(
                results(crosspost, reference, video("partial", url + "z"), original), "sqnrt52csvai1", true));
    }

    @Test
    public void findsTheOriginalWhenOnlyCrosspostsRemainInSearch() {
        RedditLink original = video("1yy20ae", "https://v.redd.it/sqnrt52csvai1");
        RedditResponse hits = results(crosspost("1yy7jqw", original), crosspost("1yy56pv", original),
                crosspost("1yy2bmn", original), crosspost("1yy481q", original));
        assertEquals("1yy20ae", RedditMediaLinks.postId(hits, "sqnrt52csvai1", true));
    }

    @Test
    public void neverUsesACrosspostsOwnIdOrGuessesBetweenParents() {
        RedditLink first = crosspost("one", video("parent1", "https://v.redd.it/abc"));
        RedditLink second = crosspost("two", video("parent2", "https://v.redd.it/abc"));
        assertNull(RedditMediaLinks.postId(results(first, second), "abc", true));
        first.isVideo = true;
        first.crossposts.get(0).url = "https://v.redd.it/other";
        assertNull(RedditMediaLinks.postId(results(first), "abc", true));
    }

    @Test
    public void skipsMissingUnrelatedAndAmbiguousThreads() {
        assertNull(RedditMediaLinks.postId(null, "abc", true));
        assertNull(RedditMediaLinks.postId(new RedditResponse(), "abc", true));
        assertNull(RedditMediaLinks.postId(results(), "abc", true));
        assertNull(RedditMediaLinks.postId(results(null, video("id", "https://example.com/abc"),
                video("../id", "https://v.redd.it/abc")), "abc", true));
        assertNull(RedditMediaLinks.postId(results(video("one", "https://v.redd.it/abc"),
                video("two", "https://vcf.redd.it/abc/")), "abc", true));
    }

    @Test
    public void directLinkAndRedditRedirectOpenTheSameVideo() {
        String video = "https://v.redd.it/sqnrt52csvai1";
        assertEquals(video, RedditMediaLinks.videoUrl(video));
        assertEquals(video, RedditMediaLinks.videoUrl("https://www.reddit.com/video/sqnrt52csvai1"));
        assertEquals(video, RedditMediaLinks.videoUrl("https://reddit.com/video/sqnrt52csvai1/?share_id=x#t"));
        assertEquals("https://vcf.redd.it/aB12", RedditMediaLinks.videoUrl("http://vcf.redd.it/aB12/"));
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
            assertNull(link, RedditMediaLinks.videoUrl(link));
        }
    }
}
