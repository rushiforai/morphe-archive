package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FlickTest {
    private final Flick flick = new Flick();

    @Test
    public void aFlickCountsOnceThePageMoves() {
        flick.down(100, 900);
        float dy = flick.up(110, 700, 72);
        assertEquals(-200f, dy, 0f);
        flick.owe(dy, 1000);
        assertEquals(-200f, flick.take(1016), 0f);
        assertEquals(0f, flick.take(1024), 0f);
    }

    @Test
    public void whatCountedAlreadyIsNotOwed() {
        flick.down(100, 900);
        flick.settle();
        assertEquals(0f, flick.up(100, 500, 72), 0f);
    }

    @Test
    public void tapsAndSidewaysSwipesAreNoScroll() {
        flick.down(100, 900);
        assertEquals(0f, flick.up(100, 840, 72), 0f);
        flick.down(100, 900);
        assertEquals(0f, flick.up(400, 760, 72), 0f);
    }

    @Test
    public void whatMovesLaterIsNotItsDoing() {
        flick.owe(-200f, 1000);
        assertEquals(0f, flick.take(1001 + Flick.WAIT_MS), 0f);
    }

    @Test
    public void theNextTouchForgetsIt() {
        flick.owe(-200f, 1000);
        flick.down(0, 0);
        assertEquals(0f, flick.take(1010), 0f);
    }
}
