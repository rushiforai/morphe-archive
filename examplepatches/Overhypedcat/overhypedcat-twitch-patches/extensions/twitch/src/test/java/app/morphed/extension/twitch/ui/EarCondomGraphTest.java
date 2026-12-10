package app.morphed.extension.twitch.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EarCondomGraphTest {
    @Test
    public void levelsSitFromZeroDbAtTheTopToMinus60AtTheBottom() {
        assertEquals(0f, EarCondomGraph.yOf(0, 120), 0);
        assertEquals(40f, EarCondomGraph.yOf(-20, 120), 1e-4);
        assertEquals(120f, EarCondomGraph.yOf(-90, 120), 0); // (below the floor: at the bottom)
        assertEquals(0f, EarCondomGraph.yOf(3, 120), 0);
    }

    @Test
    public void theNewestIsAtTheRightTheSpanAgoAtTheLeft() {
        assertEquals(800f, EarCondomGraph.xOf(10_000, 10_000, 800), 0);
        assertEquals(0f, EarCondomGraph.xOf(10_000 - EarCondomGraph.SPAN_MS, 10_000, 800), 1e-3);
        assertEquals(400f, EarCondomGraph.xOf(10_000 - EarCondomGraph.SPAN_MS / 2, 10_000, 800), 1e-3);
    }
}
