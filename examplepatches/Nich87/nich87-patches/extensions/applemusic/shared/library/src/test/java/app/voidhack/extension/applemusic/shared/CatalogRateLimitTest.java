package app.voidhack.extension.applemusic.shared;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class CatalogRateLimitTest {
    @Test public void parsesSecondsAndGmtDatesWithoutOverflowOrPartialParsing() {
        long now = 784111777000L; // Sun, 06 Nov 1994 08:49:37 GMT
        assertEquals(0, CatalogRateLimit.parseRetryAfterMs(" 0 ", now));
        assertEquals(120000, CatalogRateLimit.parseRetryAfterMs("\t120 ", now));
        assertEquals(10000, CatalogRateLimit.parseRetryAfterMs(" Sun, 06 Nov 1994 08:49:47 GMT ", now));
        assertEquals(0, CatalogRateLimit.parseRetryAfterMs("Sun, 06 Nov 1994 08:49:00 GMT", now));
        for (String invalid : new String[]{null, "", " ", "-1", "2.5", "+5", "1s",
                "Sun, 06 Nov 1994 08:49:47 GMT junk", "Sun, 99 Nov 1994 08:49:47 GMT"}) {
            assertEquals(-1, CatalogRateLimit.parseRetryAfterMs(invalid, now));
        }
        assertEquals(Long.MAX_VALUE, CatalogRateLimit.parseRetryAfterMs("9223372036854775807", now));
        assertEquals(Long.MAX_VALUE, CatalogRateLimit.parseRetryAfterMs("99999999999999999999999999", now));
    }

    @Test public void acceptsAllHttpDateFormatsAndRejectsInvalidWidths() {
        long now = 784111777000L;
        for (String valid : List.of("Sun, 06 Nov 1994 08:49:47 GMT",
                "Sunday, 06-Nov-94 08:49:47 GMT", "Sun Nov  6 08:49:47 1994",
                "Sun Nov 06 08:49:47 1994")) {
            assertEquals(valid, 10000, CatalogRateLimit.parseRetryAfterMs(valid, now));
        }
        for (String invalid : List.of("Sun, 6 Nov 1994 08:49:47 GMT", "Sun, 06 Nov 94 08:49:47 GMT",
                "Sun, 06 Nov 1994 8:49:47 GMT", "Sun, 06 Nov 1994 08:9:47 GMT",
                "Sun, 06 Nov 1994 08:49:7 GMT", "Sun, 06 Nov 1994 08:49:47 UTC",
                "Sunday, 06 Nov 1994 08:49:47 GMT", "Sun, 06-Nov-94 08:49:47 GMT",
                "Sunday, 06-Nov-1994 08:49:47 GMT", "Sunday, 6-Nov-94 08:49:47 GMT",
                "Sun Nov 6 08:49:47 1994", "Sun Nov  6 08:49:47 94", "Sun Nov  6 24:49:47 1994",
                "Sun Nov  6 08:49:47 1994 GMT", "Mon, 06 Nov 1994 08:49:47 GMT")) {
            assertEquals(invalid, -1, CatalogRateLimit.parseRetryAfterMs(invalid, now));
        }
    }

    @Test public void rfc850YearsUseTheFiftyYearBoundaryRelativeToTheResponse() {
        long now = 784111777000L;
        assertEquals(1577923200000L, CatalogRateLimit.parseRetryAfterMs("Sunday, 06-Nov-44 08:49:37 GMT", now));
        assertEquals(0, CatalogRateLimit.parseRetryAfterMs("Monday, 06-Nov-44 08:49:38 GMT", now));
        assertEquals(0, CatalogRateLimit.parseRetryAfterMs("Tuesday, 06-Nov-45 08:49:37 GMT", now));
    }

    @Test public void stopDuringLong429PreservesDeadlineButReportsCancellation() {
        AtomicBoolean stopped = new AtomicBoolean();
        CatalogRateLimit policy = new CatalogRateLimit(stopped, () -> time, () -> 0, ms -> time += ms);
        assertThrows(CancellationException.class, () -> policy.execute("search", () -> {
            stopped.set(true);
            throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 429, "search", "200");
        }));
        assertEquals(200000, policy.remainingMs());
        assertEquals(1, policy.lastLimit().attempts);
        assertEquals(0, time);
    }

    public static final class Vector {
        final String[] items;
        boolean released;
        Vector(String... items) { this.items = items; }
        public long size() { return items.length; }
        public String get(long i) { return items[(int) i]; }
        public void deallocate() { released = true; }
    }

    public static final class Headers {
        final Vector keys = new Vector("date", "rEtRy-AfTeR");
        Vector values = new Vector("today", "17");
        boolean fail;
        public Vector getHeadersKeys() { return keys; }
        public Vector getHeadersValues() {
            if (fail) throw new IllegalStateException();
            return values;
        }
    }

    @Test public void readsLongIndexedNativeHeadersAndClosesHandlesOnAllPaths() {
        Headers response = new Headers();
        assertEquals("17", AmpCatalog.retryAfter(response));
        assertTrue(response.keys.released && response.values.released);
        response = new Headers();
        response.values = new Vector("today");
        assertNull(AmpCatalog.retryAfter(response));
        assertTrue(response.keys.released && response.values.released);
        response = new Headers();
        response.values = null;
        assertNull(AmpCatalog.retryAfter(response));
        assertTrue(response.keys.released);
        response = new Headers();
        response.fail = true;
        assertNull(AmpCatalog.retryAfter(response));
        assertTrue(response.keys.released);
        assertNull(AmpCatalog.retryAfter(null));
        assertNull(AmpCatalog.retryAfter(new Object()));
    }

    private long time;
    private final CatalogRateLimit limits = new CatalogRateLimit(new AtomicBoolean(),
            () -> time, () -> 0L, ms -> { assertTrue(ms <= 100); time += ms; });

    @Test public void waitsAtCapThenRetriesAndPacesSubsequentSearches() throws Exception {
        List<Long> attempts = new ArrayList<>(), seconds = new ArrayList<>();
        limits.setCountdown(seconds::add);
        CatalogRateLimit.Request get = () -> {
            attempts.add(time);
            if (attempts.size() == 2) throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 429, "search", "120");
            return new byte[0];
        };
        limits.execute("search", get);
        limits.execute("search", get);
        limits.execute("search", get);
        assertEquals(List.of(0L, 400L, 120400L, 121000L), attempts);
        assertEquals(121, seconds.size());
        for (int i = 0; i <= 120; i++) assertEquals(120 - i, seconds.get(i).longValue());
        assertEquals(1, limits.retries());
        assertEquals(120000, limits.waitedMs());
    }

    @Test public void longCooldownSkipsRequestsAcrossOperationsUntilSafeToWait() throws Exception {
        CatalogRateLimit.Exhausted limit = assertThrows(CatalogRateLimit.Exhausted.class,
                () -> limits.execute("equivalents", () -> {
                    throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 429, "equivalents", "180");
                }));
        assertEquals(180000, limit.nextRetryAtElapsedMs);
        assertEquals(180000, limit.retryAfterMs);
        assertEquals(1, limit.attempts);
        assertThrows(CatalogRateLimit.Exhausted.class, () -> limits.execute("isrc", () -> {
            fail("No request during cooldown");
            return null;
        }));
        assertEquals(0, time);
        time = 170000;
        limits.execute("isrc", () -> { assertEquals(180000, time); return new byte[0]; });
        assertEquals(0, limits.remainingMs());
    }
}
