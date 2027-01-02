package io.github.kelsios.artistfix;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Own calls to TIDAL. Each one repeats a call the app made before and is sent to another address by
 * {@link ArtistFixInterceptor}, so TIDAL's normal sign-in applies and is never read or copied. The
 * app itself repeats calls the same way.
 */
final class TidalCalls {

    /** The app has several network clients, and not all of them are signed in or say what they are. */
    static final int NOT_AT_ALL = -1;
    static final int MAYBE = 0;
    static final int WELL = 1;
    static final int BEST = 2;

    private static final int PARALLEL = 4;
    /** For all checks in advance together, so TIDAL has no more to do than with a normal page. */
    private final Semaphore ahead = new Semaphore(3);
    private volatile long tooManyAtMs;

    private final Map<Call, String> targets = Collections.synchronizedMap(new IdentityHashMap<>());
    private final ThreadPoolExecutor pool;
    private volatile Call template;
    /** How well the model suits. */
    private volatile int suits = NOT_AT_ALL;

    TidalCalls() {
        pool = new ThreadPoolExecutor(PARALLEL, PARALLEL, 20, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, "TidalArtistFix-Load");
            t.setDaemon(true);
            return t;
        });
        pool.allowCoreThreadTimeOut(true);
    }

    /** Remembers a call of the app as the model for own ones, unless there is a better one. */
    synchronized void learn(Call call, String address, boolean artistPage) {
        int suitsNow = artistPage ? BEST : address.startsWith("https://api.tidal.com/v2/") ? WELL : MAYBE;
        if (suitsNow >= suits) {
            template = call;
            suits = suitsNow;
        }
    }

    private synchronized void forget(Call model) {
        if (model == template && suits < BEST) {
            template = null;
            suits = NOT_AT_ALL;
        }
    }

    boolean isReady() {
        return template != null;
    }

    /**
     * @return the request to send for an own call, or null when it is one of the app's
     * @throws IOException so that an own call can never bring back the model's answer instead
     */
    Request redirect(Call call, Request request) throws IOException {
        if (targets.isEmpty()) {
            return null;
        }
        String target = targets.remove(call);
        if (target == null) {
            return null;
        }
        try {
            // no-cache keeps the cache interceptor from answering with, or storing, a copy.
            return derive(request, target).header("Cache-Control", "no-cache").build();
        } catch (RuntimeException e) {
            throw new IOException(e);
        }
    }

    /**
     * Same request, other address. The conditional headers go, because the app may hold an
     * uncorrected copy and a "304 Not Modified" would bring that copy back.
     */
    static Request.Builder derive(Request source, String url) {
        HttpUrl target = source.url().resolve(url);
        if (target == null) {
            throw new IllegalArgumentException("Bad URL");
        }
        return source.newBuilder()
                .url(target)
                .removeHeader("If-None-Match")
                .removeHeader("If-Modified-Since");
    }

    /** @return the body, or null on any failure */
    private String get(String url) {
        Call model = template;
        if (model == null) {
            return null;
        }
        Call call = model.clone();
        targets.put(call, url);
        try (Response response = call.execute()) {
            if (response.code() == 429) {
                tooManyAtMs = System.currentTimeMillis();
            }
            if (response.code() == 401 || response.code() == 403) {
                forget(model);
            }
            ResponseBody body = response.body();
            return response.code() != 200 || body == null ? null : new String(body.bytes(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            return null;
        } finally {
            targets.remove(call);
        }
    }

    /** True when TIDAL has recently asked for fewer calls. */
    boolean isTooMany(long nowMs) {
        return ArtistBook.age(nowMs, tooManyAtMs) < 10L * 60_000L;
    }

    /** The calls of one check. */
    final class Loader implements Function<String, String> {
        private final boolean inAdvance;

        Loader(boolean inAdvance) {
            this.inAdvance = inAdvance;
        }

        private final Map<String, Future<String>> started = new ConcurrentHashMap<>();
        private final AtomicInteger calls = new AtomicInteger();

        /** Starts loading what will be asked for soon. */
        void prepare(List<String> urls) {
            // Checks in advance are not in a hurry.
            for (String url : inAdvance ? Collections.<String>emptyList() : urls) {
                started.computeIfAbsent(url, u -> pool.submit(() -> count(u)));
            }
        }

        @Override
        public String apply(String url) {
            Future<String> running = started.remove(url);
            try {
                return running == null ? count(url) : running.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            } catch (ExecutionException e) {
                return null;
            }
        }

        private String count(String url) {
            calls.incrementAndGet();
            if (!inAdvance) {
                return get(url);
            }
            ahead.acquireUninterruptibly();
            try {
                return get(url);
            } finally {
                ahead.release();
            }
        }

        int calls() {
            return calls.get();
        }
    }
}
