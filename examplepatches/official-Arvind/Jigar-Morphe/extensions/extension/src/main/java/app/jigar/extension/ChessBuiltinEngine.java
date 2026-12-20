/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Inbuilt pure-Java chess engine (fallback when no native Stockfish binary or TCP bridge is active).
 * Features:
 * - PeSTO tapered middlegame/endgame evaluation (material + piece-square tables + bishop pair)
 * - Iterative deepening alpha-beta with quiescence search
 * - MVV-LVA capture ordering + killer moves + history heuristic
 * - Zobrist transposition table
 * - MultiPV (1..5) root search with live progress callbacks
 */
public final class ChessBuiltinEngine {
    public static final int MATE_SCORE = 30000;
    private static final int INF = 32000;

    private static final int[] MG_VAL = {0, 82, 337, 365, 477, 1025, 0};
    private static final int[] EG_VAL = {0, 94, 281, 297, 512, 936, 0};
    private static final int[] PHASE_INC = {0, 0, 1, 1, 2, 4, 0};

    // PeSTO tables indexed from rank 8 (a8=0) down to rank 1 (h1=63)
    private static final int[] MG_PAWN = {
          0,   0,   0,   0,   0,   0,  0,   0,
         98, 134,  61,  95,  68, 126, 34, -11,
         -6,   7,  26,  31,  65,  56, 25, -20,
        -14,  13,   6,  21,  23,  12, 17, -23,
        -27,  -2,  -5,  12,  17,   6, 10, -25,
        -26,  -4,  -4, -10,   3,   3, 33, -12,
        -35,  -1, -20, -23, -15,  24, 38, -22,
          0,   0,   0,   0,   0,   0,  0,   0
    };
    private static final int[] EG_PAWN = {
          0,   0,   0,   0,   0,   0,   0,   0,
        178, 173, 158, 134, 147, 132, 165, 187,
         94, 100,  85,  67,  56,  53,  82,  84,
         32,  24,  13,   5,  -2,   4,  17,  17,
         13,   9,  -3,  -7,  -7,  -8,   3,  -1,
          4,   7,  -6,   1,   0,  -5,  -1,  -8,
         13,   8,   8,  10,  13,   0,   2,  -7,
          0,   0,   0,   0,   0,   0,   0,   0
    };
    private static final int[] MG_KNIGHT = {
        -167, -89, -34, -49,  61, -97, -15, -107,
         -73, -41,  72,  36,  23,  62,   7,  -17,
         -47,  60,  37,  65,  84, 129,  73,   44,
          -9,  17,  19,  53,  37,  69,  18,   22,
         -13,   4,  16,  13,  28,  19,  21,   -8,
         -23,  -9,  12,  10,  19,  17,  25,  -16,
         -29, -53, -12,  -3,  -1,  18, -14,  -19,
        -105, -21, -58, -33, -17, -28, -19,  -23
    };
    private static final int[] EG_KNIGHT = {
        -58, -38, -13, -28, -31, -27, -63, -99,
        -25,  -8, -25,  -2,  -9, -25, -24, -52,
        -24, -20,  10,   9,  -1,  -9, -19, -41,
        -17,   3,  22,  22,  22,  11,   8, -18,
        -18,  -6,  16,  25,  16,  17,   4, -18,
        -23,  -3,  -1,  15,  10,  -3, -20, -22,
        -42, -20, -10,  -5,  -2, -20, -23, -44,
        -29, -51, -23, -15, -22, -18, -50, -64
    };
    private static final int[] MG_BISHOP = {
        -29,   4, -82, -37, -25, -42,   7,  -8,
        -26,  16, -18, -13,  30,  59,  18, -47,
        -16,  37,  43,  40,  35,  50,  37,  -2,
         -4,   5,  19,  50,  37,  37,   7,  -2,
         -6,  13,  13,  26,  34,  12,  10,   4,
          0,  15,  15,  15,  14,  27,  18,  10,
          4,  15,  16,   0,   7,  21,  33,   1,
        -33,  -3, -14, -21, -13, -12, -39, -21
    };
    private static final int[] EG_BISHOP = {
        -14, -21, -11,  -8, -7,  -9, -17, -24,
         -8,  -4,   7, -12, -3, -13,  -4, -14,
          2,  -8,   0,  -1, -2,   6,   0,   4,
         -3,   9,  12,   9, 14,  10,   3,   2,
         -6,   3,  13,  19,  7,  10,  -3,  -9,
        -12,  -3,   8,  10, 13,   3,  -7, -15,
        -14, -18,  -7,  -1,  4,  -9, -15, -27,
        -23,  -9, -23,  -5, -9, -16,  -5, -17
    };
    private static final int[] MG_ROOK = {
         32,  42,  32,  51, 63,  9,  31,  43,
         27,  32,  58,  62, 80, 67,  26,  44,
         -5,  19,  26,  36, 17, 45,  61,  16,
        -24, -11,   7,  26, 24, 35,  -8, -20,
        -36, -26, -12,  -1,  9, -7,   6, -23,
        -45, -25, -16, -17,  3,  0,  -5, -33,
        -44, -16, -20,  -9, -1, 11,  -6, -71,
        -19, -13,   1,  17, 16,  7, -37, -26
    };
    private static final int[] EG_ROOK = {
        13, 10, 18, 15, 12,  12,   8,   5,
        11, 13, 13, 11, -3,   3,   8,   3,
         7,  7,  7,  5,  4,  -3,  -5,  -3,
         4,  3, 13,  1,  2,   1,  -1,   2,
         3,  5,  8,  4, -5,  -6,  -8, -11,
        -4,  0, -5, -1, -7, -12,  -8, -16,
        -6, -6,  0,  2, -9,  -9, -11,  -3,
        -9,  2,  3, -1, -5, -13,   4, -20
    };
    private static final int[] MG_QUEEN = {
        -28,   0,  29,  12,  59,  44,  43,  45,
        -24, -39,  -5,   1, -16,  57,  28,  54,
        -13, -17,   7,   8,  29,  56,  47,  57,
        -27, -27, -16, -16,  -1,  17,  -2,   1,
         -9, -26,  -9, -10,  -2,  -4,   3,  -3,
        -14,   2, -11,  -2,  -5,   2,  14,   5,
        -35,  -8,  11,   2,   8,  15,  -3,   1,
         -1, -18,  -9,  10, -15, -25, -31, -50
    };
    private static final int[] EG_QUEEN = {
         -9,  22,  22,  27,  27,  19,  10,  20,
        -17,  20,  32,  41,  58,  25,  30,   0,
        -20,   6,   9,  49,  47,  35,  19,   9,
          3,  22,  24,  45,  57,  40,  57,  36,
        -18,  28,  19,  47,  31,  34,  39,  23,
        -16, -27,  15,   6,   9,  17,  10,   5,
        -22, -23, -30, -16, -16, -23, -36, -32,
        -33, -28, -22, -43,  -5, -32, -20, -41
    };
    private static final int[] MG_KING = {
        -65,  23,  16, -15, -56, -34,   2,  13,
         29,  -1, -20,  -7,  -8,  -4, -38, -29,
         -9,  24,   2, -16, -20,   6,  22, -22,
        -17, -20, -12, -27, -30, -25, -14, -36,
        -49,  -1, -27, -39, -46, -44, -33, -51,
        -14, -14, -22, -46, -44, -30, -15, -27,
          1,   7,  -8, -64, -43, -16,   9,   8,
        -15,  36,  12, -54,   8, -28,  24,  14
    };
    private static final int[] EG_KING = {
        -74, -35, -18, -18, -11,  15,   4, -17,
        -12,  17,  14,  17,  17,  38,  23,  11,
         10,  17,  23,  15,  20,  45,  44,  13,
         -8,  22,  24,  27,  26,  33,  26,   3,
        -18,  -4,  21,  24,  27,  23,   9, -11,
        -19,  -3,  11,  21,  23,  16,   7,  -9,
        -27, -11,   4,  13,  14,   4,  -5, -17,
        -53, -34, -21, -11, -28, -14, -24, -43
    };

