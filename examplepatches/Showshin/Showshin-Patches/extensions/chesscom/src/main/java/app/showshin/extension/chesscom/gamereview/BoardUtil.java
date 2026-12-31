/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.showshin.extension.chesscom.gamereview;

/**
 * Minimal, allocation-light board model used by the game review.
 *
 * It does NOT generate moves or check legality: it only applies the game's own moves, to
 * normalise castling notation before it is sent to Stockfish and to cross-check positions.
 *
 * Squares are indexed 0..63 with 0 = a8 and 63 = h1 (FEN order).
 */
public final class BoardUtil {

    private BoardUtil() {}

    /** Expand the piece-placement field of a FEN into a 64 char array ('.' = empty). */
    public static char[] parseBoard(String fen) {
        char[] b = new char[64];
        java.util.Arrays.fill(b, '.');
        if (fen == null) return b;
        int sp = fen.indexOf(' ');
        String placement = sp >= 0 ? fen.substring(0, sp) : fen;
        int idx = 0;
        for (int i = 0; i < placement.length() && idx < 64; i++) {
            char c = placement.charAt(i);
            if (c == '/') continue;
            if (c >= '1' && c <= '8') {
                idx += c - '0';
            } else {
                b[idx++] = c;
            }
        }
        return b;
    }

    /** Piece placement field only. */
    public static String placement(String fen) {
        if (fen == null) return null;
        int sp = fen.indexOf(' ');
        return sp >= 0 ? fen.substring(0, sp) : fen;
    }

    public static String placement(char[] b) {
        StringBuilder sb = new StringBuilder(72);
        for (int r = 0; r < 8; r++) {
            int empty = 0;
            for (int f = 0; f < 8; f++) {
                char c = b[r * 8 + f];
                if (c == '.') {
                    empty++;
                } else {
                    if (empty > 0) { sb.append(empty); empty = 0; }
                    sb.append(c);
                }
            }
            if (empty > 0) sb.append(empty);
            if (r < 7) sb.append('/');
        }
        return sb.toString();
    }

    public static int square(String uci, int offset) {
        if (uci == null || uci.length() < offset + 2) return -1;
        int file = uci.charAt(offset) - 'a';
        int rank = uci.charAt(offset + 1) - '1';
        if (file < 0 || file > 7 || rank < 0 || rank > 7) return -1;
        return (7 - rank) * 8 + file;
    }

    public static String squareName(int sq) {
        return "" + (char) ('a' + (sq % 8)) + (char) ('1' + (7 - sq / 8));
    }

    /**
     * Convert "king takes own rook" castling notation (e1h1 / e1a1) into standard notation
     * (e1g1 / e1c1). Stockfish 19 terminates on illegal moves, so this must be done before a
     * move list is sent to the engine.
     */
    public static String normalizeCastling(char[] b, String uci) {
        if (uci == null || uci.length() < 4) return uci;
        int from = square(uci, 0);
        int to = square(uci, 2);
        if (from < 0 || to < 0) return uci;
        char p = b[from];
        if (p != 'K' && p != 'k') return uci;
        char ownRook = p == 'K' ? 'R' : 'r';
        if (b[to] == ownRook && from / 8 == to / 8) {
            int fromFile = from % 8;
            int toFile = to % 8;
            int dest = (from / 8) * 8 + (toFile > fromFile ? 6 : 2);
            return squareName(from) + squareName(dest);
        }
        return uci;
    }

