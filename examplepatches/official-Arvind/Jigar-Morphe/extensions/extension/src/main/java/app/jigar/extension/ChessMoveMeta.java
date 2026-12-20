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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure-Java helper for inbuilt Chess.com Stockfish suite:
 * - Compact opening book (ECO + opening name) keyed by FEN placement + side to move
 * - Move quality / blunder classification from expected-points loss (Chess.com style)
 * - In-game move tracker & PGN exporter from live FEN transitions
 */
public final class ChessMoveMeta {

    public static final class MoveBadge {
        public final String symbol;
        public final String label;
        public final int color;
        public final int cpLoss;

        public MoveBadge(String symbol, String label, int color, int cpLoss) {
            this.symbol = symbol;
            this.label = label;
            this.color = color;
            this.cpLoss = cpLoss;
        }
    }

    private static final Map<String, String> BOOK = new HashMap<>();
    static {
        put("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b", "B00 King's Pawn Opening");
        put("rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b", "A40 Queen's Pawn Opening");
        put("rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b", "A10 English Opening");
        put("rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R b", "A04 Réti Opening");
        put("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w", "C20 Open Game");
        put("rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b", "C40 King's Knight Opening");
        put("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w", "C44 King's Knight (Nc6)");
        put("r1bqkbnr/pppp1ppp/2n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R b", "C60 Ruy Lopez");
        put("r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b", "C50 Italian Game");
        put("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w", "C55 Two Knights Defense");
        put("r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w", "C53 Giuoco Piano");
        put("r1bqkbnr/pppp1ppp/2n5/4p3/3PP3/5N2/PPP2PPP/RNBQKB1R b", "C45 Scotch Game");
        put("rnbqkb1r/pppp1ppp/5n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w", "C42 Petrov Defense");
        put("rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w", "B20 Sicilian Defense");
        put("rnbqkbnr/pp1ppppp/8/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R b", "B27 Sicilian (Nf3)");
        put("rnbqkbnr/pp2pppp/3p4/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w", "B50 Sicilian (d6)");
        put("rnbqkb1r/pp2pppp/3p1n2/8/3NP3/8/PPP2PPP/RNBQKB1R w", "B56 Sicilian Open");
        put("rnbqkb1r/1p2pppp/p2p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R w", "B90 Sicilian Najdorf");
        put("rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w", "C00 French Defense");
        put("rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR w", "B10 Caro-Kann Defense");
        put("rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w", "B01 Scandinavian Defense");
        put("rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w", "D00 Queen's Pawn Game");
        put("rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b", "D06 Queen's Gambit");
        put("rnbqkbnr/ppp2ppp/4p3/3p4/2PP4/8/PP2PPPP/RNBQKBNR w", "D30 Queen's Gambit Declined");
        put("rnbqkbnr/pp2pppp/2p5/3p4/2PP4/8/PP2PPPP/RNBQKBNR w", "D10 Slav Defense");
        put("rnbqkbnr/ppp1pppp/8/3p4/3P1B2/8/PPP1PPPP/RN1QKBNR b", "D02 London System");
        put("rnbqkb1r/pppppppp/5n2/8/3P4/8/PPP1PPPP/RNBQKBNR w", "A45 Indian Defense");
        put("rnbqkb1r/pppppp1p/5np1/8/2PP4/8/PP2PPPP/RNBQKBNR w", "E60 King's Indian Defense");
        put("rnbqk2r/pppp1ppp/4pn2/8/1bPP4/2N5/PP2PPPP/R1BQKBNR w", "E20 Nimzo-Indian Defense");
        put("rnbqkb1r/ppp2ppp/4pn2/3p4/2PP4/5N2/PP2PPPP/RNBQKB1R w", "D37 QGD (Nf3)");
        put("rnbqkbnr/ppp1pppp/3p4/8/4P3/8/PPPP1PPP/RNBQKBNR w", "B07 Pirc Defense");
        put("rnbqkbnr/pppppp1p/6p1/8/4P3/8/PPPP1PPP/RNBQKBNR w", "B06 Modern Defense");
        put("rnbqkb1r/pppppppp/5n2/8/4P3/8/PPPP1PPP/RNBQKBNR w", "B02 Alekhine Defense");
        put("rnbqkbnr/pp1ppppp/8/2p5/4P3/2N5/PPPP1PPP/R1BQKBNR b", "B23 Closed Sicilian");
        put("rnbqkbnr/pppp1ppp/8/4p3/4P3/2N5/PPPP1PPP/R1BQKBNR b", "C25 Vienna Game");
        put("rnbqkbnr/pppp1ppp/8/4p3/4PP2/8/PPPP2PP/RNBQKBNR b", "C30 King's Gambit");
    }

    private static void put(String key, String name) {
        BOOK.put(key, name);
    }

    public static String lookupOpening(String fen) {
        if (fen == null || fen.isEmpty()) return null;
        String[] parts = fen.trim().split("\\s+");
        if (parts.length < 2) return null;
        return BOOK.get(parts[0] + " " + parts[1]);
    }

    /** Win probability curve matching Chess.com's sigmoid mapping from centipawns. */
    public static double winProb(int whiteCp) {
        return 50.0 + 50.0 * (2.0 / (1.0 + Math.exp(-0.00368208 * whiteCp)) - 1.0);
    }

