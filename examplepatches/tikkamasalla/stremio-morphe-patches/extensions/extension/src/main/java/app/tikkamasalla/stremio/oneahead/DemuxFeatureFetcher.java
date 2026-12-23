package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Runner fetcher over the existing demux package: one AudioWindowReader per file,
 * plan slices decoded at 4 kHz and placed on the file clock by their timestamps.
 * Every plan slice is a full window: target and references are correlated in full.
 * The stream URL lives only in the RangeSource built by the factory — never logged.
 */
public final class DemuxFeatureFetcher implements OneAheadRunner.FeatureFetcher, OneAheadRunner.WindowFetcher, OneAheadRunner.MidProbeAware {
    /** Builds the paced, budgeted source for one file (its URL stays inside). */
    public interface SourceFactory {
        RangeSource open(OneAheadPlanner.FileRef ref, ByteBudget budget, PlaybackGuard guard);
    }

    private final SourceFactory sources;
    private final AudioDecoder.Factory decoders;
    private final DemuxLog log;
    /** How the wanted audio language was learned (TrackChooser.SELECTED, PREVIOUS, UNKNOWN); "" for the plain rule. */
    private final String audioSource;
    /** Run language forced for references/proxy after the target chose (normalized, "" = off). */
    private volatile String runLangOverride = "";
    /** Fetch beside decode on one extra thread (speed plan item 4); off only in tests that compare with the serial read. */
    private volatile boolean overlap = true;
    /** SP-41o: direct playing target identity (exempt from absolute ref/stand-in MB/min abort); 0 enforces on all. */
    private volatile long directTargetSize, directTargetHash;
    /** SP-41z: active stand-in identity (same episode, admitted up to 350 MB / 240 s): 105 MB/min ceiling. Identity-based so concurrent reference reads keep 48. 0 clears. */
    private volatile long standInTargetSize, standInTargetHash;
    private volatile Sp307MidProbe sp307MidProbe;

    @Override
    public void setMidProbe(Sp307MidProbe probe) {
        this.sp307MidProbe = probe;
    }
    /** SP-298: season plan runtime (s) used as fallback by the relative RATE_GATE guard when a container states a corrupt > 3 h duration. 0 = unset. */
    private volatile double planRuntimeSec;

    public DemuxFeatureFetcher(SourceFactory sources, AudioDecoder.Factory decoders, DemuxLog log) {
        this(sources, decoders, log, "");
    }

    public DemuxFeatureFetcher(SourceFactory sources, AudioDecoder.Factory decoders, DemuxLog log, String audioSource) {
        this.sources = sources; this.decoders = decoders; this.log = log; this.audioSource = audioSource;
    }

    public void setOverlap(boolean on) {
        this.overlap = on;
    }

    /** SP-41o: marks the direct playing target identity so absolute ref/stand-in MB/min aborts skip it. */
    public void setDirectTarget(long fileSize, long headHash) {
        this.directTargetSize = fileSize;
        this.directTargetHash = headHash;
    }

    /** SP-41z: marks the active stand-in identity so its mid-read abort uses the 105 MB/min
     * stand-in ceiling (matching the 350 MB / 240 s admission budget) instead of the 48 MB/min
     * reference ceiling. References (other files) keep 48. 0 clears. */
    public void setStandInTarget(long fileSize, long headHash) {
        this.standInTargetSize = fileSize;
        this.standInTargetHash = headHash;
    }

    /** SP-298: sets the sane season plan runtime (s) for relative RATE_GATE fallback on corrupt > 3 h headers; 0 clears. */
    public void setPlanRuntimeSec(double sec) {
        this.planRuntimeSec = (sec > 0 && Double.isFinite(sec)) ? sec : 0.0;
    }

    /** SP-69a: active heavy replacement identity (bounded 240 s Mode.HEAD read): the 105 MB/min
     * stand-in ceiling applies instead of the 48 MB/min reference ceiling. 0 clears. */
    private volatile long sp69aHeavySize, sp69aHeavyHash;