    /**
     * Apply a legal UCI move in place.
     *
     * @return the captured piece ('.' if none)
     */
    public static char apply(char[] b, String uci) {
        int from = square(uci, 0);
        int to = square(uci, 2);
        if (from < 0 || to < 0) return '.';
        char p = b[from];
        if (p == '.') return '.';
        char captured = b[to];

        boolean white = Character.isUpperCase(p);
        char lower = Character.toLowerCase(p);

        // Castling written as king-takes-rook
        if (lower == 'k' && captured == (white ? 'R' : 'r')) {
            int row = from / 8;
            boolean kingSide = (to % 8) > (from % 8);
            b[from] = '.';
            b[to] = '.';
            b[row * 8 + (kingSide ? 6 : 2)] = p;
            b[row * 8 + (kingSide ? 5 : 3)] = white ? 'R' : 'r';
            return '.';
        }

        // Standard castling (king moves two files)
        if (lower == 'k' && Math.abs((to % 8) - (from % 8)) == 2 && from / 8 == to / 8) {
            int row = from / 8;
            boolean kingSide = (to % 8) > (from % 8);
            int rookFrom = row * 8 + (kingSide ? 7 : 0);
            int rookTo = row * 8 + (kingSide ? 5 : 3);
            b[rookTo] = b[rookFrom];
            b[rookFrom] = '.';
        }

        // En passant: pawn moves diagonally onto an empty square
        if (lower == 'p' && (from % 8) != (to % 8) && captured == '.') {
            int capSq = (from / 8) * 8 + (to % 8);
            captured = b[capSq];
            b[capSq] = '.';
        }

        b[to] = p;
        b[from] = '.';

        // Promotion
        if (uci.length() >= 5 && lower == 'p') {
            char promo = uci.charAt(4);
            b[to] = white ? Character.toUpperCase(promo) : Character.toLowerCase(promo);
        }
        return captured;
    }

    /** Piece value in pawns, kings and empty squares zero. */
    public static int pieceValue(char c) {
        switch (Character.toLowerCase(c)) {
            case 'p': return 1;
            case 'n':
            case 'b': return 3;
            case 'r': return 5;
            case 'q': return 9;
            default: return 0;
        }
    }

    /** Does the move land on the square where the opponent just captured? */
    public static boolean isRecapture(String prevMove, boolean prevWasCapture, String move) {
        if (!prevWasCapture || prevMove == null || move == null) return false;
        if (prevMove.length() < 4 || move.length() < 4) return false;
        return prevMove.regionMatches(2, move, 2, 2);
    }

    // Does a piece at `from` attack the square `to`? Sliders need a clear path.
    public static boolean attacks(char[] b, int from, int to) {
        char p = b[from];
        if (p == '.' || from == to) return false;
        int fr = from / 8, ff = from % 8, tr = to / 8, tf = to % 8;
        int dr = tr - fr, df = tf - ff;
        boolean white = Character.isUpperCase(p);
        switch (Character.toLowerCase(p)) {
            case 'p':
                return Math.abs(df) == 1 && dr == (white ? -1 : 1);
            case 'n':
                return (Math.abs(dr) == 2 && Math.abs(df) == 1) || (Math.abs(dr) == 1 && Math.abs(df) == 2);
            case 'k':
                return Math.max(Math.abs(dr), Math.abs(df)) == 1;
            case 'b':
                return Math.abs(dr) == Math.abs(df) && clear(b, from, to);
            case 'r':
                return (dr == 0 || df == 0) && clear(b, from, to);
            case 'q':
                return (dr == 0 || df == 0 || Math.abs(dr) == Math.abs(df)) && clear(b, from, to);
            default:
                return false;
        }
    }

    private static boolean clear(char[] b, int from, int to) {
        int fr = from / 8, ff = from % 8, tr = to / 8, tf = to % 8;
        int dr = Integer.signum(tr - fr), df = Integer.signum(tf - ff);
        int r = fr + dr, f = ff + df;
        while (r != tr || f != tf) {
            if (b[r * 8 + f] != '.') return false;
            r += dr;
            f += df;
        }
        return true;
    }

    /** Does the given side attack this square? */
    public static boolean attacked(char[] b, int square, boolean byWhite) {
        if (b == null || square < 0 || square >= 64) return false;
        for (int from = 0; from < 64; from++) {
            char p = b[from];
            if (p == '.' || Character.isUpperCase(p) != byWhite) continue;
            if (attacks(b, from, square)) return true;
        }
        return false;
    }

