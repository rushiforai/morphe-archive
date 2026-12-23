package app.tikkamasalla.stremio.oneahead.demux;

import java.util.List;

/**
 * Gets decoded mono PCM for the slices a caller asks for. Runs on one low-priority thread that the
 * caller owns. Slices can be any size and in any order, so a probe stage saves real bytes.
 */
public final class AudioWindowReader {
    /** Frames fed ahead of a slice so the decoder has settled when the slice starts. */
    private static final long PREROLL_US = 250_000, POSTROLL_US = 100_000;
    private static final int GUARD_EVERY_FRAMES = 32;
    /**
     * Overlap queue bounds. 2048 packets is about 44 s of AAC (21 ms each) and the decoder runs at about
     * 11x real time (75 s for 840 s of audio), so a full queue empties in about 4 s, far inside one
     * network burst gap; more depth buys nothing. 1 MiB covers the larger packets of AC-3 and E-AC-3 and
     * caps FLAC and TrueHD, on a 32-bit process that already shows 38-44 MB of large-object churn.
     */
    public static final int QUEUE_MAX_BYTES = 1 << 20, QUEUE_MAX_PACKETS = 2048;
    private static final long STOP_JOIN_MS = 20_000, TAKE_POLL_MS = 250;

    /** One slice's outcome. Only OK means the samples can be trusted to cover the slice. */
    public static final class SliceResult {
        public PtsCheck.Result pts;
        public Demuxer.ReadStats demux;
        public long bytesFetched;
        public int requests;
        /** The timestamps add up and the file was whole here. Only then does the slice count as covered. */
        public boolean ok() {
            return pts.status == PtsCheck.Status.OK && !demux.truncated && demux.resyncs == 0;
        }
    }

    private final RangeSource source;
    private final AudioDecoder.Factory decoders;
    private final PlaybackGuard guard;
    private final DemuxLog log;
    private final int outRate;
    private Demuxer demuxer;
    private TrackInfo track;
    private TrackChooser.Pick lastPick;
    private AudioDecoder decoder;
    private MonoDownsampler downsampler;
    private final CurrentSlice current = new CurrentSlice();
    private ByteBudget budget;
    private boolean needsFlush;
    private double trueEndSec = -1;
    // Where the time of this file's reads went (nanoTime sums: two calls per decoder buffer, never per sample).
    private final TimedOutput timedOutput = new TimedOutput();
    private long decodeNs, readerWaitNs, demuxNs, cbNs;
    // Overlap mode: the fetch thread (HTTP, container walking) and the decode thread run side by side.
    private boolean overlap;
    private boolean fastDecimation;
    private volatile Runnable postDecodeHook;
    private long wallNs, overlapNs;
    /**
     * SP-111: processor time the reading thread got inside the slice reads (decode,
     * resample and the caller's sink run on it). Round ZL showed the search doing 1,179 s of
     * processor work in 1,590 s; this says how much of a read's wall clock was really work and
     * how much was waiting for a core. -1 in the line when the platform does not say.
     */
    private long cpuNs;
    private boolean cpuKnown = true;
    private int queuePeakBytes;
    private double audioSec;
    private int slicesRead;
    /** SPEED-1: bytes of the chosen track's own packets: the floor the bytes of the timing line are held against. */
    private long soundBytes;
    /** SP-41o: audio seconds already fetched by the overlap reader in the current slice (0 in serial mode). */
    private volatile double sliceFetchedAudioSec;
    // Decoder facts for the timing line, snapshotted in release() (the decoder is gone by then).
    private String decName = "-";
    private long decWaitInMs, decWaitOutMs, decFrames, decIoCalls;

    private void noteCancel(String step, long startMs) {
        long ms = Math.max(0L, System.currentTimeMillis() - startMs);
        String line = "cancel seen in=" + step + " after_ms=" + ms;
        try {
            if (log != null) log.log(line);
        } catch (Throwable ignored) {
        }
        try {
            android.util.Log.i("OneAhead", line);
        } catch (Throwable ignored) {
        }
    }

