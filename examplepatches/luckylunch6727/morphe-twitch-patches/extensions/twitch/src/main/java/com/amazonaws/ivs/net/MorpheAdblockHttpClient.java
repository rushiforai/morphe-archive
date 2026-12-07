package com.amazonaws.ivs.net;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import io.github.luckylunch6727.twitch.extension.adblock.AdblockConfig;
import io.github.luckylunch6727.twitch.extension.adblock.AdblockLog;
import io.github.luckylunch6727.twitch.extension.adblock.Adblocker;
import io.github.luckylunch6727.twitch.extension.shared.Features;

/**
 * Wraps the HTTP client of the video player (Amazon IVS) to read and change playlists.
 * <p>
 * This class is in the package of the player because {@link ReadCallback} and
 * {@link StreamConsumer} are package-private there. Requests that are not playlists go to the
 * original client unchanged. Playlist requests are made with the original client on a
 * background thread, given to {@link Adblocker}, and the (maybe changed) playlist is given to
 * the player. Any failure gives the player the original response, or makes the original request.
 */
@SuppressWarnings("unused")
public final class MorpheAdblockHttpClient implements HttpClient {
    private static final int CHUNK_SIZE = 16 * 1024;
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "MorpheTwitch-Adblock");
        thread.setDaemon(true);
        return thread;
    });

    private final HttpClient delegate;

    private MorpheAdblockHttpClient(HttpClient delegate) {
        this.delegate = delegate;
    }

    /** Injection point. Called with the client that the player creates. */
    public static HttpClient wrap(HttpClient client) {
        try {
            if (client == null || client instanceof MorpheAdblockHttpClient || !Features.adblock()) return client;
            return new MorpheAdblockHttpClient(client);
        } catch (Throwable t) {
            return client;
        }
    }

    @Override
    public String description() {
        return delegate.description();
    }

    @Override
    public void release() {
        delegate.release();
    }

    @Override
    public void execute(Request request, ResponseCallback callback) {
        int action = 0; // 0: original client, 1: blocked, 2: playlist.
        String url = null;
        try {
            if (Adblocker.isEnabled() && request.getMethod() == Method.GET) {
                url = request.getUrl();
                if (Adblocker.isBlockedUrl(url)) {
                    action = 1;
                } else if (Adblocker.isPlaylistUrl(url)) {
                    action = 2;
                }
            }
        } catch (Throwable t) {
            action = 0;
        }

        if (action == 1) {
            try {
                AdblockLog.count(AdblockLog.AD_REQUESTS_BLOCKED);
            } catch (Throwable ignored) {
                // Logging must never break playback.
            }
            callback.onError(new IOException("Blocked"));
            return;
        }
        if (action == 2) {
            String playlistUrl = url;
            try {
                EXECUTOR.execute(() -> {
                    try {
                        handlePlaylist(request, playlistUrl, callback);
                    } catch (Throwable ignored) {
                        // handlePlaylist answers the player itself. Never let an error end the app.
                    }
                });
                return;
            } catch (Throwable t) {
                // Executor rejected the task, use the original client.
            }
        }
        delegate.execute(request, callback);
    }

    private void handlePlaylist(Request request, String url, ResponseCallback callback) {
        AtomicBoolean answered = new AtomicBoolean();
        try {
            boolean master = Adblocker.isLiveMasterUrl(url);
            if (master) {
                EXECUTOR.execute(AdblockConfig::refreshIfNeeded);
                String proxied = Adblocker.masterFromProxy(url);
                if (proxied != null) {
                    Adblocker.onMasterPlaylist(url, proxied);
                    answer(request, callback, 200, url, new String[]{
                            "Content-Type", "application/vnd.apple.mpegurl"}, proxied.getBytes(StandardCharsets.UTF_8), answered);
                    return;
                }
            }

            Fetched fetched;
            try {
                fetched = fetch(request);
            } catch (Throwable e) {
                // Same result as without this wrapper.
                if (answered.compareAndSet(false, true) && !request.isCancelled()) {
                    callback.onError(e instanceof Exception ? (Exception) e : new IOException(e));
                }
                return;
            }
            if (request.isCancelled()) return;

            byte[] body = fetched.body;
            if (fetched.status == 200) {
                String text = new String(body, StandardCharsets.UTF_8);
                if (master) {
                    Adblocker.onMasterPlaylist(url, text);
                } else if (text.startsWith("#EXTM3U") && text.contains("#EXTINF")) {
                    String changed = Adblocker.onMediaPlaylist(url, text);
                    if (changed != null && !changed.equals(text)) body = changed.getBytes(StandardCharsets.UTF_8);
                }
            }
            answer(request, callback, fetched.status, fetched.url, fetched.headers, body, answered);
        } catch (Throwable t) {
            try {
                AdblockLog.error("playlist request", t);
            } catch (Throwable ignored) {
                // Logging must never break playback.
            }
            if (answered.compareAndSet(false, true) && !request.isCancelled()) {
                try {
                    delegate.execute(request, callback);
                } catch (Throwable ignored) {
                    // Nothing more can be done.
                }
            }
        }
    }

    private static final class Fetched {
        int status;
        String url;
        String[] headers;
        byte[] body;
    }

    /** Makes the request with the original client and reads the whole body. */
    private Fetched fetch(Request request) throws Exception {
        long timeoutSeconds = Math.max(5, request.getTimeout()) + 5L;
        CountDownLatch responded = new CountDownLatch(1);
        AtomicReference<Response> response = new AtomicReference<>();
        AtomicReference<Exception> error = new AtomicReference<>();
        delegate.execute(request, new ResponseCallback() {
            @Override
            public void onError(Exception exception) {
                error.set(exception);
                responded.countDown();
            }

            @Override
            public void onResponse(Response value) {
                response.set(value);
                responded.countDown();
            }
        });
        if (!responded.await(timeoutSeconds, TimeUnit.SECONDS)) throw new IOException("timeout");
        if (error.get() != null) throw error.get();

        Response value = response.get();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        CountDownLatch done = new CountDownLatch(1);
        value.readContent(new ReadCallback() {
            @Override
            public int getTimeout() {
                return request.getTimeout();
            }

            @Override
            public void onData(ByteBuffer buffer, boolean endOfStream) {
                if (buffer != null) {
                    byte[] bytes = new byte[buffer.remaining()];
                    buffer.get(bytes);
                    body.write(bytes, 0, bytes.length);
                }
                if (endOfStream) done.countDown();
            }

            @Override
            public void onData(byte[] data, int length, boolean endOfStream) {
                if (data != null && length > 0) body.write(data, 0, length);
                if (endOfStream) done.countDown();
            }

            @Override
            public void onError(Exception exception) {
                error.set(exception);
                done.countDown();
            }
        });
        if (!done.await(timeoutSeconds, TimeUnit.SECONDS)) throw new IOException("read timeout");
        if (error.get() != null) throw error.get();

        Fetched fetched = new Fetched();
        fetched.status = value.getStatus();
        fetched.url = value.getUrl();
        fetched.headers = value.getHeaderPairs();
        fetched.body = body.toByteArray();
        return fetched;
    }

    private static void answer(Request request, ResponseCallback callback, int status, String url,
                               String[] headers, byte[] body, AtomicBoolean answered) {
        if (!answered.compareAndSet(false, true)) return;
        Response response = new Response(status, url);
        if (headers != null) {
            for (int i = 0; i + 1 < headers.length; i += 2) {
                String name = headers[i];
                if (name == null) continue;
                // The body may have changed and is no longer compressed.
                if (name.equalsIgnoreCase("Content-Length") || name.equalsIgnoreCase("Content-Encoding")
                        || name.equalsIgnoreCase("Transfer-Encoding")) {
                    continue;
                }
                response.setHeader(name, headers[i + 1]);
            }
        }
        response.setHeader("Content-Length", String.valueOf(body.length));
        response.setConsumer(EXECUTOR, new BytesConsumer(request, body));
        synchronized (request.lock()) {
            if (!request.isCancelled()) callback.onResponse(response);
        }
    }

    /** Gives a body from memory to the player, in the same way as the original client does. */
    private static final class BytesConsumer implements StreamConsumer {
        private final Request request;
        private final byte[] body;

        BytesConsumer(Request request, byte[] body) {
            this.request = request;
            this.body = body;
        }

        @Override
        public void consume(ReadCallback readCallback) {
            try {
                ByteBuffer buffer = ByteBuffer.allocateDirect(CHUNK_SIZE);
                int offset = 0;
                while (offset < body.length) {
                    int length = Math.min(CHUNK_SIZE, body.length - offset);
                    buffer.clear();
                    buffer.put(body, offset, length);
                    buffer.flip();
                    offset += length;
                    synchronized (request.lock()) {
                        if (request.isCancelled()) return;
                        readCallback.onData(buffer, false);
                    }
                }
                buffer.clear();
                buffer.flip();
                synchronized (request.lock()) {
                    if (request.isCancelled()) return;
                    readCallback.onData(buffer, true);
                }
            } catch (Throwable t) {
                synchronized (request.lock()) {
                    if (!request.isCancelled()) {
                        readCallback.onError(t instanceof Exception ? (Exception) t : new IOException(t));
                    }
                }
            }
        }
    }
}
