/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.chat.ui.ChatInboxItems;
import app.mix.extension.syncforreddit.web.InboxRequests;
import app.mix.extension.syncforreddit.web.WebSessionFallbackInterceptor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Leaves person-to-person messages out of Sync's Inbox without interrupting its pagination. */
@SuppressWarnings("unused")
public final class InboxInterceptor implements Interceptor {
    private static final String LOG_TAG = "MixInbox";
    private static final int PAGE_SIZE = 25;

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new InboxInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (InboxRequests.isHandled(request)) return chain.proceed(request);
        if (!InboxRequests.isListing(request)) return proceed(chain, request, false, 0);
        boolean trace = Diagnostics.tracing() && request.url().queryParameter("mark") == null;
        long started = trace ? SystemClock.elapsedRealtime() : 0;
        int page = 1;
        Response response = InboxRequests.tryRace(chain);
        if (response == null) response = proceed(chain, request, trace, page);

        if (response.code() != 200 || response.body() == null) return response;

        JSONArray kept = new JSONArray();
        Set<String> cursors = new HashSet<>();
        for (;;) {
            ResponseBody body = response.body();
            MediaType type = body.contentType();
            String raw = body.string();
            try {
                JSONObject listing = new JSONObject(raw);
                JSONObject data = listing.optJSONObject("data");
                JSONArray children = data == null ? null : data.optJSONArray("children");
                if (children == null) return response.newBuilder().body(ResponseBody.create(raw, type)).build();
                int before = kept.length();
                for (int i = 0; i < children.length(); i++) {
                    JSONObject thing = children.optJSONObject(i);
                    if (thing != null && !LegacyMessages.isPersonal(thing)) kept.put(thing);
                }
                String after = data.optString("after", "");
                if (kept.length() - before != children.length())
                    Log.d("MixChat", "inbox page items=" + children.length() + " kept="
                            + (kept.length() - before) + " more=" + !after.isEmpty());
                if (kept.length() >= PAGE_SIZE || after.isEmpty() || !cursors.add(after)) {
                    long mergeStarted = trace ? SystemClock.elapsedRealtime() : 0;
                    data.put("children", withChats(chain.request(), kept));
                    Response result = response.newBuilder().body(ResponseBody.create(listing.toString(), type)).build();
                    if (trace) {
                        Diagnostics.traceElapsed(LOG_TAG, "merge", mergeStarted);
                        Diagnostics.traceElapsed(LOG_TAG, "listing pages=" + page, started);
                    }
                    return result;
                }
                response.close();
                request = request.newBuilder().url(request.url().newBuilder()
                        .setQueryParameter("after", after).setQueryParameter("limit", "100").build()).build();
                response = proceed(chain, request, trace, ++page);
                if (response.code() != 200 || response.body() == null) return response;
            } catch (JSONException unreadable) {
                Log.w("MixChat", "inbox reply unreadable");
                return response.newBuilder().body(ResponseBody.create(raw, type)).build();
            }
        }
    }

    /** [kept] with unread chats on the first page of an Inbox section, newest first. */
    private static JSONArray withChats(Request request, JSONArray kept) throws JSONException {
        HttpUrl url = request.url();
        if (url.queryParameter("after") != null || url.queryParameter("mark") != null
                || !InboxRequests.showsChatItems(request)) return kept;
        JSONArray chats = ChatInboxItems.items();
        if (chats.length() == 0) return kept;
        List<JSONObject> all = new ArrayList<>();
        for (int i = 0; i < chats.length(); i++) all.add(chats.getJSONObject(i));
        for (int i = 0; i < kept.length(); i++) all.add(kept.getJSONObject(i));
        Collections.sort(all, (a, b) -> Long.compare(created(b), created(a)));
        return new JSONArray(all);
    }

    private static long created(JSONObject thing) {
        JSONObject data = thing.optJSONObject("data");
        return data == null ? 0 : data.optLong("created_utc", 0);
    }

    /** A message list the app's request fails on is read through the web session, before filtering. */
    private static Response proceed(Chain chain, Request request, boolean trace, int page) throws IOException {
        long start = trace ? SystemClock.elapsedRealtime() : 0;
        Response original = chain.proceed(request);
        int status = original.code();
        long received = trace ? SystemClock.elapsedRealtime() : 0;
        Response result = WebSessionFallbackInterceptor.fallback(chain, request, null, original);
        if (trace) {
            Diagnostics.trace(LOG_TAG, "page=" + page + " http=" + status + " final=" + result.code()
                    + " networkMs=" + (received - start) + " fallbackMs=" + (SystemClock.elapsedRealtime() - received));
        }
        return result;
    }
}