    /** The cheapest piece of the given side that can legally take on the square, or -1. */
    private static int cheapestAttacker(char[] b, int square, boolean byWhite) {
        int best = -1, bestValue = Integer.MAX_VALUE;
        char victim = b[square];
        for (int from = 0; from < 64; from++) {
            char p = b[from];
            if (p == '.' || Character.isUpperCase(p) != byWhite) continue;
            if (!attacks(b, from, square)) continue;
            // King is always tried last (value 100), never 0.
            int value = Character.toLowerCase(p) == 'k' ? 100 : pieceValue(p);
            if (value >= bestValue) continue;
            // Reject pinned captures, king-into-check, and captures that fail to resolve check.
            b[from] = '.';
            b[square] = p;
            boolean illegal = givesCheck(b, !byWhite);
            b[from] = p;
            b[square] = victim;
            if (illegal) continue;
            bestValue = value;
            best = from;
        }
        return best;
    }

    /**
     * Static exchange evaluation: what the given side wins by starting captures on the square,
     * both sides taking with their cheapest piece and either side free to stop. 0 or more.
     */
    public static int see(char[] b, int square, boolean byWhite) {
        return see(b, square, byWhite, 0);
    }

    private static int see(char[] b, int square, boolean byWhite, int depth) {
        if (depth > 16) return 0;
        char victim = b[square];
        if (victim == '.') return 0;
        int attacker = cheapestAttacker(b, square, byWhite);
        if (attacker < 0) return 0;
        char[] next = b.clone();
        char p = next[attacker];
        next[attacker] = '.';
        next[square] = p;
        int gain = pieceValue(victim) - see(next, square, !byWhite, depth + 1);
        return Math.max(0, gain);
    }

    /**
     * The mover's non-pawn pieces that the opponent can win by capturing them, SEE 2 or more.
     * A piece already like that before the move is not a sacrifice: it was not offered now.
     */
    private static boolean[] enPrise(char[] b, boolean ownerWhite) {
        boolean[] out = new boolean[64];
        for (int square = 0; square < 64; square++) {
            char p = b[square];
            if (p == '.' || p == 'p' || p == 'P') continue;
            if (Character.isUpperCase(p) != ownerWhite) continue;
            if (see(b, square, !ownerWhite) >= 2) out[square] = true;
        }
        return out;
    }

    /** Whether the played move offers material (>= 2 pawns net SEE). */
    public static boolean isSacrifice(char[] before, boolean moverWhite, String played) {
        return isSacrifice(before, null, moverWhite, played);
    }

