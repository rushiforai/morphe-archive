package app.showshin.extension.chesscom.stockfish;

import android.app.ActivityManager;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;

import app.showshin.extension.chesscom.gamereview.GameReview;
import app.showshin.extension.chesscom.lichesspuzzle.San;

/**
 * Analyses every position of a finished game backwards in non-overlapping chunks across parallel
 * Stockfish workers (phone or remote sf-bridge). Local phone reviews use guided backward chunking
 * (8-ply chunks tapering to 1 at the tail) with work-stealing recovery on worker failure, deferred
 * 0 ms forced-move resolution across chunk boundaries, decided-position node scaling, irreversible
 * history truncation, a 60s warm engine pool with onTrimMemory cleanup, and pipelined Lichess
 * Cloud Eval.
 */
public final class FishnetSearch {
    /** Non-overlapping positions per chunk for remote sf-bridge batches. */
    private static final int CHUNK = 5;
    /** Longer backward chunks on local workers improve TT hit rate while still tapering to 1 at tail. */
    private static final int LOCAL_MAX_CHUNK = 8;
    /** Stockfish's defaults, plus larger TT tiers for Deep (1M) and Maximum (5M) reviews. */
    private static final int THREADS = 1, HASH_MB = 16, DEEP_HASH_MB = 32, MAX_FULL_HASH_MB = 64;
    /** Light node cap for opening book plies if Lichess Cloud Eval missed or offline. */
    private static final long BOOK_MAX_NODES = 40_000;
    /** Minimum node cap for completely decided positions (mate or >= 10 pawns, non-sacrifice). */
    private static final long DECIDED_MIN_NODES = 40_000;
    private static final long POLL_MS = 250;
    /** Keep idle local review processes warm for 60s so repeat reviews start instantly. */
    private static final long WARM_IDLE_MS = 60_000;
    /** Maximum warm local processes kept in pool (Lite scales up to 7; Full keeps at most 1 idle). */
    private static final int MAX_POOL = 7;
    private static final int FULL_MAX_WARM = 1;

    private static final int PLY_PENDING = 0;
    private static final int PLY_IN_PROGRESS = 1;
    private static final int PLY_DONE = 2;

    private static final Object POOL_LOCK = new Object();
    private static final ArrayDeque<Engine> WARM_POOL = new ArrayDeque<>();
    private static boolean warmLite;
    private static int warmHashMb = HASH_MB;
    private static final AtomicBoolean PREWARMING = new AtomicBoolean();
    private static final AtomicBoolean TRIM_REGISTERED = new AtomicBoolean();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable DRAIN_IDLE = () -> {
        List<Engine> toQuit;
        synchronized (POOL_LOCK) {
            if (WARM_POOL.isEmpty()) return;
            toQuit = new ArrayList<>(WARM_POOL);
            WARM_POOL.clear();
        }
        new Thread(() -> {
            for (Engine e : toQuit) e.quit();
        }, "MorpheFishnetReaper").start();
    };

    public interface Progress {
        /** Called on the caller's thread while the engines work; throwing stops them and is passed on. */
        void searched(float fraction) throws Throwable;
    }

    /** Optional fast follow-up pass run across all warm workers after all plies finish. */
    public interface PostPass {
        void run(Engine engine, Engine.Result[] results, AtomicBoolean stop) throws Throwable;
    }

    /** Optional inline predicate run immediately after Pass 1 while TT is still 100% hot. */
    public interface InlineSecondLine {
        boolean needsSecond(int ply, Engine.Result before, Engine.Result after);
    }

