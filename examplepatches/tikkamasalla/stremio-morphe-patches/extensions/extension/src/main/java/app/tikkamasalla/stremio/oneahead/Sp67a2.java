package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

/**
 * SP-67a2 companions to the unified cross-process 2-slot {@code DebridLinkGate}:
 * the 2-slot decode lock (SP-78c; network reads run together, at most two decode +
 * resample beside each other) and the overlap log line. Never keys anything on droppedFrames (still -1 in
 * production): the second decode pauses only on {@link PlaybackGuard#shouldPause}.
 */
public final class Sp67a2 {
    private Sp67a2() {}

    /** Where sp78c decode-wait lines go in tests (null: android log only). Never carries a URL. */
    public interface Sink {
        void line(String text);
    }

    private static volatile Sink sink;

    /** Test seam: capture the sp78c decode-wait line (null restores android-log-only). */
    public static void setSink(Sink s) {
        sink = s;
    }

    /** SP-78c: decode parallelism for TV comparison. System property {@code sp78c.slots}
     * (clamped to [1, 4]); default 2 so two neighbour heads decode together. */
    static int decodeSlotsFromProperty() {
        try {
            int n = Integer.parseInt(System.getProperty("sp78c.slots", "2"));
            return Math.max(1, Math.min(4, n));
        } catch (RuntimeException malformed) {
            return 2;
        }
    }

    /** 2-slot decode lock: network reads run together, at most two decode + resample beside
     * each other, never more. Fair: first waiter first. */
    private static java.util.concurrent.Semaphore DECODE_SLOTS =
            new java.util.concurrent.Semaphore(decodeSlotsFromProperty(), true);
    /** Total permits currently in circulation (grows/shrinks with the property or SP-301 Wave-1; see ensureCapacity). */
    private static volatile int slotTotal = DECODE_SLOTS.availablePermits();
    /** SP-301: active 3-way Wave-1 overlaps; raises default 2 -> 3 decode slots while > 0 (explicit sp78c.slots always wins). */
    private static volatile int sp301Wave3Depth = 0;

    private static int sp301EffectiveSlots() {
        if (System.getProperty("sp78c.slots") != null) return decodeSlotsFromProperty();
        int base = decodeSlotsFromProperty();
        return sp301Wave3Depth > 0 ? Math.max(base, 3) : base;
    }

    /** SP-301: enters a 3-way Wave-1 overlap (raises default decode slots 2 -> 3 for target + ref #1 + ref #2). */
    static void sp301EnterThreeWayWave() {
        synchronized (Sp67a2.class) {
            sp301Wave3Depth++;
        }
        ensureCapacity();
    }

    /** SP-301: leaves a 3-way Wave-1 overlap (restores default decode slots 3 -> 2 cleanly). */
    static void sp301ExitThreeWayWave() {
        synchronized (Sp67a2.class) {
            if (sp301Wave3Depth > 0) sp301Wave3Depth--;
        }
        ensureCapacity();
    }

    /** Grows (or best-effort shrinks) the lock to the current target capacity.
     * Shrinking while slots are held takes back free permits immediately and absorbs the rest in exitDecode. */
    private static void ensureCapacity() {
        int want = sp301EffectiveSlots();
        if (slotTotal == want) return;
        synchronized (Sp67a2.class) {
            want = sp301EffectiveSlots();
            int total = slotTotal;
            if (total == want) return;
            if (want > total) {
                DECODE_SLOTS.release(want - total);
                slotTotal = want;
            } else {
                int free = DECODE_SLOTS.availablePermits();
                int drop = Math.min(total - want, free);
                for (int i = 0; i < drop; i++) {
                    if (!DECODE_SLOTS.tryAcquire()) break;
                    total--;
                }
                slotTotal = total;
            }
        }
    }

    /**
     * Enters the decode lock. While the player needs the machine
     * ({@link PlaybackGuard#shouldPause}, the governor holds) the second decode
     * sleeps here instead of contending the CPU; a cancel aborts at once.
     */
    public static void enterDecode(PlaybackGuard guard) throws DemuxException {
        ensureCapacity();
        long t0 = System.nanoTime();
        while (true) {
            if (guard != null && guard.isCancelled()) {
                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            }
            if (guard != null && guard.shouldPause()) {
                nap(50L);
                continue;
            }
            if (DECODE_SLOTS.tryAcquire()) {
                long waitMs = (System.nanoTime() - t0) / 1_000_000L;
                if (waitMs > 200L) {
                    String line = "sp78c decode slots=" + slotTotal + " waitMs=" + waitMs;
                    Sink s = sink;
                    if (s != null) {
                        try { s.line(line); } catch (Throwable ignored) { }
                    }
                    try {
                        android.util.Log.i("OneAhead", line);
                    } catch (Throwable ignored) {
                        // Logging only.
                    }
                }
                return;
            }
            if (guard != null && guard.shouldPause()) continue;
            nap(20L);
        }
    }

    /** Leaves the decode lock (idempotent-safe: never throws; absorbs excess permits if target shrank while held). */
    public static void exitDecode() {
        try {
            synchronized (Sp67a2.class) {
                int want = sp301EffectiveSlots();
                if (slotTotal > want) {
                    slotTotal--;
                    return;
                }
                DECODE_SLOTS.release();
            }
        } catch (Throwable ignored) {
            // Unbalanced exits must never break a read.
        }
    }

    /** Decode permits currently free (all slots idle; self-test only). */
    static int decodeFreeForTest() {
        return DECODE_SLOTS.availablePermits();
    }

    /** Resets the decode lock to exactly the current {@code sp78c.slots} free permits (self-test only). */
    static void resetDecodeForTest() {
        synchronized (Sp67a2.class) {
            sp301Wave3Depth = 0;
            int want = sp301EffectiveSlots();
            DECODE_SLOTS.drainPermits();
            slotTotal = want;
            DECODE_SLOTS.release(want);
        }
    }

    private static void nap(long ms) throws DemuxException {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
        }
    }

    /**
     * One line per job phase: {@code sp67a2 overlap target+ref1 start|join ms=<n>}
     * (never carries a URL, id or name). Start logs the wall since the run began;
     * join logs the overlap duration.
     */
    public static void logOverlap(String stage, long ms) {
        try {
            android.util.Log.i("OneAhead", "sp67a2 overlap target+ref1 " + stage + " ms=" + ms);
        } catch (Throwable ignored) {
            // Logging only.
        }
    }
}
