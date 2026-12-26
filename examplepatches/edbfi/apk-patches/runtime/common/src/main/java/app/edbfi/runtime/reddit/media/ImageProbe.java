// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.media;

import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Asks i.redd.it whether the images of one gallery exist: 200 for one that does, 404 and a placeholder for one that
 * doesn't. A refusal or server error says nothing about the image, so it fails the lookup and {@link GalleryRepair}
 * leaves the gallery for a later repair to try again.
 *
 * <p>Each lookup waits no longer than what is left of {@link #LOOKUP_MS} since the first, to connect and for each read,
 * and fails unsent with nothing left. {@link GalleryRepair} sends none after a failed one: a gallery of lost images on a
 * slow connection still opens, without them. Nothing is kept for the next repair, which starts over: with at most 20
 * images in a gallery, only lookups of about a second each run out of time.
 */
public final class ImageProbe implements GalleryRepair.Probe {
    /** A gallery's time for its lookups, which run one after another, from the first one. */
    static final long LOOKUP_MS = 15_000;
    private static final String TAG = "edbfi";

    private final Http.Transport transport;
    private final int timeoutMs;
    private final long limitMs;
    private long startedNanos;
    private boolean started;
    private boolean failed;

    /** One gallery's lookups over {@code transport}, each waiting at most {@code timeoutMs} to connect and for each read. */
    public ImageProbe(Http.Transport transport, int timeoutMs) {
        this(transport, timeoutMs, LOOKUP_MS);
    }

    ImageProbe(Http.Transport transport, int timeoutMs, long limitMs) {
        this.transport = transport;
        this.timeoutMs = timeoutMs;
        this.limitMs = limitMs;
    }

    @Override
    public boolean exists(String url) throws IOException {
        long now = System.nanoTime();
        if (!started) {
            started = true;
            startedNanos = now;
        }
        try {
            long leftMs = limitMs - (now - startedNanos) / 1_000_000;
            if (leftMs <= 0) throw new IOException("No time left");
            Map<String, String> headers = new LinkedHashMap<>();
            headers.put("User-Agent", Http.systemUserAgent());
            headers.put("Accept", "image/*");
            // The answer to a HEAD has no body.
            int status = transport.send("HEAD", url, headers, null, (int) Math.min(timeoutMs, leftMs), 0).status;
            // Only 404 says the image is gone. Anything else is a refusal, such as a rate limit or a block (403).
            if (status != 200 && status != 404) throw new IOException("HTTP " + status);
            return status == 200;
        } catch (IOException error) {
            Log.w(TAG, "Gallery image lookup failed: " + url, error);
            failed = true;
            throw error;
        }
    }

    /** Whether a lookup failed, so an image left out of the gallery may still exist. */
    public boolean failed() {
        return failed;
    }
}