    /** SP-69a: marks the heavy replacement under its bounded 240 s head read (cleared in finally). */
    public void setSp69aHeavyRef(long fileSize, long headHash) {
        this.sp69aHeavySize = fileSize;
        this.sp69aHeavyHash = headHash;
    }

    /** SP-69a: the absolute mid-read ceiling for this file (105 for the marked heavy replacement, else 48). */
    double absCeilingFor(OneAheadPlanner.FileRef ref) {
        boolean heavy = sp69aHeavySize > 0L && ref != null && ref.fileSize == sp69aHeavySize
                && (sp69aHeavyHash == 0L || ref.headHash == sp69aHeavyHash);
        return heavy ? OneAheadSmallRef.STANDIN_ABS_ABORT_MB_PER_MIN
                : OneAheadSmallRef.SP41O_ABS_ABORT_MB_PER_MIN;
    }

    String audioSource() {
        return audioSource;
    }

    /** References and the proxy copy decode strictly in the run language once the target chose. */
    public void setRunLang(String runLang) {
        this.runLangOverride = runLang == null ? "" : runLang;
    }

    private TrackChooser.Request requestFor(OneAheadPlanner.FileRef ref) {
        String override = runLangOverride == null ? "" : runLangOverride.trim();
        if (!override.isEmpty()) return new TrackChooser.Request(override, ref.channels(), TrackChooser.SELECTED);
        return new TrackChooser.Request(ref.language, ref.channels(), audioSource,
                ref.playedLang, ref.remembered, ref.detectorLang, ref.profileLang);
    }

    /** What a refused proxy copy had decoded so far: the runner repeats the language steps it would have run on the features. */
    public static final class GateInfo {
        public final double durationSec;
        public final String language;
        public final int rule;
        GateInfo(double durationSec, String language, int rule) {
            this.durationSec = durationSec; this.language = language == null ? "" : language; this.rule = rule;
        }
    }

    private volatile GateInfo lastGate;

    /** The refusal detail of the last DURATION_GATE (once), or null. */
    public GateInfo takeGate() {
        GateInfo g = lastGate;
        lastGate = null;
        return g;
    }

    @Override
    public EpisodeFeatures fetch(OneAheadPlanner.FilePlan fp, ByteBudget budget, PlaybackGuard guard) throws DemuxException {
        return fetch(fp, budget, guard, 0, 0);
    }

