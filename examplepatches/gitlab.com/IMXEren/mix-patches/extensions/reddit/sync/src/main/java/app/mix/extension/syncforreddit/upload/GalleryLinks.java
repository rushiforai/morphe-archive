/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.upload;

import android.content.ContentValues;
import android.net.Uri;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class GalleryLinks {
    private static final String IMAGE_HOST = "i.redd.it";
    private static final String GALLERY_HOST = "www.reddit.com";
    private static final Map<Request<?>, String[]> REQUEST_MEDIA = new WeakHashMap<>();

    private GalleryLinks() {
    }

    public static void postValues(JSONObject post, ContentValues values) {
        List<String> media = items(post);
        String processed = values.getAsString("selftext_processed");
        if (media.isEmpty() || processed == null || !processed.contains(IMAGE_HOST)) return;
        String id = post.optString("id");
        String subreddit = post.optString("subreddit");
        if (id.isEmpty() || subreddit.isEmpty()) return;

        Document document = Jsoup.parseBodyFragment(processed);
        // Keep Sync's HTML layout; pretty-printing would add whitespace text nodes.
        document.outputSettings().prettyPrint(false);
        boolean changed = false;
        for (Element link : document.select("a[href]")) {
            String mediaId = mediaId(link.attr("href"));
            if (mediaId == null || !media.contains(mediaId)) continue;
            link.attr("href", "https://" + GALLERY_HOST + "/r/" + subreddit + "/comments/" + id
                    + "/" + mediaId + "?is_gallery=true");
            changed = true;
        }
        if (changed) values.put("selftext_processed", document.body().html());
    }

    public static NetworkResponse gallery(Request<?> request, NetworkResponse response) {
        String[] target;
        synchronized (REQUEST_MEDIA) {
            target = REQUEST_MEDIA.remove(request);
        }
        if (target == null) return response;
        try {
            JSONObject root = new JSONObject(new String(response.data, StandardCharsets.UTF_8));
            JSONObject data = root.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            JSONObject child = children == null ? null : children.optJSONObject(0);
            JSONObject post = child == null ? null : child.optJSONObject("data");
            if (post == null || !target[0].equals(post.optString("id"))) return response;
            int position = items(post).indexOf(target[1]);
            if (position < 0) return response;
            root.put("position", position);
            return new NetworkResponse(response.statusCode, root.toString().getBytes(StandardCharsets.UTF_8),
                    response.notModified, response.networkTimeMs, response.allHeaders);
        } catch (JSONException error) {
            return response;
        }
    }

    public static boolean cache(Request<?> request, String link) {
        Uri uri = Uri.parse(link);
        List<String> path = uri.getPathSegments();
        int comments = path.indexOf("comments");
        if (!GALLERY_HOST.equals(uri.getHost()) || !"true".equals(uri.getQueryParameter("is_gallery"))
                || comments < 0 || comments + 3 != path.size()) return true;
        String media = path.get(comments + 2);
        if (media.isEmpty()) return true;
        synchronized (REQUEST_MEDIA) {
            REQUEST_MEDIA.put(request, new String[]{path.get(comments + 1), media});
        }
        // Don't coalesce two viewer opens with different selected images into one response.
        return false;
    }

    private static List<String> items(JSONObject post) {
        List<String> media = new ArrayList<>();
        if (post == null || !post.optBoolean("is_gallery")) return media;
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            media.add(item == null ? "" : item.optString("media_id"));
        }
        return media;
    }

    private static String mediaId(String url) {
        Uri uri = Uri.parse(url);
        String file = uri.getLastPathSegment();
        if (!IMAGE_HOST.equals(uri.getHost()) || file == null || uri.getPathSegments().size() != 1) return null;
        int dot = file.indexOf('.');
        return dot <= 0 ? null : file.substring(0, dot);
    }
}
