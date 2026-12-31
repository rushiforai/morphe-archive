package com.amazonaws.ivs.net;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.hamu86.extension.twitch.StreamAdBlocker;

/**
 * Wraps the HTTP client of the video player.
 * <p>
 * Every request of the player goes through {@link #execute}. Video segments and all other requests
 * are passed to the original client unchanged. Only HLS playlists of live streams are handled here,
 * so {@link StreamAdBlocker} can return a playlist without ads.
 * <p>
 * This class is in the player package so it can use the package private interfaces
 * {@link StreamConsumer} and {@link ReadCallback}.
 */
@SuppressWarnings("unused")
public final class TwitchAdBlockHttpClient implements HttpClient {
    private static final String TAG = "TwitchAdBlock";

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, runnable -> {
        Thread thread = new Thread(runnable, "TwitchAdBlock");
        thread.setDaemon(true);
        return thread;
    });

    private final HttpClient original;

    public TwitchAdBlockHttpClient(HttpClient original) {
        this.original = original;
    }

    public HttpClient getOriginal() {
        return original;
    }

    @Override
    public String description() {
        return original.description();
    }

    @Override
    public void release() {
        original.release();
    }

    @Override
    public void execute(Request request, ResponseCallback callback) {
        final String url;
        final StreamAdBlocker.PlaylistType type;
        try {
            url = request.getUrl();
            type = request.getMethod() == Method.GET && request.getContent() == null
                    ? StreamAdBlocker.getPlaylistType(url)
                    : StreamAdBlocker.PlaylistType.NONE;
        } catch (Throwable ex) {
            Log.e(TAG, "execute failure", ex);
            original.execute(request, callback);
            return;
        }

        if (type == StreamAdBlocker.PlaylistType.NONE) {
            original.execute(request, callback);
            return;
        }

        Future<?> future = EXECUTOR.submit(() -> handlePlaylist(request, callback, url, type));
        request.setFuture(future);
    }

    private void handlePlaylist(Request request, ResponseCallback callback, String url,
                                StreamAdBlocker.PlaylistType type) {
        if (request.isCancelled()) return;

        PlaylistResult result;
        try {
            Map<String, String> headers = request.getHeaders();
            if (type == StreamAdBlocker.PlaylistType.MASTER && StreamAdBlocker.isAdFreeStream(url)) {
                // Subscriber or Turbo: no ads, so the original client does everything.
                if (!request.isCancelled()) original.execute(request, callback);
                return;
            }
            if (type == StreamAdBlocker.PlaylistType.MASTER) {
                String proxied = StreamAdBlocker.getLiveMasterPlaylist(url);
                if (proxied != null) {
                    result = new PlaylistResult(200, url, proxied);
                } else {
                    result = fetch(url, headers);
                    if (result.status == 200) {
                        result.body = StreamAdBlocker.onMasterPlaylist(url, result.body);
                    }
                }
            } else if (type == StreamAdBlocker.PlaylistType.VOD_MASTER
                    || type == StreamAdBlocker.PlaylistType.VOD_MEDIA) {
                result = fetch(url, headers);
                if (result.status == 200) {
                    result.body = type == StreamAdBlocker.PlaylistType.VOD_MASTER
                            ? StreamAdBlocker.onVodMasterPlaylist(url, result.body)
                            : StreamAdBlocker.onVodMediaPlaylist(url, result.body);
                } else {
                    StreamAdBlocker.logVodStatus(url, result.status);
                }
            } else {
                String body = StreamAdBlocker.getMediaPlaylist(url, headers);
                if (body == null) {
                    // Not a known stream. Let the original client do the request.
                    if (!request.isCancelled()) original.execute(request, callback);
                    return;
                }
                result = new PlaylistResult(200, url, body);
            }
        } catch (IOException ex) {
            Log.w(TAG, "Playlist request failed: " + ex);
            synchronized (request.lock()) {
                if (!request.isCancelled()) callback.onError(ex);
            }
            return;
        } catch (Throwable ex) {
            // Never break playback because of a bug here.
            Log.e(TAG, "Playlist handling failure, using the original client", ex);
            if (!request.isCancelled()) original.execute(request, callback);
            return;
        }

        Response response = new Response(result.status, result.url);
        response.setHeader("Content-Type", "application/vnd.apple.mpegurl");
        final byte[] data = result.body == null
                ? new byte[0]
                : result.body.getBytes(StandardCharsets.UTF_8);
        response.setConsumer(null, new BytesConsumer(request, data));

        synchronized (request.lock()) {
            if (!request.isCancelled()) callback.onResponse(response);
        }
    }

    private static PlaylistResult fetch(String url, Map<String, String> headers) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setInstanceFollowRedirects(true);
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    connection.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }
            int status = connection.getResponseCode();
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String body = stream == null ? "" : readAll(stream);
            return new PlaylistResult(status, connection.getURL().toString(), body);
        } finally {
            connection.disconnect();
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toString("UTF-8");
        }
    }

    private static final class PlaylistResult {
        final int status;
        final String url;
        String body;

        PlaylistResult(int status, String url, String body) {
            this.status = status;
            this.url = url;
            this.body = body;
        }
    }

    /**
     * Gives the playlist bytes to the player the same way the original clients do.
     */
    private static final class BytesConsumer implements StreamConsumer {
        private final Request request;
        private final byte[] data;

        BytesConsumer(Request request, byte[] data) {
            this.request = request;
            this.data = data;
        }

        @Override
        public void consume(ReadCallback readCallback) {
            synchronized (request.lock()) {
                if (request.isCancelled()) return;
                if (data.length > 0) {
                    readCallback.onData(data, data.length, false);
                }
                if (request.isCancelled()) return;
                readCallback.onData(new byte[0], 0, true);
            }
        }
    }
}
