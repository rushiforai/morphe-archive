package app.pcx.rev;

import android.os.SystemClock;
import android.util.Log;
import java.util.LinkedHashMap;

/**
 * Warms the cache for tiles the app shows WITHOUT a PC rating, so the next time such a tile is built (the same or a later search, for 14 days)
 * it carries outside stars. Gentle by construction: per results page only the first 12 such tiles are looked at; one lookup every 8 s; a new
 * results page drops what is still waiting; every request goes through its source's gate (at least 3 s between two requests to the same site, a
 * paused source is skipped; canadagroceryreviews is never asked from here, only from the product page) and the background budget of 60 requests an hour for everything together; nothing runs when "Outside reviews" is off.
 */
final class RevPrefetch {
    private RevPrefetch() {}

    private static final String TAG = "PCXREV";
    static final int PER_PAGE = 12;
    static final long SLOW_MS = 8000, PAGE_GAP_MS = 1500;

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Object[]> QUEUE = new LinkedHashMap<>();
    private static long lastTile, lastDone;
    private static int seen;
    private static Thread thread;

    /** A tile without a PC rating was built; cached = the cache already has a final answer for it (it still counts as one of the page's first 8). */
    static void offer(RevMatch.Prod p, boolean cached) {
        synchronized (LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastTile > PAGE_GAP_MS) {
                QUEUE.clear();
                seen = 0;
            }
            lastTile = now;
            if (seen >= PER_PAGE) return;
            seen++;
            if (cached || QUEUE.containsKey(p.code) || RevNet.budgetLeft() <= 0) return;
            QUEUE.put(p.code, new Object[] {p});
            if (thread == null) {
                thread = new Thread(new Runnable() {
                    @Override public void run() { loop(); }
                }, "pcx-prefetch");
                thread.setDaemon(true);
                thread.setPriority(Thread.MIN_PRIORITY + 1);
                thread.start();
            }
            LOCK.notifyAll();
        }
    }

    private static void loop() {
        while (true) {
            RevMatch.Prod p;
            synchronized (LOCK) {
                try {
                    while (QUEUE.isEmpty()) LOCK.wait();
                    long now = SystemClock.elapsedRealtime();
                    if (RevNet.budgetLeft() <= 0) {
                        QUEUE.clear();
                        Log.d(TAG, "prefetch: hourly budget used");
                        continue;
                    }
                    long wait = lastDone + SLOW_MS - now;
                    if (wait > 0) {
                        LOCK.wait(wait);
                        continue;
                    }
                    String key = QUEUE.keySet().iterator().next();
                    Object[] e = QUEUE.remove(key);
                    p = (RevMatch.Prod) e[0];
                } catch (InterruptedException e) {
                    return;
                }
            }
            try {
                if (PcxRev.on()) {
                    RevResult have = RevStore.get(p.code);
                    if (have == null || RevLookup.refillable(have)) {
                        long t0 = SystemClock.elapsedRealtime();
                        RevNet.origin(RevNet.PREFETCH);
                        RevResult r = RevLookup.run(p, have);
                        RevStore.put(r);
                        Log.d(TAG, "prefetch " + p.code + " none=" + r.none + (r.none ? "" : " " + r.avg + " (" + r.count + ")") + (r.miss.isEmpty() ? "" : " miss=" + r.miss)
                            + " in " + (SystemClock.elapsedRealtime() - t0) + " ms");
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "prefetch failed for " + p.code + ": " + t);
            }
            synchronized (LOCK) {
                lastDone = SystemClock.elapsedRealtime();
            }
        }
    }
}
