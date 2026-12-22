package app.morphe.extension.chmate;

import android.content.Context;
import android.os.SystemClock;
import java.io.IOException;
import java.net.URI;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class ThumbnailRequestPacing {
    static final String DEFAULT_HOST = "bbs.animanch.com";
    private static final long INTERVAL_MS = 2000;
    private static final long DEFAULT_COOLDOWN_MS = 60000;
    private static final Map<String, Gate> HOSTS = new LinkedHashMap<>();

    interface Request<T> { T get(Gate gate) throws IOException; }

    static String host(String address) {
        try {
            String host = URI.create(address).getHost();
            return host == null ? "" : host.toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException invalid) {
            return "";
        }
    }

    static <T> T fetch(Context context, String address, Request<T> request) throws IOException {
        String host = host(address);
        if (context == null || !ThreadListThumbnailSettings.pacedHosts(context).contains(host))
            return request.get(null);
        Gate gate;
        synchronized (HOSTS) {
            gate = HOSTS.computeIfAbsent(host, ignored -> new Gate());
        }
        return gate.fetch(request);
    }

    static final class Deferred extends IOException {
        final long retryAt;
        Deferred(long retryAt) {
            super("Thumbnail requests are paused after HTTP 429");
            this.retryAt = retryAt;
        }
    }

    static final class Gate {
        private final long interval;
        private long lastRequest, nextRequest, retryAt;
        Gate() { this(INTERVAL_MS); }
        Gate(long interval) { this.interval = interval; }

        synchronized <T> T fetch(Request<T> request) throws IOException {
            return fetch(interval, request);
        }

        synchronized <T> T fetch(long minimumInterval, Request<T> request) throws IOException {
            return fetchWithInterval(Math.max(interval, minimumInterval), request);
        }

        synchronized <T> T fetchWithInterval(long delay, Request<T> request) throws IOException {
            return fetchWithInterval(delay, true, null, request);
        }

        synchronized <T> T fetchWithInterval(long delay, boolean keepPreviousInterval,
                java.util.function.LongConsumer onWait, Request<T> request) throws IOException {
            long now = SystemClock.elapsedRealtime();
            if (retryAt > now) throw new Deferred(retryAt);
            long allowedAt = lastRequest == 0 ? now : lastRequest + delay;
            if (keepPreviousInterval) allowedAt = Math.max(allowedAt, nextRequest);
            long wait = Math.max(0, allowedAt - now);
            try {
                if (wait > 0) {
                    if (onWait != null) onWait.accept(wait);
                    Thread.sleep(wait);
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException("Thumbnail request interrupted", interrupted);
            }
            lastRequest = SystemClock.elapsedRealtime();
            nextRequest = lastRequest + delay;
            return request.get(this);
        }

        void check(int status, String retryAfter) throws Deferred {
            if (status != 429) return;
            defer(retryAfter);
        }

        void defer(String retryAfter) throws Deferred {
            retryAt = SystemClock.elapsedRealtime() + retryDelay(retryAfter, System.currentTimeMillis());
            throw new Deferred(retryAt);
        }
    }

    static long retryDelay(String value, long wallTime) {
        if (value == null) return DEFAULT_COOLDOWN_MS;
        try {
            long seconds = Long.parseLong(value.trim());
            if (seconds >= 0) return Math.max(DEFAULT_COOLDOWN_MS,
                    Math.min(seconds, Long.MAX_VALUE / 2000) * 1000);
        } catch (NumberFormatException invalidNumber) {
            try {
                long target = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
                        .toInstant().toEpochMilli();
                return Math.max(DEFAULT_COOLDOWN_MS, target - wallTime);
            } catch (RuntimeException invalidDate) {
                // Use the default when the server does not give a usable date.
            }
        }
        return DEFAULT_COOLDOWN_MS;
    }

    private ThumbnailRequestPacing() {}
}