    /**
     * Whether the played move offers material: after it there is a non-pawn piece of the mover's
     * that the opponent wins material by taking (net SEE minus captured piece and promotion gain
     * >= 2 pawns) that either became newly en prise or was attacked on the opponent's previous
     * move and deliberately left hanging as a counter-sacrifice (without retreating or saving an
     * equal-or-larger threatened piece). Rejects promotions and already-trapped doomed pieces.
     *
     * @param before     board before the played move (not modified)
     * @param beforeOpp  board before the opponent's previous move, or null
     * @param moverWhite side that played the move
     * @param played     the played move, in UCI
     */
    public static boolean isSacrifice(char[] before, char[] beforeOpp, boolean moverWhite, String played) {
        if (before == null || played == null || played.length() < 4 || played.length() >= 5) return false;
        int from = square(played, 0);
        int to = square(played, 2);
        if (from < 0 || to < 0) return false;
        boolean[] was = enPrise(before, moverWhite);
        boolean[] wasBeforeOpp = beforeOpp != null ? enPrise(beforeOpp, moverWhite) : null;
        char[] after = before.clone();
        char captured = apply(after, played);
        int gained = captured == '.' ? 0 : pieceValue(captured);

        boolean[] now = enPrise(after, moverWhite);
        boolean retreat = isRetreat(before, after, moverWhite, played);
        boolean movedWasTrapped = isPieceTrapped(before, from, moverWhite);
        int maxSavedVal = 0;
        if (wasBeforeOpp != null && !retreat) {
            for (int s = 0; s < 64; s++) {
                if (!was[s]) continue;
                int v = pieceValue(before[s]);
                boolean saved = (s == from)
                    ? see(after, to, !moverWhite) == 0
                    : (before[s] == after[s] && !now[s]);
                if (saved && v > maxSavedVal) maxSavedVal = v;
            }
        }

        for (int s = 0; s < 64; s++) {
            if (!now[s]) continue;
            int netSac = see(after, s, !moverWhite) - gained;
            if (netSac < 2) continue;
            if (s == to && movedWasTrapped) continue;
            if (!was[s]) return true;
            // Counter-sacrifice: opponent just attacked this piece last ply and we leave it hanging.
            if (wasBeforeOpp != null && !wasBeforeOpp[s] && before[s] == after[s] && s != to
                && !retreat && maxSavedVal < pieceValue(after[s])
                && !isPieceTrapped(before, s, moverWhite)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True when the non-pawn, non-king piece at {@code sq} is en prise (SEE >= 2) and has no
     * legal escape square where it is safe (or captures a piece of at least equal value).
     */
    public static boolean isPieceTrapped(char[] b, int sq, boolean ownerWhite) {
        if (b == null || sq < 0 || sq >= 64) return false;
        char p = b[sq];
        char lo = Character.toLowerCase(p);
        if (p == '.' || lo == 'p' || lo == 'k' || Character.isUpperCase(p) != ownerWhite) return false;
        if (see(b, sq, !ownerWhite) < 2) return false;
        int myVal = pieceValue(p);
        int r = sq / 8, f = sq % 8;
        char[] scratch = b.clone();
        if (lo == 'n') {
            for (int[] d : KNIGHT_DELTAS) {
                int nr = r + d[0], nf = f + d[1];
                if (nr < 0 || nr > 7 || nf < 0 || nf > 7) continue;
                if (canEscapeTo(scratch, sq, nr * 8 + nf, ownerWhite, myVal)) return false;
            }
            return true;
        }
        int[][] dirs = lo == 'b' ? BISHOP_DIRS : (lo == 'r' ? ROOK_DIRS : QUEEN_DIRS);
        for (int[] d : dirs) {
            int nr = r + d[0], nf = f + d[1];
            while (nr >= 0 && nr <= 7 && nf >= 0 && nf <= 7) {
                int to = nr * 8 + nf;
                char t = scratch[to];
                if (t != '.' && Character.isUpperCase(t) == ownerWhite) break;
                if (canEscapeTo(scratch, sq, to, ownerWhite, myVal)) return false;
                if (t != '.') break;
                nr += d[0];
                nf += d[1];
            }
        }
        return true;
    }

    private static boolean canEscapeTo(char[] b, int from, int to, boolean ownerWhite, int myVal) {
        char p = b[from], t = b[to];
        if (t != '.' && Character.isUpperCase(t) == ownerWhite) return false;
        b[from] = '.';
        b[to] = p;
        boolean escapes = !givesCheck(b, !ownerWhite)
            && (see(b, to, !ownerWhite) == 0 || pieceValue(t) >= myVal);
        b[from] = p;
        b[to] = t;
        return escapes;
    }

    /**
     * True when the engine's PV after {@code played} is just a short tactical trade rather than
     * a sustained sacrifice: checks up to 4 plies of {@code lineAfter} ({@code downThroughout}).
     * Declined sacrifices (ply 0 not a capture) return false; mid-exchange mover recaptures on odd
     * plies are allowed only when the opponent immediately drops the mover back down >= 2 pawns.
     */
    public static boolean isPvShortTrade(char[] before, boolean moverWhite, String played,
                                         java.util.List<String> lineAfter) {
        if (before == null || played == null || lineAfter == null || lineAfter.size() < 2) return false;
        int mat0 = materialDiff(before, moverWhite);
        char[] cur = before.clone();
        apply(cur, played);
        String opp0 = lineAfter.get(0);
        if (opp0 == null || opp0.length() < 4) return false;
        if (apply(cur, opp0) == '.') return false; // Sacrifice declined.

        int maxPlies = Math.min(lineAfter.size(), 4);
        int[] diffs = new int[maxPlies];
        diffs[0] = materialDiff(cur, moverWhite) - mat0;
        int playedCount = 1;
        for (int k = 1; k < maxPlies; k++) {
            String mv = lineAfter.get(k);
            if (mv == null || mv.length() < 4) break;
            apply(cur, mv);
            diffs[playedCount++] = materialDiff(cur, moverWhite) - mat0;
        }
        if (playedCount < 2) return false;
        if (diffs[playedCount - 1] > -2) return true;
        for (int k = 1; k < playedCount; k++) {
            if (diffs[k] > -2) {
                boolean midExchange = (k % 2 == 1) && (k + 1 < playedCount) && diffs[k + 1] <= -2;
                if (!midExchange) return true;
            }
        }
        return false;
    }

    private static int materialDiff(char[] b, boolean whitePov) {
        int diff = 0;
        for (int i = 0; i < 64; i++) {
            char c = b[i];
            if (c == '.') continue;
            int v = pieceValue(c);
            diff += Character.isUpperCase(c) ? v : -v;
        }
        return whitePov ? diff : -diff;
    }

    /** True when {@code played} captures an undefended non-pawn piece (free hanging material). */
    public static boolean isFreePieceCapture(char[] before, boolean moverWhite, String played) {
        if (before == null || played == null || played.length() < 4) return false;
        int to = square(played, 2);
        if (to < 0) return false;
        char victim = before[to];
        if (victim == '.' || Character.isUpperCase(victim) == moverWhite) return false;
        return pieceValue(victim) >= 3 && !attacked(before, to, !moverWhite);
    }

    /** True when {@code played} simply captures an undefended piece the opponent just moved there. */
    public static boolean isTrivialHangCapture(char[] before, String prevMove, boolean prevWasCapture,
                                               boolean moverWhite, String played) {
        if (before == null || prevWasCapture || prevMove == null || played == null) return false;
        if (prevMove.length() < 4 || played.length() < 4) return false;
        if (!prevMove.regionMatches(2, played, 2, 2)) return false;
        int to = square(played, 2);
        if (to < 0) return false;
        char victim = before[to];
        if (victim == '.' || Character.isUpperCase(victim) == moverWhite) return false;
        return !attacked(before, to, !moverWhite);
    }

    /** Does the mover's move leave the opponent's king attacked? */
    public static boolean givesCheck(char[] b, boolean moverWhite) {
        char king = moverWhite ? 'k' : 'K';
        for (int square = 0; square < 64; square++) {
            if (b[square] == king) return attacked(b, square, moverWhite);
        }
        return false;
    }

    private static final int[][] KNIGHT_DELTAS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };
    private static final int[][] BISHOP_DIRS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
    private static final int[][] ROOK_DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final int[][] QUEEN_DIRS = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    /**
     * True when {@code playedUci} is the sole legal move in {@code board}/{@code fen}.
     * Castling cannot be the only second move because the rook along the empty castling squares
     * always has a legal move too; promotions always have 4 piece choices so are never forced.
     */
    public static boolean isForcedMove(char[] board, String fen, String playedUci) {
        if (board == null || playedUci == null || playedUci.length() < 4 || playedUci.length() >= 5) {
            return false;
        }
        int playedFrom = square(playedUci, 0);
        int playedTo = square(playedUci, 2);
        if (playedFrom < 0 || playedTo < 0) return false;
        boolean white = fen != null ? fen.indexOf(" b ") < 0 : Character.isUpperCase(board[playedFrom]);
        return countLegalMovesCap(board, fen, white, 2) == 1;
    }

    /**
     * Counts legal moves for {@code white} up to {@code cap} (ignoring castling, which is illegal
     * in check and never the sole second move when not in check). Exact for all in-check positions.
     */
    public static int countLegalMovesCap(char[] board, String fen, boolean white, int cap) {
        if (board == null || cap <= 0) return 0;
        int epSq = -1;
        if (fen != null) {
            String[] parts = fen.trim().split(" +");
            if (parts.length >= 4 && parts[3].length() == 2) epSq = square(parts[3], 0);
        }
        char[] scratch = board.clone();
        int count = 0;
        for (int from = 0; from < 64; from++) {
            char p = scratch[from];
            if (p == '.' || Character.isUpperCase(p) != white) continue;
            int r = from / 8, f = from % 8;
            char lo = Character.toLowerCase(p);
            if (lo == 'p') {
                int dir = white ? -1 : 1;
                int nr = r + dir;
                if (nr < 0 || nr > 7) continue;
                int add = (nr == 0 || nr == 7) ? 4 : 1;
                int fwd = nr * 8 + f;
                if (scratch[fwd] == '.') {
                    if (isLegalMove(scratch, white, from, fwd, -1)) {
                        count += add;
                        if (count >= cap) return count;
                    }
                    if ((white && r == 6) || (!white && r == 1)) {
                        int fwd2 = (r + 2 * dir) * 8 + f;
                        if (scratch[fwd2] == '.' && isLegalMove(scratch, white, from, fwd2, -1)) {
                            if (++count >= cap) return count;
                        }
                    }
                }
                for (int df = -1; df <= 1; df += 2) {
                    int nf = f + df;
                    if (nf < 0 || nf > 7) continue;
                    int to = nr * 8 + nf;
                    char t = scratch[to];
                    if (t != '.' && Character.isUpperCase(t) != white) {
                        if (isLegalMove(scratch, white, from, to, -1)) {
                            count += add;
                            if (count >= cap) return count;
                        }
                    } else if (to == epSq && epSq >= 0) {
                        int capSq = r * 8 + nf;
                        if (scratch[capSq] == (white ? 'p' : 'P') && isLegalMove(scratch, white, from, to, capSq)) {
                            if (++count >= cap) return count;
                        }
                    }
                }
            } else if (lo == 'n' || lo == 'k') {
                int[][] deltas = lo == 'n' ? KNIGHT_DELTAS : QUEEN_DIRS;
                for (int[] d : deltas) {
                    int nr = r + d[0], nf = f + d[1];
                    if (nr < 0 || nr > 7 || nf < 0 || nf > 7) continue;
                    int to = nr * 8 + nf;
                    char t = scratch[to];
                    if (t != '.' && Character.isUpperCase(t) == white) continue;
                    if (isLegalMove(scratch, white, from, to, -1)) {
                        if (++count >= cap) return count;
                    }
                }
            } else {
                int[][] dirs = lo == 'b' ? BISHOP_DIRS : (lo == 'r' ? ROOK_DIRS : QUEEN_DIRS);
                for (int[] d : dirs) {
                    int nr = r + d[0], nf = f + d[1];
                    while (nr >= 0 && nr <= 7 && nf >= 0 && nf <= 7) {
                        int to = nr * 8 + nf;
                        char t = scratch[to];
                        if (t != '.' && Character.isUpperCase(t) == white) break;
                        if (isLegalMove(scratch, white, from, to, -1)) {
                            if (++count >= cap) return count;
                        }
                        if (t != '.') break;
                        nr += d[0];
                        nf += d[1];
                    }
                }
            }
        }
        return count;
    }

    private static boolean isLegalMove(char[] b, boolean white, int from, int to, int epCapSq) {
        char p = b[from], cap = b[to], epCap = epCapSq >= 0 ? b[epCapSq] : '.';
        b[from] = '.';
        b[to] = p;
        if (epCapSq >= 0) b[epCapSq] = '.';
        boolean legal = !givesCheck(b, !white);
        b[from] = p;
        b[to] = cap;
        if (epCapSq >= 0) b[epCapSq] = epCap;
        return legal;
    }

    /** True when the moved piece was already en prise and simply moved to safety without checking. */
    public static boolean isRetreat(char[] before, char[] after, boolean moverWhite, String uci) {
        if (before == null || after == null || uci == null || uci.length() < 4) return false;
        int from = square(uci, 0), to = square(uci, 2);
        if (from < 0 || to < 0) return false;
        return see(before, from, !moverWhite) >= 1
            && see(after, to, !moverWhite) == 0
            && !givesCheck(after, moverWhite);
    }

    /**
     * Counts distinct non-pawn enemy targets newly threatened after {@code uci}: checks, pieces
     * attacked by a cheaper moved piece, or pieces whose SEE for the mover rises to at least 2.
     */
    public static int countNewForkTargets(char[] before, char[] after, boolean moverWhite, String uci) {
        if (before == null || after == null || uci == null || uci.length() < 4) return 0;
        int to = square(uci, 2);
        if (to < 0) return 0;
        int movedVal = pieceValue(after[to]);
        int count = 0;
        for (int s = 0; s < 64; s++) {
            char p = after[s];
            if (p == '.' || Character.isUpperCase(p) == moverWhite) continue;
            char lo = Character.toLowerCase(p);
            if (lo == 'p') continue;
            if (lo == 'k') {
                if (attacked(after, s, moverWhite) && !attacked(before, s, moverWhite)) count++;
            } else {
                if (!attacked(after, s, moverWhite)) continue;
                boolean wasAtt = before[s] == p && attacked(before, s, moverWhite);
                int sa = see(after, s, moverWhite);
                int sb = before[s] == p ? see(before, s, moverWhite) : 0;
                if ((sa >= 2 && sa > sb) || (!wasAtt && pieceValue(p) > movedVal && attacks(after, to, s))) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Flips side to move in a FEN (clears en-passant square) for a null-move threat probe. */
    public static String flipSideFen(String fen) {
        if (fen == null) return null;
        String[] parts = fen.trim().split(" +");
        if (parts.length < 2) return null;
        parts[1] = "w".equals(parts[1]) ? "b" : "w";
        if (parts.length >= 4) parts[3] = "-";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    /** Builds a legal FEN after applying {@code uci} on {@code fen} (updates placement, side and castling). */
    public static String fenAfterMove(String fen, String uci) {
        if (fen == null || uci == null || uci.length() < 4) return null;
        String[] parts = fen.trim().split(" +");
        if (parts.length < 2) return null;
        char[] board = parseBoard(fen);
        int from = square(uci, 0), to = square(uci, 2);
        if (from < 0 || to < 0) return null;
        apply(board, uci);
        String side = "w".equals(parts[1]) ? "b" : "w";
        String castling = parts.length > 2 ? parts[2] : "-";
        if (!"-".equals(castling)) {
            if (from == 60 || to == 60) castling = castling.replace("K", "").replace("Q", "");
            if (from == 63 || to == 63) castling = castling.replace("K", "");
            if (from == 56 || to == 56) castling = castling.replace("Q", "");
            if (from == 4 || to == 4) castling = castling.replace("k", "").replace("q", "");
            if (from == 7 || to == 7) castling = castling.replace("k", "");
            if (from == 0 || to == 0) castling = castling.replace("q", "");
            if (castling.isEmpty()) castling = "-";
        }
        int full = 1;
        if (parts.length > 5) {
            try { full = Integer.parseInt(parts[5]); } catch (NumberFormatException ignored) {}
        }
        if ("w".equals(side)) full++;
        return placement(board) + " " + side + " " + castling + " - 0 " + full;
    }

    /**
     * Up to two legal greedy captures by the opponent on distinct squares that differ from
     * {@code oppBest}'s destination, where the opponent appears to win net material (SEE >= 1)
     * and the target was newly offered or directly supported by {@code played}.
     */
    public static java.util.List<String> candidateBaitCaptures(
            char[] before, char[] after, boolean moverWhite, String played, char captured, String oppBest) {
        java.util.List<String> out = new java.util.ArrayList<>(2);
        if (before == null || after == null || played == null || played.length() < 4) return out;
        int mvTo = square(played, 2);
        int oppBestTo = oppBest != null && oppBest.length() >= 4 ? square(oppBest, 2) : -1;
        int gained = captured == '.' ? 0 : pieceValue(captured);
        for (int target = 0; target < 64 && out.size() < 2; target++) {
            if (target == oppBestTo) continue;
            char tp = after[target];
            if (tp == '.' || Character.isUpperCase(tp) != moverWhite) continue;
            if (pieceValue(tp) - gained < 1) continue;
            if (see(after, target, !moverWhite) < 1) continue;
            boolean wasEnPrise = before[target] == tp && see(before, target, !moverWhite) >= 1;
            if (wasEnPrise && target != mvTo && !attacks(after, mvTo, target)) continue;
            // Find the cheapest legal opponent piece that can capture on `target`.
            int bestFrom = -1, bestVal = Integer.MAX_VALUE;
            for (int from = 0; from < 64; from++) {
                char ap = after[from];
                if (ap == '.' || Character.isUpperCase(ap) == moverWhite) continue;
                if (!attacks(after, from, target)) continue;
                int v = pieceValue(ap);
                if (Character.toLowerCase(ap) == 'k') v = 100;
                if (v >= bestVal) continue;
                String uci = squareName(from) + squareName(target);
                if (Character.toLowerCase(ap) == 'p' && (target / 8 == 0 || target / 8 == 7)) uci += "q";
                char[] test = after.clone();
                apply(test, uci);
                if (givesCheck(test, moverWhite)) continue; // Illegal (pinned or king into check).
                bestVal = v;
                bestFrom = from;
            }
            if (bestFrom >= 0) {
                String uci = squareName(bestFrom) + squareName(target);
                if (Character.toLowerCase(after[bestFrom]) == 'p' && (target / 8 == 0 || target / 8 == 7)) uci += "q";
                out.add(uci);
            }
        }
        return out;
    }

    /**
     * The UCI move between two consecutive boards, for app versions whose move converter was
     * renamed. Castling is the king moving two files; promotions keep the new piece's letter.
     */
    public static String coordinate(char[] before, char[] after) {
        if (before == null || after == null) return null;
        // Castling: the king ends two files away on the same rank. chess.com's LAN is
        // "king takes own rook" (e1h1 / e1a1); normalizeCastling converts it for Stockfish.
        for (int from = 0; from < 64; from++) {
            char king = before[from];
            if (king != 'K' && king != 'k') continue;
            for (int to = 0; to < 64; to++) {
                if (after[to] != king || from / 8 != to / 8) continue;
                int fileDelta = (to % 8) - (from % 8);
                if (Math.abs(fileDelta) != 2) continue;
                int rookFile = fileDelta > 0 ? 7 : 0;
                return squareName(from) + squareName((from / 8) * 8 + rookFile);
            }
        }
        // Normal, capture, en passant or promotion: one piece lands on a changed square.
        for (int to = 0; to < 64; to++) {
            char mover = after[to];
            if (mover == '.' || mover == before[to]) continue;
            char lower = Character.toLowerCase(mover);
            for (int from = 0; from < 64; from++) {
                char piece = before[from];
                if (piece == '.' || after[from] != '.') continue;
                // An en passant capture removes the opponent's pawn from another square as
                // well; it must not be taken for the mover's own square (that would name the
                // move from the captured pawn's square, which the app cannot replay).
                if (Character.isUpperCase(piece) != Character.isUpperCase(mover)) continue;
                char lowerPiece = Character.toLowerCase(piece);
                boolean samePiece = lowerPiece == lower;
                boolean promotion = lowerPiece == 'p' && lower != 'p' && (to / 8 == 0 || to / 8 == 7);
                if (!samePiece && !promotion) continue;
                String move = squareName(from) + squareName(to);
                if (promotion) move += lower;
                return move;
            }
        }
        return null;
    }
}
