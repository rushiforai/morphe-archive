package app.showshin.extension.chesscom.stockfish;

import android.app.ActivityManager;
import android.content.Context;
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
 * Stockfish workers (phone or remote sf-bridge). Keeps each worker's transposition table warm
 * across contiguous plies, skips forced single-move positions via exact minimax identity when the
 * next ply is already evaluated, uses a light budget for book plies missed by Cloud Eval, runs
 * optional post-passes across all warm workers, and reuses idle local processes for 60 seconds.
 */
public final class FishnetSearch {
    /** Non-overlapping positions per chunk (fits NetEngine's 6-position review batch limit). */
    private static final int CHUNK = 5;
    /** Stockfish's defaults, which fishnet keeps. */
    private static final int THREADS = 1, HASH_MB = 16;
    /** Light node cap for opening book plies if Lichess Cloud Eval missed or offline. */
    private static final long BOOK_MAX_NODES = 40_000;
    private static final long POLL_MS = 250;
    /** Keep idle local review processes warm for 60s so repeat reviews start instantly. */
    private static final long WARM_IDLE_MS = 60_000;

    private static final Object POOL_LOCK = new Object();
    private static final ArrayDeque<Engine> WARM_POOL = new ArrayDeque<>();
    private static boolean warmLite;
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

    /** Optional fast follow-up pass run across all warm workers after all chunks finish. */
    public interface PostPass {
        void run(Engine engine, Engine.Result[] results, AtomicBoolean stop) throws Throwable;
    }

