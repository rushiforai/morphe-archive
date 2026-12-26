package app.noam.extension.chesscom.lichesspuzzle;

import java.util.HashMap;
import java.util.Map;

/**
 * Lichess's puzzle themes, grouped and named as on its site. A group is its title, then each theme
 * as the packs and as Lichess name it. A theme's bit in the puzzle database is its place here, so
 * in another order the puzzles would have to be downloaded again.
 */
final class Themes {
    static final String[][] GROUPS = {
        {"Phases",
            "opening", "Opening", "middlegame", "Middlegame", "endgame", "Endgame",
            "rookEndgame", "Rook endgame", "bishopEndgame", "Bishop endgame", "pawnEndgame", "Pawn endgame",
            "knightEndgame", "Knight endgame", "queenEndgame", "Queen endgame", "queenRookEndgame", "Queen and Rook"},
        {"Motifs",
            "advancedPawn", "Advanced pawn", "attackingF2F7", "Attacking f2 or f7",
            "capturingDefender", "Capture the defender", "discoveredAttack", "Discovered attack",
            "doubleCheck", "Double check", "exposedKing", "Exposed king", "fork", "Fork",
            "hangingPiece", "Hanging piece", "kingsideAttack", "Kingside attack", "pin", "Pin",
            "queensideAttack", "Queenside attack", "sacrifice", "Sacrifice", "skewer", "Skewer",
            "trappedPiece", "Trapped piece"},
        {"Advanced",
            "attraction", "Attraction", "clearance", "Clearance", "collinearMove", "Collinear move",
            "discoveredCheck", "Discovered check", "defensiveMove", "Defensive move", "deflection", "Deflection",
            "interference", "Interference", "intermezzo", "Intermezzo", "quietMove", "Quiet move",
            "xRayAttack", "X-Ray attack", "zugzwang", "Zugzwang"},
        {"Mates",
            "mate", "Checkmate", "mateIn1", "Mate in 1", "mateIn2", "Mate in 2", "mateIn3", "Mate in 3",
            "mateIn4", "Mate in 4", "mateIn5", "Mate in 5 or more"},
        {"Mate patterns",
            "anastasiaMate", "Anastasia's mate", "arabianMate", "Arabian mate", "backRankMate", "Back rank mate",
            "balestraMate", "Balestra mate", "blindSwineMate", "Blind Swine mate", "bodenMate", "Boden's mate",
            "cornerMate", "Corner mate", "doubleBishopMate", "Double bishop mate", "dovetailMate", "Dovetail mate",
            "epauletteMate", "Epaulette mate", "hookMate", "Hook mate", "killBoxMate", "Kill box mate",
            "pillsburysMate", "Pillsbury's mate", "morphysMate", "Morphy's mate", "operaMate", "Opera mate",
            "swallowstailMate", "Swallow's tail mate", "triangleMate", "Triangle mate",
            "vukovicMate", "Vuković mate", "smotheredMate", "Smothered mate"},
        {"Special moves",
            "castling", "Castling", "enPassant", "En passant", "promotion", "Promotion",
            "underPromotion", "Underpromotion"},
    };

    private static final Map<String, Long> BITS = new HashMap<>();
    private static final Map<String, String> TITLES = new HashMap<>();

    static {
        long bit = 1;
        for (String[] group : GROUPS) {
            for (int i = 1; i < group.length; i += 2) {
                BITS.put(group[i], bit);
                TITLES.put(group[i], group[i + 1]);
                bit <<= 1;
            }
        }
    }

    private Themes() {}

    /** The bits of a puzzle's themes, separated by spaces in the packs; the ones not listed here have none. */
    static long bits(String themes) {
        long bits = 0;
        for (String theme : themes.split(" ")) {
            Long bit = BITS.get(theme);
            if (bit != null) bits |= bit;
        }
        return bits;
    }

    /** A theme as Lichess shows it, or null if it is none of them. */
    static String title(String theme) {
        return TITLES.get(theme);
    }
}
