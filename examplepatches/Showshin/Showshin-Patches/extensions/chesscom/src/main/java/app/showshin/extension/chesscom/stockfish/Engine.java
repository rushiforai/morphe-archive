/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.showshin.extension.chesscom.stockfish;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.showshin.extension.chesscom.Utils;

/**
 * Stockfish as a child process spoken to over UCI. The binary ships as lib/arm64-v8a/libstockfish.so,
 * or lib/armeabi-v7a/libstockfish.so on a phone whose Android is 32-bit, so Android extracts it into
 * the native library folder, the one place an app may run a program from.
 */
/**
 * Game Review (in the {@code gamereview} package) runs its own Engine instance rather than
 * sharing this one: the two features are independently toggleable, and a review's exclusive
 * use of the process for up to a minute would otherwise stall live analysis arrows.
 */
public class Engine {
    /** Loading the network embedded in the binary takes a few seconds on slow phones. */
    static final int READY_TIMEOUT_MS = 30_000;
    private static final int SEARCH_TIMEOUT_MS = 60_000;
    /** Mates are scored as +/-(99 - moves) pawns so they stay ordered. */
    public static final float MATE_SCORE = 99f;
    /** Results while a search deepens are published from this depth on, at most this often. */
    private static final int PROGRESS_MIN_DEPTH = 10;
    private static final long PROGRESS_INTERVAL_MS = 300;

    public interface Progress {
        void onProgress(Result partial);
    }

    public static final class Result {
        /** First move of each line, best first, in UCI ("e2e4"). */
        public final List<String> moves;
        /** The best line's score in pawns from White's side. */
        public final float score;
        /** Moves to mate from White's side (positive: White mates), or 0. */
        public final int mate;
        public final int depth;
        /** No legal moves: checkmate or stalemate. */
        public final boolean over;
        /** The best line's full principal variation, in UCI, starting with its first move. */
        public final List<String> pv;
        /** Every requested line's score in pawns from White's side, in line order. */
        public final float[] lineScores;

        Result(List<String> moves, float score, int mate, int depth, boolean over, List<String> pv, float[] lineScores) {
            this.moves = moves;
            this.score = score;
            this.mate = mate;
            this.depth = depth;
            this.over = over;
            this.pv = pv;
            this.lineScores = lineScores;
        }

        public boolean valid() {
            return !moves.isEmpty() || over;
        }
    }

    private Process process;
    private volatile PrintWriter stdin;
    private volatile UciOutput output;
    private volatile boolean ready;
    private int multiPv = -1;
    /** Threads, and hash in MB; 0 sizes them for the phone. */
    private final int threads, hash;
    /** Use libstockfish_lite.so (SmallNet) when bundled, falling back to libstockfish.so. */
    private final boolean lite;

    /** Sized for the phone: half the cores and a hash from its memory. */
    public Engine() {
        this(0, 0, false);
    }

    public Engine(int threads, int hashMb) {
        this(threads, hashMb, false);
    }

    public Engine(int threads, int hashMb, boolean lite) {
        this.threads = threads;
        this.hash = hashMb;
        this.lite = lite;
    }

