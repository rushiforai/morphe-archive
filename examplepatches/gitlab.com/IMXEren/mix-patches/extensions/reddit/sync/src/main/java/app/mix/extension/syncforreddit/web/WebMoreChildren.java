/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.util.JsonReader;
import android.util.JsonToken;
import android.util.Log;

import app.mix.extension.reddit.Diagnostics;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.FormBody;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers Sync's blocked load-more with the web session: /api/morechildren.json accepts its
 * cookies and modhash, without the app's bearer, and returns the usual comment objects.
 */
final class WebMoreChildren {
    private static final String TAG = "MixWebSession";
    private static final String TRACE = "MixSyncLoadMore";
    private static final String PATH = "/api/morechildren";
    private static final String URL = RedditWeb.OAUTH_BASE + PATH + ".json";
    private static final String ME = RedditWeb.OAUTH_BASE + "/api/me.json";

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(false)
            .build();
    private static byte[] modhashSession;
    private static String cachedModhash;
    private static final ExecutorService PREPARE = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean PREPARING = new AtomicBoolean();

    /**
     * Runs the account check and modhash fetch when a thread opens, so its first load-more
     * doesn't wait for them. Both are cached for later requests.
     */
    static void prepare(Request thread) {
        if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "prepare requested bearer=" + (thread.header("Authorization") != null));
        if (thread.header("Authorization") == null || !PREPARING.compareAndSet(false, true)) return;
        PREPARE.execute(() -> {
            long started = android.os.SystemClock.elapsedRealtime();
            try {
                String cookies = WebSessionIdentity.verifiedCookies(
                        request -> CLIENT.newCall(request).execute(), thread);
                if (cookies != null) modhash(session(cookies), cookies, thread.header("User-Agent"));
                if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "prepared ms=" + (android.os.SystemClock.elapsedRealtime() - started)
                        + " ok=" + (cookies != null));
            } catch (IOException | RuntimeException error) {
                Log.w(TAG, "web session load-more preparation failed: " + error.getClass().getSimpleName());
            } finally {
                PREPARING.set(false);
            }
        });
    }

    static Response handle(Interceptor.Chain chain, Request request, String form) throws IOException {
        if (!PATH.equals(request.url().encodedPath()) || form == null) return null;
        String link = RequestForms.param(form, "link_id");
        String children = RequestForms.param(form, "children");
        if (link == null || children == null) return null;
        // No website login: wait for automatic sign-in, or fail at once without a per-tap identity request.
        if (!WebSessionHealth.ensureSignedIn()) return null;
        String cookies;
        long started = android.os.SystemClock.elapsedRealtime();
        try {
            cookies = WebSessionIdentity.verifiedCookies(chain, request);
            if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "identity ms=" + (android.os.SystemClock.elapsedRealtime() - started)
                    + " ok=" + (cookies != null));
        } catch (IOException error) {
            Log.w(TAG, "web session identity check failed: " + error.getClass().getSimpleName());
            return null;
        }
        if (cookies == null) return null;
        String userAgent = request.header("User-Agent");
        String session = session(cookies);
        long step = android.os.SystemClock.elapsedRealtime();
        String modhash = modhash(session, cookies, userAgent);
        if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "modhash ms=" + (android.os.SystemClock.elapsedRealtime() - step)
                + " ok=" + (modhash != null));
        if (modhash == null) {
            recheck(chain, request);
            return null;
        }
        long posted = android.os.SystemClock.elapsedRealtime();
        FormBody.Builder body = new FormBody.Builder()
                .add("api_type", "json").add("raw_json", "1").add("uh", modhash)
                .add("link_id", link).add("children", children);
        for (String name : new String[]{"sort", "limit_children", "depth", "id"}) {
            String value = RequestForms.param(form, name);
            if (value != null) body.add(name, value);
        }
        // Sync's query asks for profile pictures (profile_img) and media, which the replay must keep.
        String query = request.url().encodedQuery();
        String url = query == null ? URL : URL + "?" + query;
        try (Response response = CLIENT.newCall(cookieRequest(url, cookies, userAgent).post(body.build()).build()).execute()) {
            String text = response.body() == null ? null : response.body().string();
            if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "post ms=" + (android.os.SystemClock.elapsedRealtime() - posted)
                    + " code=" + response.code() + " bytes=" + (text == null ? 0 : text.length()));
            if (!response.isSuccessful() || !hasThings(text)) {
                Log.w(TAG, "web session morechildren failed: HTTP " + response.code());
                if (response.code() == 403) clearModhash(session);
                if (response.code() != 429) recheck(chain, request);
                return null;
            }
            return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                    .code(200).message("WebSession").header("Content-Type", "application/json")
                    .body(ResponseBody.create(text, MediaType.get("application/json"))).build();
        } catch (IOException error) {
            Log.w(TAG, "web session morechildren unavailable: " + error.getClass().getSimpleName());
            return null;
        }
    }

    /** The cached identity can predate the session's expiry, so verifying again reports a rejected one. */
    private static void recheck(Interceptor.Chain chain, Request request) {
        WebSessionIdentity.forget();
        try {
            WebSessionIdentity.verifiedCookies(chain, request);
        } catch (IOException error) {
            Log.w(TAG, "web session recheck failed: " + error.getClass().getSimpleName());
        }
    }
    private static boolean hasThings(String text) {
        if (text == null) return false;
        try (JsonReader reader = new JsonReader(new StringReader(text))) {
            reader.beginObject();
            while (reader.hasNext()) {
                if (!"json".equals(reader.nextName()) || reader.peek() != JsonToken.BEGIN_OBJECT) {
                    reader.skipValue();
                    continue;
                }
                reader.beginObject();
                while (reader.hasNext()) {
                    if (!"data".equals(reader.nextName()) || reader.peek() != JsonToken.BEGIN_OBJECT) {
                        reader.skipValue();
                        continue;
                    }
                    reader.beginObject();
                    while (reader.hasNext()) {
                        if ("things".equals(reader.nextName())
                                && reader.peek() == JsonToken.BEGIN_ARRAY) return true;
                        reader.skipValue();
                    }
                    return false;
                }
                return false;
            }
        } catch (IOException | IllegalStateException error) {
            return false;
        }
        return false;
    }

    private static Request.Builder cookieRequest(String url, String cookies, String userAgent) {
        return new Request.Builder().url(url).header("Cookie", cookies)
                .header("User-Agent", userAgent == null ? "" : userAgent);
    }

    private static String session(String cookies) {
        for (String item : cookies.split(";")) {
            String cookie = item.trim();
            if (cookie.startsWith("reddit_session=")) return cookie;
        }
        return cookies;
    }

    private static synchronized String modhash(String session, String cookies, String userAgent) {
        byte[] key = fingerprint(session);
        if (Arrays.equals(key, modhashSession)) return cachedModhash;
        modhashSession = null;
        cachedModhash = null;
        try (Response response = CLIENT.newCall(cookieRequest(ME, cookies, userAgent).get().build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) return null;
            JSONObject data = new JSONObject(response.body().string()).optJSONObject("data");
            String modhash = data == null ? "" : data.optString("modhash");
            if (modhash.isEmpty()) return null;
            modhashSession = key;
            cachedModhash = modhash;
            return modhash;
        } catch (IOException | JSONException error) {
            Log.w(TAG, "web session modhash failed: " + error.getClass().getSimpleName());
            return null;
        }
    }

    private static synchronized void clearModhash(String session) {
        if (Arrays.equals(fingerprint(session), modhashSession)) {
            modhashSession = null;
            cachedModhash = null;
        }
    }

    private static byte[] fingerprint(String session) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(session.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
