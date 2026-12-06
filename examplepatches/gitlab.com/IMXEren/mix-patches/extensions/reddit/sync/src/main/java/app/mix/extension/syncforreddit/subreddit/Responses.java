/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.util.Log;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

final class Responses {
    static final MediaType JSON = MediaType.get("application/json");

    private Responses() {
    }

    /**
     * The body of another API path, requested like the intercepted request (same account and
     * headers) but uncached; null when Reddit does not answer it.
     */
    static String get(Interceptor.Chain chain, Request request, String path, String query)
            throws IOException {
        HttpUrl url = request.url().newBuilder().encodedPath(path).query(query).build();
        Request lookup = request.newBuilder().url(url)
                .removeHeader("If-None-Match")
                .removeHeader("If-Modified-Since")
                .build();
        try (Response response = chain.proceed(lookup)) {
            if (!response.isSuccessful() || response.body() == null) {
                Log.w("MixSync", "Subreddit lookup failed: HTTP " + response.code());
                return null;
            }
            return response.body().string();
        }
    }

    /** The response with a new body, for one whose body was already read. */
    static Response replace(Response response, String body) {
        MediaType type = response.body() == null ? null : response.body().contentType();
        return response.newBuilder().removeHeader("Content-Length").removeHeader("Content-Encoding")
                .body(ResponseBody.create(body, type == null ? JSON : type))
                .build();
    }
}
