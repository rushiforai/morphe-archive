/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Adds the website's weekly visitor and contribution counts to a subreddit's about response. */
@SuppressWarnings("unused")
public final class WeeklyStatsInterceptor implements Interceptor {
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new WeeklyStatsInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String subreddit = SubredditPage.subreddit(request, "about.json");
        if (subreddit == null) return chain.proceed(request);
        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) return response;
        String body = response.body().string();
        SubredditPage page = SubredditPage.get(subreddit);
        if (page == null || page.visitors < 0 || page.contributions < 0) {
            return Responses.replace(response, body);
        }
        try {
            JSONObject about = new JSONObject(body);
            JSONObject data = about.optJSONObject("data");
            if (data == null) return Responses.replace(response, body);
            data.put("accounts_active", WeeklyStats.pack(page.visitors, page.contributions));
            return Responses.replace(response, about.toString());
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit weekly counts failed for " + subreddit, error);
            return Responses.replace(response, body);
        }
    }
}
