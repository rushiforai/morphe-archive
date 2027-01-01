/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import androidx.annotation.NonNull;

import app.mix.extension.reddit.ArchiveResponseCache;
import app.mix.extension.reddit.ArcticShiftApi;
import app.morphe.extension.shared.Utils;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Sync's Restore Comment request has no error listener, so its failures are reported here. */
@SuppressWarnings("unused")
public final class RestoreCommentInterceptor implements Interceptor {
    private static final String PATH = "/api/comments/ids";

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        ArchiveResponseCache.initialize(Utils.getContext());
        return builder.addInterceptor(new RestoreCommentInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!PATH.equals(request.url().encodedPath())
                || !ArcticShiftApi.isArchiveUrl(request.url().toString())) {
            return chain.proceed(request);
        }
        try {
            Response response = chain.proceed(request);
            ArcticShiftApi.notifyFailure(response.code(), true);
            return response;
        } catch (IOException error) {
            if (!chain.call().isCanceled()) ArcticShiftApi.notifyUnavailable(true);
            throw error;
        }
    }
}
