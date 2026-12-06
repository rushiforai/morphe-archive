/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.cache;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Answers Glide's image requests from the files {@link MediaCache} already downloaded. */
@SuppressWarnings("unused")
public final class CachedMediaInterceptor implements Interceptor {
    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new CachedMediaInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!"GET".equals(request.method())) return chain.proceed(request);
        File file = MediaCache.cached(request.url().toString());
        String type = file == null ? null : MediaCache.type(file);
        MediaType mediaType = type == null ? null : MediaType.parse(type);
        if (mediaType == null || !"image".equals(mediaType.type())) return chain.proceed(request);
        byte[] bytes = MediaCache.read(file);
        if (bytes == null) return chain.proceed(request);
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").header("Content-Type", type)
                .body(ResponseBody.create(bytes, mediaType)).build();
    }
}
