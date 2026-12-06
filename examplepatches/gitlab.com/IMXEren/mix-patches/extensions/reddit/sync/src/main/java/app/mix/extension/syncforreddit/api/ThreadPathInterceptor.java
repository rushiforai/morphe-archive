/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.api;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * For some subreddits the API redirects /r/<name>/comments/... to a subreddit search, while
 * /comments/... still answers with the thread. Only redirected requests are retried, so custom
 * feed threads, answered before they reach Reddit, keep their path.
 */
@SuppressWarnings("unused")
public final class ThreadPathInterceptor implements Interceptor {
    private static final String HOST = "oauth.reddit.com";
    private static final Pattern THREAD = Pattern.compile("/r/\\w+(/comments/[a-z0-9]+(?:/.*)?)");
    private static final String SEARCH_PATH = "/subreddits/search";

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new ThreadPathInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Matcher thread = THREAD.matcher(request.url().encodedPath());
        if (!"GET".equals(request.method()) || !HOST.equals(request.url().host()) || !thread.matches()) {
            return chain.proceed(request);
        }
        Response response = chain.proceed(request);
        if (response.priorResponse() == null
                || !response.request().url().encodedPath().startsWith(SEARCH_PATH)) return response;
        response.close();
        return chain.proceed(request.newBuilder()
                .url(request.url().newBuilder().encodedPath(thread.group(1)).build()).build());
    }
}
