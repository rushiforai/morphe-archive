// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.previews;

import android.os.SystemClock;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The links whose previews failed with an answer lately. Glide asks again each time a failed preview scrolls back into
 * view: a lookup that remembers its failures fails those again without asking for a while.
 */
public final class RecentFailures {
    /**
     * How long a failure is remembered, by a clock that runs while the phone sleeps and that setting its time doesn't
     * move.
     */
    private static final long RETRY_AFTER_MS = 5 * 60_000;
    private static final int MAX_LINKS = 256;

    private final Map<String, Long> failed = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > MAX_LINKS;
        }
    };

    /** Whether the link's preview failed less than {@link #RETRY_AFTER_MS} ago. */
    public synchronized boolean has(String url) {
        Long at = failed.get(url);
        if (at == null) return false;
        if (SystemClock.elapsedRealtime() - at < RETRY_AFTER_MS) return true;
        // Reading moved it to the young end of the access order: drop it, so stale links age out first.
        failed.remove(url);
        return false;
    }

    /** Remembers that the link's preview failed now. */
    public synchronized void add(String url) {
        failed.put(url, SystemClock.elapsedRealtime());
    }
}
