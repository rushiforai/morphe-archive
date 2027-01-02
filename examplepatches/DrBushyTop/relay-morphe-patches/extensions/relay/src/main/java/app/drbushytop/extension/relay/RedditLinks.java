package app.drbushytop.extension.relay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import reddit.news.data.DataStory;
import reddit.news.listings.links.managers.LinksUrlManager;
import reddit.news.listings.search.SearchFragmentRecyclerview;
import reddit.news.oauth.reddit.SortParameters;
import reddit.news.previews.RxBusPreviewIntent;

/** Reddit links opened inside Relay and from other apps. Leave other routes, including /s/ links, to Relay and Patcheddit. */
@SuppressWarnings("unused")
public final class RedditLinks {
    private static final String COMMENTS = "app.drbushytop.comments";
    private static final String GALLERY = "app.drbushytop.gallery";
    private static final String SORT = "app.drbushytop.sort";
    private static final String SECTION = "app.drbushytop.section";
    private static final String ROOT = "https://www.reddit.com";
    private static final Pattern WEB = Pattern.compile(
            "(?i)https?://(?:(?:www|old|new|np|m|i|oauth)\\.)?reddit\\.com(/[^?#]*)(?:[?#].*)?");
    private static final Pattern SHORT = Pattern.compile("(?i)https?://redd\\.it/([a-z0-9]+)/?(?:[?#].*)?");
    private static final Pattern GALLERY_PATH = Pattern.compile("/gallery/([a-z0-9]+)/?");
    private static final Pattern THREAD = Pattern.compile(
            "(?:/(?:r|user|u)/[A-Za-z0-9_-]+)?/comments/[a-z0-9]+(?:/[^/]*){0,2}/?");
    private static final Pattern PROFILE = Pattern.compile("/(?:user|u)/([A-Za-z0-9_-]+)/(\\w+)/?");
    private static final Pattern FEED = Pattern.compile("/r/([A-Za-z0-9_+]+)/(hot|new|rising|top|controversial)/?");
    private static final Pattern SEARCH = Pattern.compile("(?:/r/[A-Za-z0-9_+]+)?/search/?");

    private RedditLinks() {}

    public static boolean open(Activity activity) {
        Intent source = activity.getIntent();
        if (source == null || !Intent.ACTION_VIEW.equals(source.getAction())) return false;
        String link = source.getDataString();
        if (link == null) return false;
        return RedditMediaLinks.open(activity, link, true) || openWeb(activity, link);
    }

    public static boolean openWeb(Activity activity, String link) {
        if (activity == null || link == null) return false;

        Matcher shortLink = SHORT.matcher(link);
        if (shortLink.matches()) {
            openPost(activity, shortLink.group(1));
            return true;
        }
        String path = webPath(link);
        if (path == null) return false;
        if ("/media".equals(path) || "/media/".equals(path)) {
            return RedditMediaLinks.open(activity, link, false);
        }
        Uri uri = Uri.parse(link);
        Intent target = new Intent().setClassName(activity, "reddit.news.RedditNavigation");
        Matcher gallery = GALLERY_PATH.matcher(path);
        Matcher profile = PROFILE.matcher(path);
        Matcher feed = FEED.matcher(path);
        if (gallery.matches()) {
            target = comments(activity, postUri(gallery.group(1)))
                    .putExtra(GALLERY, imageIndex(uri.getQueryParameter("img_index")));
        } else if (THREAD.matcher(path).matches()) {
            // Profile posts use the same comments endpoint as subreddit posts.
            if (path.startsWith("/user/") || path.startsWith("/u/")) {
                uri = uri.buildUpon().encodedPath(path.substring(path.indexOf("/comments/"))).build();
            }
            target = comments(activity, uri);
        } else if (SEARCH.matcher(path).matches() && uri.getQueryParameter("q") != null) {
            // Relay counts path segments, including a trailing empty segment, to determine scope.
            target.putExtra("SearchFragment", true).putExtra("search",
                    ROOT + (path.endsWith("/") ? path.substring(0, path.length() - 1) : path)
                            + "?" + uri.getEncodedQuery());
        } else if (feed.matches()) {
            target.putExtra("SubredditFragment", true).putExtra("subreddit", feed.group(1))
                    .putExtra(SORT, sortIndex(feed.group(2), uri.getQueryParameter("t")));
        } else if (profile.matches()) {
            int section = profileSection(profile.group(2));
            if (section < 0) return false;
            target.putExtra("AccountFragment", true).putExtra("username", profile.group(1))
                    .putExtra(SECTION, section);
        } else {
            return false;
        }
        activity.startActivity(target);
        return true;
    }

