package app.voidhack.extension.applemusic.shared;

import android.os.SystemClock;

import java.io.IOException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

/** One serial scan session. Deadlines survive cancellation and use the monotonic clock. */
public final class CatalogRateLimit {
    private static final long[] BACKOFF_MS = {5_000, 15_000, 30_000, 60_000};
    private static final long MAX_AUTO_WAIT_MS = 120_000;
    private final AtomicBoolean cancelled;
    private final LongSupplier elapsed, wall;
    private final LongConsumer sleep;
    private LongConsumer countdown;
    private long lastSearchMs = -1;
    private long spacingMs = 400;
    private long retryAtMs;
    private long waitedMs;
    private int retries;
    private Exhausted lastLimit;

    public CatalogRateLimit(AtomicBoolean cancelled) {
        this(cancelled, SystemClock::elapsedRealtime, System::currentTimeMillis,
                ms -> LibraryDaap.pause(cancelled, ms, true));
    }

    public CatalogRateLimit(AtomicBoolean cancelled, LongSupplier elapsed, LongSupplier wall, LongConsumer sleep) {
        this.cancelled = cancelled;
        this.elapsed = elapsed;
        this.wall = wall;
        this.sleep = sleep;
    }

    /** Reset diagnostics for a fresh scan without discarding active cooldown or search pacing. */
    public void beginScan() {
        waitedMs = 0;
        retries = 0;
        if (remainingMs() == 0) lastLimit = null;
    }

    public void setCountdown(LongConsumer countdown) { this.countdown = countdown; }
    public long remainingMs() { return Math.max(0, retryAtMs - elapsed.getAsLong()); }
    public long waitedMs() { return waitedMs; }
    public int retries() { return retries; }
    public Exhausted lastLimit() { return lastLimit; }

    public interface Request { byte[] get() throws IOException; }

    public byte[] execute(String operation, Request request) throws IOException {
        for (int attempt = 0; ; attempt++) {
            checkCancelled();
            if (remainingMs() > MAX_AUTO_WAIT_MS) throw lastLimit;
            waitUntil(retryAtMs, true);
            if ("search".equals(operation)) {
                if (lastSearchMs >= 0) waitUntil(lastSearchMs + spacingMs, false);
                lastSearchMs = elapsed.getAsLong();
            }
            if (attempt > 0) retries++;
            try {
                return request.get();
            } catch (LibraryDaap.Failure error) {
                if (error.kind != LibraryDaap.Kind.HTTP || error.status != 429) throw error;
                spacingMs = Math.min(1000, spacingMs + 200);
                long headerMs = parseRetryAfterMs(error.retryAfter, wall.getAsLong());
                long delay = headerMs >= 0 ? headerMs : BACKOFF_MS[Math.min(attempt, BACKOFF_MS.length - 1)];
                long now = elapsed.getAsLong();
                retryAtMs = now + Math.min(delay, Long.MAX_VALUE - now);
                lastLimit = new Exhausted(operation, attempt + 1, headerMs, retryAtMs);
                checkCancelled();
                if (delay > MAX_AUTO_WAIT_MS || attempt >= BACKOFF_MS.length) throw lastLimit;
            }
        }
    }

    private void waitUntil(long deadline, boolean rateLimited) {
        long lastSeconds = 0;
        long start = elapsed.getAsLong();
        try {
            while (true) {
                checkCancelled();
                long remaining = deadline - elapsed.getAsLong();
                if (remaining <= 0) return;
                long seconds = 1 + (remaining - 1) / 1000;
                if (rateLimited && seconds != lastSeconds) {
                    if (countdown != null) countdown.accept(seconds);
                    lastSeconds = seconds;
                }
                sleep.accept(Math.min(100, remaining));
            }
        } finally {
            if (rateLimited && lastSeconds > 0) {
                waitedMs += elapsed.getAsLong() - start;
                if (countdown != null) countdown.accept(0);
            }
        }
    }

    private void checkCancelled() {
        if (cancelled.get() || Thread.currentThread().isInterrupted()) throw new CancellationException();
    }

    /** -1 means missing or invalid. A past date permits an immediate retry. */
    static long parseRetryAfterMs(String header, long nowMs) {
        if (header == null) return -1;
        String value = header.trim();
        if (value.matches("[0-9]+")) {
            try {
                long seconds = Long.parseLong(value);
                return seconds > Long.MAX_VALUE / 1000 ? Long.MAX_VALUE : seconds * 1000;
            } catch (NumberFormatException overflow) {
                return Long.MAX_VALUE;
            }
        }
        TimeZone gmt = TimeZone.getTimeZone("GMT");
        SimpleDateFormat format;
        int start = 0;
        if (value.matches("[A-Z][a-z]{2}, [0-9]{2} [A-Z][a-z]{2} [0-9]{4} [0-9]{2}:[0-9]{2}:[0-9]{2} GMT")) {
            format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        } else if (value.matches("[A-Z][a-z]+, [0-9]{2}-[A-Z][a-z]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2} GMT")) {
            // Validate the weekday only after resolving the two-digit year.
            start = value.indexOf(',') + 2;
            format = new SimpleDateFormat("dd-MMM-yy HH:mm:ss 'GMT'", Locale.US);
            // RFC 9110: years more than 50 years ahead refer to the preceding century.
            Calendar pivot = Calendar.getInstance(gmt, Locale.US);
            pivot.setTimeInMillis(nowMs);
            pivot.add(Calendar.YEAR, -50);
            pivot.set(Calendar.MILLISECOND, 0);
            pivot.add(Calendar.SECOND, 1);
            format.setTimeZone(gmt);
            format.set2DigitYearStart(pivot.getTime());
        } else if (value.matches("[A-Z][a-z]{2} [A-Z][a-z]{2} ( [1-9]|[0-9]{2}) [0-9]{2}:[0-9]{2}:[0-9]{2} [0-9]{4}")) {
            format = new SimpleDateFormat("EEE MMM dd HH:mm:ss yyyy", Locale.US);
            if (value.charAt(8) == ' ') value = value.substring(0, 8) + "0" + value.substring(9);
        } else {
            return -1;
        }
        format.setTimeZone(gmt);
        format.setLenient(false);
        ParsePosition pos = new ParsePosition(start);
        Date date = format.parse(value, pos);
        if (date == null || pos.getIndex() != value.length()) return -1;
        if (start != 0) format.applyPattern("EEEE, dd-MMM-yy HH:mm:ss 'GMT'");
        if (!format.format(date).equals(value)) return -1;
        return Math.max(0, date.getTime() - nowMs);
    }

    public static final class Exhausted extends IOException {
        public final String operation;
        public final int attempts;
        public final long retryAfterMs, nextRetryAtElapsedMs;

        private Exhausted(String operation, int attempts, long retryAfterMs, long nextRetryAtElapsedMs) {
            super("HTTP (429) operation=" + operation + " attempts=" + attempts
                    + " retry_after_ms=" + (retryAfterMs < 0 ? "absent" : retryAfterMs));
            this.operation = operation;
            this.attempts = attempts;
            this.retryAfterMs = retryAfterMs;
            this.nextRetryAtElapsedMs = nextRetryAtElapsedMs;
        }
    }
}