    private FishnetSearch() {}

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, false,
            0, null, null, progress, null, null, null, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress,
                                         PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, false,
            0, null, null, progress, null, null, postPass, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         Progress progress, PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, lite,
            0, null, null, progress, null, null, postPass, null);
    }

    /** Targeted MultiPV=1 (searchmoves-excluded) budget for finding the exact 2nd-best move on hot TT. */
    public static long secondLineNodes(long nodesPerMove) {
        return Math.max(30_000L, nodesPerMove / 8);
    }

    private static int maxWarmFor(boolean lite) {
        return lite ? MAX_POOL : FULL_MAX_WARM;
    }

    private static void registerTrimCallback(Context context) {
        if (context == null || !TRIM_REGISTERED.compareAndSet(false, true)) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        try {
            app.registerComponentCallbacks(new ComponentCallbacks2() {
                @Override
                public void onTrimMemory(int level) {
                    if (level >= TRIM_MEMORY_RUNNING_LOW || level == TRIM_MEMORY_UI_HIDDEN) {
                        MAIN.removeCallbacks(DRAIN_IDLE);
                        DRAIN_IDLE.run();
                        Analysis.releaseForReview();
                    }
                }

                @Override
                public void onConfigurationChanged(Configuration newConfig) {}

                @Override
                public void onLowMemory() {
                    MAIN.removeCallbacks(DRAIN_IDLE);
                    DRAIN_IDLE.run();
                    Analysis.releaseForReview();
                }
            });
        } catch (Throwable t) {
            TRIM_REGISTERED.set(false);
        }
    }

    private static long nodesForDepthIndex(int index, boolean lite) {
        int idx = lite && index < 1 ? 1 : index;
        if (idx <= 0) return 100_000L;
        if (idx == 1) return 300_000L;
        if (idx == 2) return 1_000_000L;
        return 5_000_000L;
    }

    private static int workerHashMb(Context context, boolean lite, long nodesPerMove) {
        if (nodesPerMove < 1_000_000L) return HASH_MB;
        if (lite) return DEEP_HASH_MB;
        ActivityManager.MemoryInfo info = memoryInfo(context);
        long availMb = info != null ? info.availMem / (1024L * 1024L) : 0L;
        if (nodesPerMove >= 5_000_000L && availMb >= 2_000L) return MAX_FULL_HASH_MB;
        if (availMb == 0L || availMb >= 1_000L) return DEEP_HASH_MB;
        return HASH_MB;
    }

    /**
     * Pre-warms local Stockfish workers in parallel (up to 4 for Lite, or 1-2 for Full when memory
     * permits) while the user picks a reviewer in ReviewChooser. Automatically reaped after 60s.
     */
    public static void prewarmLocal(Context context) {
        if (context == null) return;
        registerTrimCallback(context);
        boolean lite = GameReview.liteEngine() && GameReview.hasLiteBinary(context);
        ActivityManager.MemoryInfo mem = memoryInfo(context);
        if (!lite && mem != null && (mem.lowMemory || mem.availMem / (1024L * 1024L) < 800L)) {
            return;
        }
        long estNodes = nodesForDepthIndex(GameReview.reviewDepthIndex(), lite);
        int desiredHash = workerHashMb(context, lite, estNodes);
        int target = lite
            ? Math.min(4, defaultEngines(context, true))
            : Math.min(1, defaultEngines(context, false));
        int toSpawn;
        List<Engine> stale = null;
        synchronized (POOL_LOCK) {
            if (warmLite == lite && warmHashMb == desiredHash && WARM_POOL.size() >= target) return;
            boolean sameConfig = warmLite == lite && warmHashMb == desiredHash;
            if (!sameConfig && !WARM_POOL.isEmpty()) {
                // Quit the old-config pool before spawning so memory never holds two pools at once.
                stale = new ArrayList<>(WARM_POOL);
                WARM_POOL.clear();
            }
            toSpawn = sameConfig ? target - WARM_POOL.size() : target;
        }
        if (stale != null) {
            final List<Engine> toQuit = stale;
            Thread reaper = new Thread(() -> {
                for (Engine e : toQuit) e.quit();
            }, "MorphePrewarmReaper");
            reaper.setDaemon(true);
            reaper.start();
        }
        if (toSpawn <= 0 || !PREWARMING.compareAndSet(false, true)) return;
        Context appCtx = context.getApplicationContext();
        final Context app = appCtx != null ? appCtx : context;
        AtomicInteger pending = new AtomicInteger(toSpawn);
        for (int i = 0; i < toSpawn; i++) {
            Thread t = new Thread(() -> {
                try {
                    Engine e = new Engine(THREADS, desiredHash, lite);
                    if (e.start(app)) {
                        synchronized (POOL_LOCK) {
                            if (WARM_POOL.isEmpty()) {
                                warmLite = lite;
                                warmHashMb = desiredHash;
                            }
                            if (warmLite == lite && warmHashMb == desiredHash
                                && WARM_POOL.size() < maxWarmFor(lite)) {
                                WARM_POOL.addLast(e);
                                MAIN.removeCallbacks(DRAIN_IDLE);
                                MAIN.postDelayed(DRAIN_IDLE, WARM_IDLE_MS);
                            } else {
                                e.quit();
                            }
                        }
                    }
                } finally {
                    if (pending.decrementAndGet() == 0) PREWARMING.set(false);
                }
            }, "MorphePrewarm" + i);
            t.setDaemon(true);
            t.start();
        }
    }

    /**
     * Every position of a game: {@code fens[0]} is the start and {@code fens[i]} the position
     * after {@code i} moves. {@code moves} are the game's UCI moves, or null to send each position
     * as its FEN. {@code bookPlies} skips full search on opening book plies if Cloud Eval misses;
     * {@code forcedMoves[i]} is the normalized UCI of a single-legal-move ply (null otherwise).
     */
    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         int bookPlies, String[] forcedMoves, Progress progress, PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, lite,
            bookPlies, forcedMoves, null, progress, null, null, postPass, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         int bookPlies, String[] forcedMoves, Progress progress,
                                         PostPass secondLinePass, PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, lite,
            bookPlies, forcedMoves, null, progress, null, secondLinePass, postPass, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         int bookPlies, String[] forcedMoves, Progress progress,
                                         InlineSecondLine inlineSecond, PostPass secondLinePass, PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, lite,
            bookPlies, forcedMoves, null, progress, inlineSecond, secondLinePass, postPass, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         int bookPlies, String[] forcedMoves, boolean[] sacrificePlies,
                                         Progress progress, InlineSecondLine inlineSecond,
                                         PostPass secondLinePass, PostPass postPass, PostPass trickyPass)
        throws Throwable {
        if (!remote) {
            registerTrimCallback(context);
            // Release live-analysis Full engine before spawning review workers to prevent LMK/OOM.
            Analysis.releaseForReview();
        }
        // Pareto-optimal local two-stage: Pass 1 runs MultiPV=1 at 4/7 (~171k at Standard, beating
        // 257k MultiPV=2 in depth and tightened EP_RMSE on both Full and Lite), while candidate
        // plies resolve their exact 2nd move immediately on the hot TT via searchmoves at B/8 (~37.5k).
        boolean deferredSecondLine = !remote && lines > 1 && secondLinePass != null;
        long nodes = deferredSecondLine ? (nodesPerMove * 4 / 7) : (nodesPerMove * 6 / 7);
        long secondNodes = secondLineNodes(nodesPerMove);
        int pass1Lines = deferredSecondLine ? 1 : Math.max(1, lines);
        int workerHashMb = !remote ? workerHashMb(context, lite, nodesPerMove) : HASH_MB;
        int total = fens.length;
        int last = total - 1;
        int[] irrevBase = (!remote && moves != null) ? Engine.irreversibleBases(fens) : null;

        List<int[]> chunks = null;
        if (remote) {
            chunks = new ArrayList<>();
            for (int first = 0; first <= last; first += CHUNK) {
                int len = Math.min(CHUNK, last - first + 1);
                int[] chunk = new int[len];
                for (int k = 0; k < len; k++) chunk[k] = last - (first + k);
                chunks.add(chunk);
            }
        }

        AtomicReferenceArray<Engine.Result> results = new AtomicReferenceArray<>(total);
        AtomicInteger next = new AtomicInteger(), searched = new AtomicInteger();
        AtomicBoolean stop = new AtomicBoolean();
        // On phone reviews, prefetch opening plies from persistent Cloud Eval cache + 3-way HTTP
        // pipelining (always requesting full lines so Cloud Eval supplies secondScore for free).
        Thread cloud = !remote ? CloudEval.startPrefetch(context, fens, Math.max(1, lines), results, stop) : null;
        // Standard has enough positions to benefit from overlapping shorter searches. Fast and
        // the deeper presets keep a single process to avoid extra startup or competing searches.
        NetEngine firstRemote = remote ? new NetEngine(chunks.size() >= 4 && nodesPerMove == 300_000) : null;
        CountDownLatch connected = new CountDownLatch(1);
        int count = remote
            ? (firstRemote.canStartSecondary() ? 2 : 1)
            : Math.max(1, Math.min(engines, total));

        // Guided backward chunking with per-ply state tracking so surviving workers steal and
        // finish any chunk abandoned by a crashed or OOM-killed local worker.
        final int[] localCursor = !remote ? new int[]{last} : null;
        final int[] plyState = !remote ? new int[total] : null;
        final boolean[] deferredForced = !remote ? new boolean[total] : null;
        final AtomicInteger activeLocalWorkers = !remote ? new AtomicInteger(count) : null;
        final AtomicBoolean forcedResolved = new AtomicBoolean();

        final List<int[]> remoteChunks = chunks;
        CountDownLatch workDone = new CountDownLatch(count);
        CountDownLatch forcedDone = new CountDownLatch(count);
        CountDownLatch secondLineDone = new CountDownLatch(count);
        CountDownLatch postPassDone = new CountDownLatch(count);
        final Engine.Result[][] sharedSnapshot = new Engine.Result[1][];
        Thread[] workers = new Thread[count];
        for (int w = 0; w < workers.length; w++) {
            boolean secondRemote = remote && w == 1;
            workers[w] = new Thread(() -> {
                Engine engine = null;
                boolean pooled = false;
                boolean cleanExit = false;
                boolean workAborted = false;
                int claimedStart = -1, claimedEnd = -1;
                try {
                    try {
                        work: {
                        boolean reused = false;
                        if (remote) {
                            if (secondRemote) {
                                try {
                                    connected.await();
                                } catch (InterruptedException interrupted) {
                                    Thread.currentThread().interrupt();
                                    workAborted = true;
                                    break work;
                                }
                                engine = firstRemote.secondary();
                            } else {
                                engine = firstRemote;
                            }
                            if (engine == null || stop.get()) { workAborted = true; break work; }
                            if (!engine.start(context)) { workAborted = true; break work; }
                            if (engine == firstRemote) connected.countDown();
                            reused = true;
                        } else {
                            if (stop.get()) { workAborted = true; break work; }
                            boolean[] reusedOut = new boolean[1];
                            engine = acquireLocal(context, lite, workerHashMb, reusedOut);
                            if (engine == null) { workAborted = true; break work; }
                            reused = reusedOut[0];
                            pooled = true;
                        }
                        // Fresh local processes boot with an empty TT; only reused/remote engines need ucinewgame.
                        if (reused) engine.newGame();
                        int lineCount = Math.max(1, lines);
                        if (remote) {
                            NetEngine bridge = engine instanceof NetEngine ? (NetEngine) engine : null;
                            for (int c; !stop.get() && (c = next.getAndIncrement()) < remoteChunks.size(); ) {
                                int[] chunk = remoteChunks.get(c);
                                Engine.Result[] known = null;
                                boolean batch = false;
                                if (bridge != null && bridge.supportsReviewBatches(nodes)) {
                                    known = new Engine.Result[chunk.length];
                                    List<String> positions = new ArrayList<>(chunk.length);
                                    for (int k = 0; k < chunk.length; k++) {
                                        int ply = chunk[k];
                                        known[k] = finished(fens[ply]);
                                        if (known[k] == null) {
                                            positions.add(Engine.reviewPosition(startFen,
                                                moves != null ? moves.subList(0, ply) : null, fens[ply]));
                                        }
                                    }
                                    batch = bridge.startReviewBatch(positions, nodes, lineCount);
                                }
                                for (int k = 0; k < chunk.length && !stop.get(); k++) {
                                    int ply = chunk[k];
                                    Engine.Result result = known == null ? finished(fens[ply]) : known[k];
                                    if (result == null && !batch) result = results.get(ply);
                                    if (result == null) {
                                        if (batch) {
                                            result = bridge.nextReviewResult(fens[ply], lineCount);
                                        } else {
                                            result = engine.analyseGame(startFen,
                                                moves != null ? moves.subList(0, ply) : null,
                                                fens[ply], 0, nodes, lineCount);
                                        }
                                        if (!result.valid()) { workAborted = true; break work; }
                                    }
                                    results.compareAndSet(ply, null, result);
                                    searched.incrementAndGet();
                                }
                            }
                        } else {
                            boolean retriedEngine = false;
                            while (!stop.get()) {
                                int startPly = -1, endPly = -1;
                                synchronized (plyState) {
                                    int cur = localCursor[0];
                                    while (cur >= 0) {
                                        if (plyState[cur] == PLY_PENDING) {
                                            if (results.get(cur) != null) {
                                                plyState[cur] = PLY_DONE;
                                                searched.incrementAndGet();
                                                cur--;
                                                continue;
                                            }
                                            break;
                                        }
                                        cur--;
                                    }
                                    if (cur < 0) {
                                        localCursor[0] = -1;
                                        break;
                                    }
                                    int remaining = 0;
                                    for (int p = cur; p >= 0; p--) {
                                        if (plyState[p] == PLY_PENDING) remaining++;
                                    }
                                    int step = Math.max(1, Math.min(LOCAL_MAX_CHUNK, (remaining + count - 1) / (2 * count)));
                                    startPly = cur;
                                    int taken = 0;
                                    int p = cur;
                                    while (p >= 0 && taken < step) {
                                        if (plyState[p] == PLY_PENDING) {
                                            if (results.get(p) != null) {
                                                plyState[p] = PLY_DONE;
                                                searched.incrementAndGet();
                                            } else {
                                                plyState[p] = PLY_IN_PROGRESS;
                                                endPly = p;
                                                taken++;
                                            }
                                        } else if (taken > 0) {
                                            break;
                                        }
                                        p--;
                                    }
                                    if (taken == 0) {
                                        localCursor[0] = p;
                                        continue;
                                    }
                                    localCursor[0] = endPly - 1;
                                    claimedStart = startPly;
                                    claimedEnd = endPly;
                                }
                                for (int ply = startPly; ply >= endPly && !stop.get(); ply--) {
                                    synchronized (plyState) {
                                        if (plyState[ply] != PLY_IN_PROGRESS) continue;
                                    }
                                    Engine.Result result = finished(fens[ply]);
                                    if (result == null) result = results.get(ply);
                                    if (result == null && forcedMoves != null
                                        && ply < forcedMoves.length && forcedMoves[ply] != null && ply + 1 < total) {
                                        Engine.Result after = results.get(ply + 1);
                                        if (after == null) {
                                            // Defer boundary forced-move for 0 ms resolution once Pass 1 completes.
                                            deferredForced[ply] = true;
                                            synchronized (plyState) { plyState[ply] = PLY_DONE; }
                                            searched.incrementAndGet();
                                            continue;
                                        }
                                        if (after.valid() && !after.over
                                            && ((after.mate == 0 && Math.abs(after.score) < 50f)
                                                || (after.mate != 0 && Math.abs(after.mate) <= 50))) {
                                            result = forcedResult(forcedMoves[ply], fens[ply], after);
                                        }
                                    }
                                    if (result == null) {
                                        boolean lightBook = ply < bookPlies;
                                        Engine.Result after = (ply + 1 < total) ? results.get(ply + 1) : null;
                                        long plyNodes = lightBook ? Math.min(nodes, BOOK_MAX_NODES) : nodes;
                                        // Decided positions (forced mate or >= 10 pawns, non-sacrifice) saturate Win%
                                        // at 0/1; trimming nodes saves 15-35% without altering accuracy or labels.
                                        if (!lightBook && after != null && after.valid()
                                            && (after.mate != 0 || Math.abs(after.score) >= 10f)
                                            && (sacrificePlies == null || ply >= sacrificePlies.length || !sacrificePlies[ply])) {
                                            plyNodes = Math.min(plyNodes, Math.max(DECIDED_MIN_NODES, nodes / 4));
                                        }
                                        int plyLines = lightBook ? 1 : pass1Lines;
                                        int base = irrevBase != null ? irrevBase[ply] : 0;
                                        String posStartFen = (moves != null && base > 0 && fens[base] != null)
                                            ? fens[base] : startFen;
                                        List<String> hist = moves != null ? moves.subList(base, ply) : null;
                                        result = engine.analyseGame(posStartFen, hist, fens[ply],
                                            0, plyNodes, plyLines);
                                        if (!result.valid()) {
                                            if (!retriedEngine && !stop.get()) {
                                                retriedEngine = true;
                                                engine.quit();
                                                boolean[] reusedOut = new boolean[1];
                                                engine = acquireLocal(context, lite, workerHashMb, reusedOut);
                                                if (engine != null) {
                                                    if (reusedOut[0]) engine.newGame();
                                                    result = engine.analyseGame(posStartFen, hist, fens[ply],
                                                        0, plyNodes, plyLines);
                                                }
                                            }
                                            if (result == null || !result.valid()) {
                                                workAborted = true;
                                                break work;
                                            }
                                        }
                                        // Hot-TT inline 2nd-move probe (searchmoves excluding M1) while TT is 100% warm.
                                        if (deferredSecondLine && inlineSecond != null && !lightBook
                                            && !result.over && result.lineScores.length <= 1
                                            && !result.moves.isEmpty() && after != null && !stop.get()
                                            && inlineSecond.needsSecond(ply, result, after)) {
                                            String altMoves = San.legalMovesExcept(fens[ply], result.moves.get(0));
                                            if (!altMoves.isEmpty()) {
                                                Engine.Result r2 = engine.analyseSearchMoves(posStartFen, hist, fens[ply],
                                                    0, secondNodes, altMoves);
                                                if (r2 != null && r2.valid()) {
                                                    result = Engine.Result.withExcludedSecond(result, r2);
                                                }
                                            }
                                        }
                                    }
                                    results.compareAndSet(ply, null, result);
                                    synchronized (plyState) { plyState[ply] = PLY_DONE; }
                                    searched.incrementAndGet();
                                }
                                claimedStart = -1;
                                claimedEnd = -1;
                            }
                        }
                        }
                    } finally {
                        if (!remote) {
                            // Return any unfinished plies from a crashed/killed worker so surviving workers steal them.
                            if (claimedStart >= 0 && claimedEnd >= 0) {
                                synchronized (plyState) {
                                    int highestRequeued = -1;
                                    for (int p = claimedStart; p >= claimedEnd; p--) {
                                        if (plyState[p] == PLY_IN_PROGRESS) {
                                            plyState[p] = PLY_PENDING;
                                            if (p > highestRequeued) highestRequeued = p;
                                        }
                                    }
                                    if (highestRequeued > localCursor[0]) localCursor[0] = highestRequeued;
                                }
                            }
                            if (activeLocalWorkers.decrementAndGet() == 0 && !stop.get()) {
                                synchronized (plyState) {
                                    for (int p = 0; p < total; p++) {
                                        if (plyState[p] != PLY_DONE) {
                                            stop.set(true);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        workDone.countDown();
                        if (engine == firstRemote) connected.countDown();
                    }
                    // Resolve any boundary forced moves deferred during Pass 1 (0 ms backward sweep).
                    try {
                        if (!remote && !workAborted && !stop.get() && engine != null && engine.ready()) {
                            workDone.await();
                            if (!stop.get() && forcedResolved.compareAndSet(false, true)) {
                                resolveDeferredForced(engine, startFen, moves, fens, irrevBase,
                                    forcedMoves, deferredForced, results, nodes, pass1Lines, stop);
                            }
                        }
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    } finally {
                        forcedDone.countDown();
                    }
                    try {
                        if (deferredSecondLine && !workAborted && !stop.get() && engine != null && engine.ready()) {
                            try {
                                forcedDone.await();
                                if (!stop.get()) {
                                    Engine.Result[] snapshot = buildSnapshot(sharedSnapshot, results, total);
                                    if (snapshot != null) secondLinePass.run(engine, snapshot, stop);
                                }
                            } catch (InterruptedException interrupted) {
                                Thread.currentThread().interrupt();
                            } catch (Throwable ignored) {
                                // Best-effort second-line pass: never fail a completed review.
                            }
                        }
                    } finally {
                        secondLineDone.countDown();
                    }
                    try {
                        if (postPass != null && !workAborted && !stop.get() && engine != null && engine.ready()) {
                            try {
                                if (deferredSecondLine) secondLineDone.await();
                                else forcedDone.await();
                                if (!stop.get()) {
                                    Engine.Result[] snapshot = buildSnapshot(sharedSnapshot, results, total);
                                    if (snapshot != null) postPass.run(engine, snapshot, stop);
                                }
                            } catch (InterruptedException interrupted) {
                                Thread.currentThread().interrupt();
                            } catch (Throwable ignored) {
                                // Best-effort post-pass: never fail a completed review.
                            }
                        }
                    } finally {
                        postPassDone.countDown();
                    }
                    if (trickyPass != null && !workAborted && !stop.get() && engine != null && engine.ready()) {
                        try {
                            postPassDone.await();
                            if (!stop.get()) {
                                Engine.Result[] snapshot = buildSnapshot(sharedSnapshot, results, total);
                                if (snapshot != null) trickyPass.run(engine, snapshot, stop);
                            }
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                        } catch (Throwable ignored) {
                            // Best-effort tricky pass: never fail a completed review.
                        }
                    }
                    cleanExit = !stop.get();
                } finally {
                    if (engine != null) {
                        if (pooled && cleanExit && engine.ready()) releaseLocal(engine, lite, workerHashMb);
                        else engine.quit();
                    }
                }
            }, "MorpheFishnet" + w);
            workers[w].start();
        }

        try {
            float pass1Cap = (deferredSecondLine || postPass != null || trickyPass != null) ? 0.92f : 1f;
            for (Thread worker : workers) {
                while (worker.isAlive()) {
                    progress.searched(Math.min(pass1Cap, (float) searched.get() / total * pass1Cap));
                    worker.join(POLL_MS);
                }
            }
        } catch (Throwable stopped) {
            stop.set(true);
            if (cloud != null) cloud.interrupt();
            for (Thread worker : workers) worker.interrupt();
            for (Thread worker : workers) worker.join();
            throw stopped;
        }
        stop.set(true);
        if (cloud != null) cloud.interrupt();
        Engine.Result[] out = sharedSnapshot[0];
        if (out == null) {
            out = new Engine.Result[total];
            for (int i = 0; i < total; i++) {
                Engine.Result result = results.get(i);
                if (result == null) {
                    throw new IOException(remote
                        ? "The computer's Stockfish did not answer: check the address, the token and that sf-bridge is running"
                        : "Stockfish could not analyse the game");
                }
                out[i] = result;
            }
        }
        progress.searched(1f);
        return out;
    }

    private static void resolveDeferredForced(Engine engine, String startFen, List<String> moves, String[] fens,
                                              int[] irrevBase, String[] forcedMoves, boolean[] deferredForced,
                                              AtomicReferenceArray<Engine.Result> results, long nodes, int pass1Lines,
                                              AtomicBoolean stop) {
        int total = fens.length;
        for (int p = total - 2; p >= 0 && !stop.get(); p--) {
            if (!deferredForced[p] || results.get(p) != null) continue;
            Engine.Result after = results.get(p + 1);
            Engine.Result resolved = null;
            if (after != null && after.valid() && !after.over
                && ((after.mate == 0 && Math.abs(after.score) < 50f)
                    || (after.mate != 0 && Math.abs(after.mate) <= 50))) {
                resolved = forcedResult(forcedMoves[p], fens[p], after);
            } else {
                int base = irrevBase != null ? irrevBase[p] : 0;
                String posStartFen = (moves != null && base > 0 && fens[base] != null) ? fens[base] : startFen;
                List<String> hist = moves != null ? moves.subList(base, p) : null;
                resolved = engine.analyseGame(posStartFen, hist, fens[p], 0, nodes, pass1Lines);
            }
            if (resolved != null && resolved.valid()) {
                results.compareAndSet(p, null, resolved);
            }
        }
    }

    private static Engine.Result[] buildSnapshot(Engine.Result[][] holder,
                                                 AtomicReferenceArray<Engine.Result> results, int total) {
        synchronized (holder) {
            if (holder[0] != null) return holder[0];
            Engine.Result[] snapshot = new Engine.Result[total];
            for (int i = 0; i < total; i++) {
                snapshot[i] = results.get(i);
                if (snapshot[i] == null) return null;
            }
            holder[0] = snapshot;
            return snapshot;
        }
    }

    /** Exact minimax identity for a single-legal-move ply whose successor is already evaluated. */
    private static Engine.Result forcedResult(String moveUci, String fen, Engine.Result after) {
        List<String> pv = new ArrayList<>(Math.min(8, after.pv.size() + 1));
        pv.add(moveUci);
        for (int i = 0; i < after.pv.size() && pv.size() < 8; i++) pv.add(after.pv.get(i));
        int mate = after.mate;
        float score = after.score;
        if (mate != 0) {
            boolean moverWhite = fen == null || fen.indexOf(" b ") < 0;
            if ((mate > 0) == moverWhite) {
                mate = mate > 0 ? mate + 1 : mate - 1;
            }
            score = mate > 0 ? Engine.MATE_SCORE - mate : -Engine.MATE_SCORE - mate;
        }
        return new Engine.Result(Collections.singletonList(moveUci), score, mate,
            after.depth, false, pv, new float[]{score});
    }

    private static Engine acquireLocal(Context context, boolean lite, int hashMb, boolean[] reusedOut) {
        List<Engine> stale = null;
        Engine reused = null;
        synchronized (POOL_LOCK) {
            MAIN.removeCallbacks(DRAIN_IDLE);
            if ((warmLite != lite || warmHashMb != hashMb) && !WARM_POOL.isEmpty()) {
                stale = new ArrayList<>(WARM_POOL);
                WARM_POOL.clear();
            }
            warmLite = lite;
            warmHashMb = hashMb;
            while (!WARM_POOL.isEmpty()) {
                Engine candidate = WARM_POOL.pollFirst();
                if (candidate.ready()) {
                    reused = candidate;
                    break;
                }
                if (stale == null) stale = new ArrayList<>();
                stale.add(candidate);
            }
        }
        if (stale != null) {
            for (Engine e : stale) e.quit();
        }
        if (reused != null) {
            reusedOut[0] = true;
            return reused;
        }
        reusedOut[0] = false;
        Engine fresh = new Engine(THREADS, hashMb, lite);
        return fresh.start(context) ? fresh : null;
    }

    private static void releaseLocal(Engine engine, boolean lite, int hashMb) {
        boolean kept = false;
        synchronized (POOL_LOCK) {
            if (warmLite == lite && warmHashMb == hashMb && WARM_POOL.size() < maxWarmFor(lite)) {
                WARM_POOL.addLast(engine);
                kept = true;
                MAIN.removeCallbacks(DRAIN_IDLE);
                MAIN.postDelayed(DRAIN_IDLE, WARM_IDLE_MS);
            }
        }
        if (!kept) engine.quit();
    }

    /**
     * fishnet's score for a position where the game is over (shakmaty's outcome), or null: the
     * side to move is mated, or it is a draw.
     */
    private static Engine.Result finished(String fen) {
        San.Outcome outcome = San.outcome(fen);
        if (outcome == San.Outcome.CHECKMATE) {
            boolean whiteToMove = !fen.contains(" b ");
            float score = whiteToMove ? -Engine.MATE_SCORE : Engine.MATE_SCORE;
            return new Engine.Result(new ArrayList<>(), score, 0, 0, true, new ArrayList<>(), new float[]{score});
        }
        boolean stalemate = outcome == San.Outcome.STALEMATE;
        if (stalemate || outcome == San.Outcome.INSUFFICIENT_MATERIAL) {
            return new Engine.Result(new ArrayList<>(), 0f, 0, 0, stalemate, new ArrayList<>(), new float[]{0f});
        }
        return null;
    }

    public static int defaultEngines(Context context) {
        return defaultEngines(context, GameReview.liteEngine());
    }

    private static ActivityManager.MemoryInfo memoryInfo(Context context) {
        if (context == null) return null;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) return null;
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(info);
        return info;
    }

    /**
     * Engines side by side when the user has not picked: factors in both totalMem and live
     * availMem / lowMemory so Android LMK never kills the review mid-game. Full (~160 MB/proc)
     * caps at 1-4; Lite (~20 MB/proc) scales up to 7 workers on 8-core >= 6 GB phones.
     */
    public static int defaultEngines(Context context, boolean lite) {
        ActivityManager.MemoryInfo info = memoryInfo(context);
        long totalMb = info != null ? info.totalMem / (1024L * 1024L) : 0L;
        long availMb = info != null ? info.availMem / (1024L * 1024L) : 0L;
        int cores = Runtime.getRuntime().availableProcessors();
        if (info != null && info.lowMemory) {
            return Math.max(1, Math.min(cores, lite ? 2 : 1));
        }
        int byMemory;
        if (lite) {
            if (totalMb >= 6_000 && cores >= 8) {
                byMemory = Math.min(MAX_POOL, cores - 1);
            } else if (totalMb >= 4_000 && cores >= 8) {
                byMemory = Math.min(6, cores - 2);
            } else {
                byMemory = totalMb >= 2_000 ? 4 : 2;
            }
            if (availMb > 0) {
                // ~20 MB native + up to 32 MB hash per Lite worker, keeping ~150 MB headroom for the app.
                byMemory = Math.min(byMemory, Math.max(1, (int) ((availMb - 150L) / 56L)));
            }
        } else {
            byMemory = totalMb >= 7_000 ? 4 : totalMb >= 5_000 ? 3 : totalMb >= 3_000 ? 2 : 1;
            if (availMb > 0) {
                // Full holds ~160-220 MB per process; keep ~400 MB headroom for the app/UI.
                byMemory = Math.min(byMemory, Math.max(1, (int) ((availMb - 400L) / 200L)));
            }
        }
        return Math.max(1, Math.min(cores, byMemory));
    }
}
