package app.drbushytop.extension.relay;

import org.junit.Test;

import java.util.Collections;

import reddit.news.oauth.reddit.model.links.RedditLink;
import reddit.news.oauth.reddit.model.links.gallery.GalleryData;
import reddit.news.oauth.reddit.model.links.gallery.GalleryItem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RedditLinksTest {
    @Test
    public void handlesOnlyRedditWebHosts() {
        assertEquals("/r/woodworking/top/", RedditLinks.webPath("https://old.reddit.com/r/woodworking/top/?t=year"));
        assertEquals("/gallery/abc", RedditLinks.webPath("https://www.reddit.com/gallery/abc?img_index=2"));
        assertNull(RedditLinks.webPath("https://www.reddit.com@example.com/gallery/abc"));
        assertNull(RedditLinks.webPath("https://notreddit.com/r/woodworking/new/"));
        assertNull(RedditLinks.webPath("https://reddit.com.evil.example/search?q=woodworking"));
        assertNull(RedditLinks.webPath("https://preview.redd.it/abc.jpeg"));
    }

    @Test
    public void selectsNativeSortAndProfilePositions() {
        assertEquals(1, RedditLinks.sortIndex("new", null));
        assertEquals(2, RedditLinks.sortIndex("rising", "week"));
        assertEquals(7, RedditLinks.sortIndex("top", "year"));
        assertEquals(4, RedditLinks.sortIndex("top", null));
        assertEquals(14, RedditLinks.sortIndex("controversial", "all"));
        assertEquals(1, RedditLinks.profileSection("comments"));
        assertEquals(2, RedditLinks.profileSection("submitted"));
        assertEquals(2, RedditLinks.profileSection("posts"));
        assertEquals(-1, RedditLinks.profileSection("s"));
    }

    @Test
    public void unwrapsGifVideosWithoutChangingTheirSignature() {
        String gif = "https://i.redd.it/88afczxbn3bi1.gif";
        String video = "https://preview.redd.it/88afczxbn3bi1.gif?format=mp4&s=123";
        assertEquals(gif, RedditMediaLinks.imageUrl(gif));
        assertEquals(video, RedditMediaLinks.imageUrl("https://www.reddit.com/media?url="
                + "https%3A%2F%2Fpreview.redd.it%2F88afczxbn3bi1.gif%3Fformat%3Dmp4%26s%3D123"));
        assertEquals(RedditMediaLinks.mediaId(gif, false), RedditMediaLinks.mediaId(video, false));
    }

    private static RedditLink gallery(String post, String media) {
        RedditLink link = new RedditLink();
        link.id = post;
        GalleryItem item = new GalleryItem();
        item.mediaId = media;
        link.galleryData = new GalleryData();
        link.galleryData.galleryItems = Collections.singletonList(item);
        return link;
    }

    @Test
    public void sharesOneBasedPhotoIndexOnlyForMatchingAlbums() {
        String photo = "https://preview.redd.it/v4n5nqy5w3bi1.jpeg?width=1320&format=pjpg";
        GalleryLinks.remember(gallery("1yyvza7", "v4n5nqy5w3bi1"));
        assertEquals("1yyvza7", GalleryLinks.postId("v4n5nqy5w3bi1"));
        assertEquals("https://www.reddit.com/gallery/1yyvza7?img_index=3",
                GalleryLinks.share(photo, "1yyvza7", 2));
        assertEquals(photo, GalleryLinks.share(photo, "other", 2));
        assertEquals(2, RedditLinks.imageIndex("3"));
        assertEquals(0, RedditLinks.imageIndex("-1"));
        assertEquals(0, RedditLinks.imageIndex("999999999999"));
    }

    @Test
    public void ambiguousGalleryDoesNotOverridePhotoLink() {
        GalleryLinks.remember(gallery("first", "abc"));
        GalleryLinks.remember(gallery("second", "abc"));
        assertNull(GalleryLinks.postId("abc"));
        String photo = "https://i.redd.it/abc.jpg";
        assertEquals(photo, GalleryLinks.share(photo, "second", 0));
    }
}
