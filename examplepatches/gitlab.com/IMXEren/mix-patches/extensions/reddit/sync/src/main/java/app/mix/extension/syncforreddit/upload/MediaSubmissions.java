/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.upload;

import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.RequestBody;

import app.mix.extension.shared.requests.Requester;
import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;
import app.mix.extension.syncforreddit.upload.RedditMediaUpload.Staged;
import app.mix.extension.syncforreddit.web.RequestForms;

/** Turns submits and comments that carry staged uploads into Reddit's native media forms. */
@SuppressWarnings("unused")
public final class MediaSubmissions {
    private static final String TAG = "MixSyncUpload";
    private static final String ITEMS = "items";
    private static final int MAX_CAPTION = 180;
    private static final String FORM_TYPE = "application/x-www-form-urlencoded; charset=UTF-8";
    private static final String JSON_TYPE = "application/json; charset=UTF-8";
    private static final String GALLERY_PATH = "api/submit_gallery_post.json?raw_json=1";
    private static final String OAUTH_URL = "https://oauth.reddit.com/";
    private static final long LISTING_WAIT_MS = 12_000L;
    private static final long LISTING_INTERVAL_MS = 1_500L;
    private static final long CREATED_SLACK_S = 120L;
    private static final int TIMEOUT_MS = 15_000;
    private static final String[] GALLERY_FIELDS = {"sr", "title", "flair_id", "flair_text", "text"};
    private static final String[] GALLERY_FLAGS = {"nsfw", "spoiler", "sendreplies"};

    private MediaSubmissions() {
    }

    /** Runs once the submit request has filled its form. */
    public static void prepareSubmit(Map<String, String> params) {
        if (params == null) return;
        String kind = params.get("kind");
        if ("self".equals(kind)) {
            selfToMediaPost(params);
            return;
        }
        if (!"link".equals(kind)) return;
        String url = params.get("url");
        List<Staged> gallery = RedditMediaUpload.gallery(url);
        if (gallery != null) {
            asGallery(params, gallery, new HashMap<>());
            return;
        }
        Staged staged = RedditMediaUpload.staged(url);
        if (staged != null) asMedia(params, staged);
    }

    /** Comment and edit forms: uploaded images become rich-text image blocks. */
    public static void prepareText(Map<String, String> params) {
        if (params == null) return;
        String text = params.get("text");
        Map<String, Staged> staged = RedditMediaUpload.stagedIn(text);
        if (staged.isEmpty()) return;
        try {
            params.put("richtext_json", richText(text, staged).toString());
        } catch (JSONException error) {
            Log.w(TAG, "rich text failed", error);
        }
    }

    /**
     * Reddit leaves media embedded in self-post rich text marked as failed, so a self post with uploads
     * becomes an image, video or gallery post. Images stay referenced where they were placed with
     * numbered links into that gallery; uploads no longer in the body are left out.
     */
    private static void selfToMediaPost(Map<String, String> params) {
        String text = params.get("text");
        Map<String, Staged> staged = RedditMediaUpload.stagedIn(text);
        if (staged.isEmpty()) return;
        List<Staged> uploads = new ArrayList<>();
        Map<Staged, String> captions = new HashMap<>();
        for (Matcher matcher = uploads(staged).matcher(text); matcher.find(); ) {
            Staged item = staged.get(matcher.group(2) != null ? matcher.group(2) : matcher.group(3));
            if (uploads.contains(item)) continue;
            uploads.add(item);
            String label = matcher.group(1);
            if (label != null && !label.trim().isEmpty() && !label.trim().equals(item.location)) {
                captions.put(item, label.trim().length() > MAX_CAPTION
                        ? label.trim().substring(0, MAX_CAPTION) : label.trim());
            }
        }
        boolean video = false;
        for (Staged item : uploads) video |= item.video();
        if (video && uploads.size() > 1) {
            Log.w(TAG, "galleries cannot contain videos; posting links");
            return;
        }
        StringBuffer body = new StringBuffer();
        Matcher matcher = uploads(staged).matcher(text);
        while (matcher.find()) {
            Staged item = staged.get(matcher.group(2) != null ? matcher.group(2) : matcher.group(3));
            String reference = video ? "" : "[(" + (uploads.indexOf(item) + 1) + ")](" + item.imageUrl() + ")";
            matcher.appendReplacement(body, Matcher.quoteReplacement(reference));
        }
        matcher.appendTail(body);
        String remaining = body.toString().replaceAll("[ \\t]+\\n", "\n").replaceAll("\\n{3,}", "\n\n").trim();
        if (remaining.isEmpty()) params.remove("text");
        else params.put("text", remaining);
        if (uploads.size() == 1) asMedia(params, uploads.get(0));
        else asGallery(params, uploads, captions);
    }

