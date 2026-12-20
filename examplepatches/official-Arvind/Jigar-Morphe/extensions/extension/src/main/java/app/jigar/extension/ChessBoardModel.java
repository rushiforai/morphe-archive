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
import java.util.List;

/**
 * Compact, dependency-free chess board, FEN parser, and legal move generator
 * used by the inbuilt fallback engine and HUD move formatter.
 *
 * Squares: 0..63 where 0 = a1, 7 = h1, 56 = a8, 63 = h8.
 * Pieces: 0 = empty, 1..6 = W P,N,B,R,Q,K; -1..-6 = B P,N,B,R,Q,K.
 */
public final class ChessBoardModel {
    public static final int EMPTY = 0;
    public static final int PAWN = 1, KNIGHT = 2, BISHOP = 3, ROOK = 4, QUEEN = 5, KING = 6;
    public static final int CASTLE_WK = 1, CASTLE_WQ = 2, CASTLE_BK = 4, CASTLE_BQ = 8;

    public final int[] board = new int[64];
    public boolean whiteToMove = true;
    public int castling = 0;
    public int epSquare = -1;
    public int halfMove = 0;
    public int fullMove = 1;
    public int wkSq = 4, bkSq = 60;

    private static final int[] KNIGHT_D = {-17, -15, -10, -6, 6, 10, 15, 17};
    private static final int[] KING_D = {-9, -8, -7, -1, 1, 7, 8, 9};
    private static final int[] BISHOP_F = {-1, 1, -1, 1};
    private static final int[] BISHOP_R = {-1, -1, 1, 1};
    private static final int[] ROOK_F = {-1, 1, 0, 0};
    private static final int[] ROOK_R = {0, 0, -1, 1};

    /** Encoded move: from(6) | to(6<<6) | promo(3<<12) | flags(3<<15). flag: 1=ep, 2=castle, 4=capture */
    public static int packMove(int from, int to, int promo, int flags) {
        return (from & 63) | ((to & 63) << 6) | ((promo & 7) << 12) | ((flags & 7) << 15);
    }
    public static int from(int m) { return m & 63; }
    public static int to(int m) { return (m >>> 6) & 63; }
    public static int promo(int m) { return (m >>> 12) & 7; }
    public static int flags(int m) { return (m >>> 15) & 7; }

    public static String sqName(int sq) {
        if (sq < 0 || sq > 63) return "";
        return "" + (char) ('a' + (sq & 7)) + (char) ('1' + (sq >>> 3));
    }

    public static int parseSq(String s, int offset) {
        if (s == null || s.length() < offset + 2) return -1;
        int f = s.charAt(offset) - 'a';
        int r = s.charAt(offset + 1) - '1';
        if (f < 0 || f > 7 || r < 0 || r > 7) return -1;
        return (r << 3) | f;
    }

    public static String toUci(int m) {
        if (m == 0) return "";
        String s = sqName(from(m)) + sqName(to(m));
        int p = promo(m);
        if (p == KNIGHT) s += "n";
        else if (p == BISHOP) s += "b";
        else if (p == ROOK) s += "r";
        else if (p == QUEEN) s += "q";
        return s;
    }

    public static ChessBoardModel fromFen(String fen) {
        ChessBoardModel m = new ChessBoardModel();
        if (fen == null || fen.trim().isEmpty()) return null;
        String[] parts = fen.trim().split("\\s+");
        if (parts.length < 1) return null;
        String[] ranks = parts[0].split("/");
        if (ranks.length != 8) return null;
        for (int r = 7; r >= 0; r--) {
            String row = ranks[7 - r];
            int f = 0;
            for (int i = 0; i < row.length() && f < 8; i++) {
                char c = row.charAt(i);
                if (c >= '1' && c <= '8') {
                    f += (c - '0');
                } else {
                    int p = charToPiece(c);
                    if (p == 0) return null;
                    int sq = (r << 3) | f;
                    m.board[sq] = p;
                    if (p == KING) m.wkSq = sq;
                    else if (p == -KING) m.bkSq = sq;
                    f++;
                }
            }
            if (f != 8) return null;
        }
        m.whiteToMove = parts.length < 2 || parts[1].equals("w");
        m.castling = 0;
        if (parts.length >= 3) {
            String cs = parts[2];
            if (cs.indexOf('K') >= 0) m.castling |= CASTLE_WK;
            if (cs.indexOf('Q') >= 0) m.castling |= CASTLE_WQ;
            if (cs.indexOf('k') >= 0) m.castling |= CASTLE_BK;
            if (cs.indexOf('q') >= 0) m.castling |= CASTLE_BQ;
        }
        m.epSquare = (parts.length >= 4 && !parts[3].equals("-")) ? parseSq(parts[3], 0) : -1;
        if (parts.length >= 5) {
            try { m.halfMove = Integer.parseInt(parts[4]); } catch (Throwable ignored) {}
        }
        if (parts.length >= 6) {
            try { m.fullMove = Integer.parseInt(parts[5]); } catch (Throwable ignored) {}
        }
        return m;
    }

