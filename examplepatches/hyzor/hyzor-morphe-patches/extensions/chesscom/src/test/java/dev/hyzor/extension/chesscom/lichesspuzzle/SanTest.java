package dev.hyzor.extension.chesscom.lichesspuzzle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class SanTest {
    private static final String START =
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    @Test
    public void convertsUciOpeningToNumberedSan() {
        assertEquals("1. e4 e5 2. Nf3 Nc6", San.movetext(START, "e2e4 e7e5 g1f3 b8c6"));
    }

    @Test
    public void convertsSanBackToUci() {
        List<String> moves = San.uci(START, Arrays.asList("e4", "e5", "Nf3", "Nc6"));
        assertEquals(Arrays.asList("e2e4", "e7e5", "g1f3", "b8c6"), moves);
    }

    @Test
    public void illegalMoveProducesNull() {
        assertNull(San.movetext(START, "e2e5"));
    }

    @Test
    public void detectsCheckmateAndStalemate() {
        String fool = "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3";
        assertTrue(San.checkmate(fool));
        assertFalse(San.stalemate(fool));
        String stalemate = "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1";
        assertTrue(San.stalemate(stalemate));
        assertFalse(San.checkmate(stalemate));
    }

    @Test
    public void loneKingsAreInsufficientMaterial() {
        assertTrue(San.insufficientMaterial("8/8/4k3/8/8/4K3/8/8 w - - 0 1"));
        assertFalse(San.insufficientMaterial(START));
    }
}