    public boolean start(Context context) {
        File libDir = new File(context.getApplicationInfo().nativeLibraryDir);
        File binary = lite ? new File(libDir, "libstockfish_lite.so") : new File(libDir, "libstockfish.so");
        boolean usingLite = lite && binary.canExecute();
        if (lite && !usingLite) {
            Utils.log("libstockfish_lite.so not available; falling back to libstockfish.so");
            binary = new File(libDir, "libstockfish.so");
        }
        if (!binary.canExecute()) {
            // Which folder the app runs from, and the phone's own ABIs: a patch run for another ABI
            // leaves the engine in a folder Android never extracts.
            Utils.log("Stockfish is not in " + binary.getParent() + " (ABIs: " + Arrays.toString(Build.SUPPORTED_ABIS) + ")");
            return false;
        }
        long t0 = System.currentTimeMillis();
        try {
            ProcessBuilder builder = new ProcessBuilder(binary.getAbsolutePath());
            builder.redirectErrorStream(true);
            process = builder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()), 1 << 16);
            PrintWriter writer = new PrintWriter(new OutputStreamWriter(process.getOutputStream()), true);
            boolean ok = handshake(context, reader, writer, false);
            if (ok) {
                Utils.log("Started " + (usingLite ? "Stockfish Lite" : "Stockfish Full")
                    + " (" + binary.getName() + ") in " + (System.currentTimeMillis() - t0) + " ms");
            }
            return ok;
        } catch (IOException e) {
            Utils.logError("Stockfish did not start", e);
            return failed();
        }
    }

    /**
     * The UCI opening moves on a pipe that is already open: the phone's own process, or (NetEngine)
     * a socket to the computer. Threads and hash are sized from the phone unless a subclass says
     * otherwise.
     */
    protected boolean handshake(Context context, BufferedReader reader, PrintWriter writer,
                                boolean openingSent) {
        UciOutput current = new UciOutput(reader);
        output = current;
        stdin = writer;
        multiPv = -1;
        try {
            if (!openingSent) send("uci");
            if (!current.await("uciok", READY_TIMEOUT_MS)) return failed();
            if (!openingSent) send(startupOptions(context));
            if (!current.await("readyok", READY_TIMEOUT_MS)) return failed();
            ready = true;
            return true;
        } catch (IOException e) {
            Utils.logError("Stockfish did not answer UCI", e);
            return failed();
        }
    }

    protected String startupOptions(Context context) {
        // Stockfish 19 boots with Threads=1 and Hash=16; skip redundant re-init on local review workers.
        if (threads == 1 && hash == 16) return "isready";
        // Set Threads before Hash so Stockfish sizes the hash for the configured workers.
        return "setoption name Threads value " + (threads > 0 ? threads : autoThreads(context))
            + "\nsetoption name Hash value " + (hash > 0 ? hash : autoHashMb(context)) + "\nisready";
    }

    public boolean ready() {
        if (!ready) return false;
        if (!alive()) {
            ready = false;
            return false;
        }
        return true;
    }

    /** Whether the far end is still there: the process is running, or the socket is open. */
    protected boolean alive() {
        Process current = process;
        if (current == null) return false;
        try {
            current.exitValue();
            return false;
        } catch (IllegalThreadStateException running) {
            return true;
        }
    }

    public Result analyse(String fen, int depth, int lines, Progress progress) {
        return search("position fen " + fen, !fen.contains(" b "), depth, 0, lines, progress);
    }

    /**
     * Analyses one position of a game review, with the full move history so Stockfish sees
     * repetitions and the 50-move rule. Falls back to the bare FEN when the history is unknown
     * or does not apply ({@code history} null or empty).
     */
    public Result analyseGame(String startFen, List<String> history, String positionFen, int depth, long nodes,
                              int lines) {
        return search(reviewPosition(startFen, history, positionFen), !positionFen.contains(" b "), depth, nodes,
            lines, null);
    }

    static String reviewPosition(String startFen, List<String> history, String positionFen) {
        return history != null && !history.isEmpty()
            ? "position fen " + startFen + " moves " + String.join(" ", history)
            : "position fen " + positionFen;
    }

    /** Clears the transposition table between reviewed games. */
    public void newGame() {
        send("ucinewgame");
    }

    /** Searches to the depth and until the node budget is spent, each only when above 0. */
    private Result search(String position, boolean whiteToMove, int depth, long nodes, int lines, Progress progress) {
        if (!ready()) return empty();
        prepareSearchLines(lines);
        send(position + "\n" + "go" + (depth > 0 ? " depth " + depth : "") + (nodes > 0 ? " nodes " + nodes : ""));
        return receiveResult(whiteToMove, depth, lines, progress);
    }

    protected void prepareSearchLines(int lines) {
        if (lines != multiPv) {
            send("setoption name MultiPV value " + lines);
            multiPv = lines;
        }
    }

    protected Result receiveResult(boolean whiteToMove, int depth, int lines, Progress progress) {
        UciOutput current = output;
        if (current == null) return empty();
        try {
            return readSearch(current, lines, whiteToMove, depth, progress);
        } catch (IOException e) {
            Utils.logError("Stockfish search did not finish", e);
            quit();
            return empty();
        }
    }

    /** Ends the running search early; its best result so far is still returned. */
    public void stopSearch() {
        send("stop");
    }

    public void quit() {
        ready = false;
        UciOutput currentOutput = output;
        output = null;
        if (currentOutput != null) currentOutput.close();
        PrintWriter writer = stdin;
        stdin = null;
        if (writer != null) writer.println("quit");
        Process current = process;
        process = null;
        if (current != null) current.destroy();
        closeTransport();
    }

    /** Hangs up the pipe, when it is not a process the JVM can destroy (NetEngine's socket). */
    protected void closeTransport() {}

    private Result readSearch(UciOutput current, int lines, boolean whiteToMove, int targetDepth,
                              Progress progress) throws IOException {
        String[] firstMoves = new String[lines];
        float[] scores = new float[lines];
        boolean[] exact = new boolean[lines];
        // Store raw PV strings during search and tokenize only once at bestmove (or live progress),
        // avoiding per-depth String[]/ArrayList churn across thousands of UCI info lines.
        String[] pvRaw = new String[lines];
        int mate = 0, reached = 0, reported = 0;
        boolean over = false, stopSent = false;
        String bestmove = null;
        long deadline = UciOutput.deadline(SEARCH_TIMEOUT_MS), lastReport = 0;

        while (true) {
            String line;
            try {
                line = current.read(deadline);
            } catch (SocketTimeoutException error) {
                if (stopSent) throw error;
                send("stop");
                stopSent = true;
                deadline = UciOutput.deadline(READY_TIMEOUT_MS);
                continue;
            }
            if (line == null) throw new IOException("Stockfish disconnected before sending bestmove");
            if (line.startsWith("bestmove ")) {
                int start = 9;
                int len = line.length();
                while (start < len && line.charAt(start) <= ' ') start++;
                int end = start;
                while (end < len && line.charAt(end) > ' ') end++;
                if (end <= start) throw new IOException("Stockfish sent an empty bestmove");
                String move = line.substring(start, end);
                over = "(none)".equals(move) || "0000".equals(move);
                if (!over) bestmove = move;
                break;
            }
            if (!line.startsWith("info ") || line.startsWith("info string")) continue;
            int scoreIdx = line.indexOf(" score ");
            if (scoreIdx < 0) continue;

            int pvIdx = line.indexOf(" pv ", scoreIdx);
            int metaEnd = pvIdx > 0 ? pvIdx : line.length();
            boolean bound = indexOfBefore(line, " lowerbound", scoreIdx, metaEnd) >= 0
                || indexOfBefore(line, " upperbound", scoreIdx, metaEnd) >= 0;

            int pv = 1;
            int mpvIdx = indexOfBefore(line, " multipv ", 4, scoreIdx);
            if (mpvIdx >= 0) pv = parseIntAt(line, mpvIdx + 9);
            if (pv < 1 || pv > lines) continue;
            int index = pv - 1;
            // A fail-high or fail-low line only carries a bound.
            if (bound && exact[index]) continue;

            int depth = 0;
            int depthIdx = indexOfBefore(line, " depth ", 4, scoreIdx);
            if (depthIdx >= 0) depth = parseIntAt(line, depthIdx + 7);
            boolean isMate = line.startsWith("mate ", scoreIdx + 7);
            int value = parseIntAt(line, scoreIdx + (isMate ? 12 : 10));
            if (depth == 0 && pvIdx < 0) over = true;

            float score;
            int whiteMate = 0;
            if (isMate) {
                whiteMate = whiteToMove ? value : -value;
                if (value == 0) score = whiteToMove ? -MATE_SCORE : MATE_SCORE;
                else score = whiteMate > 0 ? MATE_SCORE - whiteMate : -MATE_SCORE - whiteMate;
            } else {
                score = (whiteToMove ? value : -value) / 100f;
            }
            scores[index] = score;
            if (!bound) exact[index] = true;
            if (pvIdx >= 0) {
                int mvStart = pvIdx + 4;
                int len = line.length();
                while (mvStart < len && line.charAt(mvStart) == ' ') mvStart++;
                if (mvStart < len) {
                    int mvEnd = line.indexOf(' ', mvStart);
                    firstMoves[index] = mvEnd > 0 ? line.substring(mvStart, mvEnd) : line.substring(mvStart);
                    if (!bound && index == 0) pvRaw[0] = line.substring(mvStart);
                }
            }
            if (index == 0) {
                reached = Math.max(reached, depth);
                mate = isMate && value != 0 ? whiteMate : 0;
            }

            if (progress != null && index == 0 && !bound && depth >= PROGRESS_MIN_DEPTH && depth > reported
                && depth < targetDepth && firstMoves[0] != null) {
                long now = System.currentTimeMillis();
                if (now - lastReport >= PROGRESS_INTERVAL_MS) {
                    reported = depth;
                    lastReport = now;
                    progress.onProgress(result(firstMoves, scores, mate, depth, false, null, pvRaw[0]));
                }
            }
        }
        return result(firstMoves, scores, mate, reached, over, bestmove, pvRaw[0]);
    }

    private static int indexOfBefore(String text, String needle, int from, int limit) {
        int found = text.indexOf(needle, from);
        return found >= 0 && found < limit ? found : -1;
    }

    private static int parseIntAt(String text, int index) {
        int len = text.length();
        while (index < len && text.charAt(index) == ' ') index++;
        if (index >= len) return 0;
        boolean neg = false;
        char first = text.charAt(index);
        if (first == '-') {
            neg = true;
            index++;
        } else if (first == '+') {
            index++;
        }
        int val = 0;
        while (index < len) {
            char c = text.charAt(index++);
            if (c < '0' || c > '9') break;
            val = val * 10 + (c - '0');
        }
        return neg ? -val : val;
    }

    private static Result result(String[] firstMoves, float[] scores, int mate, int depth, boolean over,
                                  String bestmove, String pvText) {
        String[] moves = firstMoves.clone();
        if (bestmove != null) moves[0] = bestmove;
        List<String> list = new ArrayList<>();
        for (String move : moves) {
            if (move != null && !list.contains(move)) list.add(move);
        }
        boolean finished = over && list.isEmpty();
        List<String> pv;
        if (pvText != null && !pvText.isEmpty()) {
            pv = splitSpaces(pvText);
        } else if (list.isEmpty()) {
            pv = new ArrayList<>();
        } else {
            pv = new ArrayList<>(Collections.singletonList(list.get(0)));
        }
        return new Result(list, scores[0], mate, depth, finished, pv, scores.clone());
    }

    private static List<String> splitSpaces(String text) {
        List<String> out = new ArrayList<>(12);
        int len = text.length(), i = 0;
        while (i < len) {
            while (i < len && text.charAt(i) == ' ') i++;
            int start = i;
            while (i < len && text.charAt(i) != ' ') i++;
            if (i > start) out.add(text.substring(start, i));
        }
        return out;
    }

    private static Result empty() {
        return new Result(new ArrayList<>(), 0f, 0, 0, false, new ArrayList<>(), new float[0]);
    }

    /**
     * Threads when the settings say Auto: half the phone's cores, so the phone stays cool and
     * smooth. A review on the computer has your computer's cores to spend instead.
     */
    protected int autoThreads(Context context) {
        return Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
    }

    /** The transposition table when the settings say Auto: the phone's own memory. */
    protected int autoHashMb(Context context) {
        return hashMb(context);
    }

    /** The transposition table, sized from the phone's memory. */
    private static int hashMb(Context context) {
        long totalMb = 0;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(info);
            totalMb = info.totalMem / (1024L * 1024L);
        }
        if (totalMb >= 7_000) return 256;
        if (totalMb >= 3_000) return 128;
        return 32;
    }

    private boolean failed() {
        quit();
        return false;
    }

    protected final void send(String command) {
        PrintWriter writer = stdin;
        if (writer != null) writer.println(command);
    }
}