    private FishnetSearch() {}

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, false, 0, null, progress, null);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress,
                                         PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, false, 0, null, progress, postPass);
    }

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, boolean lite,
                                         Progress progress, PostPass postPass)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, lite, 0, null, progress, postPass);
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
        // Keep the same ~257k per-position budget as classic 6/7 fishnet without the 17% dummy overlap.
        long nodes = nodesPerMove * 6 / 7;
        int last = fens.length - 1;
        List<int[]> chunks = new ArrayList<>();
        for (int first = 0; first <= last; first += CHUNK) {
            int len = Math.min(CHUNK, last - first + 1);
            int[] chunk = new int[len];
            for (int k = 0; k < len; k++) chunk[k] = last - (first + k);
            chunks.add(chunk);
        }
        int total = last + 1;

        AtomicReferenceArray<Engine.Result> results = new AtomicReferenceArray<>(total);
        AtomicInteger next = new AtomicInteger(), searched = new AtomicInteger();
        AtomicBoolean stop = new AtomicBoolean();
        // On phone reviews, prefetch opening plies from Lichess Cloud Eval sequentially while
        // Stockfish workers search backwards from the end; stops on first miss with zero delay.
        Thread cloud = !remote ? CloudEval.startPrefetch(fens, Math.max(1, lines), results, stop) : null;
        // Standard has enough positions to benefit from overlapping shorter searches. Fast and
        // the deeper presets keep a single process to avoid extra startup or competing searches.
        NetEngine firstRemote = remote ? new NetEngine(chunks.size() >= 4 && nodesPerMove == 300_000) : null;
        CountDownLatch connected = new CountDownLatch(1);
        int count = remote ? (firstRemote.canStartSecondary() ? 2 : 1) : Math.max(1, Math.min(engines, chunks.size()));
        CountDownLatch chunksDone = new CountDownLatch(count);
        final Engine.Result[][] sharedSnapshot = new Engine.Result[1][];
        Thread[] workers = new Thread[count];
        for (int w = 0; w < workers.length; w++) {
            boolean secondRemote = remote && w == 1;
            workers[w] = new Thread(() -> {
                Engine engine = null;
                boolean pooled = false;
                boolean cleanExit = false;
                try {
                    try {
                        if (remote) {
                            if (secondRemote) {
                                try {
                                    connected.await();
                                } catch (InterruptedException interrupted) {
                                    Thread.currentThread().interrupt();
                                    return;
                                }
                                engine = firstRemote.secondary();
                            } else {
                                engine = firstRemote;
                            }
                            if (engine == null || stop.get()) return;
                            if (!engine.start(context)) return;
                            if (engine == firstRemote) connected.countDown();
                        } else {
                            if (stop.get()) return;
                            engine = acquireLocal(context, lite);
                            if (engine == null) return;
                            pooled = true;
                        }
                        // Clear transposition table once per game; keep it warm across contiguous backward chunks.
                        engine.newGame();
                        int lineCount = Math.max(1, lines);
                        NetEngine bridge = engine instanceof NetEngine ? (NetEngine) engine : null;
                        for (int c; !stop.get() && (c = next.getAndIncrement()) < chunks.size(); ) {
                            int[] chunk = chunks.get(c);
                            Engine.Result[] known = null;
                            boolean batch = false;
                            if (bridge != null && bridge.supportsReviewBatches(nodes)) {
                                known = new Engine.Result[chunk.length];
                                List<String> positions = new ArrayList<>(chunk.length);
                                for (int k = 0; k < chunk.length; k++) {
                                    int ply = chunk[k];
                                    known[k] = finished(fens[ply]);
                                    if (known[k] == null) {
                                        positions.add(Engine.reviewPosition(startFen, moves != null ? moves.subList(0, ply) : null,
                                            fens[ply]));
                                    }
                                }
                                batch = bridge.startReviewBatch(positions, nodes, lineCount);
                            }
                            for (int k = 0; k < chunk.length && !stop.get(); k++) {
                                int ply = chunk[k];
                                Engine.Result result = known == null ? finished(fens[ply]) : known[k];
                                if (result == null && !batch) result = results.get(ply);
                                if (result == null && !batch && forcedMoves != null
                                    && ply < forcedMoves.length && forcedMoves[ply] != null && ply + 1 < total) {
                                    Engine.Result after = results.get(ply + 1);
                                    if (after != null && after.valid() && !after.over
                                        && after.mate == 0 && Math.abs(after.score) < 50f) {
                                        result = forcedResult(forcedMoves[ply], after);
                                    }
                                }
                                if (result == null) {
                                    if (batch) {
                                        result = bridge.nextReviewResult(fens[ply], lineCount);
                                    } else {
                                        boolean lightBook = !remote && ply < bookPlies;
                                        long plyNodes = lightBook ? Math.min(nodes, BOOK_MAX_NODES) : nodes;
                                        int plyLines = lightBook ? 1 : lineCount;
                                        result = engine.analyseGame(startFen, moves != null ? moves.subList(0, ply) : null,
                                            fens[ply], 0, plyNodes, plyLines);
                                    }
                                    if (!result.valid()) return;
                                }
                                results.compareAndSet(ply, null, result);
                                searched.incrementAndGet();
                            }
                        }
                    } finally {
                        chunksDone.countDown();
                        if (engine == firstRemote) connected.countDown();
                    }
                    if (postPass != null && !stop.get() && engine != null && engine.ready()) {
                        try {
                            chunksDone.await();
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
                    cleanExit = !stop.get();
                } finally {
                    if (engine != null) {
                        if (pooled && cleanExit && engine.ready()) releaseLocal(engine, lite);
                        else engine.quit();
                    }
                }
            }, "MorpheFishnet" + w);
            workers[w].start();
        }

        try {
            for (Thread worker : workers) {
                while (worker.isAlive()) {
                    progress.searched((float) searched.get() / total);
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
        Engine.Result[] out = new Engine.Result[total];
        for (int i = 0; i < total; i++) {
            Engine.Result result = results.get(i);
            if (result == null) {
                throw new IOException(remote
                    ? "The computer's Stockfish did not answer: check the address, the token and that sf-bridge is running"
                    : "Stockfish could not analyse the game");
            }
            out[i] = result;
        }
        progress.searched(1f);
        return out;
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
    private static Engine.Result forcedResult(String moveUci, Engine.Result after) {
        List<String> pv = new ArrayList<>(Math.min(8, after.pv.size() + 1));
        pv.add(moveUci);
        for (int i = 0; i < after.pv.size() && pv.size() < 8; i++) pv.add(after.pv.get(i));
        return new Engine.Result(Collections.singletonList(moveUci), after.score, 0,
            after.depth, false, pv, new float[]{after.score});
    }

    private static Engine acquireLocal(Context context, boolean lite) {
        List<Engine> stale = null;
        Engine reused = null;
        synchronized (POOL_LOCK) {
            MAIN.removeCallbacks(DRAIN_IDLE);
            if (warmLite != lite && !WARM_POOL.isEmpty()) {
                stale = new ArrayList<>(WARM_POOL);
                WARM_POOL.clear();
            }
            warmLite = lite;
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
        if (reused != null) return reused;
        Engine fresh = new Engine(THREADS, HASH_MB, lite);
        return fresh.start(context) ? fresh : null;
    }

    private static void releaseLocal(Engine engine, boolean lite) {
        boolean kept = false;
        synchronized (POOL_LOCK) {
            if (warmLite == lite && WARM_POOL.size() < 4) {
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

    /**
     * Engines side by side when the user has not picked: Full holds ~160 MB per process so scales
     * with RAM; Lite (~20 MB per process) scales cleanly with CPU cores up to 4 workers.
     */
    public static int defaultEngines(Context context, boolean lite) {
        long totalMb = 0;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(info);
            totalMb = info.totalMem / (1024L * 1024L);
        }
        int byMemory = lite
            ? (totalMb >= 2_000 ? 4 : 2)
            : (totalMb >= 7_000 ? 4 : totalMb >= 5_000 ? 3 : totalMb >= 3_000 ? 2 : 1);
        return Math.max(1, Math.min(Runtime.getRuntime().availableProcessors(), byMemory));
    }
}