    public static int charToPiece(char c) {
        switch (c) {
            case 'P': return PAWN; case 'N': return KNIGHT; case 'B': return BISHOP;
            case 'R': return ROOK; case 'Q': return QUEEN; case 'K': return KING;
            case 'p': return -PAWN; case 'n': return -KNIGHT; case 'b': return -BISHOP;
            case 'r': return -ROOK; case 'q': return -QUEEN; case 'k': return -KING;
            default: return 0;
        }
    }

    public static boolean isWhiteToMove(String fen) {
        if (fen == null) return true;
        String[] p = fen.trim().split("\\s+");
        return p.length < 2 || "w".equals(p[1]);
    }

    public ChessBoardModel copy() {
        ChessBoardModel c = new ChessBoardModel();
        System.arraycopy(board, 0, c.board, 0, 64);
        c.whiteToMove = whiteToMove;
        c.castling = castling;
        c.epSquare = epSquare;
        c.halfMove = halfMove;
        c.fullMove = fullMove;
        c.wkSq = wkSq;
        c.bkSq = bkSq;
        return c;
    }

    public boolean isSquareAttacked(int sq, boolean byWhite) {
        int r = sq >>> 3, f = sq & 7;
        int enemyP = byWhite ? PAWN : -PAWN;
        int pr = byWhite ? r - 1 : r + 1;
        if (pr >= 0 && pr <= 7) {
            if (f > 0 && board[(pr << 3) | (f - 1)] == enemyP) return true;
            if (f < 7 && board[(pr << 3) | (f + 1)] == enemyP) return true;
        }
        int enemyN = byWhite ? KNIGHT : -KNIGHT;
        for (int d : KNIGHT_D) {
            int t = sq + d;
            if (t < 0 || t > 63) continue;
            if (Math.abs((t & 7) - f) > 2 || Math.abs((t >>> 3) - r) > 2) continue;
            if (board[t] == enemyN) return true;
        }
        int enemyK = byWhite ? KING : -KING;
        for (int d : KING_D) {
            int t = sq + d;
            if (t < 0 || t > 63) continue;
            if (Math.abs((t & 7) - f) <= 1 && Math.abs((t >>> 3) - r) <= 1 && board[t] == enemyK) return true;
        }
        int enemyB = byWhite ? BISHOP : -BISHOP;
        int enemyQ = byWhite ? QUEEN : -QUEEN;
        for (int i = 0; i < 4; i++) {
            int cf = f + BISHOP_F[i], cr = r + BISHOP_R[i];
            while (cf >= 0 && cf < 8 && cr >= 0 && cr < 8) {
                int p = board[(cr << 3) | cf];
                if (p != 0) {
                    if (p == enemyB || p == enemyQ) return true;
                    break;
                }
                cf += BISHOP_F[i]; cr += BISHOP_R[i];
            }
        }
        int enemyR = byWhite ? ROOK : -ROOK;
        for (int i = 0; i < 4; i++) {
            int cf = f + ROOK_F[i], cr = r + ROOK_R[i];
            while (cf >= 0 && cf < 8 && cr >= 0 && cr < 8) {
                int p = board[(cr << 3) | cf];
                if (p != 0) {
                    if (p == enemyR || p == enemyQ) return true;
                    break;
                }
                cf += ROOK_F[i]; cr += ROOK_R[i];
            }
        }
        return false;
    }

    public boolean inCheck(boolean white) {
        return isSquareAttacked(white ? wkSq : bkSq, !white);
    }

    public int makeMove(int m) {
        int fr = from(m), to = to(m), pr = promo(m), fl = flags(m);
        int piece = board[fr];
        int captured = board[to];
        int undo = (captured + 8) | ((castling & 15) << 4) | ((epSquare + 1) << 8) | ((halfMove & 127) << 15);
        board[fr] = 0;
        if (fl == 1) {
            int capSq = whiteToMove ? to - 8 : to + 8;
            board[capSq] = 0;
        }
        board[to] = pr != 0 ? (whiteToMove ? pr : -pr) : piece;
        if (piece == KING) {
            wkSq = to;
            castling &= ~(CASTLE_WK | CASTLE_WQ);
            if (fl == 2) {
                if (to == 6) { board[7] = 0; board[5] = ROOK; }
                else if (to == 2) { board[0] = 0; board[3] = ROOK; }
            }
        } else if (piece == -KING) {
            bkSq = to;
            castling &= ~(CASTLE_BK | CASTLE_BQ);
            if (fl == 2) {
                if (to == 62) { board[63] = 0; board[61] = -ROOK; }
                else if (to == 58) { board[56] = 0; board[59] = -ROOK; }
            }
        }
        if (fr == 0 || to == 0) castling &= ~CASTLE_WQ;
        if (fr == 7 || to == 7) castling &= ~CASTLE_WK;
        if (fr == 56 || to == 56) castling &= ~CASTLE_BQ;
        if (fr == 63 || to == 63) castling &= ~CASTLE_BK;

        epSquare = -1;
        if ((piece == PAWN || piece == -PAWN) && Math.abs(to - fr) == 16) {
            epSquare = (fr + to) >>> 1;
        }
        halfMove = (piece == PAWN || piece == -PAWN || captured != 0 || fl == 1) ? 0 : (halfMove + 1);
        if (!whiteToMove) fullMove++;
        whiteToMove = !whiteToMove;
        return undo;
    }

