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

import java.io.IOException;
import java.io.StringReader;

import okhttp3.FormBody;
import okhttp3.Interceptor;
import okhttp3.MediaType;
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

    static Response handle(Interceptor.Chain chain, Request request, String form) throws IOException {
        if (!PATH.equals(request.url().encodedPath()) || form == null) return null;
        String link = RequestForms.param(form, "link_id");
        String children = RequestForms.param(form, "children");
        if (link == null || children == null) return null;
        // No website login: wait for automatic sign-in, or fail at once without a per-tap identity request.
        if (!WebSessionHealth.ensureSignedIn()) return null;
        long started = android.os.SystemClock.elapsedRealtime();
        WebSessionPreparation.Verified prepared;
        try {
            prepared = WebSessionPreparation.getWithModhash(request, chain::proceed);
        } catch (IOException error) {
            Log.w(TAG, "web session identity check failed: " + error.getClass().getSimpleName());
            return null;
        }
        if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "session ms=" + (android.os.SystemClock.elapsedRealtime() - started)
                + " ok=" + (prepared != null));
        if (prepared == null || !prepared.current()) {
            WebSessionHealth.suspect();
            return null;
        }
        String cookies = prepared.cookies();
        String userAgent = request.header("User-Agent");
        long posted = android.os.SystemClock.elapsedRealtime();
        FormBody.Builder body = new FormBody.Builder()
                .add("api_type", "json").add("raw_json", "1").add("uh", prepared.modhash)
                .add("link_id", link).add("children", children);
        for (String name : new String[]{"sort", "limit_children", "depth", "id"}) {
            String value = RequestForms.param(form, name);
            if (value != null) body.add(name, value);
        }
        // Sync's query asks for profile pictures (profile_img) and media, which the replay must keep.
        String query = request.url().encodedQuery();
        String url = query == null ? URL : URL + "?" + query;
        Request post = WebSessionPreparation.cookieRequest(url, cookies, userAgent).post(body.build()).build();
        try (Response response = WebSessionPreparation.COOKIE_CLIENT.newCall(post).execute()) {
            String text = response.body() == null ? null : response.body().string();
            if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "post ms=" + (android.os.SystemClock.elapsedRealtime() - posted)
                    + " code=" + response.code() + " bytes=" + (text == null ? 0 : text.length()));
            if (!response.isSuccessful() || !hasThings(text)) {
                Log.w(TAG, "web session morechildren failed: HTTP " + response.code());
                if (response.code() == 401 || response.code() == 403) WebSessionPreparation.invalidate(prepared);
                if (response.code() != 429) WebSessionHealth.suspect();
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
}