    private static void asMedia(Map<String, String> params, Staged staged) {
        params.put("url", staged.submitUrl());
        if (staged.video()) {
            params.put("kind", "video");
            if (staged.posterLocation != null) params.put("video_poster_url", staged.posterLocation);
        } else {
            params.put("kind", "image");
        }
    }

    private static void asGallery(Map<String, String> params, List<Staged> gallery, Map<Staged, String> captions) {
        JSONArray items = new JSONArray();
        try {
            for (Staged item : gallery) {
                String caption = captions.get(item);
                items.put(new JSONObject().put("media_id", item.assetId)
                        .put("caption", caption == null ? "" : caption).put("outbound_url", ""));
            }
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        params.remove("url");
        params.remove("kind");
        params.put(ITEMS, items.toString());
    }

    /** An upload, bare or as a Markdown link or image. */
    private static Pattern uploads(Map<String, Staged> staged) {
        StringBuilder urls = new StringBuilder();
        for (String location : staged.keySet()) {
            if (urls.length() > 0) urls.append('|');
            urls.append(Pattern.quote(location));
        }
        return Pattern.compile("!?\\[([^\\]\\n]*)\\]\\((" + urls + ")\\)|(" + urls + ")");
    }

    /** Rich-text replies come back as the bare thing; wrap it in the `api_type=json` shape Sync parses. */
    public static NetworkResponse textResponse(Map<String, String> params, NetworkResponse response) {
        if (params == null || !params.containsKey("richtext_json")) return response;
        try {
            JSONObject thing = new JSONObject(new String(response.data, StandardCharsets.UTF_8));
            String name = thing.optString("name", "");
            if (thing.has("json") || name.length() < 3) return response;
            String wrapped = wrapThing(new JSONObject().put("kind", name.substring(0, 2)).put("data", thing));
            return new NetworkResponse(response.statusCode, wrapped.getBytes(StandardCharsets.UTF_8),
                    response.notModified, response.networkTimeMs, response.allHeaders);
        } catch (JSONException error) {
            return response;
        }
    }

    static String wrapThing(JSONObject thing) throws JSONException {
        JSONObject data = new JSONObject().put("things", new JSONArray().put(thing));
        // Sync looks for this exact spacing before parsing.
        return "{\"json\": {\"errors\": [], \"data\": " + data + "}}";
    }

    public static String submitUrl(String url, Map<String, String> params) {
        if (params == null || !params.containsKey(ITEMS)) return url;
        int path = url.indexOf("api/submit");
        return path < 0 ? url : url.substring(0, path) + GALLERY_PATH;
    }

    public static String submitContentType(Map<String, String> params) {
        return params != null && params.containsKey(ITEMS) ? JSON_TYPE : FORM_TYPE;
    }

    /** Sync's network stack sends every body as a form; keep JSON bodies typed as JSON. */
    public static RequestBody requestBody(Request<?> request) throws AuthFailureError {
        if (!request.getUrl().startsWith(OAUTH_URL)
                || !request.getUrl().endsWith(GALLERY_PATH)) return null;
        String type = request.getBodyContentType();
        if (type == null || !type.startsWith("application/json")) return null;
        byte[] body = request.getBody();
        RequestForms.capture(request, body);
        return body == null ? null : RequestBody.create(body, MediaType.parse(type));
    }

    public static byte[] submitBody(Map<String, String> params) {
        if (params == null || params.isEmpty()) return null;
        if (params.containsKey(ITEMS)) return galleryBody(params).getBytes(StandardCharsets.UTF_8);
        StringBuilder form = new StringBuilder();
        try {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    throw new IllegalArgumentException("Submit form contains a null key or value");
                }
                if (form.length() > 0) form.append('&');
                form.append(URLEncoder.encode(entry.getKey(), "UTF-8")).append('=')
                        .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            }
        } catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
        return form.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Media posts are created asynchronously; fill in the post id Sync opens afterwards. */
    public static NetworkResponse submitResponse(Request<?> request, NetworkResponse response) {
        try {
            JSONObject root = new JSONObject(new String(response.data, StandardCharsets.UTF_8));
            JSONObject json = root.optJSONObject("json");
            JSONObject data = json == null ? null : json.optJSONObject("data");
            JSONArray errors = json == null ? null : json.optJSONArray("errors");
            if (data == null || (errors != null && errors.length() > 0)) return response;
            String id = data.optString("id", "");
            if (!id.isEmpty() && !id.startsWith("t3_")) return response;
            if (id.startsWith("t3_")) id = id.substring(3);
            if (id.isEmpty()) id = idFromUrl(data.optString("url", ""));
            if (id.isEmpty() && data.has("websocket_url")) id = findSubmitted(request);
            if (id.isEmpty()) {
                json.put("errors", new JSONArray().put(new JSONArray().put("MEDIA_PROCESSING")
                        .put("Submitted. Reddit is still processing the media; check your profile shortly.")
                        .put("")));
            } else {
                data.put("id", id);
            }
            return new NetworkResponse(response.statusCode, root.toString().getBytes(StandardCharsets.UTF_8),
                    response.notModified, response.networkTimeMs, response.allHeaders);
        } catch (JSONException error) {
            return response;
        }
    }

