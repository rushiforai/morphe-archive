package io.github.kelsios.artistfix;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.NoRouteToHostException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** Lookups in Apple's public catalogue. Waits when there were too many, but never while a page loads. */
final class AppleCalls {

    private static final long PAUSE_MS = 60_000L;
    /** Android can take away the connection of an app in the background at any time. */
    private static final long OFFLINE_MS = 30_000L;
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final long MAKE_WAY_MS = 200L;

    private final AppleLimiter limiter = new AppleLimiter();
    private volatile long pausedUntilMs;
    private volatile long offlineAtMs;
    /**
     * After a choice, and for several profiles of one artist, the same things are asked again right away.
     */
    private final RecentAnswers recent = new RecentAnswers(3 * 1024 * 1024);
    /** Checks of artists the user has opened. While there are any, checks in advance make no calls. */
    private final AtomicInteger opened = new AtomicInteger();
    private volatile long openedAtMs;
    private final ThreadPoolExecutor pool;

    AppleCalls() {
        pool = new ThreadPoolExecutor(2, 2, 20, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, "TidalArtistFix-Apple");
            t.setDaemon(true);
            return t;
        });
        pool.allowCoreThreadTimeOut(true);
    }

    void beginOpened() {
        openedAtMs = System.currentTimeMillis();
        opened.incrementAndGet();
    }

    void endOpened() {
        opened.decrementAndGet();
    }

    /** For when the user wants everything checked again. */
    void forget() {
        recent.clear();
    }

    /** What one check needed, for the log. */
    static final class Usage {
        private int calls;
        private long waitedMs;

        synchronized void add(int calls, long waitedMs) {
            this.calls += calls;
            this.waitedMs += waitedMs;
        }

        synchronized int calls() {
            return calls;
        }

        synchronized long waitedMs() {
            return waitedMs;
        }
    }

    /** The calls of one check of an artist the user has opened. */
    final class Loader implements Function<String, String> {
        final Usage usage = new Usage();
        private final Map<String, Future<String>> started = new ConcurrentHashMap<>();

        /** Starts loading what will most likely be asked for. */
        void prepare(String url) {
            started.computeIfAbsent(url, u -> pool.submit(() -> get(u, false, usage)));
        }

        @Override
        public String apply(String url) {
            Future<String> running = started.remove(url);
            try {
                return running == null ? get(url, false, usage) : running.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            } catch (ExecutionException e) {
                return null;
            }
        }
    }

    /** @return the body, or null on any failure */
    String get(String url, boolean ahead, Usage usage) {
        String known = recent.get(url, System.currentTimeMillis());
        if (known != null) {
            return known;
        }
        try {
            while (true) {
                long now = System.currentTimeMillis();
                if (ahead && isOffline(now)) {
                    return null;
                }
                long wait = Math.min(PAUSE_MS, Math.max(pausedUntilMs - now, limiter.waitFor(ahead ? AppleLimiter.neededAhead(now, openedAtMs) : 1, now)));
                if (ahead && opened.get() > 0) {
                    wait = Math.max(wait, MAKE_WAY_MS);
                }
                if (wait <= 0 && limiter.take(now)) {
                    usage.add(1, 0L);
                    String body = load(url);
                    if (body != null) {
                        recent.put(url, body, now);
                    }
                    return body;
                }
                Thread.sleep(Math.max(50L, wait));
                usage.add(0, System.currentTimeMillis() - now);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /** True when there was no connection a moment ago. */
    boolean isOffline(long nowMs) {
        return ArtistBook.age(nowMs, offlineAtMs) < OFFLINE_MS;
    }

    /** Why a lookup failed. */
    private static void note(String url, String reason, long startMs) {
        String asked = url.substring(url.indexOf('?') + 1).replaceAll("&.*", "");
        Log.w("TidalArtistFix", "Apple: " + reason + " after " + (System.currentTimeMillis() - startMs) + " ms for "
                + asked.split(",").length + " x " + asked.replaceAll("=.*", "")
                + (url.contains(AppleBatch.SONGS) ? " with songs" : ""));
    }

    private String load(String url) {
        HttpURLConnection conn = null;
        long start = System.currentTimeMillis();
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(4000);
            // The songs of an artist are collected on demand, which can take Apple more than ten seconds.
            conn.setReadTimeout(url.contains(AppleBatch.SONGS) ? 25_000 : 8000);
            conn.setRequestProperty("Accept", "application/json");
            int code = conn.getResponseCode();
            if (code != 200) {
                if (code == 403 || code == 429 || code >= 500) {
                    pausedUntilMs = System.currentTimeMillis() + PAUSE_MS;
                }
                conn.disconnect();
                note(url, "answered " + code, start);
                return null;
            }
            // Read to the end and not disconnected, so the next lookup can use the same connection.
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_BYTES) {
                        conn.disconnect();
                        note(url, "sent too much", start);
                        return null;
                    }
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            if (conn != null) {
                conn.disconnect();
            }
            if (e instanceof UnknownHostException || e instanceof NoRouteToHostException) {
                offlineAtMs = System.currentTimeMillis();
                limiter.giveBack();
            }
            note(url, e.getClass().getSimpleName(), start);
            return null;
        }
    }
}
