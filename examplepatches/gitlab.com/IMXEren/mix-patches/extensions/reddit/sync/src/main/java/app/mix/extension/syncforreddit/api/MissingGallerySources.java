/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.api;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

final class MissingGallerySources {
    private static final String TAG = "MixSync";
    private static final Pattern MEDIA_ID = Pattern.compile("[a-z0-9]{8,24}");
    private static final String[] IMAGE_SUFFIXES = {".jpeg", ".png", ".webp"};
    private static final String[] CDN_HOSTS = {"i.redd.it", "preview.redd.it"};
    private static final long PROBE_BUDGET_NS = TimeUnit.SECONDS.toNanos(4);
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .callTimeout(2, TimeUnit.SECONDS)
            .build();

    private MissingGallerySources() {}

    static void repair(JSONObject post, String userAgent) throws JSONException {
        if (!post.optBoolean("is_gallery")) return;
        JSONObject metadata = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (metadata == null || items == null) return;
        HttpUrl thumbnail = HttpUrl.parse(post.optString("thumbnail"));
        String preferredSuffix = thumbnail != null && "preview.redd.it".equals(thumbnail.host())
                ? suffix(thumbnail.encodedPath()) : null;
        long deadline = System.nanoTime() + PROBE_BUDGET_NS;

        for (int index = 0; index < items.length(); index++) {
            JSONObject item = items.optJSONObject(index);
            String id = item == null ? null : item.optString("media_id");
            if (id == null || !MEDIA_ID.matcher(id).matches()) continue;
            JSONObject media = metadata.optJSONObject(id);
            if (media == null || !"failed".equals(media.optString("status"))) continue;
            JSONObject source = media.optJSONObject("s");
            if (source != null && !source.optString("u").isEmpty()) continue;

            HttpUrl resolved = resolve(id, preferredSuffix, thumbnail, userAgent, index, deadline);
            if (resolved == null) continue;

            JSONObject image = new JSONObject().put("u", resolved.toString());
            media.put("s", image);
            media.put("p", new JSONArray().put(image));
            Log.i(TAG, "recovered gallery image " + (index + 1));
        }
    }

    private static HttpUrl resolve(String id, String preferredSuffix, HttpUrl thumbnail,
                                   String userAgent, int index, long deadline) {
        if (preferredSuffix != null) {
            HttpUrl url = onCdn(id, preferredSuffix, userAgent, index, deadline);
            if (url != null) return url;
        }
        for (String suffix : IMAGE_SUFFIXES) {
            if (suffix.equals(preferredSuffix)) continue;
            HttpUrl url = onCdn(id, suffix, userAgent, index, deadline);
            if (url != null) return url;
        }
        if (preferredSuffix != null && thumbnail != null
                && "preview.redd.it".equals(thumbnail.host())
                && thumbnail.encodedPath().equals("/" + id + preferredSuffix)
                && available(thumbnail, userAgent, index, deadline)) return thumbnail;
        return null;
    }

    private static HttpUrl onCdn(String id, String suffix, String userAgent,
                                 int index, long deadline) {
        for (String host : CDN_HOSTS) {
            HttpUrl url = image(host, id, suffix);
            if (available(url, userAgent, index, deadline)) return url;
        }
        return null;
    }

    private static HttpUrl image(String host, String id, String suffix) {
        return new HttpUrl.Builder().scheme("https").host(host)
                .addPathSegment(id + suffix).build();
    }

    private static String suffix(String path) {
        for (String suffix : IMAGE_SUFFIXES) if (path.endsWith(suffix)) return suffix;
        return null;
    }

    private static boolean available(HttpUrl url, String userAgent, int index, long deadline) {
        if (System.nanoTime() >= deadline) return false;
        Request.Builder request = new Request.Builder().url(url).head();
        if (userAgent != null) request.header("User-Agent", userAgent);
        try (Response response = CLIENT.newCall(request.build()).execute()) {
            String type = response.header("Content-Type", "");
            if (response.isSuccessful() && type.startsWith("image/")) return true;
            Log.w(TAG, "gallery image " + (index + 1) + " on " + url.host()
                    + ": HTTP " + response.code() + ", image=" + type.startsWith("image/"));
            return false;
        } catch (IOException error) {
            Log.w(TAG, "gallery image " + (index + 1) + " on " + url.host()
                    + ": " + error.getClass().getSimpleName());
            return false;
        }
    }
}
