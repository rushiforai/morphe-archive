package app.tikkamasalla.stremio.oneahead.demux;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * SP-41p: global debrid link-resolution limiter so automated probes and pre-warming never burst
 * TorBox/debrid redirectors.
 * SP-77o: SPLIT gate. Uncached resolves keep the original protection (<=2 in flight, >=500 ms
 * spacing, per-job budget, shared backoff refuses new resolves). Reads of ALREADY RESOLVED
 * links: up to {@link #MAX_READ_IN_FLIGHT} (6) across both processes, no spacing/budget,
 * target first, pause-aware, degraded to 2 while backed off.
 * <ul>
 *   <li>At most {@link #MAX_IN_FLIGHT} (2) uncached link resolves in flight at once;</li>
 *   <li>At least {@link #MIN_SPACING_MS} (500 ms) between new uncached resolve starts;</li>
 *   <li>Per-job uncached resolve budget ({@link #DEFAULT_JOB_BUDGET} = 16);</li>
 *   <li>Immediate backoff on HTTP 429/503/509 that halts new resolves (reads degrade to 2).</li>
 * </ul>
 * When {@link #configureStateFile(File)} is set (in both the app process and {@code :oneahead}),
 * a short-locked state file coordinates the resolve + read leases (crash-safe TTL), >=500 ms
 * resolve spacing, and shared 429/503/509 backoff across both processes without IPC or UI-thread
 * work. Never holds or logs any URL, token, or stream link.
 */
public final class DebridLinkGate {
    public static final int MAX_IN_FLIGHT = 2;
    /** SP-77o: range reads of an ALREADY RESOLVED link across both processes (degraded to 2 while backed off). */
    public static final int MAX_READ_IN_FLIGHT = 6;
    static final int READ_SLOTS = 6;
    /**
     * SPEED-1: connections of both lanes and both processes together on the shared gate. With the player's own that is 4, the
     * most the app has open to the debrid service at once. A waiting read of the playing episode still goes first.
     */
    public static final int MAX_TOTAL = 3;
    int totalCap = Integer.MAX_VALUE;
    public static final long MIN_SPACING_MS = 500L;
    public static final int DEFAULT_JOB_BUDGET = 16;
    public static final long BASE_BACKOFF_MS = 15_000L;
    public static final long MAX_BACKOFF_MS = 5L * 60L * 1000L;
    static final long LEASE_TTL_MS = 15_000L;
    /** SP-67a2 FIX A: how often a slow readBody heartbeats its shared lease (well under the TTL). */
    public static final long RENEW_INTERVAL_MS = 5_000L;

    public interface Clock {
        long now();
    }

    public interface Sink {
        void line(String text);
    }

    /** Acquired slot; must be released via {@link #releaseResolve(Permit)} in a finally block. */
    public static final class Permit {
        final long leaseId;
        /** SP-77o: true when this permit holds a read-lane slot (already-resolved link). */
        final boolean read;
        boolean released;

        Permit(long leaseId, boolean read) {
            this.leaseId = leaseId;
            this.read = read;
        }
    }

    private static final AtomicLong LEASE_SEQ = new AtomicLong(1L);
    private static final long PROC_SALT = (new java.security.SecureRandom().nextLong() & 0xFFFFFFFFL) << 32;
    private static final long SHARED_BACKOFF_POLL_MS = 250L;
    private static final long STATE_FILE_ERR = Long.MIN_VALUE;
    static final long STATE_FILE_DEGRADE_MS = 500L;
    private static final int STATE_FILE_DEGRADE_TRIES = 4;
    private static final Object STATE_FILE_LOCK = new Object();
    private static final DebridLinkGate SHARED = new DebridLinkGate(
            System::currentTimeMillis, MAX_IN_FLIGHT, MIN_SPACING_MS, BASE_BACKOFF_MS, Integer.MAX_VALUE, null);

    static {
        SHARED.totalCap = MAX_TOTAL;
    }

    public static DebridLinkGate shared() {
        return SHARED;
    }

    /** True when url targets loopback (127.0.0.1 / localhost / ::1): local stream server, never debrid. */
    public static boolean isLoopbackUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            String host = new java.net.URL(url).getHost();
            if (host == null) return false;
            String h = host.toLowerCase(Locale.ROOT);
            return "127.0.0.1".equals(h) || "localhost".equals(h) || "::1".equals(h) || "[::1]".equals(h);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private final Clock clock;
    private final int maxInFlight;
    private final long minSpacingMs;
    private final long baseBackoffMs;
    private volatile Sink sink;
    private volatile File stateFile;

    private int inFlight;
    /** SP-77o: live holders per lane (inFlight stays the total for backward compatibility). */
    private int resolveHeld;
    private int readHeld;
    private int resolves;
    private int cacheHits;
    private int backoffCount;
    private int backoffStreak;
    private int jobBudgetLeft;
    /** SP-67b: same-process playing-target waiters; reference/read waiters defer while > 0. */
    private int targetWaiters;
    private long lastStartMs = Long.MIN_VALUE / 4;
    private long backoffUntilMs;
    private long lastSharedBackoffCheckMs = Long.MIN_VALUE / 4;
    /** SP-77o fix: true while degraded to the process-local gate due to repeated state-file errors. */
    private boolean stateFileDegraded;

    public DebridLinkGate(Clock clock, int maxInFlight, long minSpacingMs, long baseBackoffMs,
                          int initialJobBudget, Sink sink) {
        this.clock = clock == null ? System::currentTimeMillis : clock;
        this.maxInFlight = Math.max(1, maxInFlight);
        this.minSpacingMs = Math.max(0L, minSpacingMs);
        this.baseBackoffMs = Math.max(1L, baseBackoffMs);
        this.jobBudgetLeft = Math.max(0, initialJobBudget);
        this.sink = sink;
    }

    public void setSink(Sink s) {
        sink = s;
    }

    /** Optional shared state file coordinating spacing, backoff, and <=2 leases across processes. */
    public void configureStateFile(File file) {
        if (file == null) {
            synchronized (this) { stateFileDegraded = false; }
            stateFile = null;
            return;
        }
        try {
            File p = file.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            synchronized (this) { stateFileDegraded = false; }
            stateFile = file;
        } catch (Throwable ignored) {
            // Fall back to process-local gating.
        }
    }

    /** Resets the per-job uncached resolve budget at the start of a worker job. */
    public synchronized void resetJobBudget(int budget) {
        jobBudgetLeft = Math.max(0, budget);
    }

    /** Test seam: clears local backoff state without touching production counters. */
    public synchronized void clearBackoffForTest() {
        backoffUntilMs = 0L;
        backoffStreak = 0;
    }

    public synchronized int inFlight() {
        return inFlight;
    }

    public synchronized int resolves() {
        return resolves;
    }

    public synchronized int cacheHits() {
        return cacheHits;
    }

    public synchronized int backoffCount() {
        return backoffCount;
    }

    public synchronized int budgetLeft() {
        return jobBudgetLeft;
    }

    public synchronized boolean isBackedOff() {
        return backoffRemainingMs() > 0L;
    }

    public synchronized long backoffRemainingMs() {
        long now = clock.now();
        long until = backoffUntilMs;
        File sf = stateFile;
        if (sf != null && until <= now && (now - lastSharedBackoffCheckMs >= SHARED_BACKOFF_POLL_MS || now < lastSharedBackoffCheckMs)) {
            lastSharedBackoffCheckMs = now;
            long sharedUntil = readSharedBackoffUntil(sf, now);
            if (sharedUntil > until) {
                until = sharedUntil;
                backoffUntilMs = sharedUntil;
            }
        }
        return Math.max(0L, until - now);
    }

    /** Exact timeable TV log line (never carries a URL or token). */
    public synchronized String statusLine() {
        return "debrid-gate inflight=" + inFlight + " resolves=" + resolves
                + " cacheHits=" + cacheHits + " backoff=" + backoffCount
                + " budget_left=" + jobBudgetLeft;
    }

    public void recordCacheHit() {
        String line;
        synchronized (this) {
            cacheHits++;
            line = statusLine();
        }
        emit(line);
    }

    public synchronized void onResolveSuccess() {
        backoffStreak = 0;
    }

    /** Arms immediate exponential backoff on HTTP 429/503/509 (shared across processes when configured). */
    public long onRateLimit(int httpCode, long retryAfterMs) {
        long waitMs;
        String line;
        File sf = stateFile;
        long now = clock.now();
        synchronized (this) {
            backoffCount++;
            backoffStreak++;
            int shift = Math.min(backoffStreak - 1, 5);
            long expMs = baseBackoffMs * (1L << shift);
            waitMs = Math.min(MAX_BACKOFF_MS, Math.max(Math.max(0L, retryAfterMs), expMs));
            long until = now + waitMs;
            if (until > backoffUntilMs) backoffUntilMs = until;
            line = statusLine();
        }
        if (sf != null) writeSharedBackoff(sf, now + waitMs);
        emit(line);
        return waitMs;
    }

    /**
     * SP-67a2 kind-aware acquire on the RESOLVE lane (2 slots): uncached link resolves
     * (kind "resolve") and first-touch reads share one cap. SP-77o: kind "read" here is still
     * the resolve lane; the 6-wide lane is only for resolved links via {@link #acquireRead}.
     * Never logs a URL, id or name.
     */
    public Permit acquireSp67a2(String kind, PlaybackGuard guard) {
        long t0 = System.nanoTime();
        Permit p = acquireShared(true, guard, false, kind);
        long waitMs = (System.nanoTime() - t0) / 1_000_000L;
        if (waitMs >= 5L) {
            String line;
            synchronized (this) {
                line = "sp67a2 gate inflight=" + inFlight + " kind=" + (kind == null ? "read" : kind)
                        + " wait_ms=" + waitMs;
            }
            emit(line);
        }
        return p;
    }

    /**
     * SP-67a2 FIX A: bare read slot on the SP-77o 6-wide READ lane (resolved links only; budget
     * and spacing never apply). While the shared backoff is armed reads degrade to 2 and
     * resolves are refused outright. Never logs a URL.
     */
    public Permit acquireRead(PlaybackGuard guard) {
        long t0 = System.nanoTime();
        Permit p = acquireShared(false, guard, false, "read");
        long waitMs = (System.nanoTime() - t0) / 1_000_000L;
        if (waitMs >= 5L) {
            String line;
            synchronized (this) {
                line = "sp67a2 gate inflight=" + inFlight + " kind=read wait_ms=" + waitMs;
            }
            emit(line);
        }
        return p;
    }

    /**
     * Acquires one uncached resolve permit respecting <=maxInFlight, >=minSpacingMs, per-job budget,
     * and 429/503/509 backoff. Returns null immediately if backed off, budget is exhausted, or guard cancels.
     */
    public Permit acquireResolve(PlaybackGuard guard) {
        return acquireShared(true, guard, false, "resolve");
    }

    /**
     * SP-67b: playing-target acquire; a live target waiter defers non-target waiters on EITHER
     * lane. SP-77o: chargeResolve=true takes a resolve slot (2-wide, spaced, budgeted), false
     * takes a read slot (6-wide, 2-wide while backed off). Never logs a URL, id or name.
     *
     * @param chargeResolve true for an uncached resolve (budget + spacing, like
     *                      {@link #acquireSp67a2}); false for an already-resolved target read.
     */
    public Permit acquireTarget(boolean chargeResolve, PlaybackGuard guard) {
        long t0 = System.nanoTime();
        synchronized (this) { targetWaiters++; }
        Permit p;
        try {
            p = acquireShared(chargeResolve, guard, true, chargeResolve ? "resolve" : "read");
        } finally {
            synchronized (this) { if (targetWaiters > 0) targetWaiters--; }
        }
        emit("sp67b gate priority=target waitMs=" + (System.nanoTime() - t0) / 1_000_000L);
        return p;
    }

    /** Shared waiter. SP-77o: chargeResolve=true is the RESOLVE lane (budget, spacing, 2-wide,
     * refused while backed off); false is the READ lane (6-wide, 2-wide while backed off).
     * SP-67b: wantTarget skips deferral and holds a shared waiter lease. kind feeds only the
     * sp77o role label. */
    private Permit acquireShared(boolean chargeResolve, PlaybackGuard guard, boolean wantTarget, String kind) {
        long leaseId = PROC_SALT | (LEASE_SEQ.getAndIncrement() & 0xFFFFFFFFL);
        long entryNs = System.nanoTime();
        long firstErrNs = 0L;
        int errCount = 0;
        boolean twClaimed = false;
        try {
        while (true) {
            if (guard != null && guard.isCancelled()) return null;
            if (Thread.currentThread().isInterrupted()) return null;
            if (guard != null && guard.shouldPause()) {
                firstErrNs = 0L;
                errCount = 0;
                try {
                    Thread.sleep(50L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
                continue;
            }
            long waitMs;
            String line = null;
            String sp77oLine = null;
            String degradedLine = null;
            Permit granted = null;
            synchronized (this) {
                long now = clock.now();
                if (chargeResolve && backoffUntilMs > now) return null;
                if (chargeResolve && jobBudgetLeft <= 0) {
                    line = statusLine();
                    waitMs = -1L;
                } else if (!wantTarget && targetWaiters > 0) {
                    // SP-67b: a waiting playing-target takes the next free slot first (both lanes).
                    waitMs = 25L;
                } else {
                    // SP-77o: local pre-check is per lane; the shared file is authoritative.
                    int readCap = backoffUntilMs > now ? MAX_IN_FLIGHT : MAX_READ_IN_FLIGHT;
                    long localWait = 0L;
                    if ((chargeResolve ? resolveHeld >= maxInFlight : readHeld >= readCap) || resolveHeld + readHeld >= totalCap) {
                        localWait = 25L;
                    } else if (chargeResolve && (lastStartMs + minSpacingMs) - now > 0L) {
                        localWait = Math.min((lastStartMs + minSpacingMs) - now, 50L);
                    }
                    File sf = stateFile;
                    boolean doGrant = false;
                    if (localWait > 0L && (!wantTarget || sf == null)) {
                        waitMs = localWait;
                    } else if (sf != null) {
                        boolean localBlocked = localWait > 0L;
                        long sharedWait = tryAcquireShared(sf, leaseId, now, chargeResolve, wantTarget, localBlocked);
                        if (sharedWait == STATE_FILE_ERR) {
                            boolean useLocal = stateFileDegraded;
                            if (!useLocal) {
                                long nowNs = System.nanoTime();
                                if (firstErrNs == 0L) firstErrNs = nowNs;
                                if (++errCount >= STATE_FILE_DEGRADE_TRIES
                                        && (nowNs - firstErrNs) >= STATE_FILE_DEGRADE_MS * 1_000_000L) {
                                    stateFileDegraded = true;
                                    degradedLine = "sp77o gate state-file degraded";
                                    useLocal = true;
                                }
                            }
                            if (useLocal && !localBlocked) {
                                doGrant = true;
                                waitMs = 0L;
                            } else {
                                waitMs = localBlocked ? localWait : 25L;
                            }
                        } else {
                            firstErrNs = 0L;
                            errCount = 0;
                            stateFileDegraded = false;
                            if (sharedWait < 0L) return null; // cross-process backoff: resolves refused
                            if (sharedWait > 0L) {
                                if (wantTarget) twClaimed = true;
                                waitMs = localBlocked ? localWait : Math.min(sharedWait, 50L);
                            } else {
                                twClaimed = false;
                                doGrant = true;
                                waitMs = 0L;
                            }
                        }
                    } else {
                        doGrant = true;
                        waitMs = 0L;
                    }
                    if (doGrant) {
                        granted = chargeResolve ? grantLocked(leaseId, now) : grantReadLocked(leaseId);
                        line = statusLine();
                    }
                }
                if (granted != null && !chargeResolve) {
                    long heldWaitMs = (System.nanoTime() - entryNs) / 1_000_000L;
                    if (heldWaitMs > 200L) {
                        sp77oLine = "sp77o gate resolves=" + resolveHeld + " reads=" + readHeld
                                + " waitMs=" + heldWaitMs + " role=" + sp77oRole(kind, wantTarget);
                    }
                }
            }
            if (degradedLine != null) emit(degradedLine);
            if (line != null) emit(line);
            if (sp77oLine != null) emit(sp77oLine);
            if (granted != null) {
                return granted;
            }
            if (waitMs < 0L) return null;
            try {
                Thread.sleep(Math.max(5L, waitMs));
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        } finally {
            // SP-67b: a target waiter holds no slot once granted or refused; its shared
            // waiter lease must go with it (the slot grant itself keeps others out).
            if (twClaimed) {
                File sf = stateFile;
                if (sf != null) releaseTargetWaiter(sf, leaseId);
            }
        }
    }

    /** SP-77o role label from existing caller signals (no reader change): the playing target,
     * else growth/bg when a caller already passes them as kind, else ref. */
    static String sp77oRole(String kind, boolean wantTarget) {
        if (wantTarget) return "target";
        if ("growth".equals(kind) || "bg".equals(kind)) return kind;
        return "ref";
    }

    private Permit grantLocked(long leaseId, long now) {
        inFlight++;
        resolveHeld++;
        resolves++;
        jobBudgetLeft--;
        lastStartMs = now;
        return new Permit(leaseId, false);
    }

    /** Bare read slot on the 6-wide lane: shares nothing with resolves, never charges budget/spacing. */
    private Permit grantReadLocked(long leaseId) {
        inFlight++;
        readHeld++;
        return new Permit(leaseId, true);
    }

    /** Releases a previously acquired permit (idempotent; safe in finally). */
    public void releaseResolve(Permit permit) {
        if (permit == null) return;
        File sf;
        synchronized (this) {
            if (permit.released) return;
            permit.released = true;
            if (inFlight > 0) inFlight--;
            if (permit.read) {
                if (readHeld > 0) readHeld--;
            } else {
                if (resolveHeld > 0) resolveHeld--;
            }
            sf = stateFile;
        }
        if (sf != null) releaseShared(sf, permit.leaseId);
    }

    private void emit(String line) {
        Sink s = sink;
        if (s != null) {
            try { s.line(line); } catch (Throwable ignored) { }
            return;
        }
        try { android.util.Log.i("OneAhead", line); } catch (Throwable ignored) { }
    }

    // ---- Cross-process coordination via short-locked state file ----------------
    // SP-77o: "lastStart,backoff,r0,r1,tw0,tw1,q0..q5" (each "id:exp"). Resolve leases stay
    // 2-wide with spacing; read leases (q) are 6-wide. tw gates BOTH lanes. Old 6-part files
    // parse with q zeros; old readers ignore the q tail.

    private long readSharedBackoffUntil(File file, long now) {
        synchronized (STATE_FILE_LOCK) {
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long[] st = parseState(raf, now);
                return st[1];
            } catch (Throwable ignored) {
                return 0L;
            }
        }
    }

    private void writeSharedBackoff(File file, long untilMs) {
        synchronized (STATE_FILE_LOCK) {
            boolean interrupted = Thread.interrupted();
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long now = clock.now();
                long[] st = parseState(raf, now);
                if (untilMs > st[1]) st[1] = untilMs;
                writeState(raf, st);
            } catch (Throwable ignored) {
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
        }
    }

    /** Returns 0 acquired, >0 wait ms when busy/spaced/deferred, -1 when a resolve is refused
     * by backoff, or {@link #STATE_FILE_ERR} on state-file I/O error (bounded fail-closed retry
     * before degrading to the process-local gate). SP-77o: isResolve=false takes the 6-wide lane
     * (2-wide across all q0..q5 while backed off, never refused); isResolve=true keeps the 2-wide
     * spaced lane, refused while backed off. */
    private long tryAcquireShared(File file, long leaseId, long now, boolean isResolve,
                                  boolean wantTarget, boolean localBlocked) {
        synchronized (STATE_FILE_LOCK) {
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long[] st = parseState(raf, now);
                boolean healedBackoff = false;
                if (st[1] > backoffUntilMs) {
                    backoffUntilMs = st[1];
                } else if (backoffUntilMs > now && backoffUntilMs > st[1]) {
                    st[1] = backoffUntilMs;
                    healedBackoff = true;
                }
                boolean backedOff = st[1] > now;
                if (backedOff && isResolve) {
                    if (healedBackoff) writeState(raf, st);
                    return -1L;
                }
                if (wantTarget) {
                    if (localBlocked) {
                        claimTargetWaiter(st, leaseId, now);
                        writeState(raf, st);
                        return 25L;
                    }
                } else if (targetWaiterLive(st, now)) {
                    if (healedBackoff) writeState(raf, st);
                    return 25L; // SP-67b: a playing-target waiter takes the next free slot first
                }
                int open = 0; // SPEED-1: both lanes together
                for (int i = 0; i < 2; i++) if (st[2 + i * 2 + 1] > now) open++;
                for (int i = 0; i < READ_SLOTS; i++) if (st[10 + i * 2 + 1] > now) open++;
                if (open >= totalCap) {
                    if (wantTarget) claimTargetWaiter(st, leaseId, now);
                    if (wantTarget || healedBackoff) writeState(raf, st);
                    return 25L;
                }
                if (isResolve) {
                    long spacingWait = (st[0] + minSpacingMs) - now;
                    if (spacingWait > 0L) {
                        if (wantTarget) claimTargetWaiter(st, leaseId, now);
                        if (wantTarget || healedBackoff) writeState(raf, st);
                        return spacingWait;
                    }
                    int freeSlot = firstFree(st, 2, 2, Math.min(maxInFlight, 2), now);
                    if (freeSlot < 0) {
                        if (wantTarget) claimTargetWaiter(st, leaseId, now);
                        if (wantTarget || healedBackoff) writeState(raf, st);
                        return 25L;
                    }
                    if (wantTarget) clearTargetWaiter(st, leaseId);
                    st[0] = now;
                    st[2 + freeSlot * 2] = leaseId;
                    st[2 + freeSlot * 2 + 1] = now + LEASE_TTL_MS;
                    writeState(raf, st);
                    return 0L;
                }
                int cap = backedOff ? MAX_IN_FLIGHT : MAX_READ_IN_FLIGHT;
                int freeSlot = firstFree(st, 10, READ_SLOTS, cap, now);
                if (freeSlot < 0) {
                    if (wantTarget) claimTargetWaiter(st, leaseId, now);
                    if (wantTarget || healedBackoff) writeState(raf, st);
                    return 25L;
                }
                if (wantTarget) clearTargetWaiter(st, leaseId);
                st[10 + freeSlot * 2] = leaseId;
                st[10 + freeSlot * 2 + 1] = now + LEASE_TTL_MS;
                writeState(raf, st);
                return 0L;
            } catch (Throwable ignored) {
                return STATE_FILE_ERR; // fail closed briefly; acquireShared degrades locally after bound
            }
        }
    }

    /** First free (id,exp) lease pair across all {@code slots} at st[base..], or -1 when >= cap are live. */
    private static int firstFree(long[] st, int base, int slots, int cap, long now) {
        int active = 0;
        int free = -1;
        for (int i = 0; i < slots; i++) {
            if (st[base + i * 2 + 1] > now) {
                active++;
            } else if (free < 0) {
                free = i;
            }
        }
        return active >= cap ? -1 : free;
    }

    /** True while any cross-process playing-target waiter lease is live. */
    private static boolean targetWaiterLive(long[] st, long now) {
        return (st[6] != 0L && st[7] > now) || (st[8] != 0L && st[9] > now);
    }

    /** Claims one of the two waiter leases for this waiter (refreshes its own), TTL-reclaimed on crash. */
    private static void claimTargetWaiter(long[] st, long leaseId, long now) {
        for (int i = 0; i < 2; i++) {
            int o = 6 + i * 2;
            if (st[o] == leaseId || st[o + 1] <= now) {
                st[o] = leaseId;
                st[o + 1] = now + LEASE_TTL_MS;
                return;
            }
        }
    }

    /** Clears this waiter's lease from the state array (idempotent). */
    private static void clearTargetWaiter(long[] st, long leaseId) {
        for (int i = 0; i < 2; i++) {
            int o = 6 + i * 2;
            if (st[o] == leaseId) {
                st[o] = 0L;
                st[o + 1] = 0L;
            }
        }
    }

    /** Drops this waiter's shared waiter lease (grant, refusal or cancel); idempotent. */
    private void releaseTargetWaiter(File file, long leaseId) {
        synchronized (STATE_FILE_LOCK) {
            boolean interrupted = Thread.interrupted();
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long now = clock.now();
                long[] st = parseState(raf, now);
                clearTargetWaiter(st, leaseId);
                writeState(raf, st);
            } catch (Throwable ignored) {
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * SP-67a2 FIX A: heartbeat for a permit held across a slow readBody (either lane: resolve
     * and read leases). A crashed holder never renews and is still reclaimed. Safe with
     * releaseResolve; false when the slot is gone or released.
     */
    public boolean renewPermit(Permit permit) {
        if (permit == null) return false;
        synchronized (this) {
            if (permit.released) return false;
        }
        File sf = stateFile;
        if (sf == null) return true;
        synchronized (STATE_FILE_LOCK) {
            boolean interrupted = Thread.interrupted();
            try (RandomAccessFile raf = new RandomAccessFile(sf, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long now = clock.now();
                long[] st = parseState(raf, now);
                for (int i = 0; i < 2; i++) {
                    if (st[2 + i * 2] == permit.leaseId) {
                        st[2 + i * 2 + 1] = now + LEASE_TTL_MS;
                        writeState(raf, st);
                        return true;
                    }
                }
                for (int i = 0; i < READ_SLOTS; i++) {
                    if (st[10 + i * 2] == permit.leaseId) {
                        st[10 + i * 2 + 1] = now + LEASE_TTL_MS;
                        writeState(raf, st);
                        return true;
                    }
                }
                return false;
            } catch (Throwable ignored) {
                return true; // fail open: the local finally still releases the slot
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
        }
    }

    private void releaseShared(File file, long leaseId) {
        synchronized (STATE_FILE_LOCK) {
            boolean interrupted = Thread.interrupted();
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock lock = ch.lock()) {
                long now = clock.now();
                long[] st = parseState(raf, now);
                for (int i = 0; i < 2; i++) {
                    if (st[2 + i * 2] == leaseId) {
                        st[2 + i * 2] = 0L;
                        st[2 + i * 2 + 1] = 0L;
                    }
                }
                for (int i = 0; i < READ_SLOTS; i++) {
                    if (st[10 + i * 2] == leaseId) {
                        st[10 + i * 2] = 0L;
                        st[10 + i * 2 + 1] = 0L;
                    }
                }
                writeState(raf, st);
            } catch (Throwable ignored) {
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
        }
    }

    private static long[] parseState(RandomAccessFile raf, long now) {
        // SP-77o: 22 longs; pre-77o 6-part files leave the q area zeros.
        long[] st = new long[22];
        try {
            long len = raf.length();
            if (len <= 0 || len > 512) return st;
            raf.seek(0L);
            byte[] buf = new byte[(int) len];
            raf.readFully(buf);
            String[] parts = new String(buf, StandardCharsets.UTF_8).trim().split(",");
            if (parts.length >= 2) {
                st[0] = Long.parseLong(parts[0].trim());
                st[1] = Long.parseLong(parts[1].trim());
            }
            for (int i = 0; i < 2 && 2 + i < parts.length; i++) {
                String[] kv = parts[2 + i].trim().split(":");
                if (kv.length == 2) {
                    long id = Long.parseLong(kv[0].trim());
                    long exp = Long.parseLong(kv[1].trim());
                    if (exp > now) {
                        st[2 + i * 2] = id;
                        st[2 + i * 2 + 1] = exp;
                    }
                }
            }
            // SP-67b waiter tail: absent in older files (stays zeros), ignored by older readers.
            for (int i = 0; i < 2 && 4 + i < parts.length; i++) {
                String[] kv = parts[4 + i].trim().split(":");
                if (kv.length == 2) {
                    long id = Long.parseLong(kv[0].trim());
                    long exp = Long.parseLong(kv[1].trim());
                    if (exp > now) {
                        st[6 + i * 2] = id;
                        st[6 + i * 2 + 1] = exp;
                    }
                }
            }
            // SP-77o read leases: absent pre-77o (stays zeros), ignored by old readers.
            for (int i = 0; i < READ_SLOTS && 6 + i < parts.length; i++) {
                String[] kv = parts[6 + i].trim().split(":");
                if (kv.length == 2) {
                    long id = Long.parseLong(kv[0].trim());
                    long exp = Long.parseLong(kv[1].trim());
                    if (exp > now) {
                        st[10 + i * 2] = id;
                        st[10 + i * 2 + 1] = exp;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return st;
    }

    private static void writeState(RandomAccessFile raf, long[] st) throws java.io.IOException {
        String text = String.format(Locale.ROOT, "%d,%d,%d:%d,%d:%d,%d:%d,%d:%d,"
                        + "%d:%d,%d:%d,%d:%d,%d:%d,%d:%d,%d:%d",
                st[0], st[1], st[2], st[3], st[4], st[5], st[6], st[7], st[8], st[9],
                st[10], st[11], st[12], st[13], st[14], st[15], st[16], st[17],
                st[18], st[19], st[20], st[21]);
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        raf.seek(0L);
        raf.setLength(bytes.length);
        raf.write(bytes);
    }
}
