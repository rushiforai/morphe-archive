package app.showshin.extension.chesscom.stockfish;

import android.app.ActivityManager;
import android.content.Context;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;

import app.showshin.extension.chesscom.lichesspuzzle.San;

/**
 * A game's positions searched the way Lichess's servers analyse a game (fishnet): a node budget
 * per move with Stockfish's own single thread and 16 MB hash and no depth limit, the game taken
 * backwards in chunks of five positions that each start from a cleared hash with the position
 * after them searched once first, and a finished game's last position scored without a search.
 * The chunks do not depend on each other, so several engines take them in turn and still give
 * one engine's results.
 */
public final class FishnetSearch {
    /** fishnet's Chunk.MAX_POSITIONS, the repeated position included. */
    private static final int CHUNK = 6;
    /** Stockfish's defaults, which fishnet keeps. */
    private static final int THREADS = 1, HASH_MB = 16;
    private static final long POLL_MS = 250;

    public interface Progress {
        /** Called on the caller's thread while the engines work; throwing stops them and is passed on. */
        void searched(float fraction) throws Throwable;
    }

    /** Optional fast follow-up pass run on worker 0's already-warm engine after all chunks finish. */
    public interface PostPass {
        void run(Engine engine, Engine.Result[] results, AtomicBoolean stop) throws Throwable;
    }

    private FishnetSearch() {}

    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress)
        throws Throwable {
        return search(context, startFen, moves, fens, nodesPerMove, lines, engines, remote, progress, null);
    }

    /**
     * Every position of a game: {@code fens[0]} is the start and {@code fens[i]} the position
     * after {@code i} moves. {@code moves} are the game's UCI moves, or null to send each position
     * as its FEN. {@code nodesPerMove} is the budget as lila gives it (1,000,000 for an analysis a
     * player asks for), {@code lines} how many moves to keep from each search (2 when the review
     * marks Great moves, which needs the second-best line), and {@code engines} search side by side.
     * A {@code remote} review searches on the computer through sf-bridge instead of on the phone.
     */
    public static Engine.Result[] search(Context context, String startFen, List<String> moves, String[] fens,
                                         long nodesPerMove, int lines, int engines, boolean remote, Progress progress,
                                         PostPass postPass)
        throws Throwable {
        // fishnet's NodeLimit.get spreads the budget over the repeated positions too.
        long nodes = nodesPerMove * CHUNK / (CHUNK + 1);
        int last = fens.length - 1;
        // Chunk k: the positions 5k .. 5k+4 from the end, after the one just before them in that
        // order (the last position itself for the first chunk), whose result is dropped.
        List<int[]> chunks = new ArrayList<>();
        int total = 0;
        for (int first = 0; first <= last; first += CHUNK - 1) {
            int[] chunk = new int[Math.min(CHUNK - 1, last - first + 1) + 1];
            chunk[0] = last - Math.max(0, first - 1);
            for (int k = 1; k < chunk.length; k++) chunk[k] = last - (first + k - 1);
            chunks.add(chunk);
            total += chunk.length;
        }

        AtomicReferenceArray<Engine.Result> results = new AtomicReferenceArray<>(last + 1);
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
        Thread[] workers = new Thread[count];
        for (int w = 0; w < workers.length; w++) {
            final int workerIndex = w;
            boolean secondRemote = remote && w == 1;
            workers[w] = new Thread(() -> {
                Engine engine = remote ? firstRemote : new Engine(THREADS, HASH_MB);
                try {
                    if (secondRemote) {
                        try {
                            connected.await();
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                        engine = firstRemote.secondary();
                    }
                    if (engine == null || stop.get()) return;
                    if (!engine.start(context)) return;
                    if (engine == firstRemote) connected.countDown();
                    for (int c; !stop.get() && (c = next.getAndIncrement()) < chunks.size(); ) {
                        int[] chunk = chunks.get(c);
                        engine.newGame();
                        int lineCount = Math.max(1, lines);
                        NetEngine bridge = engine instanceof NetEngine ? (NetEngine) engine : null;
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
                            if (result == null) {
                                result = batch ? bridge.nextReviewResult(fens[ply], lineCount)
                                    : engine.analyseGame(startFen, moves != null ? moves.subList(0, ply) : null,
                                        fens[ply], 0, nodes, lineCount);
                                if (!result.valid()) return;
                            }
                            if (k > 0) results.compareAndSet(ply, null, result);
                            searched.incrementAndGet();
                        }
                    }
                } finally {
                    chunksDone.countDown();
                    if (engine == firstRemote) connected.countDown();
                }
                if (workerIndex == 0 && postPass != null && !stop.get() && engine != null && engine.ready()) {
                    try {
                        chunksDone.await();
                        if (!stop.get()) {
                            Engine.Result[] snapshot = new Engine.Result[last + 1];
                            boolean complete = true;
                            for (int i = 0; i <= last; i++) {
                                snapshot[i] = results.get(i);
                                if (snapshot[i] == null) { complete = false; break; }
                            }
                            if (complete) postPass.run(engine, snapshot, stop);
                        }
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    } catch (Throwable ignored) {
                        // Best-effort post-pass: never fail a completed review.
                    }
                }
                if (engine != null) engine.quit();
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
        Engine.Result[] out = new Engine.Result[last + 1];
        for (int i = 0; i <= last; i++) {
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

    /**
     * Engines side by side when the user has not picked: on Android each holds its own copy of
     * Stockfish's network (about 110 MB, plus 50 MB of its own), so it depends on the phone's memory.
     */
    public static int defaultEngines(Context context) {
        long totalMb = 0;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(info);
            totalMb = info.totalMem / (1024L * 1024L);
        }
        int byMemory = totalMb >= 7_000 ? 4 : totalMb >= 5_000 ? 3 : totalMb >= 3_000 ? 2 : 1;
        return Math.max(1, Math.min(Runtime.getRuntime().availableProcessors(), byMemory));
    }
}