    private static final int[][] MG_PST = {null, MG_PAWN, MG_KNIGHT, MG_BISHOP, MG_ROOK, MG_QUEEN, MG_KING};
    private static final int[][] EG_PST = {null, EG_PAWN, EG_KNIGHT, EG_BISHOP, EG_ROOK, EG_QUEEN, EG_KING};

    private static final long[][] ZOBRIST = new long[13][64];
    private static final long Z_SIDE;
    static {
        Random r = new Random(0x5EEDBEEF12345678L);
        for (int p = 0; p < 13; p++) for (int s = 0; s < 64; s++) ZOBRIST[p][s] = r.nextLong();
        Z_SIDE = r.nextLong();
    }

    public static final class Line {
        public final int pvIndex;
        public final int depth;
        public final int scoreCp;
        public final boolean isMate;
        public final int mateIn;
        public final long nodes;
        public final long nps;
        public final List<String> uciMoves;

        public Line(int pvIndex, int depth, int scoreCp, boolean isMate, int mateIn, long nodes, long nps, List<String> uciMoves) {
            this.pvIndex = pvIndex;
            this.depth = depth;
            this.scoreCp = scoreCp;
            this.isMate = isMate;
            this.mateIn = mateIn;
            this.nodes = nodes;
            this.nps = nps;
            this.uciMoves = uciMoves;
        }
    }

