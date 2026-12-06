/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.util.Log;

import androidx.annotation.NonNull;

import app.mix.extension.syncforreddit.chat.ui.ChatInboxItems;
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
import java.util.regex.Pattern;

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
    private static final String HOST = "oauth.reddit.com";
    private static final Pattern INBOX = Pattern.compile("/message/(inbox|unread|messages|sent)(\\.json)?/?");
    private static final int PAGE_SIZE = 25;
    /** The Inbox sections Sync lists messages in. Its own unread check asks with mark=false. */
    private static final Pattern CHAT_SECTIONS = Pattern.compile("/message/(inbox|unread|messages)(\\.json)?/?");

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new InboxInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Response response = proceed(chain, request);
        if (!"GET".equals(request.method()) || !HOST.equals(request.url().host())
                || !INBOX.matcher(request.url().encodedPath()).matches() || response.code() != 200
                || response.body() == null) return response;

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
                    data.put("children", withChats(chain.request(), kept));
                    return response.newBuilder().body(ResponseBody.create(listing.toString(), type)).build();
                }
                response.close();
                request = request.newBuilder().url(request.url().newBuilder()
                        .setQueryParameter("after", after).setQueryParameter("limit", "100").build()).build();
                response = proceed(chain, request);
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
                || !CHAT_SECTIONS.matcher(url.encodedPath()).matches()) return kept;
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
    private static Response proceed(Chain chain, Request request) throws IOException {
        return WebSessionFallbackInterceptor.fallback(chain, request, null, chain.proceed(request));
    }
}