    /**
     * Classifies the last move played by comparing the engine eval before (prevWhiteCp) and after (curWhiteCp).
     * {@code moverWasWhite} indicates which side just made the move leading into {@code curWhiteCp}.
     */
    public static MoveBadge classifyMove(int prevWhiteCp, int curWhiteCp, boolean moverWasWhite,
                                         String playedUci, String bestPrevUci) {
        if (playedUci != null && bestPrevUci != null && !playedUci.isEmpty() && playedUci.equalsIgnoreCase(bestPrevUci)) {
            return new MoveBadge("★", "Best", 0xFF81B64C, 0);
        }
        int cpLoss = moverWasWhite ? (prevWhiteCp - curWhiteCp) : (curWhiteCp - prevWhiteCp);
        if (cpLoss < 0) cpLoss = 0;

        double prevWp = moverWasWhite ? winProb(prevWhiteCp) : (100.0 - winProb(prevWhiteCp));
        double curWp = moverWasWhite ? winProb(curWhiteCp) : (100.0 - winProb(curWhiteCp));
        double wpLoss = Math.max(0.0, prevWp - curWp);

        if (wpLoss <= 2.0 && cpLoss <= 20) return new MoveBadge("✓", "Excellent", 0xFF96BC4B, cpLoss);
        if (wpLoss <= 5.0 && cpLoss <= 55) return new MoveBadge("!", "Good", 0xFF6FA36E, cpLoss);
        if (wpLoss <= 10.0) return new MoveBadge("?!", "Inaccuracy", 0xFFF7C631, cpLoss);
        if (wpLoss <= 20.0) return new MoveBadge("?", "Mistake", 0xFFE6912C, cpLoss);
        return new MoveBadge("??", "Blunder", 0xFFCA3431, cpLoss);
    }

    /**
     * Infers the UCI move played between two consecutive FENs by comparing board squares.
     * Handles normal moves, captures, castling, and promotions.
     */
    public static String inferMoveUci(String prevFen, String curFen) {
        if (prevFen == null || curFen == null || prevFen.equals(curFen)) return null;
        ChessBoardModel a = ChessBoardModel.fromFen(prevFen);
        ChessBoardModel b = ChessBoardModel.fromFen(curFen);
        if (a == null || b == null) return null;

        List<Integer> vacated = new ArrayList<>();
        List<Integer> occupied = new ArrayList<>();
        for (int sq = 0; sq < 64; sq++) {
            int pa = a.board[sq];
            int pb = b.board[sq];
            if (pa != pb) {
                if (pb == ChessBoardModel.EMPTY) vacated.add(sq);
                else occupied.add(sq);
            }
        }
        // Castling moves king + rook (2 vacated, 2 occupied)
        if (vacated.size() == 2 && occupied.size() == 2) {
            for (int v : vacated) {
                int pv = a.board[v];
                if (Math.abs(pv) == ChessBoardModel.KING) {
                    for (int o : occupied) {
                        if (b.board[o] == pv) {
                            return ChessBoardModel.sqName(v) + ChessBoardModel.sqName(o);
                        }
                    }
                }
            }
        }
        if (occupied.size() == 1 && !vacated.isEmpty()) {
            int to = occupied.get(0);
            int newPiece = b.board[to];
            int from = vacated.get(0);
            if (vacated.size() > 1) {
                for (int v : vacated) {
                    if (a.board[v] == newPiece) {
                        from = v;
                        break;
                    }
                }
            }
            String uci = ChessBoardModel.sqName(from) + ChessBoardModel.sqName(to);
            int oldPiece = a.board[from];
            if ((oldPiece == ChessBoardModel.PAWN && to >= 56 && newPiece != ChessBoardModel.PAWN)
                    || (oldPiece == -ChessBoardModel.PAWN && to <= 7 && newPiece != -ChessBoardModel.PAWN)) {
                int ap = Math.abs(newPiece);
                if (ap == ChessBoardModel.QUEEN) uci += "q";
                else if (ap == ChessBoardModel.ROOK) uci += "r";
                else if (ap == ChessBoardModel.BISHOP) uci += "b";
                else if (ap == ChessBoardModel.KNIGHT) uci += "n";
            }
            return uci;
        }
        return null;
    }

    /** Formats a tracked list of UCI moves (and optional starting FEN) into clean PGN text. */
    public static String buildPgn(String startFen, List<String> moves, String openingName) {
        StringBuilder sb = new StringBuilder();
        String date = new SimpleDateFormat("yyyy.MM.dd", Locale.US).format(new Date());
        sb.append("[Event \"Chess.com Live Analysis\"]\n");
        sb.append("[Site \"Chess.com\"]\n");
        sb.append("[Date \"").append(date).append("\"]\n");
        if (openingName != null && !openingName.isEmpty()) {
            sb.append("[Opening \"").append(openingName).append("\"]\n");
        }
        if (startFen != null && !startFen.startsWith("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR")) {
            sb.append("[SetUp \"1\"]\n");
            sb.append("[FEN \"").append(startFen).append("\"]\n");
        }
        sb.append("[Result \"*\"]\n\n");
        for (int i = 0; i < moves.size(); i++) {
            if (i % 2 == 0) {
                sb.append((i / 2) + 1).append(". ");
            }
            sb.append(moves.get(i)).append(" ");
        }
        sb.append("*");
        return sb.toString().trim();
    }

    private ChessMoveMeta() {}
}