    /**
     * Same fetch, but when expectDurSec is above 0 the file's stated container duration is compared with it
     * right after the header is open: more than gateSec apart is a clean DURATION_GATE refusal before any slice
     * is read (the proxy copy of a different cut would otherwise be read in full and then thrown away).
     */
    @Override
    public EpisodeFeatures fetch(OneAheadPlanner.FilePlan fp, ByteBudget budget, PlaybackGuard guard,
                                 double expectDurSec, double gateSec) throws DemuxException {
        OneAheadPlanner.FileRef ref = fp.ref;
        long startNs = System.nanoTime();
        RangeSource source = sources.open(ref, budget, guard);
        AudioWindowReader reader = new AudioWindowReader(source, decoders, guard, budget, Track.SR, log);
        reader.setOverlap(overlap);
        reader.setFastDecimation(true);
        try {
            TrackInfo track = reader.prepare(requestFor(ref));
            TrackChooser.Pick pick = reader.lastPick();
            int rule = pick == null ? 0 : pick.rule;
            // The features are stored under the probed identity: a link that moved to another file is not used.
            if (ref.fileSize > 0 && source.length() > 0 && source.length() != ref.fileSize) {
                throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "size differs from the probe");
            }
            lowHeapStop(HeapGate.FETCH_BYTES);
            // The file's own clock, never the show's meta runtime: the detector's file-end rules read it.
            double dur = reader.statedDurationSec();
            if (dur <= 0) throw new DemuxException(DemuxException.Kind.MALFORMED, "no duration");
            if (expectDurSec > 0 && Math.abs(dur - expectDurSec) > gateSec) {
                lastGate = new GateInfo(dur, track.language == null || track.language.isEmpty() ? ref.language : track.language, rule);
                // SP-207: the refusal carries the length this copy states (the runner compares copies of one episode).
                throw new DemuxException(DemuxException.Kind.DURATION_GATE, "stated duration off the expected dur="
                        + String.format(java.util.Locale.US, "%.3f", dur));
            }
            // Head window selection: a HEAD plan carries its one slice (the progressive first read
            // [0,240) or an extension [240,480)); FULL keeps today's [0,headSec). Clamped to the
            // measured duration, so meta-runtime drift cannot misalign the window.
            double headFrom = 0, headTo = Math.min(fp.mode == OneAheadPlanner.Mode.HEAD
                    ? OneAheadPlanner.firstHeadSec(dur) : OneAheadPlanner.headSec(dur), dur);
            if (fp.mode == OneAheadPlanner.Mode.HEAD && fp.slices != null && fp.slices.size() == 1) {
                headFrom = Math.max(0, Math.min(fp.slices.get(0)[0], dur));
                headTo = Math.max(headFrom, Math.min(fp.slices.get(0)[1], dur));
            }
            if (fp.mode == OneAheadPlanner.Mode.HEAD && headTo - headFrom < 1.0)
                throw new DemuxException(DemuxException.Kind.MALFORMED, "empty head slice");
            float[] head = new float[(int) ((headTo - headFrom) * Track.SR)];
            final double hFrom = headFrom, hTo = headTo;
            double tailStart = Math.max(0, dur - OneAheadPlanner.tailSec(dur));
            float[] tail = new float[(int) ((dur - tailStart) * Track.SR)];
            // Centre fractions share the 20 ms grid; stereo files leave these null (fallback).
            byte[][] cenvHead = new byte[][] { new byte[head.length / Track.ENV_SAMPLES] };
            byte[][] cenvTail = new byte[][] { new byte[tail.length / Track.ENV_SAMPLES] };
            final boolean[][] cenvSeen = new boolean[][] { { false } };
            reader.setCenvSink((frac, count, ptsUs) -> {
                cenvSeen[0][0] = true;
                double atSec = ptsUs / 1e6;
                if (atSec >= hFrom && atSec < hTo) cfill(cenvHead[0], hFrom, frac, count, ptsUs);
                if (atSec + count * 0.02 > tailStart) cfill(cenvTail[0], tailStart, frac, count, ptsUs);
            });
            // Slices are re-derived from the measured duration, so container drift cannot misalign
            // windows; a HEAD plan reads exactly its selected head slice above.
            List<double[]> slices = fp.mode == OneAheadPlanner.Mode.HEAD
                    ? java.util.Collections.singletonList(new double[]{hFrom, hTo})
                    : OneAheadPlanner.slices(dur, fp.mode);
            // Re-price with the real index: over the episode cap is a clean refusal, not a partial fetch.
            long est = reader.estimateBytes(slices.toArray(new double[0][]));
            if (est > 0) budget.check(est);
            // SP-41e read guard: the copy's own file rate (probed size over stated duration) is what
            // a healthy read costs per audio-second. Past the settling window a read burning several
            // times that rate is blowing up (re-fetch storms, pathological index walks): abort it so
            // the runner moves to the next copy instead of paying minutes for a doomed window.
            final long guardBytes0 = source.bytesFetched();
            final long guardStartNs = System.nanoTime();
            final double planDur = planRuntimeSec > 0 ? planRuntimeSec
                    : (OneAheadGate.isPlausibleEpisodeSec(ref.durationSec) ? ref.durationSec : 0.0);
            final double guardDur = OneAheadGate.rateGuardDurationSec(planDur, dur);
            if (guardDur != dur) {
                reader.setCeilingDurationSec(guardDur > 0 ? guardDur : -1.0);
            }
            final double guardRate = (ref.fileSize > 0 && guardDur > 0) ? (double) ref.fileSize / guardDur : -1;
            final boolean isDirectTarget = directTargetSize > 0L && ref.fileSize == directTargetSize
                    && (directTargetHash == 0L || ref.headHash == directTargetHash);
            final boolean isStandIn = !isDirectTarget && standInTargetSize > 0L
                    && ref.fileSize == standInTargetSize
                    && (standInTargetHash == 0L || ref.headHash == standInTargetHash);
            final boolean enforceAbsCeiling = !isDirectTarget;
            final double absCeiling = isStandIn ? OneAheadSmallRef.STANDIN_ABS_ABORT_MB_PER_MIN
                    : absCeilingFor(ref);
            final double[] guardAudioSec = {0};
            List<AudioWindowReader.SliceResult> bad = new ArrayList<>();
            // SP-62: proven EOF — any slice whose demuxer reported end-of-stream (its walk
            // reached the file's last bytes at fileSize). A bounded head read that stopped at
            // its own window/byte limit never sets this, so it can never count as truncation.
            boolean sawEof = false;
            final Sp307MidProbe midProbe = sp307MidProbe;
            final int midSlot = (midProbe != null && fp.mode == OneAheadPlanner.Mode.HEAD
                    && hFrom == 0.0 && hTo >= Sp307MidProbe.MIN_FULL_WIN_SEC)
                    ? midProbe.slotFor(OneAheadRunner.sp41eHeadKey(ref)) : -1;
            final boolean[] midEmitted = {false};
            final String midLang = (track.language == null || track.language.isEmpty()) ? ref.language : track.language;
            if (midSlot == 0) {
                reader.setPostDecodeHook(() -> {
                    if (midProbe.readyForCheck()) midProbe.tryRunCheckOnMainThread(guard);
                });
            } else if (midSlot > 0) {
                reader.setPostDecodeHook(() -> {
                    if (midProbe.isDetectRunning()) midProbe.awaitDetectDone(guard);
                });
            }
            try {
            for (double[] s : slices) {
                final double sliceAudioBase = guardAudioSec[0];
                AudioWindowReader.SliceResult r = reader.read(s[0], s[1], (mono, n, sr, ptsUs) -> {
                    guardAudioSec[0] += (double) n / (double) sr;
                    long fetchedNow = source.bytesFetched() - guardBytes0;
                    double wallNow = (System.nanoTime() - guardStartNs) / 1_000_000_000.0;
                    // SP-112: the fetch runs ahead of a slow or held decoder (packet queue), so the
                    // cost check divides bytes by the seconds FETCHED, not the seconds decoded.
                    double fetchedAudioSec = Math.max(guardAudioSec[0], sliceAudioBase + reader.sliceFetchedAudioSec());
                    if (guardRate > 0 && OneAheadSmallRef.rateAbort(
                            fetchedNow, fetchedAudioSec, wallNow, ref.fileSize, guardDur)) {
                        log.log(OneAheadSmallRef.sp41oPriceLine("read", ref.episodeId,
                                (fetchedNow / 1_000_000.0) / Math.max(1e-6, fetchedAudioSec / 60.0), "abort"));
                        throw new DemuxException(DemuxException.Kind.RATE_GATE,
                                "bytes per audio-sec off the file rate");
                    }
                    if (enforceAbsCeiling && guardAudioSec[0] >= OneAheadSmallRef.SP41O_ABORT_AUDIO_FLOOR_S
                            && OneAheadSmallRef.absRateAbort(fetchedNow, fetchedAudioSec, wallNow, absCeiling)) {
                        log.log(OneAheadSmallRef.sp41oPriceLine("read", ref.episodeId,
                                (fetchedNow / 1_000_000.0) / Math.max(1e-6, fetchedAudioSec / 60.0), "abort"));
                        throw new DemuxException(DemuxException.Kind.RATE_GATE,
                                "absolute MB/min ceiling exceeded");
                    }
                    double atSec = ptsUs / 1e6;
                    // A slice can overlap both windows on a short file: it fills each it overlaps.
                    if (atSec >= hFrom && atSec < hTo) fill(head, hFrom, mono, n, ptsUs);
                    if (midSlot >= 0 && !midEmitted[0] && atSec >= midProbe.midSec
                            && guardAudioSec[0] >= midProbe.midSec - 2.0) {
                        midEmitted[0] = true;
                        int midN = Math.min(head.length, (int) Math.round(midProbe.midSec * Track.SR));
                        if (midN > 0) {
                            float[] snap = new float[midN];
                            System.arraycopy(head, 0, snap, 0, midN);
                            byte[] cSnap = null;
                            if (cenvSeen[0][0] && cenvHead[0] != null) {
                                int cLen = Math.min(cenvHead[0].length, midN / Track.ENV_SAMPLES);
                                if (cLen > 0) {
                                    cSnap = new byte[cLen];
                                    System.arraycopy(cenvHead[0], 0, cSnap, 0, cLen);
                                }
                            }
                            double midDur = reader.durationSec() > 0 ? reader.durationSec() : dur;
                            midProbe.offerRaw(midSlot, new Sp307MidProbe.RawSnap(
                                    snap, cSnap, midDur, midLang, rule,
                                    ref.episodeId, ref.fileSize, ref.headHash, ref.finale, midProbe.midSec));
                        }
                    }
                    if (atSec + n / (double) sr > tailStart) fill(tail, tailStart, mono, n, ptsUs);
                });
                if (!r.ok()) bad.add(r);
                if (r.demux != null && r.demux.endOfStream) sawEof = true;
            }
            } finally {
                if (midSlot >= 0) reader.setPostDecodeHook(null);
            }
            if (!bad.isEmpty()) throw new DemuxException(DemuxException.Kind.MALFORMED, "untrusted slice");
            double audioEnd = reader.durationSec();
            lowHeapStop(HeapGate.BUILD_BYTES); // the read may have taken an hour
            long build0 = System.nanoTime();
            final long buildCpu0 = AudioWindowReader.threadCpuNs(); // SP-111: this thread's part of the build
            // A HEAD/TAIL plan reads one window only: the other Track stays null (never built, never cached alone).
            // A FULL plan builds head and tail side by side (the box has four cores and the read used about
            // one); outputs are the same values as building them one after another, and Track.planFor
            // shares the read-only FFT tables between the two threads.
            final boolean wantHead = fp.mode != OneAheadPlanner.Mode.TAIL;
            final boolean wantTail = fp.mode != OneAheadPlanner.Mode.HEAD;
            final Track[] headBuilt = new Track[1];
            final Throwable[] buildError = new Throwable[1];
            Thread headBuild = null;
            if (wantHead && wantTail) {
                headBuild = new Thread(() -> {
                    try {
                        headBuilt[0] = Track.build(hFrom, head, 8);
                    } catch (Throwable e) {
                        buildError[0] = e;
                    }
                }, "oneahead-build");
                headBuild.setDaemon(true);
                headBuild.start();
            }
            Track t = wantTail ? Track.build(tailStart, tail, 8) : null;
            Track h;
            if (headBuild != null) {
                try {
                    headBuild.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new DemuxException(DemuxException.Kind.CANCELLED, "build interrupted");
                }
                if (buildError[0] instanceof RuntimeException) throw (RuntimeException) buildError[0];
                if (buildError[0] != null) {
                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "build " + buildError[0].getClass().getSimpleName());
                }
                h = headBuilt[0];
            } else {
                h = wantHead ? Track.build(hFrom, head, 8) : null;
            }
            long buildCpu1 = AudioWindowReader.threadCpuNs();
            log.log("oneahead build file=" + ref.episodeId + " buildMs=" + (System.nanoTime() - build0) / 1_000_000L // the two FFT band limits, outside decodeMs and resampleMs
                    + " cpuMs=" + (buildCpu0 >= 0 && buildCpu1 >= buildCpu0 ? (buildCpu1 - buildCpu0) / 1_000_000L : -1L)
                    + " samples=" + ((h == null ? 0 : h.n) + (t == null ? 0 : t.n)));
            if (cenvSeen[0][0]) {
                if (h != null) h = h.withCenv(cenvHead[0]);
                if (t != null) t = t.withCenv(cenvTail[0]);
            }
            return new EpisodeFeatures(ref.episodeId, ref.fileSize, ref.headHash,
                    track.language == null || track.language.isEmpty() ? ref.language : track.language,
                    dur, audioEnd, ref.finale, h, t, rule, sawEof);
        } finally {
            reader.release();
            logTiming(reader, ref, startNs);
        }
    }

    /** One line per file read: where the seconds went (the stream URL is never in it). */
    private void logTiming(AudioWindowReader reader, OneAheadPlanner.FileRef ref, long startNs) {
        if (reader.hasRead()) log.log(reader.timingLine(ref.episodeId, (System.nanoTime() - startNs) / 1e9));
        String pace = reader.paceLine(ref.episodeId);
        if (pace != null) log.log(pace);
    }

    private static void lowHeapStop(long bytes) throws DemuxException {
        if (!HeapGate.fits(bytes)) throw new DemuxException(DemuxException.Kind.CANCELLED, "low heap");
    }

    /** One short PCM window of a file (mono 4 kHz floats), for proxy alignment. Never cached. */
    @Override
    public float[] fetchWindow(OneAheadPlanner.FileRef ref, double startSec, double lenSec,
                               ByteBudget budget, PlaybackGuard guard) throws DemuxException {
        long startNs = System.nanoTime();
        RangeSource source = sources.open(ref, budget, guard);
        AudioWindowReader reader = new AudioWindowReader(source, decoders, guard, budget, Track.SR, log);
        reader.setOverlap(overlap);
        reader.setFastDecimation(true);
        try {
            TrackInfo track = reader.prepare(requestFor(ref));
            if (ref.fileSize > 0 && source.length() > 0 && source.length() != ref.fileSize) {
                throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "size differs from the probe");
            }
            float[] win = new float[(int) Math.round(lenSec * Track.SR)];
            int[] last = {0};
            AudioWindowReader.SliceResult r = reader.read(startSec, startSec + lenSec, (mono, n, sr, ptsUs) -> {
                int at = (int) Math.round(ptsUs / 1e6 * Track.SR - startSec * Track.SR);
                for (int i = 0; i < n; i++) {
                    int j = at + i;
                    if (j >= 0 && j < win.length) { win[j] = mono[i] / 32768f; if (j >= last[0]) last[0] = j + 1; }
                }
            });
            if (!r.ok()) throw new DemuxException(DemuxException.Kind.MALFORMED, "untrusted slice");
            if (track == null) throw new DemuxException(DemuxException.Kind.NO_TRACK, "no track");
            return win;
        } finally {
            reader.release();
            logTiming(reader, ref, startNs);
        }
    }

    private static void fill(float[] win, double baseSec, short[] mono, int n, long ptsUs) {
        int at = (int) Math.round(ptsUs / 1e6 * Track.SR - baseSec * Track.SR);
        for (int i = 0; i < n; i++) {
            int j = at + i;
            if (j >= 0 && j < win.length) win[j] = mono[i] / 32768f;
        }
    }

    private static void cfill(byte[] win, double baseSec, byte[] frac, int n, long ptsUs) {
        int at = (int) Math.round(ptsUs / 1e6 * (Track.SR / Track.ENV_SAMPLES) - baseSec * (Track.SR / Track.ENV_SAMPLES));
        for (int i = 0; i < n; i++) {
            int j = at + i;
            if (j >= 0 && j < win.length) win[j] = frac[i];
        }
    }
}
