/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.os.SystemClock;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.web.RedditWeb;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Requests a subreddit's posts together with its about response. Sync asks for the posts only after
 * checking that response, and is then handed the request already under way.
 */
@SuppressWarnings("unused")
public final class PostsPreload implements Interceptor {
    private static final String LOG_TAG = "MixPostsPreload";
    private static final long MAX_AGE_MS = 30_000;
    private static final ExecutorService LOADER = Executors.newCachedThreadPool();
    private static volatile OkHttpClient client;
    private static volatile String expected;
    private static Preload current;

    /** Added after every other interceptor, which then treat the preloaded response as Reddit's own. */
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new PostsPreload());
    }

    /** Shares the app's connections and timeouts, without its interceptors. */
    public static void setClient(OkHttpClient value) {
        OkHttpClient.Builder builder = value.newBuilder();
        builder.interceptors().clear();
        client = builder.build();
    }

    /** Called with the posts address Sync will request once the about response it is starting allows it. */
    public static void expect(String url) {
        expected = url;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if ("GET".equals(request.method()) && RedditWeb.OAUTH_HOST.equals(request.url().host())) {
            List<String> path = request.url().pathSegments();
            if (path.size() == 3 && "r".equals(path.get(0)) && "about.json".equals(path.get(2))) {
                start(request, path.get(1));
            } else {
                Preload preload = take(request);
                Response response = preload == null ? null : preload.response(request);
                if (response != null) return response;
            }
        }
        return chain.proceed(request);
    }

    private static void start(Request about, String subreddit) {
        String address = expected;
        expected = null;
        HttpUrl url = address == null ? null : HttpUrl.parse(address);
        if (url == null || client == null || !RedditWeb.OAUTH_HOST.equals(url.host())) return;
        List<String> path = url.pathSegments();
        if (path.size() != 3 || !"r".equals(path.get(0)) || !subreddit.equalsIgnoreCase(path.get(1))) return;
        Preload preload = new Preload(about.newBuilder().url(url)
                .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build());
        synchronized (PostsPreload.class) {
            current = preload;
        }
        LOADER.execute(preload.task);
    }

    /** The preload for exactly this request. Each one is used once, so refreshing loads anew. */
    private static synchronized Preload take(Request request) {
        Preload preload = current;
        if (preload == null || !preload.matches(request)) return null;
        current = null;
        return preload;
    }

    private static final class Preload {
        final FutureTask<Loaded> task;
        private final HttpUrl url;
        private final String authorization;
        private final long startedAt = SystemClock.elapsedRealtime();

        Preload(Request request) {
            url = request.url();
            authorization = request.header("Authorization");
            task = new FutureTask<>(() -> {
                try (Response response = client.newCall(request).execute()) {
                    ResponseBody body = response.body();
                    return new Loaded(response, body == null ? null
                            : ResponseBody.create(body.bytes(), body.contentType()));
                }
            });
        }

        boolean matches(Request request) {
            return url.equals(request.url()) && authorization != null
                    && authorization.equals(request.header("Authorization"))
                    && SystemClock.elapsedRealtime() - startedAt < MAX_AGE_MS;
        }

        private void trace(String outcome, boolean finished, long asked) {
            if (!Diagnostics.tracing()) return;
            Diagnostics.trace(LOG_TAG, "preload=" + outcome + " finished=" + finished + " headStartMs="
                    + (asked - startedAt) + " waitMs=" + (SystemClock.elapsedRealtime() - asked));
        }

        /** The preloaded response, or null if it already failed and Sync's own request should go ahead. */
        Response response(Request request) throws IOException {
            boolean finished = task.isDone();
            long asked = SystemClock.elapsedRealtime();
            try {
                Loaded loaded = task.get();
                trace("used status=" + loaded.response.code(), finished, asked);
                return loaded.response.newBuilder().request(request).body(loaded.body).build();
            } catch (ExecutionException error) {
                Throwable cause = error.getCause();
                trace("failed error=" + (cause == null ? "none" : cause.getClass().getSimpleName()), finished, asked);
                if (finished) return null;
                throw error.getCause() instanceof IOException ? (IOException) error.getCause() : new IOException(error);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException(error);
            }
        }
    }

    private static final class Loaded {
        final Response response;
        final ResponseBody body;

        Loaded(Response response, ResponseBody body) {
            this.response = response;
            this.body = body;
        }
    }
}
