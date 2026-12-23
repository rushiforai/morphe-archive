package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

/**
 * SP-307: zero-reconnect mid-stream Wave-1 early check coordinator.
 *
 * <p>During a playing episode's Wave-1 240 s head reads (target + ref #1 + ref #2 in parallel),
 * each reader streams [0, 240 s) in one unbroken HTTP read. When a reader crosses {@link #midSec}
 * (135 s), its PCM callback takes a fast (~0.5 ms) copy of [0, 135 s) into this coordinator without
 * blocking or reconnecting. Once all three snapshots are available, the MAIN worker thread (never a
 * ref daemon thread, and outside {@link Sp67a2} decode slots) builds the three 135 s tracks and
 * runs the runner's strict early-publish check. If an intro ends cleanly before 125 s, it publishes
 * immediately (~8-10 s earlier); otherwise all three open HTTP streams continue seamlessly to 240 s
 * with zero reconnects and zero extra range requests.
 */
final class Sp307MidProbe {
    /** Mid-stream snapshot point: catches openings ending <= 125 s with full 10 s edge margin. */
    static final double MID_SEC = 135.0;
    /** Minimum full Wave-1 window length for mid-stream probing to engage. */
    static final double MIN_FULL_WIN_SEC = 200.0;

    static final class RawSnap {
        final float[] pcm;
        final byte[] cenv;
        final double durationSec;
        final String language;
        final int langRule;
        final String episodeId;
        final long fileSize;
        final long headHash;
        final boolean finale;
        final double midSec;

        RawSnap(float[] pcm, byte[] cenv, double durationSec, String language, int langRule,
                String episodeId, long fileSize, long headHash, boolean finale, double midSec) {
            this.pcm = pcm;
            this.cenv = cenv;
            this.durationSec = durationSec;
            this.language = language;
            this.langRule = langRule;
            this.episodeId = episodeId;
            this.fileSize = fileSize;
            this.headHash = headHash;
            this.finale = finale;
            this.midSec = midSec;
        }

        EpisodeFeatures build() {
            Track tr = Track.build(0.0, pcm, 8);
            if (cenv != null && cenv.length > 0) tr = tr.withCenv(cenv);
            return new EpisodeFeatures(episodeId, fileSize, headHash, language,
                    durationSec, midSec, finale, tr, null, langRule);
        }
    }

    private final Object lock = new Object();
    final double midSec;
    final String targetKey;
    final String ref1Key;
    final String ref2Key;
    private final Runnable checkAction;
    private final java.util.function.BooleanSupplier extraCancel;

    private RawSnap raw0, raw1, raw2;
    private EpisodeFeatures built0, built1, built2;
    private boolean ref1Done, ref2Done;
    private boolean checkClaimed;
    private volatile boolean detectRunning;
    private boolean published;
    private Detector.Segment publishedIntro;

    Sp307MidProbe(double midSec, String targetKey, String ref1Key, String ref2Key,
                  Runnable checkAction, java.util.function.BooleanSupplier extraCancel) {
        this.midSec = midSec;
        this.targetKey = targetKey;
        this.ref1Key = ref1Key;
        this.ref2Key = ref2Key;
        this.checkAction = checkAction;
        this.extraCancel = extraCancel;
    }

    private boolean isCancelled(PlaybackGuard guard) {
        return (guard != null && guard.isCancelled())
                || (extraCancel != null && extraCancel.getAsBoolean());
    }

    /** Returns slot index 0 (target), 1 (ref1), 2 (ref2), or -1 if this file is not part of the probe. */
    int slotFor(String headKey) {
        if (headKey == null || headKey.isEmpty()) return -1;
        if (headKey.equals(targetKey)) return 0;
        if (headKey.equals(ref1Key)) return 1;
        if (headKey.equals(ref2Key)) return 2;
        return -1;
    }

    void offerRaw(int slot, RawSnap raw) {
        if (raw == null) return;
        synchronized (lock) {
            if (checkClaimed) return; // check already started or cancelled; drop transient copy immediately
            if (slot == 0 && raw0 == null && built0 == null) raw0 = raw;
            else if (slot == 1 && raw1 == null && built1 == null) raw1 = raw;
            else if (slot == 2 && raw2 == null && built2 == null) raw2 = raw;
            else return;
            lock.notifyAll();
        }
    }

    void offerBuilt(int slot, EpisodeFeatures feat) {
        if (feat == null || feat.head == null) return;
        synchronized (lock) {
            if (checkClaimed) return;
            if (slot == 0 && built0 == null) { built0 = feat; raw0 = null; }
            else if (slot == 1 && built1 == null) { built1 = feat; raw1 = null; }
            else if (slot == 2 && built2 == null) { built2 = feat; raw2 = null; }
            else return;
            lock.notifyAll();
        }
    }

    void markRefDone(int slot) {
        synchronized (lock) {
            if (slot == 1) ref1Done = true;
            else if (slot == 2) ref2Done = true;
            lock.notifyAll();
        }
    }