    /** Each upload becomes one media block between the surrounding paragraphs. */
    static JSONObject richText(String text, Map<String, Staged> staged) throws JSONException {
        Matcher matcher = uploads(staged).matcher(text);
        JSONArray blocks = new JSONArray();
        int cursor = 0;
        while (matcher.find()) {
            Staged item = staged.get(matcher.group(2) != null ? matcher.group(2) : matcher.group(3));
            paragraph(blocks, text.substring(cursor, matcher.start()));
            JSONObject block = new JSONObject().put("e", item.video() ? "video" : "img").put("id", item.assetId);
            if (item.web()) block.put("p", new JSONObject().put("e", "img").put("id", item.webPosterId));
            else block.put("c", "");
            blocks.put(block);
            cursor = matcher.end();
        }
        paragraph(blocks, text.substring(cursor));
        return new JSONObject().put("document", blocks);
    }

    private static void paragraph(JSONArray blocks, String text) throws JSONException {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return;
        blocks.put(new JSONObject().put("e", "par")
                .put("c", new JSONArray().put(new JSONObject().put("e", "text").put("t", trimmed))));
    }

    private static String galleryBody(Map<String, String> params) {
        try {
            JSONObject body = new JSONObject()
                    .put("api_type", "json")
                    .put("items", new JSONArray(params.get(ITEMS)))
                    .put("resubmit", true)
                    .put("show_error_list", true)
                    .put("validate_on_submit", false);
            for (String field : GALLERY_FIELDS) {
                String value = params.get(field);
                if (value != null && !value.isEmpty()) body.put(field, value);
            }
            for (String flag : GALLERY_FLAGS) {
                body.put(flag, Boolean.parseBoolean(params.get(flag)));
            }
            return body.toString();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String idFromUrl(String url) {
        if (url.isEmpty()) return "";
        List<String> segments = Uri.parse(url).getPathSegments();
        for (int i = 0; i < segments.size() - 1; i++) {
            String segment = segments.get(i);
            if ("comments".equals(segment) || "gallery".equals(segment)) return segments.get(i + 1);
        }
        return "";
    }

    /** Waits for the new post to show up in the account's own submissions. */
    private static String findSubmitted(Request<?> request) {
        try {
            String authorization = request.getHeaders().get("Authorization");
            if (authorization == null) return "";
            String title = formValue(request.getBody(), "title");
            String subreddit = formValue(request.getBody(), "sr");
            String mediaUrl = formValue(request.getBody(), "url");
            if (title == null || mediaUrl == null) return "";
            Uri asset = Uri.parse(mediaUrl);
            if (!("i.redd.it".equals(asset.getHost()) || "v.redd.it".equals(asset.getHost()))) return "";
            String assetId = asset.getLastPathSegment();
            if (assetId == null || assetId.isEmpty()) return "";
            String name = get(OAUTH_URL + "api/v1/me", authorization).optString("name", "");
            if (name.isEmpty()) return "";
            long since = System.currentTimeMillis() / 1000L - CREATED_SLACK_S;
            long deadline = SystemClock.elapsedRealtime() + LISTING_WAIT_MS;
            while (true) {
                JSONObject listing = get(OAUTH_URL + "user/" + Uri.encode(name)
                        + "/submitted.json?sort=new&limit=10&raw_json=1", authorization);
                JSONObject data = listing.optJSONObject("data");
                JSONArray children = data == null ? null : data.optJSONArray("children");
                for (int i = 0; children != null && i < children.length(); i++) {
                    JSONObject child = children.optJSONObject(i);
                    JSONObject post = child == null ? null : child.optJSONObject("data");
                    if (post != null && title.equals(post.optString("title"))
                            && post.optLong("created_utc") >= since
                            && (subreddit == null || subreddit.equalsIgnoreCase(post.optString("subreddit")))) {
                        Uri posted = Uri.parse(post.optString("url", ""));
                        boolean matchingUrl = asset.getHost().equals(posted.getHost())
                                && assetId.equals(posted.getLastPathSegment());
                        JSONObject media = post.optJSONObject("media");
                        JSONObject video = media == null ? null : media.optJSONObject("reddit_video");
                        Uri fallback = Uri.parse(video == null ? "" : video.optString("fallback_url", ""));
                        boolean matchingVideo = "v.redd.it".equals(asset.getHost())
                                && asset.getHost().equals(fallback.getHost())
                                && !fallback.getPathSegments().isEmpty()
                                && assetId.equals(fallback.getPathSegments().get(0));
                        if (matchingUrl || matchingVideo) return post.optString("id", "");
                    }
                }
                if (SystemClock.elapsedRealtime() + LISTING_INTERVAL_MS > deadline) return "";
                SystemClock.sleep(LISTING_INTERVAL_MS);
            }
        } catch (Exception error) {
            Log.w(TAG, "submitted post lookup failed: " + error.getClass().getSimpleName());
            return "";
        }
    }

    private static JSONObject get(String url, String authorization) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Authorization", authorization);
        String userAgent = OAuthClientSettings.userAgent();
        if (!userAgent.isEmpty()) connection.setRequestProperty("User-Agent", userAgent);
        if (connection.getResponseCode() != 200) {
            int status = connection.getResponseCode();
            connection.disconnect();
            throw new IllegalStateException("HTTP " + status);
        }
        return Requester.parseJSONObjectAndDisconnect(connection);
    }

    private static String formValue(byte[] body, String key) throws UnsupportedEncodingException {
        if (body == null) return null;
        String form = new String(body, StandardCharsets.UTF_8);
        for (String pair : form.split("&")) {
            int split = pair.indexOf('=');
            if (split > 0 && key.equals(pair.substring(0, split))) {
                return URLDecoder.decode(pair.substring(split + 1), "UTF-8");
            }
        }
        return null;
    }
}
