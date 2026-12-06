/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.util.Log;
import androidx.annotation.NonNull;

import app.mix.extension.reddit.ArchiveResponseCache;
import app.morphe.extension.shared.Utils;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@SuppressWarnings("unused")
public final class DeletedContentInterceptor implements Interceptor {
    private static final String MORE_CHILDREN = "/api/morechildren";
    private static final long AUTHOR_SCAN_BYTES = 1L << 20;
    // A deleted account's name field, whatever spacing the JSON uses. Text that only mentions it doesn't match.
    private static final Pattern DELETED_AUTHOR = Pattern.compile("\"author\"\\s*:\\s*\"\\[deleted\\]\"");

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        ArchiveResponseCache.initialize(Utils.getContext());
        // Outermost, so it restores the response Sync finally receives, including ones other
        // interceptors build themselves, such as load-more-comments rebuilt from the thread.
        builder.interceptors().add(0, new DeletedContentInterceptor());
        return builder.addInterceptor(new MediaFallbackInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!UndeleteSettings.undeleteEnabled() || !isReddit(request)) return chain.proceed(request);
        if ("POST".equals(request.method()) && MORE_CHILDREN.equals(request.url().encodedPath())) {
            Response response = chain.proceed(request);
            if (!response.isSuccessful() || response.body() == null) return response;
            String body = response.body().string();
            return jsonResponse(response, DeletedPostRestorer.restoreMoreChildren(body, request.header("User-Agent"),
                    new RestoredAvatars.Lookup(chain, request)));
        }
        if (!"GET".equals(request.method())) return chain.proceed(request);
        String[] segments = request.url().encodedPath().split("/");
        int comments = -1;
        for (int i = 0; i < segments.length; i++) {
            if ("comments".equals(segments[i])) {
                comments = i;
                break;
            }
        }
        if (comments < 0 || comments + 1 >= segments.length) {
            return handleSubreddit(chain, request, segments);
        }
        String id = segments[comments + 1];
        if (id.endsWith(".json")) id = id.substring(0, id.length() - 5);
        Response response = chain.proceed(request);
        String userAgent = request.header("User-Agent");
        if (response.isSuccessful()) {
            String body = response.body().string();
            String restored = DeletedPostRestorer.restore(body, userAgent, new RestoredAvatars.Lookup(chain, request));
            if (!body.equals(restored)) Log.i("MixSync", "Restored direct post " + id);
            return jsonResponse(response, restored);
        }
        if (response.code() != 403 && response.code() != 404 && response.code() != 410) {
            return response;
        }
        String restored = DeletedPostRestorer.restoreMissing(id, userAgent, new RestoredAvatars.Lookup(chain, request));
        if (restored == null) return response;
        Log.i("MixSync", "Recovered missing post " + id + " after HTTP " + response.code());
        response.close();
        return jsonResponse(request, restored);
    }

    private static Response handleSubreddit(Chain chain, Request request, String[] segments)
            throws IOException {
        if (segments.length < 3 || !"r".equals(segments[1])) {
            return restoreAuthors(chain, request);
        }
        String subreddit = segments[2];
        if (subreddit.endsWith(".json")) subreddit = subreddit.substring(0, subreddit.length() - 5);
        if (subreddit.isEmpty() || "mod".equals(subreddit)) return restoreAuthors(chain, request);
        String resource = segments.length > 3 ? segments[3] : "";
        boolean about = "about.json".equals(resource);
        boolean rules = "about".equals(resource) && segments.length > 4
                && "rules.json".equals(segments[4]);
        boolean listing = resource.isEmpty() || ".json".equals(resource)
                || "new.json".equals(resource) || "hot.json".equals(resource)
                || "top.json".equals(resource) || "rising.json".equals(resource)
                || "controversial.json".equals(resource);
        if (!about && !rules && !listing) return restoreAuthors(chain, request);
        Response response = chain.proceed(request);
        String userAgent = request.header("User-Agent");
        if (listing && response.isSuccessful()) {
            String body = response.body().string();
            String feed = "r:" + subreddit.toLowerCase(Locale.ROOT);
            return jsonResponse(response, DeletedPostRestorer.restoreListing(body, feed, userAgent));
        }
        if (response.isSuccessful() || response.code() != 403 && response.code() != 404
                && response.code() != 410) return response;
        try {
            String restored = about ? BannedSubredditRestorer.about(subreddit, userAgent)
                    : rules ? BannedSubredditRestorer.rules(subreddit, userAgent)
                    : BannedSubredditRestorer.posts(request, subreddit, userAgent);
            if (restored == null) return response;
            Log.i("MixSync", "Recovered subreddit " + subreddit + " after HTTP " + response.code());
            response.close();
            return jsonResponse(request, restored);
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit recovery failed for " + subreddit, error);
            return response;
        }
    }

    /** Other post lists, such as the front page, search or saved: only deleted accounts' names. */
    private static Response restoreAuthors(Chain chain, Request request) throws IOException {
        Response response = chain.proceed(request);
        if (!UndeleteSettings.restoreDeletedAuthors()
                || request.url().encodedPath().startsWith("/api/") || !response.isSuccessful()
                || response.body() == null) return response;
        MediaType type = response.body().contentType();
        if (type == null || !"application".equals(type.type()) || !"json".equals(type.subtype()))
            return response;
        ResponseBody sample = response.peekBody(AUTHOR_SCAN_BYTES + 1);
        if (sample.contentLength() <= AUTHOR_SCAN_BYTES && !DELETED_AUTHOR.matcher(sample.string()).find())
            return response;
        String body = response.body().string();
        String restored = DELETED_AUTHOR.matcher(body).find()
                ? DeletedPostRestorer.restoreListing(body, null, request.header("User-Agent")) : body;
        return jsonResponse(response, restored);
    }

    static Response jsonResponse(Response response, String json) {
        MediaType type = response.body().contentType();
        return response.newBuilder().removeHeader("Content-Length")
                .removeHeader("Content-Encoding")
                .body(ResponseBody.create(json, type == null ? MediaType.get("application/json") : type))
                .build();
    }

    static Response jsonResponse(Request request, String json) {
        return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1)
                .code(200).message("OK").header("Content-Type", "application/json")
                .body(ResponseBody.create(json, MediaType.get("application/json"))).build();
    }

    private static boolean isReddit(Request request) {
        String host = request.url().host();
        return "oauth.reddit.com".equals(host) || "www.reddit.com".equals(host);
    }
}
