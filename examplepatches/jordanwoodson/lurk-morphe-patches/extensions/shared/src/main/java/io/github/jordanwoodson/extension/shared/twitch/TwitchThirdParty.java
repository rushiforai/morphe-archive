package io.github.jordanwoodson.extension.shared.twitch;

import android.util.JsonReader;
import android.util.JsonToken;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.LurkHttp;

/**
 * Network access for the opt-in third-party chat add-ons (emotes and badges). Every request runs on a
 * small pool of background threads with short timeouts, sends no cookies or Twitch credentials, and
 * identifies itself only as Lurk (not the device model). Callers never wait for it on a UI or chat thread.
 * The requests go through {@link LurkHttp}, which has no cookie jar: the one Twitch sets for the whole process
 * (for its web views and its video player) is never read or written.
 */
final class TwitchThirdParty {
    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_REDIRECTS = 5;

    private static final ThreadPoolExecutor POOL = lane("third-party", 3, 50);

    private static final ThreadLocal<BooleanSupplier> ACTIVE_REQUEST = new ThreadLocal<>();
    private static final java.util.concurrent.atomic.AtomicLong CATALOG_REVISION = new java.util.concurrent.atomic.AtomicLong();
    static void catalogChanged() { CATALOG_REVISION.incrementAndGet(); }
    static long catalogRevision() { return CATALOG_REVISION.get(); }


    private TwitchThirdParty() {
    }

    /**
     * A small bounded pool of daemon threads that end when idle. A caller that keeps one service's requests apart
     * from another's (so a service that hangs can't hold up the others) gives each service a lane of its own.
     */
    static ThreadPoolExecutor lane(String name, int threads, int queue) {
        ThreadPoolExecutor lane = new ThreadPoolExecutor(threads, threads, 30, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queue), runnable -> {
                    Thread thread = new Thread(Guarded.task("third-party: " + name, runnable), "lurk-" + name);
                    thread.setDaemon(true);
                    return thread;
                });
        lane.allowCoreThreadTimeOut(true);
        return lane;
    }

    /** A request given up because nothing wants its answer any more: not a failure of the service. */
    static final class Cancelled extends IOException {
        Cancelled() {
            super("Provider request no longer owned");
        }
    }

    interface JsonParser<T> {
        T parse(JsonReader reader) throws IOException;
    }

    /** One pending provider request can be shared by native callers and up to 64 RN owners. */
    static final class Demand implements BooleanSupplier {
        private boolean nativeOwner;
        private final java.util.List<BooleanSupplier> owners = new java.util.ArrayList<>();
        synchronized void add(BooleanSupplier owner) {
            if (owner == null) nativeOwner = true;
            else {
                owners.removeIf(previous -> !previous.getAsBoolean());
                if (!owners.contains(owner) && owners.size() < 64) owners.add(owner);
            }
        }
        @Override public synchronized boolean getAsBoolean() {
            if (nativeOwner) return true;
            owners.removeIf(owner -> !owner.getAsBoolean());
            return !owners.isEmpty();
        }
    }

    /** Runs {@code task} in the background. A failing task only logs. */
    static void run(String what, Runnable task) {
        run(what, () -> true, task, () -> { });
    }

    /** Recheck demand on the worker; completion also runs on cancellation and queue rejection. */
    static void run(String what, BooleanSupplier wanted, Runnable task, Runnable completion) {
        run(POOL, what, wanted, task, completion);
    }

    /** {@link #run(String, BooleanSupplier, Runnable, Runnable)} on {@code lane} instead of the shared pool. */
    static void run(Executor lane, String what, BooleanSupplier wanted, Runnable task, Runnable completion) {
        try {
            lane.execute(() -> {
                try {
                    ACTIVE_REQUEST.set(wanted);
                    if (wanted.getAsBoolean()) task.run();
                } catch (RuntimeException | OutOfMemoryError e) {
                    // Out of memory over a list or an image costs that list or image, not the app.
                    Logger.d("third-party: " + what + " failed: " + e);
                } finally {
                    ACTIVE_REQUEST.remove();
                    completion.run();
                }
            });
        } catch (RejectedExecutionException e) {
            completion.run();
            Logger.d("third-party: " + what + " rejected");
        }
    }

    /**
     * GETs {@code url} and streams its JSON body through {@code parser}. Returns {@code notFound} on HTTP
     * 404 (a channel the service doesn't know), and throws on any other failure.
     */
    static <T> T getJson(String url, JsonParser<T> parser, T notFound) throws IOException {
        return getJson(url, parser, notFound, READ_TIMEOUT_MS);
    }

    /** {@link #getJson(String, JsonParser, Object)} with its own read timeout, for small, frequent requests. */
    static <T> T getJson(String url, JsonParser<T> parser, T notFound, int readTimeoutMs) throws IOException {
        try (LurkHttp.Response response = open(url, "application/json", readTimeoutMs)) {
            if (response.status == 404) return notFound;
            if (response.status != 200) throw new IOException("HTTP " + response.status);
            try (JsonReader reader = new JsonReader(new InputStreamReader(response.body, StandardCharsets.UTF_8))) {
                reader.setLenient(true);
                return parser.parse(reader);
            }
        }
    }

    /** GETs {@code url} as bytes, at most {@code max} of them. */
    static byte[] getBytes(String url, int max) throws IOException {
        try (LurkHttp.Response response = open(url, "image/png,image/*", READ_TIMEOUT_MS)) {
            if (response.status != 200) throw new IOException("HTTP " + response.status);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = response.body.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > max) throw new IOException("too large");
            }
            return out.toByteArray();
        }
    }

    private static LurkHttp.Response open(String url, String accept, int readTimeoutMs) throws IOException {
        BooleanSupplier wanted = ACTIVE_REQUEST.get();
        if (wanted != null && !wanted.getAsBoolean()) throw new Cancelled();
        return LurkHttp.open(new LurkHttp.Request(url)
                .header("User-Agent", LurkHttp.USER_AGENT)
                .header("Accept", accept)
                .timeouts(CONNECT_TIMEOUT_MS, readTimeoutMs)
                .redirects(MAX_REDIRECTS));
    }

    // JsonReader helpers. Every value of an unexpected type is skipped, so a changed field can't fail a whole list.

    static String string(JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.STRING || token == JsonToken.NUMBER) return reader.nextString();
        reader.skipValue();
        return null;
    }

    static boolean bool(JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.BOOLEAN) return reader.nextBoolean();
        reader.skipValue();
        return false;
    }

    static long number(JsonReader reader, long fallback) throws IOException {
        if (reader.peek() == JsonToken.NUMBER) {
            try {
                return reader.nextLong();
            } catch (NumberFormatException e) {
                reader.skipValue();
                return fallback;
            }
        }
        reader.skipValue();
        return fallback;
    }

    /** True and inside the object when the next value is an object; otherwise skips it. */
    static boolean beginObject(JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.BEGIN_OBJECT) {
            reader.beginObject();
            return true;
        }
        reader.skipValue();
        return false;
    }

    /** True and inside the array when the next value is an array; otherwise skips it. */
    static boolean beginArray(JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.BEGIN_ARRAY) {
            reader.beginArray();
            return true;
        }
        reader.skipValue();
        return false;
    }
}
