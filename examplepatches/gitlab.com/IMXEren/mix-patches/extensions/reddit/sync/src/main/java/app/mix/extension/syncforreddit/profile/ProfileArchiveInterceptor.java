/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.profile;

import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;

import app.mix.extension.reddit.ArcticShiftApi;
import app.mix.extension.reddit.ArcticShiftRateLimit;
import app.mix.extension.reddit.ArchiveResponseCache;
import app.mix.extension.reddit.Diagnostics;
import app.morphe.extension.shared.Utils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class ProfileArchiveInterceptor implements Interceptor {
    private static final String LOG_TAG = "MixProfileFeed";
    /** Arctic Shift answers 422 when it is briefly overloaded. */
    private static final int HTTP_OVERLOADED = 422;
    private static final int FIRST_RETRY_MS = 1000;
    private static final int LAST_RETRY_MS = 4000;
    /** More than a listing without rows takes, and cut short anything with rows isn't valid. */
    private static final int EMPTY_LISTING_BYTES = 1024;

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
        Uri uri = Uri.parse(url);
        String section = ProfileFeedMerger.nativeSection(uri);
        if (section != null) return nativeSection(chain, uri.getPathSegments().get(1), section);
        if (!ProfileFeedMerger.isProfileArchiveRequest(url)) {
            return chain.proceed(request);
        }
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        if (HiddenFeed.isUrl(url)) return hiddenListing(request, url);
        byte[] cached = ArchiveResponseCache.RESPONSES.get(url);
        if (cached != null) {
            Log.d("MixSync", "Profile archive cache hit: " + request.url().encodedPath());
            Diagnostics.traceElapsed(LOG_TAG, "profile archive cache", started);
            return listing(request, cached);
        }
        Response response;
        try {
            response = chain.proceed(request);
        } catch (IOException error) {
            return fallbackOrThrow(chain, error);
        }
        int retries = 0;
        for (int delay = FIRST_RETRY_MS; response.code() == HTTP_OVERLOADED && delay <= LAST_RETRY_MS; delay *= 2) {
            response.close();
            try {
                Thread.sleep(delay);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException("Profile archive retry interrupted", interrupted);
            }
            retries++;
            try {
                response = chain.proceed(request);
            } catch (IOException error) {
                return fallbackOrThrow(chain, error);
            }
        }
        if (started != 0) Diagnostics.trace(LOG_TAG, "profile archive status=" + response.code()
                + " retries=" + retries + " ms=" + (SystemClock.elapsedRealtime() - started));
        if (response.isSuccessful()) {
            if (response.body() == null) return response;
            byte[] body;
            try {
                body = response.body().bytes();
            } catch (IOException error) {
                response.close();
                return fallbackOrThrow(chain, error);
            }
            response.close();
            ArchiveResponseCache.RESPONSES.put(url, body);
            return response.newBuilder().body(ResponseBody.create(body,
                    MediaType.get("application/json"))).build();
        }
        ArcticShiftRateLimit.observe(url, response.code(),
                response.header("X-RateLimit-Reset"), response.header("X-RateLimit-Reset-At"));
        Log.w("MixSync", "Profile archive HTTP " + response.code() + " at "
                + request.url().encodedPath());
        ArcticShiftApi.notifyFailure(response.code(), false);
        int nativeStatus = ProfileFeedMerger.nativeStatus(url);
        if (nativeStatus == ProfileFeedMerger.NATIVE_NOT_ASKED) return response;
        Diagnostics.trace(LOG_TAG, "profile archive status=" + response.code() + " native=" + nativeStatus);
        response.close();
        return nativeResult(request, nativeStatus);
    }

    private static Response fallbackOrThrow(Chain chain, IOException error) throws IOException {
        if (chain.call().isCanceled()) throw error;
        ArcticShiftApi.notifyUnavailable(false);
        Request request = chain.request();
        int nativeStatus = ProfileFeedMerger.nativeStatus(request.url().toString());
        if (nativeStatus == ProfileFeedMerger.NATIVE_NOT_ASKED) throw error;
        Diagnostics.trace(LOG_TAG, "profile archive error=" + error.getClass().getSimpleName()
                + " native=" + nativeStatus);
        return nativeResult(request, nativeStatus);
    }

    /** The archive failure was already shown, so what Sync receives is Reddit's own result. */
    private static Response nativeResult(Request request, int nativeStatus) throws IOException {
        if (nativeStatus == ProfileFeedMerger.NATIVE_UNREACHABLE) {
            throw new IOException("Reddit profile request failed");
        }
        Response listing = listing(request, ProfileFeedMerger.FAILED_ARCHIVE_BODY
                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return nativeStatus == ProfileFeedMerger.NATIVE_LOADED ? listing : listing.newBuilder()
                .code(nativeStatus).header(ArcticShiftRateLimit.NATIVE_HEADER, "1").build();
    }

    /** Reddit's own page. The archive is asked at the same time, and used only if Reddit has nothing to show. */
    private static Response nativeSection(Chain chain, String name, String section) throws IOException {
        Request request = chain.request();
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        HiddenFeed archived = HiddenFeed.prepare(name, section);
        Response response = null;
        IOException failure = null;
        try {
            response = chain.proceed(request);
            if (!isMissing(response)) return response;
        } catch (IOException error) {
            if (chain.call().isCanceled()) throw error;
            failure = error;
        }
        int status = response == null ? ProfileFeedMerger.NATIVE_UNREACHABLE : response.code();
        long step = Diagnostics.traceElapsed(LOG_TAG, "profile native missing status=" + status, started);
        String rows = archived.instead(section, status == 200 || status == 403 || status == 404);
        Diagnostics.traceElapsed(LOG_TAG, "profile archive instead=" + (rows != null), step);
        if (rows == null) {
            if (failure != null) throw failure;
            return response;
        }
        if (response != null) response.close();
        return listing(request, rows.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Whether Reddit has no rows or failed. Sync handles a rejected token itself, the web session a block page. */
    private static boolean isMissing(Response response) throws IOException {
        int status = response.code();
        if (status == 403) {
            String type = response.header("Content-Type");
            return type != null && type.startsWith("application/json");
        }
        if (!response.isSuccessful()) return status == 404 || status == 429 || status >= 500;
        try {
            return new JSONObject(response.peekBody(EMPTY_LISTING_BYTES).string())
                    .getJSONObject("data").getJSONArray("children").length() == 0;
        } catch (JSONException longer) {
            return false;
        }
    }

    private static Response hiddenListing(Request request, String url) throws IOException {
        try {
            return listing(request, HiddenFeed.load(url).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (HiddenFeed.Unavailable error) {
            return emptyListing(request).newBuilder().code(error.status)
                    .header(ArcticShiftRateLimit.NATIVE_HEADER, "1").build();
        }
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