    private boolean hasSlotLocked(int slot) {
        if (slot == 0) return built0 != null || raw0 != null;
        if (slot == 1) return built1 != null || raw1 != null;
        if (slot == 2) return built2 != null || raw2 != null;
        return false;
    }

    boolean hasSlot(int slot) {
        synchronized (lock) {
            return hasSlotLocked(slot);
        }
    }

    boolean readyForCheck() {
        synchronized (lock) {
            return !checkClaimed && hasSlotLocked(0) && hasSlotLocked(1) && hasSlotLocked(2);
        }
    }

    boolean isChecked() {
        synchronized (lock) { return checkClaimed; }
    }

    boolean isDetectRunning() {
        return detectRunning;
    }

    /**
     * Runs {@link #checkAction} at most once on the calling (main worker) thread when all three
     * slots have snapshots. Releases raw snapshots promptly so GC can reclaim them.
     */
    boolean tryRunCheckOnMainThread(PlaybackGuard guard) {
        synchronized (lock) {
            if (checkClaimed || !hasSlotLocked(0) || !hasSlotLocked(1) || !hasSlotLocked(2)) return false;
            if (isCancelled(guard)) {
                checkClaimed = true;
                raw0 = raw1 = raw2 = null;
                lock.notifyAll();
                return false;
            }
            checkClaimed = true;
            detectRunning = true;
        }
        try {
            if (checkAction != null) checkAction.run();
            return true;
        } finally {
            synchronized (lock) {
                raw0 = raw1 = raw2 = null;
                detectRunning = false;
                lock.notifyAll();
            }
        }
    }

    /**
     * Builds and returns {target, ref1, ref2} 135 s EpisodeFeatures, clearing raw float arrays
     * one by one to minimize transient peak heap. Must only be called from {@link #checkAction}.
     */
    EpisodeFeatures[] buildTriplet() {
        RawSnap r0, r1, r2;
        EpisodeFeatures b0, b1, b2;
        synchronized (lock) {
            r0 = raw0; raw0 = null; b0 = built0;
            r1 = raw1; raw1 = null; b1 = built1;
            r2 = raw2; raw2 = null; b2 = built2;
        }
        EpisodeFeatures f0 = b0 != null ? b0 : (r0 != null ? r0.build() : null);
        r0 = null;
        EpisodeFeatures f1 = b1 != null ? b1 : (r1 != null ? r1.build() : null);
        r1 = null;
        EpisodeFeatures f2 = b2 != null ? b2 : (r2 != null ? r2.build() : null);
        r2 = null;
        return new EpisodeFeatures[]{f0, f1, f2};
    }

    /**
     * Called by ref #1 / ref #2 threads OUTSIDE {@link Sp67a2} decode slots so the main thread's
     * ~1 s mid-stream detect + alignment gets full CPU without closing any HTTP socket.
     */
    void awaitDetectDone(PlaybackGuard guard) {
        synchronized (lock) {
            while (detectRunning) {
                if (isCancelled(guard)) return;
                try { lock.wait(50L); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
            }
        }
    }

    /**
     * Called on the main worker thread after the target head read finishes when refs #1/#2 have
     * not yet both crossed {@link #midSec}: waits ONLY for both refs to cross 135 s (or finish/fail),
     * never for 240 s.
     */
    boolean awaitBothRefsOrFinished(PlaybackGuard guard) {
        synchronized (lock) {
            while (!checkClaimed && ((!hasSlotLocked(1) && !ref1Done) || (!hasSlotLocked(2) && !ref2Done))) {
                if (isCancelled(guard)) return false;
                try { lock.wait(50L); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); return false; }
            }
            return !checkClaimed && hasSlotLocked(1) && hasSlotLocked(2);
        }
    }

    void recordPublished(Detector.Segment intro) {
        synchronized (lock) {
            published = true;
            publishedIntro = intro;
        }
    }

    boolean isPublished() {
        synchronized (lock) { return published; }
    }

    Detector.Segment publishedIntro() {
        synchronized (lock) { return publishedIntro; }
    }

    /** Slices an already-built EpisodeFeatures head to [0, midSec) without network I/O. */
    static EpisodeFeatures sliceHead(EpisodeFeatures f, double midSec) {
        if (f == null || f.head == null) return null;
        if (f.head.offset > 0.5 || f.head.end() < midSec - 2.0) return null;
        Track sub = f.head.slice(0.0, midSec);
        if (f.head.cenv != null && sub.n > 0) {
            int cLen = Math.min(f.head.cenv.length, sub.n / Track.ENV_SAMPLES);
            if (cLen > 0) {
                byte[] cSnap = new byte[cLen];
                System.arraycopy(f.head.cenv, 0, cSnap, 0, cLen);
                sub = sub.withCenv(cSnap);
            }
        }
        return new EpisodeFeatures(f.id, f.fileSize, f.headHash, f.language,
                f.duration, Math.min(f.audioEnd > 0 ? f.audioEnd : midSec, midSec),
                f.finale, sub, null, f.langRule);
    }
}
