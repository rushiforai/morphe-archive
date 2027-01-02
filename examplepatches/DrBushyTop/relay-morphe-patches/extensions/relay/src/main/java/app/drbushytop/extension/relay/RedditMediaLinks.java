package app.drbushytop.extension.relay;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import reddit.news.oauth.reddit.RedditApi;
import reddit.news.oauth.reddit.model.RedditListing;
import reddit.news.oauth.reddit.model.RedditResponse;
import reddit.news.oauth.reddit.model.links.RedditLink;
import reddit.news.previews.RxBusPreviewIntent;
import rx.schedulers.Schedulers;

@SuppressWarnings("unused")
public final class RedditMediaLinks {
    private static final String MEDIA_ID = "app.drbushytop.mediaId";
    private static final String IS_VIDEO = "app.drbushytop.isVideo";
    private static final String POST_ID = "app.drbushytop.mediaPost";
    private static final Pattern VIDEO = Pattern.compile(
            "(?i)https?://(?:(v(?:cf)?\\.redd\\.it)/|(?:www\\.)?reddit\\.com/video/)"
                    + "([a-z0-9]{1,64})/?(?:[?#].*)?");
    // A preview can prepend the post title and version to the original i.redd.it upload ID.
    private static final Pattern IMAGE = Pattern.compile(
            "(?i)https?://(?:preview\\.redd\\.it/(?:[a-z0-9_-]+-v[0-9]+-)?|i\\.redd\\.it/)([a-z0-9]{1,64})"
                    + "\\.(jpe?g|png|webp|gif)(?:[?#].*)?");
    private static final Pattern VIDEO_FORMAT = Pattern.compile("(?i)[?&]format=mp4(?:[&#]|$)");
    private static final Pattern MEDIA_PAGE = Pattern.compile(
            "(?i)https?://(?:www\\.)?reddit\\.com/media/?\\?([^#]*)(?:#.*)?");

    private RedditMediaLinks() {
    }

    /** The player expects the video root and appends DASHPlaylist.mpd itself. */
    static String videoUrl(String link) {
        if (link == null) return null;
        Matcher match = VIDEO.matcher(link);
        if (!match.matches()) return null;
        String host = match.group(1);
        return "https://" + (host == null ? "v.redd.it" : host) + "/" + match.group(2);
    }

    /** A browser can follow Reddit's redirect before Android hands the link to Relay. */
    static String imageUrl(String link) {
        if (link == null) return null;
        Matcher page = MEDIA_PAGE.matcher(link);
        String url = page.matches() ? unwrapImage(page.group(1)) : link;
        return mediaId(url, false) == null ? null : url;
    }

    private static String unwrapImage(String query) {
        String url = null;
        for (String param : query.split("&")) {
            if (!param.startsWith("url=")) continue;
            if (url != null) return null;
            try {
                // Decode only the wrapper. The image's signed query must stay intact.
                url = URLDecoder.decode(param.substring(4), "UTF-8");
            } catch (IllegalArgumentException | UnsupportedEncodingException e) {
                return null;
            }
        }
        return url;
    }

    static boolean open(Activity activity, String link, boolean findPost) {
        String url = videoUrl(link);
        boolean video = url != null;
        if (!video) url = imageUrl(link);
        if (url == null) return false;

        // Same handoff as UrlLinkClickManager for a media link tapped inside Relay.
        Intent preview = new Intent().setClassName(activity, "reddit.news.previews.ActivityPreview");
        if (findPost) {
            preview.putExtra(MEDIA_ID, mediaId(url, video));
            preview.putExtra(IS_VIDEO, video);
        }
        RxBusPreviewIntent.d().h(new RxBusPreviewIntent.Media(url));
        activity.startActivity(preview);
        return true;
    }

    static String mediaId(String url, boolean video) {
        if (url == null) return null;
        Matcher match = (video ? VIDEO : IMAGE).matcher(url);
        if (!match.matches()) return null;
        if (!video && !"gif".equalsIgnoreCase(match.group(2)) && VIDEO_FORMAT.matcher(url).find()) return null;
        return match.group(video ? 2 : 1);
    }

    /**
     * Relay's /api/info?url= request can fail even when Reddit search works. Search by
     * media ID while the viewer starts. Keep the result on this preview's intent so a
     * late reply cannot open a thread or carry over to the next preview.
     */
    public static void lookup(Activity player, RedditApi api) {
        Intent intent = player.getIntent();
        String mediaId = intent.getStringExtra(MEDIA_ID);
        if (mediaId == null || intent.hasExtra(POST_ID)) return;
        boolean video = intent.getBooleanExtra(IS_VIDEO, false);

        String gallery = video ? null : GalleryLinks.postId(mediaId);
        if (gallery != null) {
            intent.putExtra(POST_ID, gallery);
            return;
        }

        Map<String, String> params = new HashMap<>();
        params.put("q", "url:" + mediaId);
        params.put("type", "link");
        params.put("limit", "25");
        api.getListing("search", params).U(Schedulers.d()).T(result -> {
            String id = postId(result, mediaId, video);
            if (id != null) {
                new Handler(Looper.getMainLooper()).post(() -> intent.putExtra(POST_ID, id));
            }
        }, error -> Log.w("RelayMediaLinks", "Post lookup failed: " + error.getClass().getSimpleName()));
    }

    /** Search can return crossposts and partial URL matches. Only trust one original upload. */
    static String postId(Object result, String mediaId, boolean video) {
        if (!(result instanceof RedditResponse)) return null;
        Object data = ((RedditResponse) result).data;
        if (!(data instanceof RedditListing)) return null;
        RedditListing listing = (RedditListing) data;
        if (listing.children == null) return null;

        String id = null;
        for (Object child : listing.children) {
            if (!(child instanceof RedditLink)) continue;
            RedditLink post = (RedditLink) child;
            // A removed post can disappear from search while its comments remain accessible.
            // Reddit includes the original upload in each crosspost's crosspost_parent_list.
            if (post.crossposts != null && !post.crossposts.isEmpty()) {
                if (post.crossposts.size() != 1) continue;
                post = post.crossposts.get(0);
                if (post == null || (post.crossposts != null && !post.crossposts.isEmpty())) continue;
            }
            if (post.isVideo != video || post.id == null || !post.id.matches("[a-z0-9]+")) continue;
            if (!mediaId.equals(mediaId(post.url, video))) continue;
            if (id != null && !id.equals(post.id)) return null;
            id = post.id;
        }
        return id;
    }

    /** Relay finishes the player after this call, so the next Back leaves the thread. */
    public static void onBack(Activity player) {
        Intent intent = player.getIntent();
        String id = intent.getStringExtra(POST_ID);
        if (id == null) return;
        intent.removeExtra(POST_ID);
        RedditLinks.openPost(player, id);
    }
}
