package app.showshin.extension.chesscom.stockfish;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;

import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.misc.Network;

/**
 * Optional accelerator for Local Stockfish reviews: fills opening plies from a persistent LRU
 * cache (0 ms on repeat openings, even across app restarts / offline) and Lichess's Cloud Eval
 * API via 3-way pipelining while local Stockfish workers search backwards from the end of the
 * game. Stops immediately on first cache miss (404), network error, 429 (65s global backoff),
 * repeated board placement, or a ply already evaluated by Stockfish.
 */
final class CloudEval {
    private static final String ENDPOINT = "https://lichess.org/api/cloud-eval";
    private static final int MIN_DEPTH = 20;
    private static final int CONNECT_TIMEOUT_MS = 3_000;
    private static final int READ_TIMEOUT_MS = 4_000;
    private static final long RATE_LIMIT_BACKOFF_MS = 65_000L;
    private static final int CACHE_MAX = 512;
    private static final String DISK_CACHE_NAME = "morphe_cloudeval_v1.json";

    private static final Map<String, Engine.Result> CACHE =
        new LinkedHashMap<String, Engine.Result>(CACHE_MAX, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Engine.Result> eldest) {
                return size() > CACHE_MAX;
            }
        };

    private static volatile long blockedUntil;
    private static volatile boolean diskLoaded;
    private static final AtomicBoolean DISK_SAVING = new AtomicBoolean();

    private CloudEval() {}

    static Thread startPrefetch(String[] fens, int lines, AtomicReferenceArray<Engine.Result> results,
                                AtomicBoolean stop) {
        return startPrefetch(null, fens, lines, results, stop);
    }

    static Thread startPrefetch(Context context, String[] fens, int lines,
                                AtomicReferenceArray<Engine.Result> results, AtomicBoolean stop) {
        if (fens == null || fens.length == 0) return null;
        final File cacheFile = context != null ? new File(context.getCacheDir(), DISK_CACHE_NAME) : null;
        if (cacheFile != null && !diskLoaded) loadDiskCache(cacheFile);
        // Never use Cloud Eval past the first repeated board placement (protects 3-fold repetition evals).
        int limit = uniquePrefixLength(fens);
        if (limit <= 0) return null;

        // Synchronous 0 ms fill from in-memory session cache for any leading cached plies.
        int startPly = 0;
        int cacheHits = 0;
        while (startPly < limit) {
            String fen = fens[startPly];
            if (fen == null || fen.isEmpty()) break;
            Engine.Result cached = getCached(fen, lines);
            if (cached == null) break;
            if (results.compareAndSet(startPly, null, cached)) cacheHits++;
            startPly++;
        }
        if (cacheHits > 0) Utils.log("Cloud Eval cache filled " + cacheHits + " plies");
        if (startPly >= limit || System.currentTimeMillis() < blockedUntil) return null;

        final int firstUncached = startPly;
        final int maxPly = limit;
        Thread coordinator = new Thread(() -> {
            AtomicInteger nextPly = new AtomicInteger(firstUncached);
            AtomicBoolean done = new AtomicBoolean(false);
            AtomicInteger netHits = new AtomicInteger();

            Runnable worker = () -> {
                while (!stop.get() && !done.get()) {
                    int ply = nextPly.getAndIncrement();
                    if (ply >= maxPly || results.get(ply) != null) {
                        done.set(true);
                        break;
                    }
                    String fen = fens[ply];
                    if (fen == null || fen.isEmpty()) {
                        done.set(true);
                        break;
                    }
                    Engine.Result eval = getCached(fen, lines);
                    if (eval == null) {
                        eval = query(fen, lines, stop);
                        if (eval == null) {
                            done.set(true);
                            break;
                        }
                        putCached(fen, lines, eval);
                    }
                    if (results.compareAndSet(ply, null, eval)) netHits.incrementAndGet();
                }
            };

            // Pipeline 3 concurrent requests so Cloud Eval fills ~3x faster ahead of Stockfish workers.
            Thread peer1 = new Thread(worker, "MorpheCloudEval2");
            Thread peer2 = new Thread(worker, "MorpheCloudEval3");
            peer1.setDaemon(true);
            peer2.setDaemon(true);
            peer1.start();
            peer2.start();
            try {
                worker.run();
                peer1.join();
                peer2.join();
            } catch (InterruptedException interrupted) {
                peer1.interrupt();
                peer2.interrupt();
                Thread.currentThread().interrupt();
            }
            int hits = netHits.get();
            if (hits > 0) {
                Utils.log("Lichess Cloud Eval filled " + hits + " plies");
                if (cacheFile != null) saveDiskCacheAsync(cacheFile);
            }
        }, "MorpheCloudEval");
        coordinator.setDaemon(true);
        coordinator.start();
        return coordinator;
    }

    private static synchronized void loadDiskCache(File file) {
        if (diskLoaded) return;
        diskLoaded = true;
        if (!file.isFile() || file.length() <= 2 || file.length() > 512_000) return;
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) file.length());
            byte[] buf = new byte[4096];
            for (int n; (n = in.read(buf)) != -1; ) out.write(buf, 0, n);
            JSONObject root = new JSONObject(out.toString("UTF-8"));
            int loaded = 0;
            synchronized (CACHE) {
                Iterator<String> it = root.keys();
                while (it.hasNext()) {
                    String key = it.next();
                    JSONArray arr = root.optJSONArray(key);
                    Engine.Result r = decodeCached(arr);
                    if (r != null) {
                        CACHE.put(key, r);
                        loaded++;
                    }
                }
            }
            if (loaded > 0) Utils.log("Cloud Eval disk cache loaded " + loaded + " entries");
        } catch (Throwable ignored) {
            // Corrupt or unavailable cache file is silently ignored.
        }
    }

    private static void saveDiskCacheAsync(File file) {
        if (!DISK_SAVING.compareAndSet(false, true)) return;
        Thread writer = new Thread(() -> {
            try {
                JSONObject root = new JSONObject();
                synchronized (CACHE) {
                    for (Map.Entry<String, Engine.Result> e : CACHE.entrySet()) {
                        JSONArray encoded = encodeCached(e.getValue());
                        if (encoded != null) root.put(e.getKey(), encoded);
                    }
                }
                File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
                byte[] bytes = root.toString().getBytes(StandardCharsets.UTF_8);
                try (FileOutputStream fos = new FileOutputStream(tmp)) {
                    fos.write(bytes);
                }
                if (!tmp.renameTo(file)) tmp.delete();
            } catch (Throwable ignored) {
                // Best-effort cache persistence.
            } finally {
                DISK_SAVING.set(false);
            }
        }, "MorpheCloudEvalSave");
        writer.setDaemon(true);
        writer.start();
    }

    private static JSONArray encodeCached(Engine.Result r) {
        if (r == null || !r.valid() || r.moves.isEmpty()) return null;
        try {
            JSONArray a = new JSONArray();
            a.put(r.score);
            a.put(r.mate);
            a.put(r.depth);
            JSONArray moves = new JSONArray();
            for (String m : r.moves) moves.put(m);
            a.put(moves);
            JSONArray scores = new JSONArray();
            for (float s : r.lineScores) scores.put(s);
            a.put(scores);
            JSONArray pv = new JSONArray();
            int pvLimit = Math.min(r.pv.size(), 10);
            for (int i = 0; i < pvLimit; i++) pv.put(r.pv.get(i));
            a.put(pv);
            return a;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Engine.Result decodeCached(JSONArray a) {
        if (a == null || a.length() < 6) return null;
        try {
            float score = (float) a.getDouble(0);
            int mate = a.getInt(1);
            int depth = a.getInt(2);
            JSONArray movesArr = a.getJSONArray(3);
            JSONArray scoresArr = a.getJSONArray(4);
            JSONArray pvArr = a.getJSONArray(5);
            if (movesArr.length() == 0 || scoresArr.length() == 0) return null;
            List<String> moves = new ArrayList<>(movesArr.length());
            for (int i = 0; i < movesArr.length(); i++) moves.add(movesArr.getString(i));
            float[] scores = new float[scoresArr.length()];
            for (int i = 0; i < scoresArr.length(); i++) scores[i] = (float) scoresArr.getDouble(i);
            List<String> pv = new ArrayList<>(pvArr.length());
            for (int i = 0; i < pvArr.length(); i++) pv.add(pvArr.getString(i));
            return new Engine.Result(moves, score, mate, depth, false, pv, scores);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int uniquePrefixLength(String[] fens) {
        Set<String> seen = new HashSet<>(Math.min(fens.length, 32));
        for (int i = 0; i < fens.length; i++) {
            String fen = fens[i];
            if (fen == null || fen.isEmpty()) return i;
            int sp = fen.indexOf(' ');
            String placement = sp > 0 ? fen.substring(0, sp) : fen;
            if (!seen.add(placement)) return i;
        }
        return fens.length;
    }

    /** Normalizes FEN to its first 4 fields (placement, side, castling, ep) so transpositions hit cache. */
    private static String normalizeFenKey(String fen) {
        int spaces = 0, len = fen.length();
        for (int i = 0; i < len; i++) {
            if (fen.charAt(i) == ' ') {
                spaces++;
                if (spaces == 4) return fen.substring(0, i);
            }
        }
        return fen;
    }

    private static Engine.Result getCached(String fen, int lines) {
        String base = normalizeFenKey(fen);
        synchronized (CACHE) {
            Engine.Result exact = CACHE.get(base + "|" + lines);
            if (exact != null) return exact;
            // A cached multi-line eval (e.g. 2 lines) also satisfies a 1-line request.
            if (lines == 1) {
                Engine.Result two = CACHE.get(base + "|2");
                if (two != null) return two;
            }
            return null;
        }
    }

    private static void putCached(String fen, int lines, Engine.Result result) {
        String base = normalizeFenKey(fen);
        synchronized (CACHE) {
            CACHE.put(base + "|" + lines, result);
        }
    }

    private static Engine.Result query(String fen, int lines, AtomicBoolean stop) {
        if (System.currentTimeMillis() < blockedUntil) return null;
        HttpURLConnection connection = null;
        try {
            String url = ENDPOINT + "?fen=" + URLEncoder.encode(fen, "UTF-8") + "&multiPv=" + lines;
            connection = Network.openConnection(url);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Showshin's Patches");
            int code = connection.getResponseCode();
            if (code == 429) {
                blockedUntil = System.currentTimeMillis() + RATE_LIMIT_BACKOFF_MS;
                Utils.log("Lichess Cloud Eval rate-limited (429); cooling down for 65s");
                return null;
            }
            if (code != HttpURLConnection.HTTP_OK) return null;
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) != -1; ) out.write(buf, 0, n);
                return parse(out.toString("UTF-8"), fen, lines);
            }
        } catch (Throwable error) {
            if ((stop == null || !stop.get())
                && !(error instanceof InterruptedIOException)
                && !Thread.currentThread().isInterrupted()) {
                Network.invalidateHost("lichess.org");
            }
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** Parses a Lichess Cloud Eval JSON response into an Engine.Result with standard castling UCI. */
    static Engine.Result parse(String json, String fen, int requiredLines) {
        try {
            JSONObject root = new JSONObject(json);
            int depth = root.optInt("depth", 0);
            JSONArray pvs = root.optJSONArray("pvs");
            if (depth < MIN_DEPTH || pvs == null || pvs.length() < requiredLines) return null;

            int count = Math.min(pvs.length(), requiredLines);
            List<String> firstMoves = new ArrayList<>(count);
            float[] lineScores = new float[count];
            List<String> bestPv = new ArrayList<>();
            int bestMate = 0;

            for (int i = 0; i < count; i++) {
                JSONObject pvObj = pvs.getJSONObject(i);
                String movesStr = pvObj.optString("moves", "").trim();
                if (movesStr.isEmpty()) return null;
                String[] rawMoves = movesStr.split("\\s+");
                List<String> normalized = normalizePv(fen, rawMoves);
                if (normalized.isEmpty()) return null;

                float score;
                int mate = 0;
                if (pvObj.has("mate") && !pvObj.isNull("mate")) {
                    mate = pvObj.getInt("mate");
                    if (mate == 0) return null;
                    score = mate > 0 ? Engine.MATE_SCORE - mate : -Engine.MATE_SCORE - mate;
                } else if (pvObj.has("cp") && !pvObj.isNull("cp")) {
                    score = pvObj.getInt("cp") / 100f;
                } else {
                    return null;
                }
                firstMoves.add(normalized.get(0));
                lineScores[i] = score;
                if (i == 0) {
                    bestPv = normalized;
                    bestMate = mate;
                }
            }
            return new Engine.Result(firstMoves, lineScores[0], bestMate, depth, false, bestPv, lineScores);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Converts Lichess's Chess960 castling UCI (e1h1/e1a1/e8h8/e8a8) into standard king-dest UCI. */
    static List<String> normalizePv(String fen, String[] rawMoves) {
        char[] board = parsePlacement(fen);
        List<String> out = new ArrayList<>(rawMoves.length);
        for (String move : rawMoves) {
            if (move == null || move.length() < 4) break;
            String norm = normalizeCastling(board, move);
            out.add(norm);
            if (board != null) apply(board, norm);
        }
        return out;
    }

    private static String normalizeCastling(char[] board, String move) {
        if (board == null || move.length() != 4) return move;
        int from = square(move, 0);
        if (from < 0) return move;
        char piece = board[from];
        if (piece == 'K' && from == 4) {
            if ("e1h1".equals(move)) return "e1g1";
            if ("e1a1".equals(move)) return "e1c1";
        } else if (piece == 'k' && from == 60) {
            if ("e8h8".equals(move)) return "e8g8";
            if ("e8a8".equals(move)) return "e8c8";
        }
        return move;
    }

    private static char[] parsePlacement(String fen) {
        if (fen == null) return null;
        int sp = fen.indexOf(' ');
        String placement = sp > 0 ? fen.substring(0, sp) : fen;
        char[] board = new char[64];
        int rank = 7, file = 0;
        for (int i = 0; i < placement.length(); i++) {
            char c = placement.charAt(i);
            if (c == '/') {
                rank--;
                file = 0;
            } else if (c >= '1' && c <= '8') {
                file += c - '0';
            } else if (rank >= 0 && file < 8) {
                board[rank * 8 + file++] = c;
            }
        }
        return board;
    }

    private static int square(String uci, int offset) {
        int file = uci.charAt(offset) - 'a';
        int rank = uci.charAt(offset + 1) - '1';
        return (file < 0 || file > 7 || rank < 0 || rank > 7) ? -1 : rank * 8 + file;
    }

    private static void apply(char[] board, String move) {
        int from = square(move, 0);
        int to = square(move, 2);
        if (from < 0 || to < 0) return;
        char piece = board[from];
        board[from] = 0;
        if (piece == 'K' && from == 4 && to == 6) { board[7] = 0; board[5] = 'R'; }
        else if (piece == 'K' && from == 4 && to == 2) { board[0] = 0; board[3] = 'R'; }
        else if (piece == 'k' && from == 60 && to == 62) { board[63] = 0; board[61] = 'r'; }
        else if (piece == 'k' && from == 60 && to == 58) { board[56] = 0; board[59] = 'r'; }
        if (move.length() >= 5 && (piece == 'P' || piece == 'p')) {
            char promo = move.charAt(4);
            piece = piece == 'P' ? Character.toUpperCase(promo) : Character.toLowerCase(promo);
        }
        board[to] = piece;
    }
}