    public interface Callback {
        void onUpdate(List<Line> lines, int depth, long nodes, long nps, boolean finished);
    }

    private static final int TT_SIZE = 1 << 18; // 262k entries (~4MB)
    private static final int TT_MASK = TT_SIZE - 1;
    private final long[] ttKey = new long[TT_SIZE];
    private final int[] ttScore = new int[TT_SIZE];
    private final byte[] ttDepth = new byte[TT_SIZE];
    private final byte[] ttFlag = new byte[TT_SIZE]; // 0=empty,1=exact,2=alpha,3=beta
    private final int[] ttMove = new int[TT_SIZE];
    private final int[][] killers = new int[64][2];
    private final int[][] history = new int[64][64];

    private long nodes;
    private long startMs;
    private long deadlineMs;
    private AtomicBoolean stopFlag;

    public void search(String fen, int maxDepth, int maxTimeMs, int multiPv, AtomicBoolean stop, Callback cb) {
        ChessBoardModel pos = ChessBoardModel.fromFen(fen);
        if (pos == null) return;
        this.stopFlag = stop;
        this.nodes = 0;
        this.startMs = System.currentTimeMillis();
        this.deadlineMs = maxTimeMs > 0 ? (startMs + maxTimeMs) : Long.MAX_VALUE;
        Arrays.fill(ttFlag, (byte) 0);
        for (int[] row : killers) Arrays.fill(row, 0);
        for (int[] row : history) Arrays.fill(row, 0);

        int[] rootMoves = new int[256];
        int nMoves = pos.generateLegalMoves(rootMoves, false);
        if (nMoves == 0) {
            int score = pos.inCheck(pos.whiteToMove) ? -MATE_SCORE : 0;
            boolean mate = pos.inCheck(pos.whiteToMove);
            cb.onUpdate(Collections.singletonList(new Line(1, 0, score, mate, 0, 0, 0, Collections.<String>emptyList())), 0, 0, 0, true);
            return;
        }
        int pvCount = Math.max(1, Math.min(multiPv, nMoves));
        int depthLimit = Math.max(1, Math.min(maxDepth, 9));

        List<Line> lastLines = new ArrayList<>();
        for (int d = 1; d <= depthLimit; d++) {
            if (shouldStop() && d > 1) break;
            List<int[]> scored = new ArrayList<>(nMoves);
            for (int i = 0; i < nMoves; i++) {
                if (shouldStop() && d > 1) break;
                int mv = rootMoves[i];
                int undo = pos.makeMove(mv);
                int score = -negamax(pos, d - 1, -INF, INF, 1, true);
                pos.unmakeMove(mv, undo);
                scored.add(new int[]{mv, score});
            }
            if (shouldStop() && d > 1) break;
            Collections.sort(scored, new Comparator<int[]>() {
                @Override
                public int compare(int[] a, int[] b) {
                    return Integer.compare(b[1], a[1]);
                }
            });
            for (int i = 0; i < scored.size(); i++) rootMoves[i] = scored.get(i)[0];

            long elapsed = Math.max(1L, System.currentTimeMillis() - startMs);
            long nps = (nodes * 1000L) / elapsed;
            List<Line> lines = new ArrayList<>(pvCount);
            for (int i = 0; i < pvCount; i++) {
                int mv = scored.get(i)[0];
                int sc = scored.get(i)[1];
                boolean isMate = Math.abs(sc) >= MATE_SCORE - 100;
                int mateIn = 0;
                if (isMate) {
                    int plies = MATE_SCORE - Math.abs(sc);
                    mateIn = (plies + 1) / 2;
                    if (sc < 0) mateIn = -mateIn;
                }
                List<String> pv = new ArrayList<>();
                pv.add(ChessBoardModel.toUci(mv));
                int undo = pos.makeMove(mv);
                extractPv(pos, pv, Math.min(6, d));
                pos.unmakeMove(mv, undo);
                lines.add(new Line(i + 1, d, sc, isMate, mateIn, nodes, nps, pv));
            }
            lastLines = lines;
            cb.onUpdate(lines, d, nodes, nps, false);
        }
        long elapsed = Math.max(1L, System.currentTimeMillis() - startMs);
        cb.onUpdate(lastLines, lastLines.isEmpty() ? 0 : lastLines.get(0).depth, nodes, (nodes * 1000L) / elapsed, true);
    }

