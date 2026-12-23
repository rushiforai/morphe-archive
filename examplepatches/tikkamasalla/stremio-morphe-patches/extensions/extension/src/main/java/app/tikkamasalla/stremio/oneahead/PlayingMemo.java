package app.tikkamasalla.stremio.oneahead;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Remembers, per playing file (video id) and per part (source tag + label), the on-device text or
 * theme range the viewer was shown, so a later load of the same file's stored result (a job that
 * finishes mid-episode, a re-open of the file) cannot move or drop it once it matters. Modelled on
 * {@link ListenerSource.Memo}. Pure, no Android.
 *
 * <ul>
 * <li>Locked: the range was skipped by the app, or the playhead is within {@link #LOCK_S} of its
 * start (or past it). A locked range comes back exactly as remembered, whatever the new load says.</li>
 * <li>A result that arrives with the range starting less than {@link #MIN_LEAD_S} ahead of the
 * playhead (or the playhead already inside it) is flagged late and keeps its automatic flag: the
 * player's late-arrival rule decides whether the remainder is skipped.</li>
 * <li>Otherwise the newest load replaces the remembered range.</li>
 * </ul>
 * Entries are kept per video id across media resets (bounded, oldest out), so re-opening the same
 * file in this process finds the same decision.
 */
public final class PlayingMemo {
    public static final double LOCK_S = 30.0;
    public static final double MIN_LEAD_S = 3.0;
    static final int MAX_ENTRIES = 24;

    /** Whether the app already skipped the range with this key ("label@start-end"). */
    public interface Env {
        boolean skipped(String key);
    }

    /** What the caller must use. {@code found=false}: no range. */
    public static final class Result {
        public final boolean found, auto, locked, late;
        public final double start, end;
        /** The caller's extra number and word, remembered with the range (the text scan's roll start and rule). */
        public final double aux;
        public final String tag;

        Result(boolean found, double start, double end, boolean auto, boolean locked, boolean late,
               double aux, String tag) {
            this.found = found;
            this.start = start;
            this.end = end;
            this.auto = auto;
            this.locked = locked;
            this.late = late;
            this.aux = aux;
            this.tag = tag;
        }
    }

    private static final class Entry {
        String label;
        double start, end;
        boolean auto, provisional;
        double aux;
        String tag;
    }

    private final Map<String, Entry> map = new LinkedHashMap<String, Entry>();

    /** The key the bridge's Segment gives a range. */
    public static String segKey(String label, double start, double end) {
        return label + "@" + start + "-" + end;
    }

    /**
     * Applies one load. {@code found} false = the new load has no such range. {@code posSec} negative =
     * unknown. {@code env} may be null. {@code aux} and {@code tag} ride along with the range.
     */
    public synchronized Result apply(String vid, String part, String label, boolean found, double start,
                                     double end, boolean auto, double aux, String tag, double posSec, Env env) {
        return apply(vid, part, label, found, start, end, auto, false, aux, tag, posSec, env);
    }

    public synchronized Result apply(String vid, String part, String label, boolean found, double start,
                                     double end, boolean auto, boolean provisional, double aux, String tag,
                                     double posSec, Env env) {
        String k = vid + "|" + part;
        Entry en = map.get(k);
        if (en != null && !(en.provisional && found && (!provisional || start > en.end))) {
            boolean locked = (env != null && env.skipped(segKey(en.label, en.start, en.end)))
                    || (posSec >= 0 && posSec >= en.start - LOCK_S);
            if (locked) {
                if (found && "theme|OP".equals(part)
                        && Math.abs(start - en.start) <= 2.5 && end > en.end + 1.0) {
                    en.end = end;
                    if (!provisional) en.provisional = false;
                    boolean late = en.auto && posSec >= 0 && en.start - posSec < MIN_LEAD_S;
                    return new Result(true, en.start, en.end, en.auto, false, late, en.aux, en.tag);
                }
                return new Result(true, en.start, en.end, en.auto, true, false, en.aux, en.tag);
            }
        }
        if (!found) {
            map.remove(k);
            return new Result(false, Double.NaN, Double.NaN, false, false, false, Double.NaN, "none");
        }
        boolean late = auto && posSec >= 0 && start - posSec < MIN_LEAD_S;
        Entry ne = new Entry();
        ne.label = label;
        ne.start = start;
        ne.end = end;
        // Late no longer means button-only (owner, 2026-11-21: skips are automatic). The range keeps
        // its automatic flag; the player's late-arrival rule (no seek key and no jump since playback
        // ran into the range, at least 5 s left) decides whether the remainder is skipped.
        ne.auto = auto;
        ne.provisional = provisional;
        ne.aux = aux;
        ne.tag = tag;
        map.remove(k);
        map.put(k, ne);
        while (map.size() > MAX_ENTRIES) {
            map.remove(map.keySet().iterator().next());
        }
        return new Result(true, ne.start, ne.end, ne.auto, false, late, aux, tag);
    }

    /** Retracts an unconfirmed provisional entry so a rejected partial never locks out a real match. */
    public synchronized void retractProvisional(String vid, String part) {
        Entry en = map.get(vid + "|" + part);
        if (en != null && en.provisional) map.remove(vid + "|" + part);
    }

    public synchronized int size() {
        return map.size();
    }

    public synchronized void clear() {
        map.clear();
    }
}
