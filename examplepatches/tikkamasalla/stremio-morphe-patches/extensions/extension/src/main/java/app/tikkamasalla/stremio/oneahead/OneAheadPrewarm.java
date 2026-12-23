package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

/**
 * In-memory pre-warm state for the playing-episode job (app process only): holds at most one
 * background metadata/stream-list task keyed by (videoId, streamUrlHash) with a bounded TTL.
 * Never reads media, never starts a worker process, never writes disk, and never logs addresses.
 */
final class OneAheadPrewarm {
    static final long DEFAULT_TTL_MS = 120_000L;
    static final long DEFAULT_WAIT_MS = 20_000L;
    static final int MAX_BUNDLE_ROWS = 600;

    static final class Data {
        final List<String> seasonIds;
        final double runtimeSec;
        final String metaName;
        final Map<String, List<String[]>> rowsByEp;
        final Set<String> unairedIds;

        Data(Map<String, List<String[]>> rowsByEp) { this(null, 0.0, "", rowsByEp, null); }
        Data(List<String> seasonIds, double runtimeSec, String metaName, Map<String, List<String[]>> rowsByEp) {
            this(seasonIds, runtimeSec, metaName, rowsByEp, null);
        }
        Data(List<String> seasonIds, double runtimeSec, String metaName, Map<String, List<String[]>> rowsByEp,
             Set<String> unairedIds) {
            this.seasonIds = seasonIds == null ? null : new ArrayList<String>(seasonIds);
            this.runtimeSec = runtimeSec;
            this.metaName = metaName == null ? "" : metaName;
            this.rowsByEp = rowsByEp == null ? Collections.<String, List<String[]>>emptyMap() : rowsByEp;
            this.unairedIds = copySet(unairedIds);
        }
    }

    interface Task { Data run(BooleanSupplier cancelled) throws Exception; }

    static final class Taken {
        final long ageMs;
        final List<String[]> proxyRows;
        final List<String> seasonIds;
        final double runtimeSec;
        final String metaName;
        final Map<String, List<String[]>> rowsByEp;
        final Set<String> unairedIds;

        Taken(long ageMs, List<String[]> proxyRows, List<String> seasonIds, double runtimeSec,
              String metaName, Map<String, List<String[]>> rowsByEp) {
            this(ageMs, proxyRows, seasonIds, runtimeSec, metaName, rowsByEp, null);
        }

        Taken(long ageMs, List<String[]> proxyRows, List<String> seasonIds, double runtimeSec,
              String metaName, Map<String, List<String[]>> rowsByEp, Set<String> unairedIds) {
            this.ageMs = Math.max(0L, ageMs);
            this.proxyRows = proxyRows == null ? Collections.<String[]>emptyList() : proxyRows;
            this.seasonIds = seasonIds;
            this.runtimeSec = runtimeSec;
            this.metaName = metaName == null ? "" : metaName;
            this.rowsByEp = rowsByEp == null ? Collections.<String, List<String[]>>emptyMap() : rowsByEp;
            this.unairedIds = copySet(unairedIds);
        }
    }

    private static final class Slot {
        final String videoId;
        final long startedAtMs;
        /** SP-150: 0 while the slot was started at the stream screen and no stream is picked yet. Both under the monitor. */
        long urlHash;
        List<String[]> proxyRows;
        volatile boolean cancelled;
        boolean done;
        Data data;
        Thread thread;

        Slot(String videoId, long urlHash, long startedAtMs, List<String[]> proxyRows) {
            this.videoId = videoId; this.urlHash = urlHash;
            this.startedAtMs = startedAtMs; this.proxyRows = proxyRows;
        }
    }

    private final LongSupplier clock;
    private final long ttlMs;
    private Slot current;
    /** SP-150: age of the screen's task at the last start() that bound one; -1 when that start() began a new task. */
    private long lastBindAgeMs = -1L;

    OneAheadPrewarm() { this(System::currentTimeMillis, DEFAULT_TTL_MS); }
    OneAheadPrewarm(LongSupplier clock, long ttlMs) {
        this.clock = clock == null ? System::currentTimeMillis : clock;
        this.ttlMs = Math.max(1L, ttlMs);
    }

