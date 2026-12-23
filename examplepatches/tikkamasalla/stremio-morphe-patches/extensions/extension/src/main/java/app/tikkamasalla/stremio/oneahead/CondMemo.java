package app.tikkamasalla.stremio.oneahead;

import java.util.HashMap;

/**
 * What the bridge has decided for each single-database intro of ONE playback item, so the
 * decision cannot flip back and forth while the item plays (a flip changes the segment key
 * and the app skips the same intro twice, or brings a dropped mark back).
 *
 * Rules, per (item, range):
 * <ul>
 * <li>a range the app has already auto-skipped (the stated edges, or the edges a replacement
 * gave it) is never replaced, moved or dropped afterwards: the last decision is repeated;</li>
 * <li>a dropped range stays dropped for the item, whatever verdict arrives later;</li>
 * <li>a confirmed range (audio verdict or template agreement) cannot be dropped or moved once
 * the playhead is within {@link #CONFIRMED_LOCK_S} of its start;</li>
 * <li>a replacement made earlier is repeated once the playhead is within 2 s of the earlier
 * of the two starts (the decision does not fall back to the stated edges there).</li>
 * </ul>
 * The memory is cleared when the media is reset. Pure: no Android, no IO.
 */
public final class CondMemo {
    /** A confirmed range is locked once the playhead is this close to its start (s). */
    public static final double CONFIRMED_LOCK_S = 30.0;

    /** What the caller knows about the segment list. */
    public interface Env {
        /** True when a range with these edges could be used: sane and not overlapping another segment. */
        boolean placeable(double start, double end);

        /** True when the app has already auto-skipped the intro with exactly these edges in this item. */
        boolean skipped(double start, double end);
    }

    private static final class Entry {
        boolean confirmed;
        boolean dropped;
        EdgeMerge.CondAction last;
    }

    private final HashMap<String, Entry> map = new HashMap<>();

    /** Forget everything (media reset). */
    public synchronized void clear() {
        map.clear();
    }

    /**
     * The decision for one single-database intro with the stated edges {@code start}/{@code end}.
     * {@code key} identifies (item, stated range). A repeat of an earlier decision is the same object.
     */
    public synchronized EdgeMerge.CondAction decide(String key, DbAudioVerify.Cond verdict, double[] template,
                                                    double start, double end, double runtime, boolean late,
                                                    double playhead, Env env) {
        Entry e = map.get(key);
        if (e == null) {
            e = new Entry();
            map.put(key, e);
        }
        if (e.dropped) return new EdgeMerge.CondAction(EdgeMerge.COND_DROP, start, end, null);
        EdgeMerge.CondAction last = e.last;
        boolean movedBefore = last != null && last.action == EdgeMerge.COND_SHIFT;
        boolean skipped = env.skipped(start, end) || (movedBefore && env.skipped(last.start, last.end));
        if (skipped) {
            return last != null ? repeat(last) : new EdgeMerge.CondAction(EdgeMerge.COND_KEEP, start, end, null);
        }
        if (last != null) {
            boolean confirmedLock = e.confirmed && playhead >= 0 && playhead >= start - CONFIRMED_LOCK_S;
            boolean movedLock = movedBefore && playhead >= 0 && playhead >= Math.min(start, last.start) - 2.0;
            if (confirmedLock || movedLock) return repeat(last);
        }
        EdgeMerge.CondAction a = EdgeMerge.dbConditional(verdict, template, start, end, runtime, late, playhead);
        if (a.action == EdgeMerge.COND_SHIFT && !env.placeable(a.start, a.end)) {
            boolean templateReplace = a.log != null && a.log.startsWith(EdgeMerge.COND_TEMPLATE_REPLACE);
            if (templateReplace) {
                // the template's place is not usable: the audio verdict decides the stated range
                a = EdgeMerge.dbConditional(verdict, start, end, runtime, late);
                if (a.action == EdgeMerge.COND_KEEP) {
                    a = new EdgeMerge.CondAction(EdgeMerge.COND_KEEP, start, end, EdgeMerge.COND_TEMPLATE_REFUSED);
                }
            }
            if (a.action == EdgeMerge.COND_SHIFT && !env.placeable(a.start, a.end)) {
                a = new EdgeMerge.CondAction(EdgeMerge.COND_DROP, start, end, EdgeMerge.COND_REJECTED);
            }
        }
        if ((verdict != null && verdict.state == DbAudioVerify.Cond.CONFIRMED)
                || EdgeMerge.COND_TEMPLATE_CONFIRMED.equals(a.log)) {
            e.confirmed = true;
        }
        e.last = a;
        if (a.action == EdgeMerge.COND_DROP) e.dropped = true;
        return a;
    }

    /** The same decision again (same edges, same log word: the bridge logs each word once per range). */
    private static EdgeMerge.CondAction repeat(EdgeMerge.CondAction a) {
        return a;
    }
}