    private void extractPv(ChessBoardModel pos, List<String> out, int maxLen) {
        if (maxLen <= 0) return;
        long key = hash(pos);
        int idx = (int) (key & TT_MASK);
        if (ttFlag[idx] == 0 || ttKey[idx] != key) return;
        int mv = ttMove[idx];
        if (mv == 0) return;
        int[] buf = new int[256];
        int n = pos.generateLegalMoves(buf, false);
        boolean legal = false;
        for (int i = 0; i < n; i++) if (buf[i] == mv) { legal = true; break; }
        if (!legal) return;
        out.add(ChessBoardModel.toUci(mv));
        int undo = pos.makeMove(mv);
        extractPv(pos, out, maxLen - 1);
        pos.unmakeMove(mv, undo);
    }

    private boolean shouldStop() {
        if (stopFlag != null && stopFlag.get()) return true;
        return (nodes & 2047) == 0 && System.currentTimeMillis() >= deadlineMs;
    }

    private int negamax(ChessBoardModel pos, int depth, int alpha, int beta, int ply, boolean allowNull) {
        nodes++;
        if (shouldStop()) return 0;

        int origAlpha = alpha;
        long key = hash(pos);
        int idx = (int) (key & TT_MASK);
        int ttBest = 0;
        if (ttFlag[idx] != 0 && ttKey[idx] == key) {
            ttBest = ttMove[idx];
            if (ttDepth[idx] >= depth) {
                int s = ttScore[idx];
                if (ttFlag[idx] == 1) return s;
                if (ttFlag[idx] == 2 && s <= alpha) return alpha;
                if (ttFlag[idx] == 3 && s >= beta) return beta;
            }
        }

        boolean inChk = pos.inCheck(pos.whiteToMove);
        if (inChk) depth++;
        if (depth <= 0) return quiesce(pos, alpha, beta);

        if (allowNull && !inChk && depth >= 3 && hasNonPawnMaterial(pos, pos.whiteToMove)) {
            int savedEp = pos.epSquare;
            pos.epSquare = -1;
            pos.whiteToMove = !pos.whiteToMove;
            int ns = -negamax(pos, depth - 3, -beta, -beta + 1, ply + 1, false);
            pos.whiteToMove = !pos.whiteToMove;
            pos.epSquare = savedEp;
            if (shouldStop()) return 0;
            if (ns >= beta) return beta;
        }

        int[] moves = new int[256];
        int n = pos.generateLegalMoves(moves, false);
        if (n == 0) {
            return inChk ? (-MATE_SCORE + ply) : 0;
        }

        int[] scores = new int[n];
        for (int i = 0; i < n; i++) scores[i] = scoreMove(pos, moves[i], ttBest, ply);

        int bestMove = moves[0];
        int bestScore = -INF;
        for (int i = 0; i < n; i++) {
            pickBest(moves, scores, i, n);
            int mv = moves[i];
            int undo = pos.makeMove(mv);
            int sc;
            if (i == 0) {
                sc = -negamax(pos, depth - 1, -beta, -alpha, ply + 1, true);
            } else {
                sc = -negamax(pos, depth - 1, -alpha - 1, -alpha, ply + 1, true);
                if (sc > alpha && sc < beta) {
                    sc = -negamax(pos, depth - 1, -beta, -alpha, ply + 1, true);
                }
            }
            pos.unmakeMove(mv, undo);
            if (shouldStop()) return 0;
            if (sc > bestScore) {
                bestScore = sc;
                bestMove = mv;
                if (sc > alpha) {
                    alpha = sc;
                    if (alpha >= beta) {
                        if (ChessBoardModel.flags(mv) == 0 && ply < 64) {
                            killers[ply][1] = killers[ply][0];
                            killers[ply][0] = mv;
                            history[ChessBoardModel.from(mv)][ChessBoardModel.to(mv)] += depth * depth;
                        }
                        break;
                    }
                }
            }
        }

        ttKey[idx] = key;
        ttScore[idx] = bestScore;
        ttDepth[idx] = (byte) depth;
        ttMove[idx] = bestMove;
        if (bestScore <= origAlpha) ttFlag[idx] = 2;
        else if (bestScore >= beta) ttFlag[idx] = 3;
        else ttFlag[idx] = 1;
        return bestScore;
    }