    public void unmakeMove(int m, int undo) {
        whiteToMove = !whiteToMove;
        if (!whiteToMove) fullMove--;
        int fr = from(m), to = to(m), pr = promo(m), fl = flags(m);
        int captured = (undo & 15) - 8;
        castling = (undo >>> 4) & 15;
        epSquare = ((undo >>> 8) & 127) - 1;
        halfMove = (undo >>> 15) & 127;
        int moved = pr != 0 ? (whiteToMove ? PAWN : -PAWN) : board[to];
        board[fr] = moved;
        board[to] = captured;
        if (fl == 1) {
            int capSq = whiteToMove ? to - 8 : to + 8;
            board[capSq] = whiteToMove ? -PAWN : PAWN;
        } else if (fl == 2) {
            if (to == 6) { board[5] = 0; board[7] = ROOK; }
            else if (to == 2) { board[3] = 0; board[0] = ROOK; }
            else if (to == 62) { board[61] = 0; board[63] = -ROOK; }
            else if (to == 58) { board[59] = 0; board[56] = -ROOK; }
        }
        if (moved == KING) wkSq = fr;
        else if (moved == -KING) bkSq = fr;
    }

    public int generateLegalMoves(int[] out, boolean capturesOnly) {
        int[] pseudo = new int[256];
        int n = generatePseudo(pseudo, capturesOnly);
        int legal = 0;
        boolean side = whiteToMove;
        for (int i = 0; i < n; i++) {
            int mv = pseudo[i];
            int undo = makeMove(mv);
            if (!inCheck(side)) out[legal++] = mv;
            unmakeMove(mv, undo);
        }
        return legal;
    }

