// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Reddit refuses (403) {@code /api/info.json?id=t3_<post>}, which the apps use to load one post: a gallery, an inline
 * v.redd.it video. The post's page {@code /comments/<post>.json?limit=1} still answers, and its first element is the
 * same listing. This asks for the page instead, and turns it back into the listing the app expects.
 */
public final class PostPage {
    private PostPage() {}

    /**
     * The post ID, lowercased, of a request to a Reddit host for exactly one post from {@code /api/info}, or null for
     * any other request: several ids, a comment, a lookup by URL.
     */
    public static String postId(String url) {
        URI uri = redditUri(url);
        if (uri == null) return null;
        String path = uri.getPath();
        if (!"/api/info.json".equals(path) && !"/api/info".equals(path) && !"/api/info/".equals(path)) return null;
        Map<String, List<String>> query = query(uri.getRawQuery());
        if (query == null) return null;
        for (String key : query.keySet()) {
            if (!key.equals("id") && !key.equals("raw_json")) return null;
        }
        List<String> ids = query.get("id");
        if (ids == null || ids.size() != 1) return null;
        String id = ids.get(0).toLowerCase(Locale.ROOT);
        return id.matches("t3_[a-z0-9]+") ? id.substring(3) : null;
    }

    /** The post's page with just the post, on the app's host, as raw JSON if the app asked for that. */
    public static String pageUrl(String appUrl, String post) throws URISyntaxException {
        URI app = new URI(appUrl);
        Map<String, List<String>> query = query(app.getRawQuery());
        String raw = query != null && query.containsKey("raw_json") ? "&raw_json=" + query.get("raw_json").get(0) : "";
        return app.getScheme() + "://" + app.getRawAuthority() + "/comments/" + post + ".json?limit=1" + raw;
    }

    /** The post ID of a URL {@link #pageUrl} gives, on a Reddit host, or null for any other URL. */
    public static String pagePostId(String url) {
        URI uri = redditUri(url);
        if (uri == null || uri.getRawFragment() != null) return null;
        String path = uri.getRawPath();
        if (path == null || !path.matches("/comments/[a-z0-9]+\\.json")) return null;
        String query = uri.getRawQuery();
        if (query == null || !query.matches("limit=1(&raw_json=[^&]*)?")) return null;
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

    /** The query's parameters, still encoded, or null for one that doesn't read as {@code name=value&...}. */
    private static Map<String, List<String>> query(String raw) {
        Map<String, List<String>> parameters = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return parameters;
        for (String pair : raw.split("&", -1)) {
            int equals = pair.indexOf('=');
            if (equals <= 0) return null;
            String name = pair.substring(0, equals);
            List<String> values = parameters.get(name);
            if (values == null) parameters.put(name, values = new ArrayList<>());
            values.add(pair.substring(equals + 1));
        }
        return parameters;
    }
}
