package app.drbushytop.extension.relay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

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
public final class RedditVideoLinks {
    private static final String VIDEO_ID = "app.drbushytop.videoId";
    private static final String POST_ID = "app.drbushytop.videoPost";
    private static final Pattern VIDEO = Pattern.compile(
            "(?i)https?://(?:(v(?:cf)?\\.redd\\.it)/|(?:www\\.)?reddit\\.com/video/)"
                    + "([a-z0-9]{1,64})/?(?:[?#].*)?");

    private RedditVideoLinks() {
    }

    /** The player expects the video root and appends DASHPlaylist.mpd itself. */
    static String videoUrl(String link) {
        if (link == null) return null;
        Matcher match = VIDEO.matcher(link);
        if (!match.matches()) return null;
        String host = match.group(1);
        return "https://" + (host == null ? "v.redd.it" : host) + "/" + match.group(2);
    }

    public static boolean open(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return false;
        String url = videoUrl(intent.getDataString());
        if (url == null) return false;

        // Same handoff as UrlLinkClickManager for a media link tapped inside Relay.
        Intent preview = new Intent().setClassName(activity, "reddit.news.previews.ActivityPreview");
        preview.putExtra(VIDEO_ID, url.substring(url.lastIndexOf('/') + 1));
        RxBusPreviewIntent.d().h(new RxBusPreviewIntent.Media(url));
        activity.startActivity(preview);
        return true;
    }

    /**
     * Relay's /api/info?url= request can fail even when Reddit search works. Search by
     * media ID while the video starts. Keep the result on this preview's intent so a
     * late reply cannot open a thread or carry over to the next video.
     */
    public static void lookup(Activity player, RedditApi api) {
        Intent intent = player.getIntent();
        String videoId = intent.getStringExtra(VIDEO_ID);
        if (videoId == null || intent.hasExtra(POST_ID)) return;

        Map<String, String> params = new HashMap<>();
        params.put("q", "url:" + videoId);
        params.put("type", "link");
        params.put("limit", "25");
        api.getListing("search", params).U(Schedulers.d()).T(result -> {
            String id = postId(result, videoId);
            if (id != null) {
                new Handler(Looper.getMainLooper()).post(() -> intent.putExtra(POST_ID, id));
            }
        }, error -> Log.w("RelayVideoLinks", "Video post lookup failed: " + error.getClass().getSimpleName()));
    }

    /** Search can return crossposts and partial URL matches. Only trust one original upload. */
    static String postId(Object result, String videoId) {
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
            if (!post.isVideo || post.url == null || post.id == null || !post.id.matches("[a-z0-9]+")) continue;
            Matcher match = VIDEO.matcher(post.url);
            if (!match.matches() || !videoId.equals(match.group(2))) continue;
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
        player.startActivity(new Intent().setClassName(player, "reddit.news.WebAndComments")
                .setData(Uri.parse("https://www.reddit.com/comments/" + id)));
    }
}
