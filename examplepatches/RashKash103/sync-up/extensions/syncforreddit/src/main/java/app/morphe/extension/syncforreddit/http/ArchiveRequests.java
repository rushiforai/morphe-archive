package app.morphe.extension.syncforreddit.http;

import androidx.annotation.Nullable;


import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorServer;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;
import app.morphe.extension.shared.requests.Requester;

/**
 * Requests to the archives the undelete patches read from.
 *
 * <p>These are free community services, and a feed can ask for dozens of images at once, so
 * the calls are held to a few at a time and spaced apart. They are also slow enough to matter:
 * without a timeout a stalled lookup holds an image loading thread indefinitely, which is worse
 * than simply not recovering the image.
 */
public final class ArchiveRequests {
    /** Enough to keep a feed moving without flooding the archive. */
    private static final int CONCURRENT_REQUESTS = 2;

    private static final long MINIMUM_SPACING_MS = 250;

    /**
     * How long anything waits on an archive.
     *
     * <p>These calls are made while a thread's comments are held, so this is time the comments
     * are not on screen. A wait of fifteen seconds was one a reader noticed on every thread that
     * held anything removed, for the whole of an outage.
     */
    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 5_000;

    /** Consecutive failures from one host before it is left alone for a while. */
    private static final int FAILURES_BEFORE_RESTING = 2;

    /** How long a host that is not answering is left alone. */
    private static final long REST_FOR_MS = 5 * 60_000;

    /**
     * What each host has done lately.
     *
     * <p>Kept per host: these are several separate services, and one of them being down says
     * nothing about the others.
     */
    private static final ConcurrentHashMap<String, AtomicInteger> refusals =
            new ConcurrentHashMap<>();
    private static final Map<String, Long> restingUntil = new ConcurrentHashMap<>();

    private static final Semaphore inFlight = new Semaphore(CONCURRENT_REQUESTS, true);
    private static final Object spacingLock = new Object();
    private static long lastRequestAt;

    private ArchiveRequests() {}

    /**
     * Distinguishes an archive that answered from one that could not be reached, which callers
     * cache the result of: a lookup that failed must not be remembered as one that came back
     * empty, or a single slow moment leaves everything unrecoverable until the app restarts.
     *
     * @return The response body.
     * @throws IOException If the archive could not be asked, including when it turns the request
     *                     away for asking too often.
     */
    public static String get(String url, String accept) throws IOException {
        return get(url, accept, null);
    }

    /** What a host said, whether or not it was willing to answer. */
    public static final class Said {
        public final int code;
        public final String body;

        Said(int code, String body) {
            this.code = code;
            this.body = body;
        }

        public boolean answered() {
            return code == HttpURLConnection.HTTP_OK;
        }
    }

    /**
     * The same, but handing back what a refusal said rather than throwing it away.
     *
     * <p>For a service that explains itself. A frontend somebody hosts answers a post it cannot
     * fetch with a page saying why — age-restricted, rate-limited, blocked — and that sentence
     * is the only thing that tells a reader what happened. Losing it leaves them with a bare
     * status code, or worse, whatever the app does next.
     *
     * <p>Restrained and rested exactly as above: a host that will not answer is still left
     * alone, since a refusal costs it the same as an answer.
     */
    public static Said getEvenIfRefused(String url, String accept) throws IOException {
        return getEvenIfRefused(url, accept, READ_TIMEOUT_MS);
    }

    /**
     * The same, waiting longer.
     *
     * <p>Five seconds is right for an archive asked about something already on the screen: that
     * wait is time a thread's comments are *not* on the screen, which is why it is short. It is
     * wrong for a service that is the content — a mirrored post has nothing to show until it
     * answers, so giving up at five seconds shows the reader a failure where waiting would have
     * shown them the post. Measured: a post timed out at five and arrived on the next ask.
     */
    public static Said getEvenIfRefused(String url, String accept, int waitMs)
            throws IOException {
        return getEvenIfRefused(url, accept, waitMs, null);
    }

    /** The same, with headers of its own — a password for the reader's own server, say. */
    public static Said getEvenIfRefused(String url, String accept, int waitMs,
                                        @Nullable Map<String, String> alsoSend)
            throws IOException {
        try {
            return new Said(HttpURLConnection.HTTP_OK, get(url, accept, alsoSend, waitMs));
        } catch (Refused refused) {
            return new Said(refused.code, refused.body);
        }
    }

    /** A host that answered, but with a refusal. Carries what it said. */
    private static final class Refused extends IOException {
        final int code;
        final String body;

