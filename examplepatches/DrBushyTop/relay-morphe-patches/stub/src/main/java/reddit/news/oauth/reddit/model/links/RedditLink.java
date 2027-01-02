package reddit.news.oauth.reddit.model.links;

import java.util.ArrayList;

public class RedditLink {
    public String id;
    public String url;
    public boolean isVideo;
    public reddit.news.oauth.reddit.model.links.gallery.GalleryData galleryData;
    public ArrayList<RedditLink> crossposts;
}
