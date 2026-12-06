/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.providers;

import android.net.Uri;

import org.json.JSONObject;

import java.util.Locale;

import app.mix.extension.shared.fixes.redgifs.BaseFixRedgifsApiPatch;
import okhttp3.OkHttpClient;

public final class RedgifsMedia extends BaseFixRedgifsApiPatch {
    static {
        INSTANCE = new RedgifsMedia();
    }

    private RedgifsMedia() {
    }

    public String getDefaultUserAgent() {
        return "";
    }

    public static OkHttpClient install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(INSTANCE).build();
    }

    public static boolean matches(String link) {
        Uri uri = Uri.parse(link);
        return "https".equals(uri.getScheme()) && ("redgifs.com".equals(uri.getHost())
                || "www.redgifs.com".equals(uri.getHost()));
    }

    public static String id(String link) {
        return extractGifId(link);
    }

    public static String extractGifId(String url) {
        if (url == null) return null;
        try {
            int queryStart = url.indexOf('?');
            if (queryStart >= 0) url = url.substring(0, queryStart);
            int fragmentStart = url.indexOf('#');
            if (fragmentStart >= 0) url = url.substring(0, fragmentStart);
            if (url.endsWith("/")) url = url.substring(0, url.length() - 1);
            String id = url.substring(url.lastIndexOf('/') + 1);
            id = id.replace(".gif", "").replace(".mp4", "").replace(".webm", "")
                    .replace("-mobile", "").replace("-size_restricted", "")
                    .replace("-max-1mb-poster", "");
            if (id.contains("-")) id = id.split("-")[0];
            return id.toLowerCase(Locale.ROOT);
        } catch (Exception ignored) {
            return null;
        }
    }


    public static JSONObject embed(JSONObject post) {
        JSONObject media = post.optJSONObject("secure_media");
        if (media == null) media = post.optJSONObject("media");
        return media == null ? null : media.optJSONObject("oembed");
    }
}
