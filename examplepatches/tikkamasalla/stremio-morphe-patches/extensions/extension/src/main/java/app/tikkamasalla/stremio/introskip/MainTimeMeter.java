package app.tikkamasalla.stremio.introskip;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main-thread time spent in the mod's stream-list hooks for one open of a stream list, by part.
 * Pure (no android classes). {@link #line()} gives the single log line once the total passes the
 * threshold, and null otherwise or when it was already given.
 */
final class MainTimeMeter {
    static final long LOG_OVER_NS = 8000000L;

    private final Map<String, Long> parts = new LinkedHashMap<String, Long>();
    private long totalNs;
    private int rows;
    private boolean logged;

    synchronized void add(String part, long ns, int rowCount) {
        if (ns < 0L) ns = 0L;
        Long old = parts.get(part);
        parts.put(part, (old == null ? 0L : old) + ns);
        totalNs += ns;
        if (rowCount > rows) rows = rowCount;
    }

    synchronized long partNs(String part) {
        Long v = parts.get(part);
        return v == null ? 0L : v;
    }

    /** "menu-main ms=<n> rows=<n> parts=<name:ms,...>" once the total is over the threshold; else null. */
    synchronized String line() {
        if (logged || totalNs <= LOG_OVER_NS) return null;
        logged = true;
        StringBuilder sb = new StringBuilder("menu-main ms=").append(ms(totalNs)).append(" rows=").append(rows)
                .append(" parts=");
        boolean first = true;
        for (Map.Entry<String, Long> e : parts.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append(e.getKey()).append(':').append(ms(e.getValue()));
        }
        return sb.toString();
    }

    private static long ms(long ns) {
        return Math.round(ns / 1000000.0);
    }
}