    static String webPath(String link) {
        Matcher web = WEB.matcher(link);
        return web.matches() ? web.group(1) : null;
    }

    private static Uri postUri(String id) {
        return Uri.parse(ROOT + "/comments/" + id);
    }

    private static Intent comments(Activity activity, Uri uri) {
        return new Intent().setClassName(activity, "reddit.news.WebAndComments")
                .setData(uri).putExtra(COMMENTS, true);
    }

    static void openPost(Activity activity, String id) {
        activity.startActivity(comments(activity, postUri(id)));
    }

    static int imageIndex(String value) {
        if (value == null || !value.matches("[1-9][0-9]?")) return 0;
        return Integer.parseInt(value) - 1;
    }

    // These are the positions in Relay 10.2.40's SortParameters and ProfileUrlManager.
    static int sortIndex(String sort, String period) {
        if ("new".equals(sort)) return 1;
        if ("rising".equals(sort)) return 2;
        if ("hot".equals(sort)) return 0;
        int offset = Arrays.asList("hour", "day", "week", "month", "year", "all").indexOf(period);
        return ("top".equals(sort) ? 3 : 9) + (offset < 0 ? 1 : offset);
    }

    static int profileSection(String tab) {
        return Arrays.asList("overview", "comments", "submitted", "upvoted", "downvoted", "hidden", "saved")
                .indexOf("posts".equals(tab) ? "submitted" : tab);
    }

    // Relay ignores requests during onCreateView because the fragment has no view yet.
    public static void submitSearch(SearchFragmentRecyclerview fragment, String query) {
        if (query == null || query.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            if (fragment.isAdded()) fragment.S(query);
        });
    }

    public static int takeSection(Activity activity) {
        Intent intent = activity.getIntent();
        int section = intent.getIntExtra(SECTION, 0);
        intent.removeExtra(SECTION);
        return section;
    }

    public static void applySort(Activity activity, LinksUrlManager manager) {
        if (activity == null) return;
        Intent intent = activity.getIntent();
        int sort = intent.getIntExtra(SORT, -1);
        if (sort < 0) return;
        intent.removeExtra(SORT);
        manager.l(new SortParameters(sort));
    }

    /** Relay calls URL setup again after the asynchronous story download. Open the album once. */
    public static boolean showComments(Bundle args, Activity activity, DataStory story) {
        GalleryLinks.remember(story);
        Intent intent = args == null ? null : args.getParcelable("intent");
        if (intent == null || !intent.getBooleanExtra(COMMENTS, false)) return false;
        // The first setup call can still hold the previous post while Relay fetches this one.
        if (activity != null && !activity.isFinishing() && intent.hasExtra(GALLERY)
                && story != null && story.p0 && story.z0 != null && !story.z0.isEmpty()
                && story.i != null && intent.getData() != null
                && story.i.equals(intent.getData().getLastPathSegment())) {
            int index = intent.getIntExtra(GALLERY, 0);
            intent.removeExtra(GALLERY);
            RxBusPreviewIntent.d().h(new RxBusPreviewIntent.Media(story.i, story.z0, false));
            activity.startActivity(new Intent().setClassName(activity, "reddit.news.previews.ActivityPreview")
                    .putExtra("albumNumber", index < story.z0.size() ? index : 0));
        }
        return true;
    }
}
