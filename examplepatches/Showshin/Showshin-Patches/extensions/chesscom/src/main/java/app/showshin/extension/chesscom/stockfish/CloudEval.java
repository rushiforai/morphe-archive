package app.showshin.extension.chesscom.stockfish;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReferenceArray;

import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.misc.Network;

/**
 * Optional accelerator for Local Stockfish reviews: sequentially queries Lichess's pre-computed
 * Cloud Eval cache from ply 0 forward while Stockfish workers search backwards from the end of the
 * game. Runs until the first cache miss (404), network error, 429 (with a 65s global backoff to
 * respect Lichess's API rules), or a ply already evaluated by Stockfish.
 */
final class CloudEval {
    private static final String ENDPOINT = "https://lichess.org/api/cloud-eval";
    private static final int MIN_DEPTH = 20;
    private static final int CONNECT_TIMEOUT_MS = 3_000;
    private static final int READ_TIMEOUT_MS = 4_000;
    private static final long RATE_LIMIT_BACKOFF_MS = 65_000L;

    private static volatile long blockedUntil;

    private CloudEval() {}

    static Thread startPrefetch(String[] fens, int lines, AtomicReferenceArray<Engine.Result> results,
                                AtomicBoolean stop) {
        if (fens == null || fens.length == 0 || System.currentTimeMillis() < blockedUntil) return null;
        Thread thread = new Thread(() -> {
            int hits = 0;
            for (int ply = 0; ply < fens.length && !stop.get(); ply++) {
                if (results.get(ply) != null) break;
                String fen = fens[ply];
                if (fen == null || fen.isEmpty()) break;
                Engine.Result eval = query(fen, lines);
                if (eval == null) break; // Stop on first 404, 429, timeout, or offline error.
                if (results.compareAndSet(ply, null, eval)) hits++;
            }
            if (hits > 0) Utils.log("Lichess Cloud Eval filled " + hits + " plies");
        }, "MorpheCloudEval");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private static Engine.Result query(String fen, int lines) {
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
        } catch (Throwable ignored) {
            Network.invalidateHost("lichess.org");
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
