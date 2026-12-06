/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Puts a subreddit's community highlights atop the first page of its hot feed, as pinned posts. */
@SuppressWarnings("unused")
public final class HighlightsInterceptor implements Interceptor {
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new HighlightsInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String subreddit = SubredditPage.subreddit(request, "hot.json");
        if (subreddit == null || request.url().queryParameter("after") != null) {
            return chain.proceed(request);
        }
        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) return response;
        String body = response.body().string();
        SubredditPage page = SubredditPage.get(subreddit);
        if (page == null || page.highlights.isEmpty()) return Responses.replace(response, body);
        try {
            JSONObject listing = new JSONObject(body);
            JSONObject data = listing.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children == null) return Responses.replace(response, body);
            Map<String, JSONObject> posts = new LinkedHashMap<>();
            for (int i = 0; i < children.length(); i++) {
                JSONObject child = children.optJSONObject(i);
                JSONObject post = child == null ? null : child.optJSONObject("data");
                if (post != null) posts.put(post.optString("id"), child);
            }
            JSONArray ordered = new JSONArray();
            for (String id : page.highlights) {
                JSONObject child = posts.remove(id);
                if (child == null) child = post(chain, request, id);
                if (child == null) continue;
                child.getJSONObject("data").put("stickied", true);
                ordered.put(child);
            }
            for (JSONObject child : posts.values()) ordered.put(child);
            data.put("children", ordered);
            return Responses.replace(response, listing.toString());
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit highlights failed for " + subreddit, error);
            return Responses.replace(response, body);
        }
    }

    /** A highlight outside the feed's first page, read the way the post's own page reads it. */
    private static JSONObject post(Chain chain, Request request, String id) throws Exception {
        String thread = Responses.get(chain, request, "/comments/" + id + ".json", "limit=1");
        return thread == null ? null : new JSONArray(thread).getJSONObject(0)
                .getJSONObject("data").getJSONArray("children").optJSONObject(0);
    }
}
