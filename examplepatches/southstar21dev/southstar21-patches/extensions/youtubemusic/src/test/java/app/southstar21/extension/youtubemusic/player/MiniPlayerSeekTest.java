package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MiniPlayerSeekTest {
    @Test
    public void draggingMovesByTheShareOfTheWidth() {
        assertEquals(150_000, MiniPlayerSeek.dragged(100_000, 250f, 1000, 200_000));
        assertEquals(50_000, MiniPlayerSeek.dragged(100_000, -250f, 1000, 200_000));
        assertEquals(100_000, MiniPlayerSeek.dragged(0, 500f, 1000, 200_000));
    }

    @Test
    public void draggingStaysInTheSong() {
        assertEquals(0, MiniPlayerSeek.dragged(100_000, -900f, 1000, 200_000));
        assertEquals(200_000, MiniPlayerSeek.dragged(100_000, 900f, 1000, 200_000));
    }
}
