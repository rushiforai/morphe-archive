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
public final class ImageProbe implements GalleryRepair.Probe {
    static final int REMEMBERED = 256;
    /** How long after a gallery's first lookup another may start: they run one after another. */
    static final long LOOKUP_MS = 15_000;
    private static final String TAG = "edbfi";
    // The answer to a HEAD has no body.
    private static final int MAX_BYTES = 64 * 1024;

    private final GalleryRepair.Probe network;
    // Null for a probe that remembers nothing.
    private final Map<String, Boolean> answers;

    /** A probe over {@code transport}, waiting {@code timeoutMs} to connect and for the answer. */
    public ImageProbe(final Http.Transport transport, final int timeoutMs, boolean remember) {
        this(new GalleryRepair.Probe() {
            @Override
            public boolean exists(String url) throws IOException {
                return head(transport, url, timeoutMs);
            }
        }, remember);
    }

    /** A remembering probe that asks {@code network}. */
    ImageProbe(GalleryRepair.Probe network) {
        this(network, true);
    }

    private ImageProbe(GalleryRepair.Probe network, boolean remember) {
        this.network = network;
        this.answers = !remember ? null : new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > REMEMBERED;
            }
        };
    }

    @Override
    public boolean exists(String url) throws IOException {
        if (remembers(url)) return true;
        boolean answer = network.exists(url);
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
     * One gallery's lookups. {@link #LOOKUP_MS} after the first, the next one fails instead of being sent, and
     * {@link GalleryRepair} sends none after a failed one: a gallery of lost images on a slow connection still opens,
     * without them.
     */
    public final class Lookup implements GalleryRepair.Probe {
        private final long limitNanos;
        private long startedNanos;
        private boolean started;
        private boolean failed;

        Lookup(long limitMs) {
            limitNanos = limitMs * 1_000_000;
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
                if (now - startedNanos > limitNanos) {
                    Log.w(TAG, "Gallery search ran out of time at " + url);
                    throw new IOException("No time left to look up " + url);
                }
                return ImageProbe.this.exists(url);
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
            int status = transport.send("HEAD", url, headers, null, false, timeoutMs, MAX_BYTES).status;
            // Only 404 says the image is gone. Anything else is a refusal, such as a rate limit or a block (403).
            if (status != 200 && status != 404) throw new IOException("HTTP " + status);
            return status == 200;
        } catch (IOException error) {
            Log.w(TAG, "Gallery image lookup failed: " + url, error);
            throw error;
        }
    }
}
