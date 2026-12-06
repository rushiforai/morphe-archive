/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;

/**
 * GIF search for chat, from Giphy with the key Reddit's chat website uses. The chosen GIF is then
 * downloaded and sent as an image, as the website does.
 */
public final class ChatGifs {
    // Reddit's chat website's public Giphy key.
    private static final String KEY = "k2kwyMA6VeyHM6ZRT96OXDGaersnx73Z";
    private static final String API = "https://api.giphy.com/v1/gifs/";
    private static final int LIMIT = 30;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static final class Gif {
        public final String preview;
        public final String url;
        public final int width;
        public final int height;

        Gif(String preview, String url, int width, int height) {
            this.preview = preview;
            this.url = url;
            this.width = width;
            this.height = height;
        }
    }

    private ChatGifs() {}

    /** Trending GIFs for an empty [query], otherwise search results, rated PG like Reddit's. */
    public static void search(String query, ChatRepository.Callback<List<Gif>> callback) {
        IO.execute(() -> {
            List<Gif> gifs = null;
            String error = null;
            try {
                gifs = fetch(query);
            } catch (IOException | JSONException failed) {
                error = "Couldn't load GIFs";
            }
            List<Gif> result = gifs;
            String failure = error;
            MAIN.post(() -> callback.complete(result, failure));
        });
    }

    /** The GIF's file, for sending. */
    public static void download(Gif gif, ChatRepository.Callback<byte[]> callback) {
        IO.execute(() -> {
            byte[] bytes = ChatAvatars.bytes(gif.url);
            MAIN.post(() -> callback.complete(bytes, bytes == null ? "Couldn't download the GIF" : null));
        });
    }

    static boolean host(String host) {
        return host != null && (host.equals("i.giphy.com") || host.matches("media[0-9]*\\.giphy\\.com"));
    }

    private static List<Gif> fetch(String query) throws IOException, JSONException {
        boolean trending = query == null || query.trim().isEmpty();
        HttpUrl.Builder url = HttpUrl.parse(API + (trending ? "trending" : "search")).newBuilder()
                .addQueryParameter("api_key", KEY).addQueryParameter("limit", String.valueOf(LIMIT))
                .addQueryParameter("rating", "pg");
        if (!trending) url.addQueryParameter("q", query.trim());
        try (Response response = ChatRepository.http().newCall(new Request.Builder().url(url.build()).build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) throw new IOException("GIFs unavailable");
            JSONArray data = new JSONObject(response.body().string()).optJSONArray("data");
            List<Gif> gifs = new ArrayList<>();
            if (data != null) for (int i = 0; i < data.length(); i++) {
                JSONObject images = data.optJSONObject(i) == null ? null : data.optJSONObject(i).optJSONObject("images");
                if (images == null) continue;
                JSONObject preview = images.optJSONObject("fixed_width");
                JSONObject full = images.optJSONObject("downsized");
                if (full == null || full.optString("url").isEmpty()) full = images.optJSONObject("original");
                if (preview == null || full == null) continue;
                gifs.add(new Gif(preview.optString("url"), full.optString("url"),
                        full.optInt("width"), full.optInt("height")));
            }
            return gifs;
        }
    }
}
