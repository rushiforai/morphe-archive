package dev.hyzor.extension.chesscom.gamereview;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BoardUtilTest {
    private static final String START =
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    @Test
    public void parsesAndReformatsPlacement() {
        char[] board = BoardUtil.parseBoard(START);
        assertEquals(64, board.length);
        assertEquals('r', board[0]);
        assertEquals('K', board[60]);
        assertEquals(BoardUtil.placement(START), BoardUtil.placement(board));
    }

    @Test
    public void appliesSimplePawnMove() {
        char[] board = BoardUtil.parseBoard(START);
        assertEquals('.', BoardUtil.apply(board, "e2e4"));
        assertEquals('.', board[BoardUtil.square("e2", 0)]);
        assertEquals('P', board[BoardUtil.square("e4", 0)]);
        assertEquals("e2e4", BoardUtil.coordinate(BoardUtil.parseBoard(START), board));
    }

    @Test
    public void normalisesCastlingToKingTarget() {
        String fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";
        assertEquals("e1g1", BoardUtil.normalizeCastling(BoardUtil.parseBoard(fen), "e1h1"));
        assertEquals("e1c1", BoardUtil.normalizeCastling(BoardUtil.parseBoard(fen), "e1a1"));
    }
}
