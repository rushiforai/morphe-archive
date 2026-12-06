/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.profile;

import android.util.Log;

import androidx.annotation.NonNull;

import app.mix.extension.reddit.ArcticShiftRateLimit;
import app.mix.extension.reddit.ArchiveResponseCache;
import app.morphe.extension.shared.Utils;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class ProfileArchiveInterceptor implements Interceptor {
    /** Arctic Shift answers 422 when it is briefly overloaded. */
    private static final int HTTP_OVERLOADED = 422;
    private static final int FIRST_RETRY_MS = 1000;
    private static final int LAST_RETRY_MS = 4000;

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        ArchiveResponseCache.initialize(Utils.getContext());
        return builder.addInterceptor(new ProfileArchiveInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (ProfileFeedMerger.isBufferedArchiveRequest(url)) {
            return emptyListing(request);
        }
        if (!ProfileFeedMerger.isProfileArchiveRequest(url)) {
            return chain.proceed(request);
        }
        byte[] cached = ArchiveResponseCache.RESPONSES.get(url);
        if (cached != null) {
            Log.d("MixSync", "Profile archive cache hit: " + request.url().encodedPath());
            return listing(request, cached);
        }
        Response response = chain.proceed(request);
        for (int delay = FIRST_RETRY_MS; response.code() == HTTP_OVERLOADED && delay <= LAST_RETRY_MS; delay *= 2) {
            response.close();
            try {
                Thread.sleep(delay);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException("Profile archive retry interrupted", interrupted);
            }
            response = chain.proceed(request);
        }
        if (response.isSuccessful()) {
            if (response.body() == null) return response;
            byte[] body = response.body().bytes();
            response.close();
            ArchiveResponseCache.RESPONSES.put(url, body);
            return response.newBuilder().body(ResponseBody.create(body,
                    MediaType.get("application/json"))).build();
        }
        ArcticShiftRateLimit.observe(url, response.code(),
                response.header("X-RateLimit-Reset"), response.header("X-RateLimit-Reset-At"));
        Log.w("MixSync", "Profile archive HTTP " + response.code() + " at "
                + request.url().encodedPath());
        return response;
    }

    private static Response emptyListing(Request request) {
        return listing(request, "{\"data\":[]}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static Response listing(Request request, byte[] body) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").header("Cache-Control", "no-store")
                .body(ResponseBody.create(body, MediaType.get("application/json"))).build();
    }
}
