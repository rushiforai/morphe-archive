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
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Moves a subreddit's pinned posts from its feed into {@link HighlightsRow}, whichever sort is used. */
@SuppressWarnings("unused")
public final class HighlightsInterceptor implements Interceptor {
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        SubredditPage.highlightsShown = true;
        return builder.addInterceptor(new HighlightsInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String subreddit = SubredditPage.openedBy(request);
        Response response = chain.proceed(request);
        if (subreddit == null || request.url().encodedPath().endsWith("/about.json")
                || !response.isSuccessful() || response.body() == null) return response;
        String body = response.body().string();
        try {
            JSONObject listing = new JSONObject(body);
            JSONObject data = listing.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children == null) return Responses.replace(response, body);
            List<Highlight> pinned = new ArrayList<>();
            JSONArray others = new JSONArray();
            for (int i = 0; i < children.length(); i++) {
                JSONObject post = children.getJSONObject(i).optJSONObject("data");
                if (post != null && post.optBoolean("stickied")) pinned.add(new Highlight(post));
                else others.put(children.get(i));
            }
            // Sync reads an empty first page as an error.
            if (others.length() == 0) pinned.clear();
            Highlights.pin(subreddit, pinned);
            if (pinned.isEmpty()) return Responses.replace(response, body);
            data.put("children", others);
            return Responses.replace(response, listing.toString());
        } catch (JSONException error) {
            Log.w("MixSync", "Subreddit highlights failed: " + error.getClass().getSimpleName());
            return Responses.replace(response, body);
        }
    }
}