    public AudioWindowReader(RangeSource source, AudioDecoder.Factory decoders, PlaybackGuard guard,
                             ByteBudget budget, int outRate, DemuxLog log) {
        this.source = source;
        this.decoders = decoders;
        this.guard = guard;
        this.budget = budget;
        this.outRate = outRate;
        this.log = log;
    }

    /**
     * SP-204b: the codec of each audio track of a file none of whose tracks can be read, for the refusal line
     * (" [A_DTS, A_TRUEHD]"; "!" marks a compressed or encrypted track). Breaking Bad S4E2 on the TV, 12-11: three
     * neighbour copies were refused "2 audio tracks, none usable" and the log could not say why. Container names
     * only (letters, digits, "_/.-", 24 characters at most), six tracks at most. Never throws; "" for no tracks.
     */
    public static String codecsOf(List<TrackInfo> tracks) {
        try {
            if (tracks == null || tracks.isEmpty()) return "";
            StringBuilder sb = new StringBuilder(" [");
            int n = 0;
            for (TrackInfo t : tracks) {
                if (n == 6) { sb.append(", ..."); break; }
                if (n++ > 0) sb.append(", ");
                String c = t == null ? null : t.codecId != null && !t.codecId.isEmpty() ? t.codecId : t.mime;
                StringBuilder clean = new StringBuilder();
                if (c != null) for (int i = 0; i < c.length() && clean.length() < 24; i++) {
                    char ch = c.charAt(i);
                    if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')
                            || ch == '_' || ch == '/' || ch == '.' || ch == '-') clean.append(ch);
                }
                sb.append(clean.length() == 0 ? "?" : clean.toString());
                if (t != null && t.unreadable) sb.append('!');
            }
            return sb.append(']').toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Reads the index and picks the track; costs metadata only. Fails cleanly with NO_TRACK. */
    public TrackInfo prepare(TrackChooser.Request request) throws DemuxException {
        List<TrackInfo> tracks = tracks();
        TrackChooser.Pick pick = TrackChooser.pick(tracks, request, decoders);
        track = pick.track;
        lastPick = pick;
        if (track == null) {
            throw new DemuxException(DemuxException.Kind.NO_TRACK, tracks.size() + " audio tracks, none usable" + codecsOf(tracks));
        }
        demuxer.select(track);
        log.log("track " + track + " of " + tracks.size() + " (" + TrackChooser.reason(tracks, track, request) + "), duration " + demuxer.durationSec());
        log.log(TrackChooser.pickLine(pick, track));
        return track;
    }

    /** The pick that chose the prepared track (rule + language), or null before prepare. */
    public TrackChooser.Pick lastPick() {
        return lastPick;
    }

    /** The file's audio tracks; opens the container on the first call. */
    public List<TrackInfo> tracks() throws DemuxException {
        if (demuxer == null) demuxer = openDemuxer(source, log);
        return demuxer.tracks();
    }

    /**
     * True runs the fetch (HTTP and container walking) on one extra thread while this thread decodes, joined
     * by a bounded queue of packets. Same ranges, bytes, packets and samples as the serial read; only the
     * waiting is shared. Default off.
     */
    public void setOverlap(boolean on) {
        overlap = on;
    }

    /**
     * True resamples a 48 kHz source to the 4 kHz output in two stages (about half the multiplications, same passband,
     * transition and stopband to the tolerances in MonoDownsampler). Set before the first read. Default off.
     */
    public void setFastDecimation(boolean on) {
        fastDecimation = on;
    }

    /** MKV or MP4 by the file's first bytes. */
    static Demuxer openDemuxer(RangeSource source, DemuxLog log) throws DemuxException {
        // SPEED-1: the bytes that tell the container are the start of its index: one request for both.
        RangeInput in = new RangeInput(source, 256 * 1024);
        if (!in.ensure(12)) throw new DemuxException(DemuxException.Kind.MALFORMED, "file too short");
        byte[] head = in.buf();
        Demuxer d;
        if (head[0] == 0x1A && head[1] == 0x45 && (head[2] & 0xFF) == 0xDF && (head[3] & 0xFF) == 0xA3) {
            d = new MkvDemuxer(in, log);
        } else {
            d = new Mp4Demuxer(in, log);
        }
        d.open();
        return d;
    }

    public Demuxer demuxer() {
        return demuxer;
    }

    /** Container's duration, or the real end once a read has found the stream stops earlier. */
    public double durationSec() {
        return trueEndSec > 0 ? trueEndSec : demuxer.durationSec();
    }

    /** Container's stated duration, whatever the stream does. */
    public double statedDurationSec() {
        return demuxer.durationSec();
    }

    /** Bytes the slices would span; -1 when not known. A caller checks this against its budget first. */
    public long estimateBytes(double[][] slices) {
        long sum = 0;
        for (double[] s : slices) {
            long one = demuxer.estimateBytes((long) (s[0] * 1e6) - PREROLL_US, (long) (s[1] * 1e6) + POSTROLL_US);
            if (one < 0) return -1;
            sum += one;
        }
        return sum;
    }

    /** SP-359: {bytes, seconds} the read planner expects for this window ({@link Demuxer#plannedRead}); null when it has no plan. */
    public double[] plannedRead(double fromSec, double toSec) {
        return demuxer.plannedRead((long) (fromSec * 1e6) - PREROLL_US, (long) (toSec * 1e6) + POSTROLL_US);
    }

    /** Centre fractions for the current slice go here; null disables (stereo-safe). */
    /** SP-307: optional hook run on the decode thread right after Sp67a2.exitDecode(). */
    public void setPostDecodeHook(Runnable hook) {
        this.postDecodeHook = hook;
    }

    public void setCenvSink(MonoDownsampler.CenvSink s) {
        current.csink = s;
        if (downsampler != null) downsampler.setCenvSink(current);
    }

    /** Per-read byte ceiling: file share times safety, so valid reads never hit it. */
    static final double READ_CEILING_SAFETY = 3.0;
    static final long READ_CEILING_FLOOR = 32L * 1024 * 1024;
    /** Reason words for the ceiling log line (never a stream address). */
    static final String CEILING_LINE = "oneahead read-ceiling abort";
    /** SP-298b: optional duration override (s) for readCeilingBytes when a corrupt > 3 h header
     * would price a healthy read at 1/10th its true rate. 0 = use demuxer duration; < 0 = disable
     * relative ceiling (uncorroborated corrupt header; ByteBudget still bounds the read). */
    private volatile double ceilingDurationSec;

    /** SP-298b: sets the ceiling duration override (s); 0 restores demuxer duration, < 0 disables relative ceiling. */
    public void setCeilingDurationSec(double sec) {
        this.ceilingDurationSec = (Double.isNaN(sec) || Double.isInfinite(sec)) ? 0.0 : sec;
    }

    /** Hard per-read ceiling for [startSec,endSec), or -1 when size/duration unknown. */
    long readCeilingBytes(double startSec, double endSec) {
        double rawDur = demuxer == null ? -1 : demuxer.durationSec();
        return readCeilingBytesForDur(startSec, endSec, rawDur);
    }

    /** SP-298b: pure core of {@link #readCeilingBytes} given the container's stated duration. */
    public long readCeilingBytesForDur(double startSec, double endSec, double rawDurSec) {
        try {
            double ov = ceilingDurationSec;
            if (ov < 0.0) return -1;
            long fileSize = source.length();
            double durSec = ov > 0.0 ? ov : rawDurSec;
            // The estimate and the walk both span the pre/post-roll around the
            // window, so the ceiling window must include it too; otherwise a
            // valid read on a high-bitrate file can sit above the ceiling.
            double winSec = (endSec - startSec) + (PREROLL_US + POSTROLL_US) / 1e6;
            if (fileSize <= 0 || !(durSec > 0) || !(winSec > 0)) return -1;
            double expected = (double) fileSize * winSec / durSec;
            double ceil = expected * READ_CEILING_SAFETY;
            if (!(ceil > 0) || ceil >= (double) Long.MAX_VALUE) return -1;
            return Math.max(READ_CEILING_FLOOR, (long) ceil);
        } catch (RuntimeException bad) {
            return -1;
        }
    }

    void logCeilingAbort(long bytes, long ceiling, String reason) {
        try {
            log.log(CEILING_LINE + " bytes=" + bytes + " ceiling=" + ceiling + " reason=" + reason);
        } catch (Throwable ignored) {
        }
        try {
            android.util.Log.i("OneAhead", CEILING_LINE + " bytes=" + bytes + " ceiling=" + ceiling + " reason=" + reason);
        } catch (Throwable ignored) {
        }
    }

    /** Audio seconds already fetched ahead in the current slice by the overlap thread (0 when serial). */
    public double sliceFetchedAudioSec() {
        return sliceFetchedAudioSec;
    }

    /** Decodes [startSec, endSec) into the sink. Refuses before fetching when the estimate is over budget. */
    public SliceResult read(double startSec, double endSec, PcmSink sink) throws DemuxException {
        sliceFetchedAudioSec = 0.0;
        long startUs = (long) (startSec * 1e6), endUs = (long) (endSec * 1e6);
        long estimate = demuxer.estimateBytes(startUs - PREROLL_US, endUs + POSTROLL_US);
        if (estimate > 0) budget.check(estimate);
        long ceiling = readCeilingBytes(startSec, endSec);
        // Do not abort on estimate > ceiling: sparse MKV Cues make estimateBytes() span
        // multi-minute Cue gaps even when searchCluster() narrows the actual fetch.
        // Real runaway reads are caught by setFetchCeiling() and FrameSink checks below.
        long bytesBefore = source.bytesFetched();
        int requestsBefore = source.requests();
        final PtsCheck check = new PtsCheck();
        if (decoder == null) {
            downsampler = new MonoDownsampler(outRate, current, current, fastDecimation);
            downsampler.setCenvSink(current);
            decoder = decoders.create(track, timedOutput);
        } else if (needsFlush) {
            long f0 = System.nanoTime(), c0 = cbNs;
            // SP-67a2: decode + resample behind the 1-slot decode lock (network stays beside it).
            app.tikkamasalla.stremio.oneahead.Sp67a2.enterDecode(guard);
            try {
                decoder.flush();
            } finally {
                app.tikkamasalla.stremio.oneahead.Sp67a2.exitDecode();
            }
            decodeNs += System.nanoTime() - f0 - (cbNs - c0);
        }
        needsFlush = true;
        current.check = check;
        current.sink = sink;
        downsampler.reset();
        downsampler.setGate(startUs, endUs);
        final int[] sinceGuard = {0};
        SliceResult r = new SliceResult();
        long wall0 = System.nanoTime(), dec0 = decodeNs, cb0 = cbNs, wait0 = readerWaitNs, net0 = source.readNanos();
        final long cpu0 = threadCpuNs();
        final long ceilingF = ceiling, bytesBeforeF = bytesBefore;
        final boolean[] ceilingLogged = {false};
        // Fetch-level ceiling: the walk checks it where bytes are fetched, so a
        // frame-silent runaway (no sink call past the window, TIMEOUT-starved decode)
        // still aborts. -1 disables (unknown size/duration).
        try {
            demuxer.setFetchCeiling(bytesBefore, ceiling);
        } catch (RuntimeException ignored) {
        }
        try {
            if (overlap) {
                r.demux = demuxOverlapped(startUs - PREROLL_US, endUs + POSTROLL_US, check, ceilingF, bytesBeforeF, ceilingLogged);
            } else {
                try {
                    r.demux = demuxer.read(startUs - PREROLL_US, endUs + POSTROLL_US, new Demuxer.FrameSink() {
                        @Override
                        public void onFrame(byte[] data, int off, int len, long ptsUs) throws DemuxException {
                            if (ceilingF > 0 && source.bytesFetched() - bytesBeforeF > ceilingF) {
                                if (!ceilingLogged[0]) {
                                    ceilingLogged[0] = true;
                                    logCeilingAbort(source.bytesFetched() - bytesBeforeF, ceilingF, "walk");
                                }
                                throw new DemuxException(DemuxException.Kind.BUDGET,
                                        "read ceiling: fetched over " + ceilingF);
                            }
                            if (++sinceGuard[0] >= GUARD_EVERY_FRAMES) {
                                sinceGuard[0] = 0;
                                if (guard.shouldPause()) source.idle();
                                awaitGuard();
                            }
                            decodeFrame(check, data, off, len, ptsUs);
                        }
                    });
                } finally {
                    long own = System.nanoTime() - wall0 - (decodeNs - dec0) - (cbNs - cb0) - (readerWaitNs - wait0)
                            - (source.readNanos() - net0);
                    demuxNs += Math.max(0, own);
                }
            }
            long d0 = System.nanoTime(), c1 = cbNs;
            // SP-67a2: the end-of-stream drain is decode work: behind the 1-slot lock.
            app.tikkamasalla.stremio.oneahead.Sp67a2.enterDecode(guard);
            try {
                decoder.drainToEnd();
            } finally {
                app.tikkamasalla.stremio.oneahead.Sp67a2.exitDecode();
            }
            decodeNs += System.nanoTime() - d0 - (cbNs - c1);
        } catch (DemuxException | RuntimeException error) {
            if (!ceilingLogged[0] && error instanceof DemuxException
                    && ((DemuxException) error).kind == DemuxException.Kind.BUDGET
                    && error.getMessage() != null && error.getMessage().contains("read ceiling")
                    && ceilingF > 0) {
                ceilingLogged[0] = true;
                logCeilingAbort(source.bytesFetched() - bytesBeforeF, ceilingF, "walk");
            }
            release();
            if (error instanceof DemuxException) throw (DemuxException) error;
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, error.getClass().getSimpleName());
        } finally {
            try {
                demuxer.setFetchCeiling(0, -1);
            } catch (RuntimeException ignored) {
            }
            wallNs += System.nanoTime() - wall0;
            long cpu1 = threadCpuNs();
            if (cpu0 >= 0 && cpu1 >= cpu0) cpuNs += cpu1 - cpu0;
            else cpuKnown = false;
        }
        downsampler.flushBlock();
        r.pts = check.finish(startUs, endUs, r.demux.endOfStream);
        r.bytesFetched = source.bytesFetched() - bytesBefore;
        r.requests = source.requests() - requestsBefore;
        if (r.pts.trueEndUs > 0) trueEndSec = r.pts.trueEndUs / 1e6;
        audioSec += Math.max(0, endSec - startSec);
        soundBytes += r.demux.audioBytes;
        slicesRead++;
        log.log("slice " + startSec + ".." + endSec + ": " + r.pts + ", " + r.bytesFetched + " bytes, " + r.requests + " requests");
        return r;
    }