    private int quiesce(ChessBoardModel pos, int alpha, int beta) {
        nodes++;
        if (shouldStop()) return 0;
        int stand = eval(pos);
        if (stand >= beta) return beta;
        if (stand > alpha) alpha = stand;
        int[] moves = new int[128];
        int n = pos.generateLegalMoves(moves, true);
        int[] scores = new int[n];
        for (int i = 0; i < n; i++) scores[i] = scoreMove(pos, moves[i], 0, 63);
        for (int i = 0; i < n; i++) {
            pickBest(moves, scores, i, n);
            int mv = moves[i];
            int undo = pos.makeMove(mv);
            int sc = -quiesce(pos, -beta, -alpha);
            pos.unmakeMove(mv, undo);
            if (sc >= beta) return beta;
            if (sc > alpha) alpha = sc;
        }
        return alpha;
    }

    private int scoreMove(ChessBoardModel pos, int mv, int ttBest, int ply) {
        if (mv == ttBest) return 10000000;
        int fl = ChessBoardModel.flags(mv);
        int pr = ChessBoardModel.promo(mv);
        int fr = ChessBoardModel.from(mv);
        int to = ChessBoardModel.to(mv);
        if (fl == 4 || fl == 1) {
            int vic = fl == 1 ? 1 : Math.abs(pos.board[to]);
            int att = Math.abs(pos.board[fr]);
            return 1000000 + vic * 100 - att;
        }
        if (pr != 0) return 900000 + pr * 100;
        if (ply < 64) {
            if (mv == killers[ply][0]) return 800000;
            if (mv == killers[ply][1]) return 700000;
        }
        return history[fr][to];
    }

    private static void pickBest(int[] moves, int[] scores, int start, int n) {
        int best = start;
        for (int j = start + 1; j < n; j++) {
            if (scores[j] > scores[best]) best = j;
        }
        if (best != start) {
            int tm = moves[start]; moves[start] = moves[best]; moves[best] = tm;
            int ts = scores[start]; scores[start] = scores[best]; scores[best] = ts;
        }
    }

    private static boolean hasNonPawnMaterial(ChessBoardModel pos, boolean white) {
        for (int i = 0; i < 64; i++) {
            int p = pos.board[i];
            if ((white && p >= 2 && p <= 5) || (!white && p <= -2 && p >= -5)) return true;
        }
        return false;
    }

    private static long hash(ChessBoardModel pos) {
        long h = pos.whiteToMove ? Z_SIDE : 0L;
        for (int s = 0; s < 64; s++) {
            int p = pos.board[s];
            if (p != 0) h ^= ZOBRIST[p + 6][s];
        }
        return h;
    }

    public static int eval(ChessBoardModel pos) {
        int mgW = 0, mgB = 0, egW = 0, egB = 0, phase = 0;
        int wb = 0, bb = 0;
        for (int sq = 0; sq < 64; sq++) {
            int p = pos.board[sq];
            if (p == 0) continue;
            int abs = Math.abs(p);
            int r = sq >>> 3, f = sq & 7;
            phase += PHASE_INC[abs];
            if (p > 0) {
                int pi = ((7 - r) << 3) | f;
                mgW += MG_VAL[abs] + MG_PST[abs][pi];
                egW += EG_VAL[abs] + EG_PST[abs][pi];
                if (abs == 3) wb++;
            } else {
                int pi = (r << 3) | f;
                mgB += MG_VAL[abs] + MG_PST[abs][pi];
                egB += EG_VAL[abs] + EG_PST[abs][pi];
                if (abs == 3) bb++;
            }
        }
        if (wb >= 2) { mgW += 30; egW += 50; }
        if (bb >= 2) { mgB += 30; egB += 50; }
        int mgScore = mgW - mgB;
        int egScore = egW - egB;
        int mgPhase = Math.min(24, phase);
        int egPhase = 24 - mgPhase;
        int score = (mgScore * mgPhase + egScore * egPhase) / 24;
        return pos.whiteToMove ? score : -score;
    }
}
