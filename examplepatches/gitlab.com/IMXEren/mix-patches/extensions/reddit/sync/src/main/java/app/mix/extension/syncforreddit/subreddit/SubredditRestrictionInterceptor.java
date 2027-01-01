/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.subreddit;

import android.text.Html;
import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.web.RedditWeb;
import app.mix.extension.syncforreddit.web.WebPages;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Reddit's API answers a subreddit blocked in the reader's country with a bare server error. Its website
 * names the reason, which is attached to that error for {@link SubredditRestrictionView}.
 */
@SuppressWarnings("unused")
public final class SubredditRestrictionInterceptor implements Interceptor {
    static final String TITLE = "mix_restriction_title";
    static final String REASON = "mix_restriction_reason";

    private static final String LOG_TAG = "MixRestriction";
    private static final String MARKER = "data-testid=\"unavailable-subreddit-message\">";

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new SubredditRestrictionInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        if (response.code() < 500 || !"GET".equals(request.method())
                || !RedditWeb.OAUTH_HOST.equals(request.url().host())) return response;
        List<String> path = request.url().pathSegments();
        if (path.size() != 3 || !"r".equals(path.get(0)) || !"about.json".equals(path.get(2))) return response;
        try {
            String restriction = restriction(WebPages.get(request, "/r/" + path.get(1) + "/"));
            Diagnostics.trace(LOG_TAG, "subreddit status=" + response.code() + " restricted=" + (restriction != null));
            if (restriction == null) return response;
            response.close();
            return Responses.replace(response, restriction);
        } catch (IOException | JSONException error) {
            Log.w(LOG_TAG, "Could not read why a subreddit is unavailable: " + error.getClass().getSimpleName());
            return response;
        }
    }

    static String restriction(String page) throws JSONException {
        int marker = page == null ? -1 : page.indexOf(MARKER);
        int heading = marker < 0 ? -1 : page.lastIndexOf("role=\"heading\"", marker);
        int end = heading < 0 ? -1 : page.indexOf("<back-to-reddit", marker);
        if (end < 0) return null;
        String title = text(page.substring(page.indexOf('>', heading) + 1, page.indexOf("</div>", heading)));
        if (title.isEmpty()) return null;
        return new JSONObject().put(TITLE, title)
                .put(REASON, text(page.substring(marker + MARKER.length(), end))).toString();
    }

    @SuppressWarnings("deprecation")
    private static String text(String html) {
        return Html.fromHtml(html).toString().trim();
    }
}