    private void decodeFrame(PtsCheck check, byte[] data, int off, int len, long ptsUs) throws DemuxException {
        check.fed(ptsUs);
        // SP-67a2: decode plus the synchronous downsampling it drives, behind the 1-slot
        // lock; the fetch thread never needs it, so networks stay together.
        // The second decode pauses here on PlaybackGuard.shouldPause (governor holds).
        app.tikkamasalla.stremio.oneahead.Sp67a2.enterDecode(guard);
        try {
            long q0 = System.nanoTime(), c0 = cbNs;
            decoder.queue(data, off, len, ptsUs);
            decodeNs += System.nanoTime() - q0 - (cbNs - c0);
        } finally {
            app.tikkamasalla.stremio.oneahead.Sp67a2.exitDecode();
        }
        Runnable h = postDecodeHook;
        if (h != null) h.run();
    }

    /** What the fetch thread leaves for the decode thread: its result or failure, and where its time went. */
    private static final class Fetched {
        Demuxer.ReadStats stats;
        Throwable failure;
        long wallNs, netNs;
    }

    /**
     * The overlapped form of the serial read: the demuxer (and with it every HTTP range request and the pace
     * sleeps) runs on one extra thread and hands packets over a bounded queue; this thread decodes them in
     * order, polling the guard every GUARD_EVERY_FRAMES packets exactly as the serial sink does. The fetch
     * thread polls the guard before every request on its own (HttpRangeSource.await), so a hold or a cancel
     * stops both sides. On any exit this thread closes the queue, aborts the source's live connection when it
     * is leaving early, and joins the fetch thread: no thread or connection outlives the call.
     */
    private Demuxer.ReadStats demuxOverlapped(final long fromUs, final long toUs, PtsCheck check,
                                              final long ceiling, final long bytesBefore, final boolean[] ceilingLogged) throws DemuxException {
        final PacketQueue queue = new PacketQueue(QUEUE_MAX_BYTES, QUEUE_MAX_PACKETS);
        final Fetched fetched = new Fetched();
        Thread fetcher = new Thread(new Runnable() {
            @Override
            public void run() {
                long p0 = System.nanoTime(), net0 = source.readNanos();
                try {
                    fetched.stats = demuxer.read(fromUs, toUs, new Demuxer.FrameSink() {
                        @Override
                        public void onFrame(byte[] data, int off, int len, long ptsUs) throws DemuxException {
                            if (ceiling > 0 && source.bytesFetched() - bytesBefore > ceiling) {
                                if (!ceilingLogged[0]) {
                                    ceilingLogged[0] = true;
                                    logCeilingAbort(source.bytesFetched() - bytesBefore, ceiling, "walk");
                                }
                                throw new DemuxException(DemuxException.Kind.BUDGET,
                                        "read ceiling: fetched over " + ceiling);
                            }
                            if (!queue.put(data, off, len, ptsUs, source::idle)) {
                                throw new DemuxException(DemuxException.Kind.CANCELLED, "reader stopped");
                            }
                            double aheadSec = (ptsUs - fromUs) / 1e6;
                            if (aheadSec > sliceFetchedAudioSec) sliceFetchedAudioSec = aheadSec;
                        }
                    });
                } catch (Throwable error) {
                    fetched.failure = error;
                    queue.close(); // a failed fetch: the slice is thrown away, so the queued packets are not decoded
                } finally {
                    fetched.wallNs = System.nanoTime() - p0;
                    fetched.netNs = source.readNanos() - net0;
                    queue.finish();
                }
            }
        }, "oneahead-fetch");
        fetcher.setDaemon(true);
        fetcher.setPriority(Thread.currentThread().getPriority());
        long c0 = System.nanoTime(), wait0 = source.waitNanos(), readerWait0 = readerWaitNs;
        long overlapStartMs = System.currentTimeMillis();
        Throwable mine = null;
        int sinceGuard = 0;
        fetcher.start();
        try {
            PacketQueue.Packet p;
            while ((p = queue.take(TAKE_POLL_MS)) != null) {
                if (p == PacketQueue.TIMEOUT) {
                    // Starved: the fetch side is the slow one. The runaway this ceiling
                    // exists to stop delivers nothing past the window, so the decode
                    // thread would otherwise loop here forever without hitting the
                    // packet-taken check below. Enforce the same ceiling before continue.
                    if (ceiling > 0 && source.bytesFetched() - bytesBefore > ceiling) {
                        if (!ceilingLogged[0]) {
                            ceilingLogged[0] = true;
                            logCeilingAbort(source.bytesFetched() - bytesBefore, ceiling, "walk");
                        }
                        throw new DemuxException(DemuxException.Kind.BUDGET,
                                "read ceiling: fetched over " + ceiling);
                    }
                    // Starved: the fetch side is the slow one. Still look at the guard, so a cancel is not left to it.
                    if (guard.isCancelled()) {
                        noteCancel("overlap", overlapStartMs);
                        throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                    }
                    continue;
                }
                if (++sinceGuard >= GUARD_EVERY_FRAMES) {
                    sinceGuard = 0;
                    awaitGuard();
                }
                if (ceiling > 0 && source.bytesFetched() - bytesBefore > ceiling) {
                    if (!ceilingLogged[0]) {
                        ceilingLogged[0] = true;
                        logCeilingAbort(source.bytesFetched() - bytesBefore, ceiling, "walk");
                    }
                    throw new DemuxException(DemuxException.Kind.BUDGET,
                            "read ceiling: fetched over " + ceiling);
                }
                decodeFrame(check, p.data, 0, p.data.length, p.ptsUs);
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            mine = new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
        } catch (DemuxException | RuntimeException | Error error) {
            mine = error;
        } finally {
            queue.close();
            if (mine != null) {
                source.abort();
                release(); // leaving early: give the decoder back now, not after the join
            }
            boolean wasInterrupted = Thread.interrupted();
            try {
                fetcher.join(STOP_JOIN_MS);
            } catch (InterruptedException error) {
                wasInterrupted = true;
            }
            if (wasInterrupted) Thread.currentThread().interrupt();
            if (fetcher.isAlive()) {
                log.log("oneahead fetch thread did not stop in " + STOP_JOIN_MS + " ms");
                if (mine == null) mine = new DemuxException(DemuxException.Kind.IO, "fetch thread stuck");
            } else {
                source.clearAbort();
            }
        }
        long wall = System.nanoTime() - c0;
        long fetchBusy = Math.max(0, fetched.wallNs - queue.blockedNanos());
        long decodeBusy = Math.max(0, wall - queue.starvedNanos());
        demuxNs += Math.max(0, fetchBusy - fetched.netNs);
        // Guard-hold sleeps are not work on either side: a hold in which both threads sleep is not overlap.
        long fetchLive = Math.max(0, fetchBusy - (source.waitNanos() - wait0));
        long decodeLive = Math.max(0, decodeBusy - (readerWaitNs - readerWait0));
        overlapNs += Math.max(0, Math.min(fetchLive + decodeLive - wall, Math.min(fetchLive, decodeLive)));
        queuePeakBytes = Math.max(queuePeakBytes, queue.peakBytes());
        if (mine instanceof DemuxException) throw (DemuxException) mine;
        if (mine instanceof RuntimeException) throw (RuntimeException) mine;
        if (mine instanceof Error) throw (Error) mine;
        Throwable theirs = fetched.failure;
        if (theirs instanceof DemuxException) throw (DemuxException) theirs;
        if (theirs instanceof RuntimeException) throw (RuntimeException) theirs;
        if (theirs instanceof Error) throw (Error) theirs;
        return fetched.stats;
    }

    private void awaitGuard() throws DemuxException {
        long startMs = System.currentTimeMillis();
        try {
            while (true) {
                if (guard.isCancelled()) {
                    noteCancel("yield", startMs);
                    throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                }
                if (!guard.shouldPause()) return;
                long t0 = System.nanoTime();
                try {
                    Thread.sleep(250);
                } finally {
                    readerWaitNs += System.nanoTime() - t0;
                }
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
        }
    }

    /** The most packet bytes the overlap queue ever held (0 in serial mode). */
    public int queuePeakBytes() {
        return queuePeakBytes;
    }

    /** True once a slice has been asked for, so a caller logs the summary only for real reads. */
    public boolean hasRead() {
        return slicesRead > 0 || decodeNs > 0 || demuxNs > 0;
    }

    /**
     * One summary line for everything this reader did to one file. The parts add up to about secs:
     * net (HTTP time without sleeps), wait (player pauses and backoffs), pace (the byte cap sleeps),
     * demux (container walking), decode (codec calls without their output callbacks), resample
     * (downmix and 4 kHz decimation) and sink (the caller copy of the samples). With overlap on, net, wait,
     * pace and demux run beside decode, resample and sink: wallMs is the time spent inside the slice reads,
     * overlapMs the work that ran on both threads at once (what the serial sum would have added on top of
     * the wall), queuePeakKB the most packet bytes ever queued.
     */
    public String timingLine(String file, double secs) {
        long wait = source.waitNanos() + readerWaitNs, pace = source.paceNanos();
        long net = Math.max(0, source.readNanos() - source.waitNanos() - pace);
        long sink = current.sinkNs, resample = Math.max(0, cbNs - sink);
        return String.format(java.util.Locale.ROOT,
                "oneahead read file=%s reqs=%d bytes=%d secs=%.1f waitMs=%d paceMs=%d decodeMs=%d sinkMs=%d demuxMs=%d"
                        + " netMs=%d resampleMs=%d audioSec=%.0f slices=%d wallMs=%d overlapMs=%d queuePeakKB=%d ranges=%d soundKB=%d sparse=%s"
                        + " decoder=%s waitInMs=%d waitOutMs=%d frames=%d ioCalls=%d cpuMs=%d",
                file, source.requests(), source.bytesFetched(), secs, wait / 1_000_000L, pace / 1_000_000L,
                decodeNs / 1_000_000L, sink / 1_000_000L, demuxNs / 1_000_000L, net / 1_000_000L,
                resample / 1_000_000L, audioSec, slicesRead, wallNs / 1_000_000L, overlapNs / 1_000_000L,
                (queuePeakBytes + 1023) / 1024, source.partsFetched(), soundBytes / 1024,
                demuxer == null ? "no why=none" : demuxer.sparseNote(), decName, decWaitInMs, decWaitOutMs, decFrames, decIoCalls,
                cpuKnown ? cpuNs / 1_000_000L : -1L);
    }

    /**
     * SP-111: processor time of the calling thread so far, in nanoseconds, or -1
     * where the platform does not say (a test run on a PC). Never throws.
     */
    public static long threadCpuNs() {
        try {
            return android.os.Debug.threadCpuTimeNanos();
        } catch (Throwable notAndroid) {
            return -1L;
        }
    }

    /** The adaptive-pace summary line for this file (null when the pace is fixed). */
    public String paceLine(String file) {
        return source.paceLine(file);
    }

    /** Gives the decoder back. Call when done, and at once when the caller's guard says the player needs it. */
    public void release() {
        if (decoder != null) {
            decName = decoder.decoderName();
            decWaitInMs = decoder.waitInMs();
            decWaitOutMs = decoder.waitOutMs();
            decFrames = decoder.framesFed();
            decIoCalls = decoder.ioCalls();
            decoder.release();
        }
        decoder = null;
        needsFlush = false;
    }

    /** The decoder output, timed once per buffer on its way into the downsampler. */
    private final class TimedOutput implements AudioDecoder.Output {
        @Override
        public void onDecoded(java.nio.ByteBuffer pcm, int encoding, int channels, int sampleRate, long ptsUs) throws DemuxException {
            long t0 = System.nanoTime();
            try {
                downsampler.onDecoded(pcm, encoding, channels, sampleRate, ptsUs);
            } finally {
                cbNs += System.nanoTime() - t0;
            }
        }
    }

    /** The decoder and downsampler live across slices; this points them at the current slice's check and sink. */
    private static final class CurrentSlice implements AudioDecoder.Output, PcmSink, MonoDownsampler.CenvSink {
        PtsCheck check;
        PcmSink sink;
        MonoDownsampler.CenvSink csink;
        long sinkNs;

        @Override
        public void onDecoded(java.nio.ByteBuffer pcm, int encoding, int channels, int sampleRate, long ptsUs) {
            check.onDecoded(pcm, encoding, channels, sampleRate, ptsUs);
        }

        @Override
        public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) throws DemuxException {
            long t0 = System.nanoTime();
            try {
                sink.onPcm(mono, count, sampleRate, ptsUs);
            } finally {
                sinkNs += System.nanoTime() - t0;
            }
        }

        @Override
        public void onCenv(byte[] frac, int count, long ptsUs) {
            if (csink != null) csink.onCenv(frac, count, ptsUs);
        }
    }
}