    /** Starts one pre-warm task, replacing and cancelling any prior one; false when disabled/invalid. */
    boolean start(boolean enabled, String videoId, long urlHash, List<String[]> proxyRows, final Task task) {
        synchronized (this) { lastBindAgeMs = -1L; } // SP-150: set again below only when this call binds the screen's task
        if (!enabled) { clear(); return false; }
        if (videoId == null || videoId.isEmpty() || urlHash == 0L || task == null) return false;
        synchronized (this) {
            Slot s = current;
            // SP-150: the task started at the stream screen for this episode is still worth having (running, or done
            // with something): the pick binds it to the picked stream instead of asking everything again.
            if (s != null && s.urlHash == 0L && !s.cancelled && videoId.equals(s.videoId) && (!s.done || s.data != null)) {
                long age = clock.getAsLong() - s.startedAtMs;
                if (age >= 0L && age <= ttlMs) {
                    s.urlHash = urlHash;
                    s.proxyRows = copyRows(proxyRows);
                    lastBindAgeMs = age;
                    return true;
                }
            }
            // inside the monitor (launch() re-enters it): the check above and the replacement are one step
            launch(new Slot(videoId, urlHash, clock.getAsLong(), copyRows(proxyRows)), task);
        }
        return true;
    }

    /**
     * SP-150: starts the task when the stream SCREEN opens, before any stream is picked: the season's episode list
     * and the neighbour episodes' stream lists do not depend on the pick. The slot has no stream yet, so nobody
     * can take it until start() binds it at the pick (or take() does, for a pick by hand). A slot of the same
     * video that is still alive is kept: no second task. True only when a new task was started.
     */
    boolean startEarly(boolean enabled, String videoId, final Task task) {
        if (!enabled) { clear(); return false; }
        if (videoId == null || videoId.isEmpty() || task == null) return false;
        synchronized (this) {
            Slot s = current;
            if (s != null && !s.cancelled && videoId.equals(s.videoId)) {
                long age = clock.getAsLong() - s.startedAtMs;
                if (age >= 0L && age <= ttlMs) return false;
            }
            // inside the monitor: two screens (or a screen and a pick) can never both start a task for one episode
            launch(new Slot(videoId, 0L, clock.getAsLong(), Collections.<String[]>emptyList()), task);
        }
        return true;
    }

    synchronized long lastBindAgeMs() { return lastBindAgeMs; }