    private int generatePseudo(int[] out, boolean capturesOnly) {
        int n = 0;
        boolean w = whiteToMove;
        for (int sq = 0; sq < 64; sq++) {
            int p = board[sq];
            if (p == 0 || (w && p < 0) || (!w && p > 0)) continue;
            int abs = Math.abs(p);
            int r = sq >>> 3, f = sq & 7;
            if (abs == PAWN) {
                int dir = w ? 8 : -8;
                int startR = w ? 1 : 6;
                int promoR = w ? 6 : 1;
                int one = sq + dir;
                if (!capturesOnly && one >= 0 && one < 64 && board[one] == 0) {
                    if (r == promoR) {
                        out[n++] = packMove(sq, one, QUEEN, 0);
                        out[n++] = packMove(sq, one, ROOK, 0);
                        out[n++] = packMove(sq, one, BISHOP, 0);
                        out[n++] = packMove(sq, one, KNIGHT, 0);
                    } else {
                        out[n++] = packMove(sq, one, 0, 0);
                        int two = one + dir;
                        if (r == startR && board[two] == 0) out[n++] = packMove(sq, two, 0, 0);
                    }
                }
                for (int df = -1; df <= 1; df += 2) {
                    int nf = f + df;
                    if (nf < 0 || nf > 7) continue;
                    int cap = one + df;
                    if (cap < 0 || cap > 63) continue;
                    int cp = board[cap];
                    if (cp != 0 && ((w && cp < 0) || (!w && cp > 0))) {
                        if (r == promoR) {
                            out[n++] = packMove(sq, cap, QUEEN, 4);
                            out[n++] = packMove(sq, cap, ROOK, 4);
                            out[n++] = packMove(sq, cap, BISHOP, 4);
                            out[n++] = packMove(sq, cap, KNIGHT, 4);
                        } else {
                            out[n++] = packMove(sq, cap, 0, 4);
                        }
                    } else if (cap == epSquare) {
                        out[n++] = packMove(sq, cap, 0, 1);
                    }
                }
            } else if (abs == KNIGHT) {
                for (int d : KNIGHT_D) {
                    int t = sq + d;
                    if (t < 0 || t > 63) continue;
                    if (Math.abs((t & 7) - f) > 2 || Math.abs((t >>> 3) - r) > 2) continue;
                    int tp = board[t];
                    if (tp == 0) { if (!capturesOnly) out[n++] = packMove(sq, t, 0, 0); }
                    else if ((w && tp < 0) || (!w && tp > 0)) out[n++] = packMove(sq, t, 0, 4);
                }
            } else if (abs == BISHOP || abs == ROOK || abs == QUEEN) {
                if (abs == BISHOP || abs == QUEEN) {
                    for (int i = 0; i < 4; i++) n = addSliders(out, n, sq, f, r, BISHOP_F[i], BISHOP_R[i], w, capturesOnly);
                }
                if (abs == ROOK || abs == QUEEN) {
                    for (int i = 0; i < 4; i++) n = addSliders(out, n, sq, f, r, ROOK_F[i], ROOK_R[i], w, capturesOnly);
                }
            } else if (abs == KING) {
                for (int d : KING_D) {
                    int t = sq + d;
                    if (t < 0 || t > 63) continue;
                    if (Math.abs((t & 7) - f) > 1 || Math.abs((t >>> 3) - r) > 1) continue;
                    int tp = board[t];
                    if (tp == 0) { if (!capturesOnly) out[n++] = packMove(sq, t, 0, 0); }
                    else if ((w && tp < 0) || (!w && tp > 0)) out[n++] = packMove(sq, t, 0, 4);
                }
                if (!capturesOnly) {
                    if (w && sq == 4 && !inCheck(true)) {
                        if ((castling & CASTLE_WK) != 0 && board[5] == 0 && board[6] == 0 && board[7] == ROOK
                                && !isSquareAttacked(5, false) && !isSquareAttacked(6, false))
                            out[n++] = packMove(4, 6, 0, 2);
                        if ((castling & CASTLE_WQ) != 0 && board[3] == 0 && board[2] == 0 && board[1] == 0 && board[0] == ROOK
                                && !isSquareAttacked(3, false) && !isSquareAttacked(2, false))
                            out[n++] = packMove(4, 2, 0, 2);
                    } else if (!w && sq == 60 && !inCheck(false)) {
                        if ((castling & CASTLE_BK) != 0 && board[61] == 0 && board[62] == 0 && board[63] == -ROOK
                                && !isSquareAttacked(61, true) && !isSquareAttacked(62, true))
                            out[n++] = packMove(60, 62, 0, 2);
                        if ((castling & CASTLE_BQ) != 0 && board[59] == 0 && board[58] == 0 && board[57] == 0 && board[56] == -ROOK
                                && !isSquareAttacked(59, true) && !isSquareAttacked(58, true))
                            out[n++] = packMove(60, 58, 0, 2);
                    }
                }
            }
        }
        return n;
    }

    private int addSliders(int[] out, int n, int sq, int f, int r, int df, int dr, boolean w, boolean capturesOnly) {
        int cf = f + df, cr = r + dr;
        while (cf >= 0 && cf < 8 && cr >= 0 && cr < 8) {
            int t = (cr << 3) | cf;
            int tp = board[t];
            if (tp == 0) {
                if (!capturesOnly) out[n++] = packMove(sq, t, 0, 0);
            } else {
                if ((w && tp < 0) || (!w && tp > 0)) out[n++] = packMove(sq, t, 0, 4);
                break;
            }
            cf += df; cr += dr;
        }
        return n;
    }

    /** Formats a UCI move (e.g. "e2e4", "g1f3") cleanly for HUD display (e.g. "e4", "Nf3"). */
    public String formatUciShort(String uci) {
        if (uci == null || uci.length() < 4) return uci == null ? "" : uci;
        int fr = parseSq(uci, 0), to = parseSq(uci, 2);
        if (fr < 0 || to < 0) return uci;
        int p = Math.abs(board[fr]);
        boolean cap = board[to] != 0 || (p == PAWN && to == epSquare);
        if (p == KING && Math.abs((to & 7) - (fr & 7)) == 2) return (to & 7) == 6 ? "O-O" : "O-O-O";
        StringBuilder sb = new StringBuilder();
        if (p == KNIGHT) sb.append('N');
        else if (p == BISHOP) sb.append('B');
        else if (p == ROOK) sb.append('R');
        else if (p == QUEEN) sb.append('Q');
        else if (p == KING) sb.append('K');
        else if (cap) sb.append((char) ('a' + (fr & 7)));
        if (cap) sb.append('x');
        sb.append(sqName(to));
        if (uci.length() >= 5) sb.append('=').append(Character.toUpperCase(uci.charAt(4)));
        return sb.toString();
    }

    public List<String> legalMovesUci() {
        int[] buf = new int[256];
        int n = generateLegalMoves(buf, false);
        List<String> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) list.add(toUci(buf[i]));
        return list;
    }
}