        Refused(int code, String body) {
            super("The archive answered " + code);
            this.code = code;
            this.body = body;
        }
    }

    /**
     * The same, with headers of its own. Imgur's API wants the client id named in one, and it
     * is asked for an album the same way and under the same restraint as everything else here.
     *
     * @param alsoSend Headers to send beside the Accept, or null for none.
     */
    public static String get(String url, String accept, Map<String, String> alsoSend)
            throws IOException {
        return get(url, accept, alsoSend, READ_TIMEOUT_MS);
    }

    /** The same, with how long to wait for an answer. */
    public static String get(String url, String accept, Map<String, String> alsoSend, int waitMs)
            throws IOException {
        String host = hostOf(url);
        // An archive that has just failed twice is not asked again for a while. Without this an
        // outage is paid for over and over — once per thread holding anything removed, every
        // one of them waiting out the timeout before the comments appear.
        Long until = restingUntil.get(host);
        if (until != null && System.currentTimeMillis() < until) {
            throw new IOException(host + " is not answering; leaving it alone for now");
        }

        try {
            inFlight.acquire();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted waiting to call the archive", ex);
        }

        try {
            space();

            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", accept);
            if (alsoSend != null) {
                for (Map.Entry<String, String> each : alsoSend.entrySet()) {
                    connection.setRequestProperty(each.getKey(), each.getValue());
                }
            }
            // A server the reader runs themselves is very often behind one asking for a client
            // certificate, and a certificate names whoever holds it — so it is offered to that
            // one host and to nothing else, asked of the address rather than of the caller.
            for (MirrorSite site : MirrorSites.all()) {
                if (MirrorAddress.isOurAddress(site, url)) {
                    MirrorServer.offerOn(site, connection);
                    break;
                }
            }
            connection.setUseCaches(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(waitMs);

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                // Read before disconnecting: what a refusal says is the only thing that
                // explains it, and `getEvenIfRefused` hands it to whoever asked.
                String said = "";
                try {
                    said = Requester.parseErrorStringAndDisconnect(connection);
                } catch (Throwable ignored) {
                    connection.disconnect();
                }
                Logger.printInfo(() -> "The archive answered " + code + " for " + url);
                // **A refusal is the host answering.** It must not count against it, or a
                // handful of posts the service genuinely will not serve — an age-restricted one
                // answers 404 — rests the host and every request after that fails as though it
                // were down. That is exactly what happened: a few such posts and then nothing
                // worked for five minutes.
                answering(host);
                throw new Refused(code, said == null ? "" : said);
            }
            String answered = Requester.parseStringAndDisconnect(connection);
            answering(host);
            return answered;
        } catch (Refused refused) {
            // Answered, just not with what was asked for. Already counted as an answer above.
            throw refused;
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not reach the archive for " + url + ": " + ex);
            notAnswering(host);
            throw ex;
        } finally {
            inFlight.release();
        }
    }

    /** Remembered so that a host which comes back is asked again straight away. */
    private static void answering(String host) {
        refusals.remove(host);
        restingUntil.remove(host);
    }

    private static void notAnswering(String host) {
        // Not Map.computeIfAbsent, which arrived in API 24 and throws below it. Asked of
        // ConcurrentHashMap rather than of Map, since putIfAbsent on the interface is API 24
        // as well while the one on the concurrent map has always been there.
        AtomicInteger seen = refusals.get(host);
        if (seen == null) {
            AtomicInteger first = new AtomicInteger();
            AtomicInteger raced = refusals.putIfAbsent(host, first);
            seen = raced == null ? first : raced;
        }
        int failed = seen.incrementAndGet();
        if (failed >= FAILURES_BEFORE_RESTING) {
            restingUntil.put(host, System.currentTimeMillis() + REST_FOR_MS);
            refusals.remove(host);
            Logger.printInfo(() -> host + " has not answered " + failed
                    + " times; leaving it alone for " + (REST_FOR_MS / 60_000) + " minutes");
        }
    }

    private static String hostOf(String url) {
        try {
            String host = new URL(url).getHost();
            return host == null ? url : host;
        } catch (IOException ex) {
            return url;
        }
    }

    private static void space() {
        long waitFor;
        synchronized (spacingLock) {
            long now = System.currentTimeMillis();
            waitFor = Math.max(0, lastRequestAt + MINIMUM_SPACING_MS - now);
            lastRequestAt = now + waitFor;
        }

        if (waitFor > 0) {
            try {
                Thread.sleep(waitFor);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
