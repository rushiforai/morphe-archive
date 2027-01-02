package app.drbushytop.extension.relay;

import java.util.LinkedHashMap;
import java.util.Map;

import reddit.news.data.DataStory;
import reddit.news.oauth.reddit.model.links.MediaPreview;
import reddit.news.oauth.reddit.model.links.RedditLink;
import reddit.news.oauth.reddit.model.links.gallery.GalleryItem;

/** Reddit indexes the album URL, not the individual photo URLs. Keep recent associations in memory. */
public final class GalleryLinks {
    private static final Map<String, String> POSTS = new LinkedHashMap<String, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 1024;
        }
    };

    private GalleryLinks() {}

    public static void remember(RedditLink post) {
        if (post.galleryData == null || post.galleryData.galleryItems == null
                || (post.crossposts != null && !post.crossposts.isEmpty())) return;
        for (GalleryItem item : post.galleryData.galleryItems) {
            if (item != null) remember(item.mediaId, post.id);
        }
    }

    static void remember(DataStory story) {
        if (story == null || !story.p0 || story.z0 == null) return;
        for (MediaPreview photo : story.z0) {
            if (photo != null) remember(RedditMediaLinks.mediaId(photo.mediaUrl, false), story.i);
        }
    }

    private static synchronized void remember(String mediaId, String postId) {
        if (mediaId == null || postId == null || !postId.matches("[a-z0-9]+")) return;
        String old = POSTS.get(mediaId);
        POSTS.put(mediaId, old == null || old.equals(postId) ? postId : "");
    }

    static synchronized String postId(String mediaId) {
        String id = POSTS.get(mediaId);
        return "".equals(id) ? null : id;
    }

    /** Keep the selected photo and its parent together when sharing to a different device. */
    public static String share(String url, String storyId, int position) {
        String parent = postId(RedditMediaLinks.mediaId(url, false));
        if (parent == null || !parent.equals(storyId) || position < 0) return url;
        return "https://www.reddit.com/gallery/" + parent + "?img_index=" + (position + 1);
    }
}
