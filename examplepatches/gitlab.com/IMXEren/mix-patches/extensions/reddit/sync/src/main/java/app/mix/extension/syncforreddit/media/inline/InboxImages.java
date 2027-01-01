/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.inline;

import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.web.RedditWeb;
import app.mix.extension.syncforreddit.web.WebPages;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Turns the images of inbox replies into links, as they are in threads. Reddit's text only
 * names the image there, which Sync reads as an emote it never finds. The address is in the comment.
 */
@SuppressWarnings("unused")
public final class InboxImages implements Interceptor {
    private static final String LOG_TAG = "MixInboxImages";
    private static final int MAX_REMEMBERED = 200;
    /** An image that takes longer links to its comment until the next refresh. */
    private static final long WAIT_MS = 1000;
    private static final Pattern IMAGE = Pattern.compile("!\\[[^\\]]*]\\(([a-z0-9]{10,16})\\)");
    private static final Pattern CONTEXT = Pattern.compile("/comments/(\\w+)/[^/]*/(\\w+)");
    private static final ExecutorService LOADER = Executors.newFixedThreadPool(3);
    /** Image addresses by the image's id. */
    private static final Map<String, String> ADDRESSES = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(16, .75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > MAX_REMEMBERED;
                }
            });

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new InboxImages());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        List<String> path = request.url().pathSegments();
        if (!"GET".equals(request.method()) || !RedditWeb.OAUTH_HOST.equals(request.url().host())
                || !"message".equals(path.get(0)) || !response.isSuccessful() || response.body() == null) return response;
        MediaType type = response.body().contentType();
        String body = response.body().string();
        try {
            JSONObject listing = new JSONObject(body);
            JSONObject data = listing.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children != null && link(request, children)) body = listing.toString();
        } catch (JSONException error) {
            Log.w(LOG_TAG, "Inbox not read");
        }
        return response.newBuilder().removeHeader("Content-Length").removeHeader("Content-Encoding")
                .body(ResponseBody.create(body, type)).build();
    }

    private static boolean link(Request request, JSONArray children) throws JSONException {
        Set<String> lookups = new LinkedHashSet<>();
        for (int i = 0; i < children.length(); i++) {
            JSONObject message = children.getJSONObject(i).optJSONObject("data");
            if (message == null) continue;
            Matcher image = IMAGE.matcher(message.optString("body"));
            Matcher context = CONTEXT.matcher(message.optString("context"));
            if (image.find() && !ADDRESSES.containsKey(image.group(1)) && context.find()) {
                lookups.add("/comments/" + context.group(1) + "/_/" + context.group(2) + ".json");
            }
        }
        long started = SystemClock.elapsedRealtime();
        CountDownLatch loaded = new CountDownLatch(lookups.size());
        for (String path : lookups) {
            LOADER.execute(() -> {
                try {
                    load(request, path);
                } finally {
                    loaded.countDown();
                }
            });
        }
        try {
            boolean finished = loaded.await(WAIT_MS, TimeUnit.MILLISECONDS);
            if (Diagnostics.tracing() && !lookups.isEmpty()) {
                Diagnostics.trace(LOG_TAG, "lookups=" + lookups.size() + " finished=" + finished
                        + " waitMs=" + (SystemClock.elapsedRealtime() - started));
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }

        // Reddit escapes the text unless asked for raw JSON.
        boolean raw = "1".equals(request.url().queryParameter("raw_json"));
        int images = 0;
        int comments = 0;
        boolean changed = false;
        for (int i = 0; i < children.length(); i++) {
            JSONObject message = children.getJSONObject(i).optJSONObject("data");
            if (message == null) continue;
            Matcher image = IMAGE.matcher(message.optString("body"));
            StringBuffer linked = new StringBuffer();
            while (image.find()) {
                String address = ADDRESSES.get(image.group(1));
                String context = message.optString("context");
                if (address == null && context.isEmpty()) continue;
                if (address == null) comments++;
                else images++;
                image.appendReplacement(linked, Matcher.quoteReplacement(address == null
                        ? "[Image](" + RedditWeb.WWW_BASE + context + ")"
                        : raw ? address : address.replace("&", "&amp;")));
            }
            if (linked.length() == 0) continue;
            message.put("body", image.appendTail(linked).toString());
            changed = true;
        }
        if (changed && Diagnostics.tracing()) {
            Diagnostics.trace(LOG_TAG, "linked images=" + images + " comments=" + comments);
        }
        return changed;
    }

    private static void load(Request request, String path) {
        try {
            String thread = WebPages.api(request, path, "limit=1&context=0&raw_json=1");
            JSONObject images = thread == null ? null : new JSONArray(thread).getJSONObject(1).getJSONObject("data")
                    .getJSONArray("children").getJSONObject(0).getJSONObject("data").optJSONObject("media_metadata");
            JSONArray ids = images == null ? null : images.names();
            for (int i = 0; ids != null && i < ids.length(); i++) {
                JSONObject image = images.getJSONObject(ids.getString(i)).optJSONObject("s");
                String address = image == null ? "" : image.optString("gif", image.optString("u"));
                if (!address.isEmpty()) ADDRESSES.put(ids.getString(i), address);
            }
        } catch (IOException | JSONException error) {
            Log.w(LOG_TAG, "Comment not read: " + error.getClass().getSimpleName());
        }
    }
}