    private void launch(final Slot slot, final Task task) {
        Thread t = new Thread(() -> {
            Data res = null;
            try {
                if (!slot.cancelled && !Thread.currentThread().isInterrupted())
                    res = sanitize(task.run(() -> slot.cancelled || Thread.currentThread().isInterrupted()));
            } catch (Throwable ignored) { res = null; }
            finally {
                synchronized (OneAheadPrewarm.this) {
                    if (!slot.cancelled) slot.data = res;
                    slot.done = true;
                    OneAheadPrewarm.this.notifyAll();
                }
            }
        }, "oneahead-prewarm");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY);
        synchronized (this) {
            cancelLocked(current);
            slot.thread = t;
            current = slot;
            t.start();
        }
    }

    /** Consumes the matching pre-warm if fresh (waiting up to maxWaitMs while in flight), else null. */
    Taken take(boolean enabled, String videoId, long urlHash, long maxWaitMs, BooleanSupplier abortWait) {
        if (!enabled) { clear(); return null; }
        if (videoId == null || videoId.isEmpty() || urlHash == 0L) return null;
        synchronized (this) {
            Slot s = current;
            if (s == null) return null;
            // SP-150: started at the stream screen and no pick bound it (a pick by hand): whoever plays this episode takes it.
            // (review) Not on a zero-wait look at a task that still runs: that returns nothing anyway (the slot has no
            // rows of its own), and a slot stamped here could no longer be bound by the pick.
            boolean unbound = s.urlHash == 0L && videoId.equals(s.videoId);
            if (unbound && !s.done && maxWaitMs == 0L) return null;
            if (unbound) s.urlHash = urlHash;
            if (!videoId.equals(s.videoId) || s.urlHash != urlHash) { cancelLocked(s); current = null; return null; }
            long age = clock.getAsLong() - s.startedAtMs;
            if (age < 0L || age > ttlMs) { cancelLocked(s); current = null; return null; }
            if (!s.done && maxWaitMs > 0L) {
                long deadline = System.currentTimeMillis() + maxWaitMs;
                while (current == s && !s.done && !s.cancelled) {
                    if (abortWait != null && abortWait.getAsBoolean()) break;
                    long curAge = clock.getAsLong() - s.startedAtMs;
                    if (curAge < 0L || curAge > ttlMs) break;
                    long left = deadline - System.currentTimeMillis();
                    if (left <= 0L) break;
                    try { wait(Math.min(left, 100L)); }
                    catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                }
            }
            if (current != s || s.cancelled) return null;
            age = clock.getAsLong() - s.startedAtMs;
            if (age < 0L || age > ttlMs) { cancelLocked(s); current = null; return null; }
            if (!s.done) {
                if (maxWaitMs == 0L) {
                    // Zero-wait: hand proxy rows now, keep the slot so the async refs
                    // (mergeWithQuery in candidates, logging prewarm used refs=) use full rows when done.
                    // A copy: the slot stays live and its list must not be shared with the taker.
                    return s.proxyRows.isEmpty() ? null
                            : new Taken(age, new ArrayList<String[]>(s.proxyRows), null, 0.0, "", Collections.<String, List<String[]>>emptyMap());
                }
                current = null;
                cancelLocked(s);
                return s.proxyRows.isEmpty() ? null
                        : new Taken(age, new ArrayList<String[]>(s.proxyRows), null, 0.0, "", Collections.<String, List<String[]>>emptyMap());
            }
            current = null;
            Data d = s.data;
            Map<String, List<String[]>> rows = d == null ? Collections.<String, List<String[]>>emptyMap() : d.rowsByEp;
            List<String> sids = d == null ? null : d.seasonIds;
            if (rows.isEmpty() && s.proxyRows.isEmpty() && (sids == null || sids.isEmpty())) return null;
            return new Taken(age, new ArrayList<String[]>(s.proxyRows), sids, d == null ? 0.0 : d.runtimeSec,
                    d == null ? "" : d.metaName, rows, d == null ? null : d.unairedIds);
        }
    }

    synchronized void dropIfOtherVideo(String videoId) {
        if (videoId == null || videoId.isEmpty() || current == null) return;
        if (!videoId.equals(current.videoId)) { cancelLocked(current); current = null; }
    }

    /**
     * Cancels the kept slot only when it still belongs to this episode and stream;
     * a slot for any other episode is never touched.
     */
    synchronized void dropIfVideo(String videoId, long urlHash) {
        if (videoId == null || videoId.isEmpty() || urlHash == 0L || current == null) return;
        if (videoId.equals(current.videoId) && current.urlHash == urlHash) { cancelLocked(current); current = null; }
    }

    synchronized void clear() { if (current != null) { cancelLocked(current); current = null; } }
    synchronized boolean hasActive() { return current != null && !current.cancelled; }

    private void cancelLocked(Slot s) {
        if (s == null) return;
        s.cancelled = true;
        Thread t = s.thread;
        if (t != null) t.interrupt();
        notifyAll();
    }

    /** Reuses non-empty pre-warmed episode rows and queries only missing episodes via fallbackQuery. */
    static Map<String, List<String[]>> mergeWithQuery(List<String> batch, Map<String, List<String[]>> prewarmRows,
                                                      OneAheadTrigger.EpisodeQuery fallbackQuery, int[] usedOut) {
        Map<String, List<String[]>> out = new LinkedHashMap<String, List<String[]>>();
        List<String> missing = new ArrayList<String>();
        int used = 0;
        if (batch != null) {
            for (String epId : batch) {
                List<String[]> hit = prewarmRows == null ? null : prewarmRows.get(epId);
                if (hit != null && !hit.isEmpty()) { out.put(epId, hit); used++; }
                else missing.add(epId);
            }
        }
        if (usedOut != null && usedOut.length > 0) usedOut[0] = used;
        if (!missing.isEmpty() && fallbackQuery != null) out.putAll(OneAheadTrigger.queryEpisodesConcurrently(missing, fallbackQuery));
        return out;
    }

    /** Privacy-safe log line carrying counts, age and video id (never addresses). */
    static String usedLogLine(int refs, long ageMs, String videoId) {
        return "prewarm used refs=" + refs + " age_ms=" + Math.max(0L, ageMs)
                + (videoId == null || videoId.isEmpty() ? "" : " vid=" + videoId);
    }

    private static Data sanitize(Data raw) {
        if (raw == null) return null;
        Map<String, List<String[]>> clean = new LinkedHashMap<String, List<String[]>>();
        if (raw.rowsByEp != null) {
            for (Map.Entry<String, List<String[]>> e : raw.rowsByEp.entrySet()) {
                if (e.getKey() != null && !e.getKey().isEmpty() && e.getValue() != null && !e.getValue().isEmpty())
                    clean.put(e.getKey(), copyRows(e.getValue()));
            }
        }
        List<String> sids = raw.seasonIds == null || raw.seasonIds.isEmpty() ? null : new ArrayList<String>(raw.seasonIds);
        return clean.isEmpty() && sids == null ? null : new Data(sids, raw.runtimeSec, raw.metaName, clean, raw.unairedIds);
    }

    private static Set<String> copySet(Set<String> src) {
        if (src == null || src.isEmpty()) return Collections.<String>emptySet();
        Set<String> out = new LinkedHashSet<String>();
        for (String s : src) if (s != null && !s.isEmpty()) out.add(s);
        return out.isEmpty() ? Collections.<String>emptySet() : Collections.unmodifiableSet(out);
    }

    private static List<String[]> copyRows(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) return Collections.<String[]>emptyList();
        List<String[]> out = new ArrayList<String[]>(rows.size());
        for (String[] r : rows) if (r != null) out.add(r.clone());
        return out;
    }
}
