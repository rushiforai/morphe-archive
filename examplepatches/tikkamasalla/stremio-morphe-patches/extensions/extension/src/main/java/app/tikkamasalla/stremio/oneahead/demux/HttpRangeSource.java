package app.tikkamasalla.stremio.oneahead.demux;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Paced byte-range reads for one thread. Follows redirects by hand so the resolved link is
 * reused, leaves 206 sockets to keep-alive (no disconnect), and aborts instead of draining when a
 * server ignores Range. Every failure path sleeps first and every retry count is capped, so no
 * error can turn into a tight request loop against the debrid CDN.
 */
public final class HttpRangeSource implements RangeSource {
    /** Supplies a new link when the current one is dead; null when none can be had. */
    public interface LinkRefresher {
        String freshUrl() throws DemuxException;
    }

    private static final int MAX_HOPS = 6, MAX_REFRESHES = 2, MAX_LIMITED = 3, MAX_ERRORS = 3, MAX_DROPS = 5;
    private static final int IO_STEP = 64 * 1024;
    private static final long MAX_RETRY_AFTER_MS = 5 * 60 * 1000L;

    private final PlaybackGuard guard;
    private final ByteBudget budget;
    private final LinkRefresher refresher;
    private final long paceBytesPerSec;
    private final String userAgent;
    private String url;
    private String resolved;
    private long length = -1;
    private String etag;
    private boolean rangesIgnored;
    private long fetched;
    private int requests, refreshes, limited, errors, drops;
    private long paceStartNs, paceOwedNs;
    private PaceRate paceRate;
    private long reqNetNs;
    private long reqSampleBytes;
    private long reqSampleNetNs;
    private boolean reqUnpaced;
    private long notBeforeMs;
    private long readNs, waitNs, paceNs;
    /** Set from another thread to end a read in progress; live is the connection that read is blocked on. */
    private volatile boolean aborted;
    private volatile HttpURLConnection live;
    private volatile DemuxLog cancelLog;
    // SPEED-1: one answer read by several read() calls (see expect): the open connection, what it still holds, and its gate slot.
    private long expectEnd = -1, ahead = 4L << 20, heldPos, heldEnd, bodyLeft = -1;
    private HttpURLConnection held;
    private String heldTarget;
    private DebridLinkGate heldGate;
    private Slot heldSlot;
    /** A skip inside a held answer up to this is read and dropped: about as much is under way already when an answer is given up. */
    private static final int HELD_SKIP = 4 << 20;
    /** The pace's speed sample over a held answer: one per this many bytes, as with 4 MB requests. */
    private static final long SAMPLE_BYTES = 4L << 20;
    private long sampleBytes, sampleStartNs, samplePaceNs, openPaceNs, sampleIdleNs, sampleWaitNs, heldSinceNs;
    // SPEED-1: many ranges in one request (see readParts).
    private Parts multi;
    private int partsFetched;
    /** Servers (host names only) that did not answer ranges in one request: not asked again in this process. */
    static final java.util.Set<String> NO_PARTS = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());

    /** Where cancel-seen lines go (null: Android log only). Never affects bytes when no cancel happens. */
    public void setCancelLog(DemuxLog l) {
        cancelLog = l;
    }

    private void noteCancel(String step, long startMs) {
        long ms = Math.max(0L, System.currentTimeMillis() - startMs);
        String line = "cancel seen in=" + step + " after_ms=" + ms;
        DemuxLog l = cancelLog;
        if (l != null) {
            try {
                l.log(line);
            } catch (Throwable ignored) {
            }
        }
        try {
            android.util.Log.i("OneAhead", line);
        } catch (Throwable ignored) {
        }
    }

    public long connectTimeoutMs = 8000, readTimeoutMs = 15000;
    /** Base of the backoffs, shortened only by tests. */
    public long backoffUnitMs = 1000;
    /** SP-41p: probe sources fail fast on 429/503/509 (after arming gate backoff) instead of sleeping retries. */
    public boolean failFastOnRateLimit;
    /** SP-41w: IO retry cap after the first attempt (default MAX_ERRORS; ref probes set 0 to fail fast on timeout). */
    public int maxErrors = MAX_ERRORS;
    private DebridLinkGate linkGate = DebridLinkGate.shared();
    private ResolvedUrlCache urlCache = ResolvedUrlCache.shared();
    /** SP-67a2 log kind for the shared 2 slots: "resolve" (probe/probeRef/probeRich/target
     * validation) or "read" (bulk fetch). The slot is the same either way. */
    public String sp67a2Kind = "read";
    /** SP-67b: true for a request of the PLAYING episode: it takes the next free slot before
     * any waiting reference / prewarm request (priority inside the same 2-slot gate). */
    public boolean sp67bTarget;
    /** SP-77o2: where the per-read timing lines go (null: android log only). Never carries a URL. */
    public interface ReadLog {
        void line(String text);
    }
    private volatile ReadLog sp77o2Sink;
    /** Test seam: capture the {@code sp77o2 read ...} timing line (null restores android-log-only). */
    public void setSp77o2Sink(ReadLog l) {
        sp77o2Sink = l;
    }
    /** SP-77o2: process-wide fallback base for the per-read timing line (monotonic ms).
     * Anchored lazily at the first anchor-less read; a job-plumbed source re-anchors it
     * to its job start (per-job reset). Atomic: first anchor and re-anchors race-free.
     * Never a URL. */
    public static final java.util.concurrent.atomic.AtomicLong sp77o2JobBaseMs =
            new java.util.concurrent.atomic.AtomicLong(0L);
    /** SP-77o2: job-start anchor (monotonic ms, same clock as the base above) for this
     * source's timing line (0 = use the shared base). Set once per job by the job owner. */
    public volatile long sp77o2JobStartMs;
    /** SP-67a2 FIX C: mutable current permit for one fetch (readBody may close + retake it on shouldPause). */
    private static final class Slot {
        DebridLinkGate.Permit permit;
        boolean read;
        long acquiredNs;
    }
    private boolean resolvedFromCache;
    private boolean cacheReResolved;

    /** Test seam: replace the shared link gate (null disables gating). */
    public void setLinkGate(DebridLinkGate g) {
        this.linkGate = g;
    }

    /** Test seam: replace the shared resolved-URL cache (null disables caching). */
    public void setUrlCache(ResolvedUrlCache c) {
        this.urlCache = c;
    }

    /** Local stream server (127.0.0.1 / localhost) is exempt from the default shared TorBox gate/cache. */
    private DebridLinkGate activeGate() {
        DebridLinkGate g = linkGate;
        return (g == DebridLinkGate.shared() && DebridLinkGate.isLoopbackUrl(url)) ? null : g;
    }

    private ResolvedUrlCache activeCache() {
        ResolvedUrlCache c = urlCache;
        return (c == ResolvedUrlCache.shared() && DebridLinkGate.isLoopbackUrl(url)) ? null : c;
    }

    public HttpRangeSource(String url, PlaybackGuard guard, ByteBudget budget, long paceBytesPerSec,
                           LinkRefresher refresher, String userAgent) {
        this.url = url;
        this.guard = guard;
        this.budget = budget;
        this.paceBytesPerSec = paceBytesPerSec;
        this.refresher = refresher;
        this.userAgent = userAgent;
    }

    @Override
    public long length() {
        return length;
    }

    @Override
    public long bytesFetched() {
        return fetched;
    }

    @Override
    public int requests() {
        return requests;
    }

    @Override
    public long readNanos() {
        return readNs;
    }

    @Override
    public long waitNanos() {
        return waitNs;
    }

    @Override
    public long paceNanos() {
        return paceNs;
    }

    /** Replaces the fixed pace by a rate that follows the player's health; null keeps the fixed pace. */
    public void setPaceRate(PaceRate rate) {
        this.paceRate = rate;
    }

    @Override
    public void abort() {
        aborted = true;
        HttpURLConnection c = live;
        if (c != null) c.disconnect();
    }

    @Override
    public void clearAbort() {
        aborted = false;
    }

    @Override
    public String paceLine(String file) {
        PaceRate r = paceRate;
        return r == null ? null : r.statsLine(file);
    }

    @Override
    public int read(long pos, byte[] dst, int off, int len) throws DemuxException {
        long t0 = System.nanoTime();
        try {
            return readTimed(pos, dst, off, len);
        } finally {
            readNs += System.nanoTime() - t0;
        }
    }

    @Override
    public boolean streams() {
        return !rangesIgnored;
    }

    /** Milliseconds from asking a server already spoken to until its answer starts, and bytes per second of unpaced answers: this device, all files. */
    private static volatile double latencyMs = 130, linkBps = 20_000_000;

    @Override
    public double latencyMs() {
        return latencyMs;
    }

    @Override
    public long planBps() {
        PaceRate pr = paceRate;
        long pace = pr != null ? pr.planBps() : paceBytesPerSec, link = (long) linkBps;
        return pace > 0 ? Math.min(pace, link) : link;
    }

    /** One measurement moves the running figure by a fifth, inside sane bounds. */
    private static double blend(double old, double now, double min, double max) {
        return Math.max(min, Math.min(max, old * 0.8 + now * 0.2));
    }

    @Override
    public int partsFetched() {
        return partsFetched;
    }

    @Override
    public void expect(long end) {
        expectEnd = end;
        if (end >= 0) return;
        ahead = 4L << 20;
        giveUp();
    }

    @Override
    public void idle() {
        letGo();
    }

    /** Ends a held answer that is not wanted any more: what the server may have sent of it already is charged, though nobody reads it. */
    private void giveUp() {
        if (held == null) return;
        long sent = Math.min(bodyLeft, HELD_SKIP);
        fetched += sent;
        budget.add(sent);
        PaceRate pr = paceRate;
        long bps = pr != null ? pr.bytesPerSec((int) sent) : paceBytesPerSec;
        if (bps > 0) paceOwedNs += sent * 1_000_000_000L / bps; // the next read waits for them
        letGo();
    }

    /** Closes the held answer and gives its gate slot back. */
    private void letGo() {
        HttpURLConnection c = held;
        if (c == null) return;
        held = null;
        live = null;
        c.disconnect();
        if (heldGate != null && heldSlot.permit != null) heldGate.releaseResolve(heldSlot.permit);
        heldSlot = null;
        sampleIdleNs += System.nanoTime() - heldSinceNs;
        noteHeld(0, true);
    }

    /** One speed sample per 4 MB of a held answer. One the reader itself held up is no measure of the link: it ends a running probe. */
    private void noteHeld(int got, boolean last) {
        sampleBytes += got;
        if (sampleBytes < SAMPLE_BYTES && !(last && sampleBytes > 0)) return;
        PaceRate pr = paceRate;
        long took = Math.max(1, System.nanoTime() - sampleStartNs - (paceNs - samplePaceNs));
        boolean clean = sampleIdleNs * 10 < took && waitNs == sampleWaitNs;
        if (clean && sampleBytes >= SAMPLE_BYTES && paceNs == openPaceNs) linkBps = blend(linkBps, sampleBytes * 1e9 / took, 1e6, 1e8);
        if (pr != null) {
            if (reqUnpaced && !clean) pr.noteGuardWait();
            pr.noteRequest(sampleBytes, took, reqUnpaced && clean);
        }
        startSample(pr, reqUnpaced);
    }

    /** A probe starts only with a new connection: after a paced stretch the first megabytes would come out of the socket's buffer. */
    private void startSample(PaceRate pr, boolean mayProbe) {
        sampleBytes = 0;
        sampleIdleNs = 0;
        sampleWaitNs = waitNs;
        sampleStartNs = System.nanoTime();
        samplePaceNs = paceNs;
        reqUnpaced = mayProbe && pr != null && pr.wantsProbe();
    }

    /** The next bytes of the held answer; the skipped ones before them are dropped. */
    private int fetchHeld(long pos, byte[] dst, int off, int len) throws IOException, DemuxException {
        HttpURLConnection c = held;
        Slot slot = heldSlot;
        DebridLinkGate gate = heldGate;
        long waitBaseNs = waitNs, from = heldPos;
        sampleIdleNs += System.nanoTime() - heldSinceNs;
        held = null;
        try {
            int got = readBody(c, 206, pos, heldTarget, dst, off, len, gate, slot, heldEnd, (int) (pos - heldPos));
            if (waitNs != waitBaseNs) reqUnpaced = false;
            noteHeld(got + (int) (pos - from), held == null);
            return got;
        } finally {
            if (held == null && gate != null && slot.permit != null) gate.releaseResolve(slot.permit);
        }
    }

    @Override
    public boolean readParts(Parts p) throws DemuxException {
        long t0 = System.nanoTime();
        try {
            letGo();
            int total = 0;
            for (int i = 0; i < p.n; i++) {
                if (length >= 0 && p.at[i] + p.len[i] > length) return false;
                total += p.len[i];
            }
            if (p.n > 1) {
                String host = new URL(resolved != null ? resolved : url).getHost();
                if (rangesIgnored || NO_PARTS.contains(host)) return false;
                multi = p;
                p.raw = null;
                readTimed(p.at[0], null, 0, total);
                if (p.raw == null) return false;
            } else {
                p.raw = new byte[total];
                for (int got = 0, n; got < total; got += n) {
                    if ((n = readTimed(p.at[0] + got, p.raw, got, total - got)) <= 0) return false;
                }
            }
            partsFetched += p.n;
            return true;
        } catch (java.net.MalformedURLException bad) {
            return false;
        } finally {
            multi = null;
            readNs += System.nanoTime() - t0;
        }
    }

    private static void setAside(String target) throws IOException {
        NO_PARTS.add(new URL(target).getHost());
    }

    /** The answer to a request for many ranges, or 0 when the server sent something else (p.raw stays null then). */
    private int fetchParts(HttpURLConnection c, String target, DebridLinkGate gate, Slot slot) throws IOException, DemuxException {
        Parts p = multi;
        String type = c.getHeaderField("Content-Type");
        long size = contentLength(c), asked = 0;
        for (int i = 0; i < p.n; i++) asked += p.len[i];
        if (type == null || !type.trim().toLowerCase(Locale.ROOT).startsWith("multipart/byteranges") || size < asked || size > asked + p.n * 1024L + 1024) {
            c.disconnect();
            setAside(target);
            return 0;
        }
        byte[] raw = new byte[(int) size];
        int got = readBody(c, 206, p.at[0], target, raw, 0, raw.length, gate, slot, p.at[0] + raw.length, 0);
        if (got < raw.length) throw new IOException("cut answer");
        int at = 0;
        for (int i = 0; i < p.n; i++) {
            int head = at;
            while (at + 4 <= got && !(raw[at] == 13 && raw[at + 1] == 10 && raw[at + 2] == 13 && raw[at + 3] == 10)) at++;
            String range = null;
            for (String line : new String(raw, head, at - head, java.nio.charset.StandardCharsets.ISO_8859_1).split("\r\n")) {
                if (line.toLowerCase(Locale.ROOT).startsWith("content-range:")) range = line.substring(14);
            }
            at += 4;
            long total = totalOf(range);
            if (total >= 0 && length >= 0 && total != length) throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "size differs");
            // Every range must come back as asked, in the order asked: anything else is read the plain way.
            if (startOf(range) != p.at[i] || !range.contains("-" + (p.at[i] + p.len[i] - 1) + "/") || at + p.len[i] > got) {
                setAside(target);
                return 0;
            }
            p.off[i] = at;
            at += p.len[i];
        }
        p.raw = raw;
        return got;
    }

    private int readTimed(long pos, byte[] dst, int off, int len) throws DemuxException {
        if (held != null && (pos < heldPos || pos - heldPos > HELD_SKIP || pos >= heldEnd)) giveUp();
        try {
            return readLoop(pos, dst, off, len);
        } catch (DemuxException | RuntimeException error) {
            letGo();
            throw error;
        }
    }

    private int readLoop(long pos, byte[] dst, int off, int len) throws DemuxException {
        if (length >= 0 && pos >= length) return 0;
        if (length >= 0 && multi == null) len = (int) Math.min(len, length - pos);
        if (held != null) len = (int) Math.min(len, heldEnd - pos);
        if (rangesIgnored && pos > 0) throw new DemuxException(DemuxException.Kind.NO_RANGE_SUPPORT, "server sent 200");
        while (true) {
            await();
            budget.check(held == null ? len : len + pos - heldPos);
            long waitMs = notBeforeMs - System.currentTimeMillis();
            if (waitMs > 0) sleep(waitMs);
            boolean wasHeld = held != null;
            try {
                int got = wasHeld ? fetchHeld(pos, dst, off, len) : fetch(pos, dst, off, len);
                errors = 0;
                limited = 0;
                return got;
            } catch (java.net.MalformedURLException error) {
                // A missing or unparseable URL cannot become valid on retry: fail at once
                // instead of stalling through the 2+6+18 s IO backoff loop (never log the URL).
                throw new DemuxException(DemuxException.Kind.IO, error.getClass().getSimpleName());
            } catch (IOException error) {
                if (wasHeld || multi != null && guard.shouldPause()) continue; // SPEED-1: a held answer that ended, or a pause: ask anew
                if (++errors > maxErrors) {
                    throw new DemuxException(DemuxException.Kind.IO, error.getClass().getSimpleName());
                }
                sleep(backoffUnitMs * 2 * pow3(errors - 1));
            }
        }
    }

    /** Gate waits track live pause/cancel state without capturing the link. */
    private PlaybackGuard gateGuard() {
        return new PlaybackGuard() {
            @Override public boolean shouldPause() { return guard.shouldPause(); }
            @Override public boolean isCancelled() { return aborted || guard.isCancelled(); }
        };
    }

    private int fetch(long pos, byte[] dst, int off, int len) throws IOException, DemuxException {
        DebridLinkGate gate = activeGate();
        ResolvedUrlCache cache = activeCache();
        if (resolved == null && cache != null && url != null && !url.isEmpty()) {
            ResolvedUrlCache.Entry hit = cache.get(url);
            if (hit != null && hit.resolvedUrl != null && !hit.resolvedUrl.isEmpty()) {
                resolved = hit.resolvedUrl;
                resolvedFromCache = true;
                if (gate != null) gate.recordCacheHit();
            }
        }
        String target = resolved != null ? resolved : url;
        if (target == null || target.isEmpty()) {
            throw new DemuxException(DemuxException.Kind.IO, "empty url");
        }
        DebridLinkGate.Permit permit = null;
        boolean readPermit = false;
        long permitAcquiredNs = 0L;
        // SP-77o2: one timing line per read (role + lane below). The base is the job start
        // when plumbed, else the process-wide anchor (per-job reset: a job-plumbed source
        // re-anchors the shared base to its own start). Start/end are monotonic ms from
        // that base (nanoTime, never wall clock) so overlap math needs only a common clock.
        final long sp77o2NowMonoMs = System.nanoTime() / 1_000_000L;
        final long sp77o2BaseF;
        if (sp77o2JobStartMs != 0L) {
            sp77o2BaseF = sp77o2JobStartMs;
            long cur = sp77o2JobBaseMs.get();
            while (cur != sp77o2BaseF && !sp77o2JobBaseMs.compareAndSet(cur, sp77o2BaseF)) {
                cur = sp77o2JobBaseMs.get();
            }
        } else {
            if (sp77o2JobBaseMs.get() == 0L) {
                sp77o2JobBaseMs.compareAndSet(0L, sp77o2NowMonoMs);
            }
            sp77o2BaseF = sp77o2JobBaseMs.get();
        }
        String sp77o2Role = sp67bTarget ? "target"
                : ("growth".equals(sp67a2Kind) || "bg".equals(sp67a2Kind) ? sp67a2Kind : "ref");
        String sp77o2Lane = "resolve";
        try {
            for (int hop = 0; hop < MAX_HOPS; hop++) {
                if (permit == null && gate != null) {
                    // SP-77o2: the resolve lane covers only the link resolution (until the
                    // final URL is known); the body swaps to the 6-wide read lane below.
                    // Uncached resolves charge budget + spacing; cached reads take a bare
                    // slot but still honor 429/503/509 backoff.
                    boolean uncached = (resolved == null);
                    long gateT0 = System.nanoTime();
                    // SP-67b: a playing-episode request takes the next free slot before any
                    // waiting reference / prewarm request (same 2 slots, never preempting).
                    permit = sp67bTarget ? gate.acquireTarget(uncached, gateGuard())
                            : uncached ? gate.acquireSp67a2(sp67a2Kind, gateGuard())
                            : gate.acquireRead(gateGuard());
                    readPermit = !uncached;
                    // SP-77o2: label the lane actually held from the start, so a read that
                    // fails before 206/200 still reports its real lane (resolve vs read/target).
                    sp77o2Lane = readPermit ? (sp67bTarget ? "target" : "read") : "resolve";
                    waitNs += System.nanoTime() - gateT0;
                    if (permit == null) {
                        if (aborted || guard.isCancelled()) {
                            noteCancel("gate", System.currentTimeMillis());
                            throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                        }
                        throw new DemuxException(DemuxException.Kind.RATE_LIMITED,
                                gate.isBackedOff() ? "debrid gate backed off" : "debrid gate budget exhausted");
                    }
                    permitAcquiredNs = System.nanoTime();
                }
                // SP-67a2 FIX C: renewal clock starts at acquisition; heartbeat between
                // redirect hops and slow resolves so the 15 s lease never lapses pre-body.
                if (permit != null && gate != null && permitAcquiredNs != 0L
                        && System.nanoTime() - permitAcquiredNs
                                >= DebridLinkGate.RENEW_INTERVAL_MS * 1_000_000L) {
                    gate.renewPermit(permit);
                    permitAcquiredNs = System.nanoTime();
                }
                requests++;
                HttpURLConnection c = (HttpURLConnection) new URL(target).openConnection();
                live = c;
                if (aborted) { // abort() ran after await() and before live was set: it saw no connection to close
                    c.disconnect();
                    noteCancel("read", System.currentTimeMillis());
                    throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                }
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout((int) connectTimeoutMs);
                c.setReadTimeout((int) readTimeoutMs);
                // SPEED-1: the reads after this one too, when announced: 4 MB, then twice as much each time (a read stopped early, or a
                // file that is not what its index says, wastes little), up to about two seconds' worth, so that a gate slot comes free as often.
                long most = Math.max(4L << 20, Math.min(ahead, 2 * planBps()));
                long end = multi != null ? pos + len : Math.max(pos + len, Math.min(Math.min(expectEnd, length), pos + Math.min(most, budget.remaining())));
                StringBuilder spec = new StringBuilder("bytes=");
                if (multi == null) spec.append(pos).append('-').append(end - 1);
                else for (int i = 0; i < multi.n; i++) {
                    spec.append(i == 0 ? "" : ",").append(multi.at[i]).append('-').append(multi.at[i] + multi.len[i] - 1);
                }
                c.setRequestProperty("Range", spec.toString());
                // Android's stack would otherwise ask for gzip, which breaks byte positions.
                c.setRequestProperty("Accept-Encoding", "identity");
                if (userAgent != null) c.setRequestProperty("User-Agent", userAgent);
                int code;
                long askedNs = System.nanoTime();
                try {
                    code = c.getResponseCode();
                    if (code == 206 && resolved != null && fetched > 0) latencyMs = blend(latencyMs, (System.nanoTime() - askedNs) / 1e6, 20, 2000);
                } catch (IOException | RuntimeException e) {
                    live = null;
                    c.disconnect();
                    throw e;
                }
                if (code >= 300 && code < 400) {
                    String location = c.getHeaderField("Location");
                    discardAndClose(c);
                    if (location == null) throw new DemuxException(DemuxException.Kind.IO, "redirect without target");
                    target = new URL(new URL(target), location).toString();
                    continue;
                }
                if (multi != null && code != 206 && code != 429 && code != 503 && code != 509) {
                    c.disconnect(); // SPEED-1: no answer to many ranges, whatever the reason: the plain read that follows deals with it
                    if (code < 401 || code > 410 && code < 451 || code == 500 || code == 501) setAside(target); // else a dead link or a passing fault
                    return 0;
                }
                // SP-77o2: the body below rides the read lane (swapped just inside);
                // the resolve permit is released in the finally below when held.
                if (code == 206 || (code == 200 && pos == 0)) {
                    if (multi == null) checkIdentity(c, code, pos);
                    // SP-67a2 FIX C: slow resolve may have outrun the renewal interval.
                    if (permit != null && gate != null && permitAcquiredNs != 0L
                            && System.nanoTime() - permitAcquiredNs
                                    >= DebridLinkGate.RENEW_INTERVAL_MS * 1_000_000L) {
                        gate.renewPermit(permit);
                        permitAcquiredNs = System.nanoTime();
                    }
                    boolean didResolve = (resolved == null);
                    resolved = target;
                    if (didResolve) {
                        if (cache != null && url != null && !url.isEmpty()) {
                            cache.put(url, target, length, etag);
                        }
                        if (gate != null) gate.onResolveSuccess();
                    }
                    resolvedFromCache = false;
                    // SP-77o2: swap the resolve permit for a read-lane permit before readBody.
                    // The resolve lane covered only the link resolution (redirect hops +
                    // first response above). The body below rides the 6-wide READ lane so
                    // two neighbour heads download together; the playing target keeps its
                    // priority (acquireTarget, uncharged). The open socket stays. A
                    // first-touch line logged as lane=read/target proves this swap branch
                    // ran (it is set only here and at acquire time for resolved reads).
                    if (permit != null && gate != null && !readPermit) {
                        gate.releaseResolve(permit);
                        permit = null;
                        long swapT0 = System.nanoTime();
                        permit = sp67bTarget ? gate.acquireTarget(false, gateGuard())
                                : gate.acquireRead(gateGuard());
                        waitNs += System.nanoTime() - swapT0;
                        if (permit == null) {
                            live = null;
                            c.disconnect();
                            if (aborted || guard.isCancelled()) {
                                noteCancel("gate", System.currentTimeMillis());
                                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                            }
                            throw new DemuxException(DemuxException.Kind.RATE_LIMITED,
                                    gate.isBackedOff() ? "debrid gate backed off" : "debrid gate budget exhausted");
                        }
                        permitAcquiredNs = System.nanoTime();
                        readPermit = true;
                        sp77o2Lane = sp67bTarget ? "target" : "read";
                    }
                    reqNetNs = 0;
                    reqSampleBytes = 0;
                    reqSampleNetNs = 0;
                    PaceRate pr = paceRate;
                    startSample(pr, true);
                    openPaceNs = paceNs;
                    bodyLeft = contentLength(c);
                    long waitBaseNs = waitNs;
                    Slot slot = new Slot();
                    slot.permit = permit;
                    slot.read = readPermit;
                    slot.acquiredNs = permitAcquiredNs;
                    int got;
                    try {
                        got = multi != null ? fetchParts(c, target, gate, slot)
                                : readBody(c, code, pos, target, dst, off, len, gate, slot, end, 0);
                    } finally {
                        // SP-67a2 FIX C: readBody may have retaken the slot on pause;
                        // copy back in finally so an exception after a pause never leaks it.
                        permit = slot.permit;
                        readPermit = slot.read;
                        permitAcquiredNs = slot.acquiredNs;
                    }
                    if (waitNs != waitBaseNs) reqUnpaced = false; // guard/backoff waited mid-body: not a clean probe, so the sample must not price the link (keeps reqNetNs inclusive for diagnostics; the safe direction)
                    if (reqNetNs < 0) reqNetNs = 0;
                    if (end > pos + len) {
                        ahead = 2 * most;
                        noteHeld(got, held == null);
                    } else if (pr != null) {
                        if (multi != null) {
                            pr.noteRequest(got, reqNetNs, false); // the server's own seeks between ranges say nothing of the link
                        } else if (reqUnpaced && reqSampleBytes > 0 && reqSampleNetNs > 0) {
                            pr.noteRequest(reqSampleBytes, reqSampleNetNs, true);
                        } else {
                            pr.noteRequest(got, reqNetNs, reqUnpaced);
                        }
                    }
                    return got;
                }
                if (code == 200) {
                    c.disconnect();
                    rangesIgnored = true;
                    throw new DemuxException(DemuxException.Kind.NO_RANGE_SUPPORT, "server sent 200");
                }
                if (code == 416) {
                    long total = totalOf(c.getHeaderField("Content-Range"));
                    discardAndClose(c);
                    if (total >= 0) length = total;
                    return 0;
                }
                String retryAfter = c.getHeaderField("Retry-After");
                discardAndClose(c);
                // SP-67a2 FIX C: a TorBox request holds a slot exactly while its HTTP
                // connection is open, never while sleeping. Release before the backoff
                // sleep; the retry re-acquires a valid slot through the gate below.
                if (permit != null && gate != null) {
                    gate.releaseResolve(permit);
                    permit = null;
                    readPermit = false;
                    permitAcquiredNs = 0L;
                }
                boolean becameUncached = handleRefusal(code, retryAfter);
                if (becameUncached && readPermit && permit != null && gate != null) {
                    // The cached URL died mid-fetch: this is an uncached re-resolve now, so
                    // swap the bare read slot for a budget-charged resolve slot (as before).
                    gate.releaseResolve(permit);
                    permit = null;
                    readPermit = false;
                }
                target = resolved != null ? resolved : url;
                hop = -1; // A refusal that was handled starts a new request, not another hop.
            }
            throw new DemuxException(DemuxException.Kind.IO, "too many redirects");
        } finally {
            if (permit != null && gate != null && held == null) gate.releaseResolve(permit); // held: with the connection
            // SP-77o2: one timing line per read (success or failure): the next TV round
            // proves target/ref overlap from start/end on a common clock.
            String line = "sp77o2 read role=" + sp77o2Role
                    + " start=" + Math.max(0L, sp77o2NowMonoMs - sp77o2BaseF)
                    + " end=" + Math.max(0L, System.nanoTime() / 1_000_000L - sp77o2BaseF)
                    + " lane=" + sp77o2Lane;
            ReadLog rl = sp77o2Sink;
            if (rl != null) {
                try { rl.line(line); } catch (Throwable ignored) { }
            }
            try {
                android.util.Log.i("OneAhead", line);
            } catch (Throwable ignored) {
                // Logging only.
            }
        }
    }

    /** Handles a refusal; true when the next attempt is an uncached re-resolve (the caller
     * swaps a bare read permit for a budget-charged resolve permit). */
    private boolean handleRefusal(int code, String retryAfter) throws DemuxException {
        DebridLinkGate gate = activeGate();
        ResolvedUrlCache cache = activeCache();
        if (code == 401 || code == 403 || code == 404 || code == 410 || code == 451) {
            if (resolvedFromCache) {
                if (cache != null && url != null) cache.invalidate(url);
                resolved = null;
                resolvedFromCache = false;
                if (cacheReResolved) throw new DemuxException(DemuxException.Kind.LINK_EXPIRED, "HTTP " + code);
                cacheReResolved = true;
                sleep(backoffUnitMs);
                return true;
            }
            if (resolved != null && !resolved.equals(url)) {
                if (cache != null && url != null) cache.invalidate(url);
                resolved = null; // The CDN link died: ask the original link again once.
                if (cacheReResolved) throw new DemuxException(DemuxException.Kind.LINK_EXPIRED, "HTTP " + code);
                cacheReResolved = true;
            } else if (refresher != null && refreshes < MAX_REFRESHES) {
                if (cache != null && url != null) cache.invalidate(url);
                String fresh = refresher.freshUrl();
                if (fresh == null) throw new DemuxException(DemuxException.Kind.LINK_EXPIRED, "HTTP " + code);
                url = fresh;
                resolved = null;
            } else {
                throw new DemuxException(DemuxException.Kind.LINK_EXPIRED, "HTTP " + code);
            }
            if (++refreshes > MAX_REFRESHES) throw new DemuxException(DemuxException.Kind.LINK_EXPIRED, "HTTP " + code);
            sleep(backoffUnitMs);
            return true;
        }
        if (code == 429 || code == 503 || code == 509) {
            long raMs = parseRetryAfterMs(retryAfter);
            if (gate != null) gate.onRateLimit(code, raMs);
            if (failFastOnRateLimit) throw new DemuxException(DemuxException.Kind.RATE_LIMITED, "HTTP " + code);
            if (++limited > MAX_LIMITED) throw new DemuxException(DemuxException.Kind.RATE_LIMITED, "HTTP " + code);
            long waitMs = Math.max(raMs, backoffUnitMs * 5 * pow3(limited - 1));
            if (waitMs > MAX_RETRY_AFTER_MS) throw new DemuxException(DemuxException.Kind.RATE_LIMITED, "wait too long");
            notBeforeMs = System.currentTimeMillis() + waitMs;
            sleep(waitMs);
            return false;
        }
        // Debrid redirectors answer 500 now and then: back off, then give up.
        if (++errors > maxErrors) throw new DemuxException(DemuxException.Kind.IO, "HTTP " + code);
        sleep(backoffUnitMs * 2 * pow3(errors - 1));
        return false;
    }

    /** The response's Content-Length, or -1 when absent or malformed. */
    private static long contentLength(HttpURLConnection c) {
        try {
            String v = c.getHeaderField("Content-Length");
            if (v == null) return -1;
            return Long.parseLong(v.trim());
        } catch (RuntimeException malformed) {
            return -1;
        }
    }

    private void checkIdentity(HttpURLConnection c, int code, long pos) throws DemuxException {
        long total;
        if (code == 206) {
            String range = c.getHeaderField("Content-Range");
            total = totalOf(range);
            if (startOf(range) != pos) {
                c.disconnect();
                throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "range starts elsewhere");
            }
        } else {
            total = contentLength(c);
            rangesIgnored = true;
        }
        String tag = c.getHeaderField("ETag");
        if ((length >= 0 && total >= 0 && total != length) || (etag != null && tag != null && !etag.equals(tag))) {
            c.disconnect();
            throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "size or tag differs");
        }
        if (total >= 0) length = total;
        if (tag != null) etag = tag;
    }

    /** Body bytes count as they arrive. A dropped connection returns what it delivered. */
    private int readBody(HttpURLConnection c, int code, long pos, String targetUrl,
                         byte[] dst, int off, int len,
                         DebridLinkGate gate, Slot slot, long end, int skip) throws IOException, DemuxException {
        int got = 0;
        boolean clean = false, hold = false;
        HttpURLConnection cur = c;
        int curCode = code;
        InputStream in = cur.getInputStream();
        try {
            // Net time of one request: from the start of the body to the last byte, without the pacer's
            // own sleeps. The wait for the response (before the body) is the server's latency, not the
            // link's speed, and is left out; a guard pause inside the body stays in (it only lowers the
            // sample, the safe direction: bytes that queued up during a pause must not look fast).
            long bodyStartNs = System.nanoTime();
            long paceBaseNs = paceNs;
            long bodyWaitBaseNs = waitNs;
            // TT-43: bytes already buffered with the response headers drain in microseconds right
            // after getResponseCode(). Exclude that initial header-flushed burst from the link-speed
            // sample once a real wire wait is seen, so those zero-time bytes do not inflate the estimate.
            long sampleStartNs = bodyStartNs;
            long samplePaceBaseNs = paceBaseNs;
            long sampleDropBytes = 0;
            boolean sawWireWait = false;
            boolean unthrottled = false;
            // SP-67a2 FIX C: renewal clock starts when the permit was acquired, not at body entry.
            long lastRenewNs = slot.acquiredNs != 0L ? slot.acquiredNs : System.nanoTime();
            while (got < len) {
                if (aborted || guard.isCancelled()) {
                    noteCancel("yield", System.currentTimeMillis());
                    throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                }
                if (guard.shouldPause()) {
                    if (multi != null || skip > 0) throw new IOException("paused"); // SPEED-1: asked again after the pause
                    if (gate != null && slot.permit != null) {
                        // SP-67a2 FIX C: never hold a slot or socket across a pause. Close,
                        // release, wait slot-free, retake it (bare read slot, no budget charge)
                        // and resume with a new Range from the byte already received.
                        try { in.close(); } catch (IOException ignored) { }
                        cur.disconnect();
                        live = null;
                        gate.releaseResolve(slot.permit);
                        slot.permit = null;
                        long t0 = System.nanoTime();
                        try {
                            while (guard.shouldPause()) {
                                if (aborted || guard.isCancelled()) {
                                    noteCancel("pause", System.currentTimeMillis());
                                    throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                                }
                                sleep(50L);
                            }
                        } finally {
                            waitNs += System.nanoTime() - t0;
                        }
                        PaceRate paused = paceRate;
                        if (paused != null) paused.noteGuardWait();
                        long gateT0 = System.nanoTime();
                        slot.permit = gate.acquireRead(gateGuard());
                        slot.read = true;
                        waitNs += System.nanoTime() - gateT0;
                        if (slot.permit == null) {
                            if (aborted || guard.isCancelled()) {
                                noteCancel("gate", System.currentTimeMillis());
                                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                            }
                            throw new DemuxException(DemuxException.Kind.RATE_LIMITED,
                                    gate.isBackedOff() ? "debrid gate backed off" : "debrid gate budget exhausted");
                        }
                        slot.acquiredNs = System.nanoTime();
                        lastRenewNs = slot.acquiredNs;
                        // Same cached URL: a bare read slot, never a budget-charged resolve.
                        HttpURLConnection nc = null;
                        int ncCode = -1;
                        String ncTarget = targetUrl;
                        for (int rh = 0; rh < MAX_HOPS; rh++) {
                            nc = (HttpURLConnection) new URL(ncTarget).openConnection();
                            live = nc;
                            nc.setInstanceFollowRedirects(false);
                            nc.setConnectTimeout((int) connectTimeoutMs);
                            nc.setReadTimeout((int) readTimeoutMs);
                            nc.setRequestProperty("Range", "bytes=" + (pos + got) + "-" + (end - 1));
                            nc.setRequestProperty("Accept-Encoding", "identity");
                            if (userAgent != null) nc.setRequestProperty("User-Agent", userAgent);
                            try {
                                ncCode = nc.getResponseCode();
                            } catch (IOException | RuntimeException e) {
                                live = null;
                                nc.disconnect();
                                throw e;
                            }
                            if (ncCode >= 300 && ncCode < 400) {
                                String loc = nc.getHeaderField("Location");
                                discardAndClose(nc);
                                live = null;
                                if (loc == null) throw new IOException("empty body");
                                ncTarget = new URL(new URL(ncTarget), loc).toString();
                                nc = null;
                                continue;
                            }
                            if (ncCode == 429 || ncCode == 503 || ncCode == 509) {
                                // SP-67a2 FIX C2: resume refusal arms the shared backoff exactly
                                // like the first request (release, onRateLimit+sleep, retry via gate).
                                String retryAfter = nc.getHeaderField("Retry-After");
                                discardAndClose(nc);
                                live = null;
                                nc = null;
                                if (gate != null && slot.permit != null) {
                                    gate.releaseResolve(slot.permit);
                                    slot.permit = null;
                                    slot.read = false;
                                    slot.acquiredNs = 0L;
                                }
                                handleRefusal(ncCode, retryAfter);
                                if (gate != null) {
                                    slot.permit = gate.acquireRead(gateGuard());
                                    slot.read = true;
                                    if (slot.permit == null) {
                                        if (aborted || guard.isCancelled()) {
                                            noteCancel("gate", System.currentTimeMillis());
                                            throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                                        }
                                        throw new DemuxException(DemuxException.Kind.RATE_LIMITED,
                                                gate.isBackedOff() ? "debrid gate backed off" : "debrid gate budget exhausted");
                                    }
                                    slot.acquiredNs = System.nanoTime();
                                    lastRenewNs = slot.acquiredNs;
                                }
                                continue;
                            }
                            break;
                        }
                        if (nc == null || ncCode != 206) {
                            if (nc != null) { discardAndClose(nc); live = null; }
                            throw new IOException("empty body");
                        }
                        if (startOf(nc.getHeaderField("Content-Range")) != pos + got) {
                            discardAndClose(nc);
                            live = null;
                            throw new DemuxException(DemuxException.Kind.FILE_CHANGED, "range starts elsewhere");
                        }
                        cur = nc;
                        curCode = ncCode;
                        bodyLeft = contentLength(cur);
                        in = cur.getInputStream();
                    } else {
                        // No shared slot held (loopback / ungated): pause the old way.
                        long waitBeforeNs = waitNs;
                        await();
                        if (waitNs != waitBeforeNs) {
                            PaceRate probe = paceRate;
                            if (probe != null) probe.noteGuardWait();
                        }
                    }
                }
                // SP-67a2 FIX A: heartbeat the shared lease during a slow body (~every 5 s,
                // right before the blocking read) so one readTimeoutMs block never outruns the TTL.
                if (gate != null && slot.permit != null
                        && System.nanoTime() - lastRenewNs
                                >= DebridLinkGate.RENEW_INTERVAL_MS * 1_000_000L) {
                    gate.renewPermit(slot.permit);
                    lastRenewNs = System.nanoTime();
                    slot.acquiredNs = lastRenewNs;
                }
                long readStartNs = System.nanoTime();
                int n = in.read(dst, off + got, Math.min(skip > 0 ? skip : IO_STEP, Math.min(IO_STEP, len - got)));
                long readEndNs = System.nanoTime();
                reqNetNs = readEndNs - bodyStartNs - (paceNs - paceBaseNs);
                if (n <= 0) break;
                if (bodyLeft >= 0) bodyLeft -= n;
                if (skip > 0) { // SPEED-1: bytes of a held answer nobody wants (dst is only scratch for them)
                    skip -= n;
                    fetched += n;
                    budget.add(n);
                    pace(n);
                    continue;
                }
                got += n;
                if (!sawWireWait && !unthrottled) {
                    long blockNs = readEndNs - readStartNs;
                    long elapsedNs = readEndNs - bodyStartNs;
                    boolean instant = waitNs == bodyWaitBaseNs
                            && (elapsedNs < 15L * got || (blockNs < 2_000_000L && elapsedNs < 2_000_000L));
                    if (instant) {
                        if (got <= len / 2) {
                            sampleStartNs = readEndNs;
                            samplePaceBaseNs = paceNs;
                            sampleDropBytes = got;
                        } else {
                            // Over half the body drained at memory speed (unthrottled local/fast transfer):
                            // keep the full request bytes and elapsed time.
                            unthrottled = true;
                            sampleDropBytes = 0;
                        }
                    } else {
                        sawWireWait = true;
                    }
                }
                if (sawWireWait && sampleDropBytes > 0 && got > sampleDropBytes) {
                    long sNet = readEndNs - sampleStartNs - (paceNs - samplePaceBaseNs);
                    if (sNet > 0) {
                        reqSampleBytes = got - sampleDropBytes;
                        reqSampleNetNs = sNet;
                    }
                }
                fetched += n;
                budget.add(n);
                pace(n);
            }
            // A short 206 means the socket ended early; 200 and an over-long 206 cannot be drained.
            clean = got == len && curCode == 206 && bodyLeft == 0;
            hold = got == len && curCode == 206 && bodyLeft > 0 && pos + len < end;
        } catch (IOException error) {
            if (got == 0 || multi != null) throw error;
        } finally {
            live = null;
            if (clean) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // Only loses the keep-alive socket.
                }
            } else if (hold) {
                live = held = cur;
                heldTarget = targetUrl;
                heldPos = pos + got;
                heldSinceNs = System.nanoTime();
                heldEnd = heldPos + bodyLeft; // what this answer really holds: a server may send less than was asked
                heldGate = gate;
                heldSlot = slot;
            } else {
                cur.disconnect();
            }
        }
        if (got < len && !(length >= 0 && bodyLeft == 0)) {
            if (++drops > MAX_DROPS) throw new DemuxException(DemuxException.Kind.IO, "connection keeps dropping");
            // SP-67a2 FIX C2: never hold a slot across the drop-backoff sleep.
            if (gate != null && slot.permit != null) {
                gate.releaseResolve(slot.permit);
                slot.permit = null;
                slot.read = false;
                slot.acquiredNs = 0L;
            }
            sleep(backoffUnitMs * drops);
            if (gate != null) {
                slot.permit = gate.acquireRead(gateGuard());
                slot.read = true;
                if (slot.permit == null) {
                    if (aborted || guard.isCancelled()) {
                        noteCancel("gate", System.currentTimeMillis());
                        throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                    }
                    throw new DemuxException(DemuxException.Kind.RATE_LIMITED,
                            gate.isBackedOff() ? "debrid gate backed off" : "debrid gate budget exhausted");
                }
                slot.acquiredNs = System.nanoTime();
            }
            if (got == 0) throw new IOException("empty body");
        } else {
            drops = 0;
        }
        return got;
    }

    private void pace(int n) throws DemuxException {
        PaceRate adaptive = paceRate;
        long bps = adaptive != null ? adaptive.bytesPerSec(n) : paceBytesPerSec;
        if (bps <= 0) return;
        long now = System.nanoTime();
        if (now - paceStartNs > 2_000_000_000L + paceOwedNs) {
            paceStartNs = now; // Idle for a while: no credit for the pause.
            paceOwedNs = 0;
        }
        // The time these bytes are worth at the rate in force now; a rate change only prices later bytes.
        paceOwedNs += n * 1_000_000_000L / bps;
        long aheadNs = paceOwedNs - (now - paceStartNs);
        if (aheadNs > 5_000_000L) sleep(aheadNs / 1_000_000L, true);
    }

    private void await() throws DemuxException {
        long startMs = System.currentTimeMillis();
        while (true) {
            if (aborted || guard.isCancelled()) {
                noteCancel("yield", startMs);
                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            }
            if (!guard.shouldPause()) return;
            letGo(); // SPEED-1: nothing stays open through a pause
            long t0 = System.nanoTime();
            try {
                nap(250);
            } finally {
                waitNs += System.nanoTime() - t0;
            }
        }
    }

    /** Sleeps in steps so a cancel is seen quickly. */
    private void sleep(long ms) throws DemuxException {
        sleep(ms, false);
    }

    private void sleep(long ms, boolean pacing) throws DemuxException {
        long startMs = System.currentTimeMillis();
        long end = startMs + ms;
        long t0 = System.nanoTime();
        try {
            while (true) {
                if (aborted || guard.isCancelled()) {
                    noteCancel(pacing ? "pace" : "wait", startMs);
                    throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                }
                long left = end - System.currentTimeMillis();
                if (left <= 0) return;
                nap(Math.min(left, 250));
            }
        } finally {
            long spent = System.nanoTime() - t0;
            if (pacing) paceNs += spent;
            else waitNs += spent;
        }
    }

    private static void nap(long ms) throws DemuxException {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
        }
    }

    private static void discardAndClose(HttpURLConnection c) {
        try {
            InputStream body = c.getErrorStream();
            if (body != null) body.close();
        } catch (IOException ignored) {
            // Nothing to do: the socket is simply not reused.
        }
        c.disconnect();
    }

    private static long pow3(int n) {
        long v = 1;
        for (int i = 0; i < n; i++) v *= 3;
        return v;
    }

    /** "bytes 0-99/1000" gives 0; -1 when absent or malformed. */
    static long startOf(String contentRange) {
        if (contentRange == null) return -1;
        try {
            String s = contentRange.trim().toLowerCase(Locale.ROOT);
            if (!s.startsWith("bytes")) return -1;
            s = s.substring(5).trim();
            return Long.parseLong(s.substring(0, s.indexOf('-')).trim());
        } catch (RuntimeException malformed) {
            return -1;
        }
    }

    /** "bytes 0-99/1000" or "bytes * /1000" gives 1000; -1 when absent or "*". */
    static long totalOf(String contentRange) {
        if (contentRange == null) return -1;
        try {
            return Long.parseLong(contentRange.substring(contentRange.indexOf('/') + 1).trim());
        } catch (RuntimeException malformed) {
            return -1;
        }
    }

    static long parseRetryAfterMs(String value) {
        if (value == null) return 0;
        try {
            return Long.parseLong(value.trim()) * 1000L;
        } catch (NumberFormatException httpDate) {
            return 60_000L; // A date form: do not parse it, just wait a long moment.
        }
    }
}
