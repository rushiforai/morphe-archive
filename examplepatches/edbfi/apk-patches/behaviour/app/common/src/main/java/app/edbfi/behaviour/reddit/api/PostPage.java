// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Reddit refuses (403) {@code /api/info.json?id=t3_<post>}, which the apps use to load one post: a gallery, an inline
 * v.redd.it video. The post's page {@code /comments/<post>.json?limit=1} still answers, and its first element is the
 * same listing. This asks for the page instead, and turns it back into the listing the app expects.
 */
public final class PostPage {
    private static final Pattern POST = Pattern.compile("t3_[a-z0-9]+");
    private static final Pattern PAGE_PATH = Pattern.compile("/comments/[a-z0-9]+\\.json");
    private static final Pattern PAGE_QUERY = Pattern.compile("limit=1(&raw_json=[^&]*)?");

    public final String post;
    public final String url;

    private PostPage(URI app, String post, String rawJson) {
        this.post = post;
        this.url = app.getScheme() + "://" + app.getRawAuthority() + "/comments/" + post + ".json?limit=1"
                + (rawJson == null ? "" : "&" + rawJson);
    }

    /**
     * The page to request for exactly one post, or null to leave the app's lookup alone. Read the encoded query
     * once, keeping the first raw_json parameter verbatim, including an empty value.
     */
    public static PostPage fromInfo(String url) {
        URI uri = redditUri(url);
        if (uri == null) return null;
        String path = uri.getPath();
        if (!"/api/info.json".equals(path) && !"/api/info".equals(path) && !"/api/info/".equals(path)) return null;
        String query = uri.getRawQuery();
        if (query == null) return null;
        String post = null;
        String rawJson = null;
        for (String pair : query.split("&", -1)) {
            if (pair.startsWith("id=") && post == null) {
                String id = pair.substring(3).toLowerCase(Locale.ROOT);
                if (!POST.matcher(id).matches()) return null;
                post = id.substring(3);
            } else if (pair.startsWith("raw_json=")) {
                if (rawJson == null) rawJson = pair;
            } else {
                return null;
            }
        }
        return post == null ? null : new PostPage(uri, post, rawJson);
    }

    /** The post ID of a page URL this class builds, on a Reddit host, or null for any other URL. */
    public static String pagePostId(String url) {
        URI uri = redditUri(url);
        if (uri == null || uri.getRawFragment() != null) return null;
        String path = uri.getRawPath();
        if (path == null || !PAGE_PATH.matcher(path).matches()) return null;
        String query = uri.getRawQuery();
        if (query == null || !PAGE_QUERY.matcher(query).matches()) return null;
        return path.substring("/comments/".length(), path.length() - ".json".length());
    }

    /** The page's listing of the post, checked to hold that post and nothing else, as {@code /api/info} answers. */
    public static JSONObject listing(JSONArray page, String post) throws JSONException {
        JSONObject listing = page.getJSONObject(0);
        JSONArray children = listing.getJSONObject("data").getJSONArray("children");
        JSONObject first = children.getJSONObject(0);
        if (children.length() != 1 || !"t3".equals(first.optString("kind")) || !post.equals(first.getJSONObject("data").optString("id"))) {
            throw new JSONException("The page is not about post " + post);
        }
        return listing;
    }

    /** The URL as a URI if it is http or https to reddit.com or a subdomain, with no port or user info, else null. */
    private static URI redditUri(String url) {
        if (url == null) return null;
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException error) {
            return null;
        }
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return null;
        String host = uri.getHost();
        if (host == null || uri.getPort() != -1 || uri.getRawUserInfo() != null) return null;
        String name = host.toLowerCase(Locale.ROOT);
        return name.equals("reddit.com") || name.endsWith(".reddit.com") ? uri : null;
    }
}
