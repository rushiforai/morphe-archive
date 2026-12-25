// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.media;

import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Asks i.redd.it whether a gallery image exists: 200 for one that does, 404 and a placeholder for one that doesn't. A
 * refusal or server error says nothing about the image, so it fails the lookup and {@link GalleryRepair} leaves the
 * gallery for a later repair to try again.
 *
 * <p>A remembering probe keeps the images found, the most recently used {@link #REMEMBERED} of them, for an app that
 * repairs the same cached gallery each time it opens. "Not found" isn't kept, since Reddit may still finish an
 * unprocessed image; nor are failed lookups.
 */
public final class ImageProbe {
    static final int REMEMBERED = 256;
    /** A gallery's time for its lookups, which run one after another, from the first one. */
    static final long LOOKUP_MS = 15_000;
    private static final String TAG = "edbfi";

    /** Asks for one image, waiting {@code timeoutMs} to connect and for each read; a fake in tests. */
    interface Network {
        boolean exists(String url, int timeoutMs) throws IOException;
    }

    private final Network network;
    private final int timeoutMs;
    // Null for a probe that remembers nothing.
    private final Map<String, Boolean> answers;

    /** A probe over {@code transport}, waiting at most {@code timeoutMs} to connect and for each read. */
    public ImageProbe(Http.Transport transport, int timeoutMs, boolean remember) {
        this((url, timeout) -> head(transport, url, timeout), timeoutMs, remember);
    }

    ImageProbe(Network network, int timeoutMs, boolean remember) {
        this.network = network;
        this.timeoutMs = timeoutMs;
        this.answers = !remember ? null : new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > REMEMBERED;
            }
        };
    }

    private boolean ask(String url, int timeout) throws IOException {
        boolean answer = network.exists(url, timeout);
        if (answer && answers != null) {
            synchronized (answers) {
                answers.put(url, true);
            }
        }
        return answer;
    }

    private boolean remembers(String url) {
        if (answers == null) return false;
        synchronized (answers) {
            return answers.get(url) != null;
        }
    }

    /** This probe for one gallery's repair. */
    public Lookup lookup() {
        return new Lookup(LOOKUP_MS);
    }

    /**
     * One gallery's lookups. Each waits no longer than what is left of {@link #LOOKUP_MS} since the first, to connect
     * and for each read, and fails unsent with nothing left. {@link GalleryRepair} sends none after a failed one: a
     * gallery of lost images on a slow connection still opens, without them.
     */
    public final class Lookup implements GalleryRepair.Probe {
        private final long limitMs;
        private long startedNanos;
        private boolean started;
        private boolean failed;

        Lookup(long limitMs) {
            this.limitMs = limitMs;
        }

        @Override
        public boolean exists(String url) throws IOException {
            if (remembers(url)) return true;
            long now = System.nanoTime();
            if (!started) {
                started = true;
                startedNanos = now;
            }
            try {
                long leftMs = limitMs - (now - startedNanos) / 1_000_000;
                if (leftMs <= 0) {
                    Log.w(TAG, "Gallery search ran out of time at " + url);
                    throw new IOException("No time left to look up " + url);
                }
                return ask(url, (int) Math.min(timeoutMs, leftMs));
            } catch (IOException error) {
                failed = true;
                throw error;
            }
        }

        /** Whether a lookup failed, so an image left out of the gallery may still exist. */
        public boolean failed() {
            return failed;
        }
    }

    static boolean head(Http.Transport transport, String url, int timeoutMs) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", Http.systemUserAgent());
        headers.put("Accept", "image/*");
        try {
            // The answer to a HEAD has no body.
            int status = transport.send("HEAD", url, headers, null, false, timeoutMs, 0).status;
            // Only 404 says the image is gone. Anything else is a refusal, such as a rate limit or a block (403).
            if (status != 200 && status != 404) throw new IOException("HTTP " + status);
            return status == 200;
        } catch (IOException error) {
            Log.w(TAG, "Gallery image lookup failed: " + url, error);
            throw error;
        }
    }
}
