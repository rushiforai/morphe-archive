package app.template.extension.zalo.call;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RecordingPlayerTest {
    @Test
    public void speedGoesRound() {
        assertEquals(1.5f, RecordingPlayer.nextSpeed(1f), 0);
        assertEquals(2f, RecordingPlayer.nextSpeed(1.5f), 0);
        assertEquals(1f, RecordingPlayer.nextSpeed(2f), 0);
    }

    @Test
    public void pictureKeepsItsShapeInsideTheBox() {
        assertArrayEquals(new int[] { 500, 1000 }, RecordingPlayer.fit(720, 1440, 1000, 1000));
        assertArrayEquals(new int[] { 1000, 500 }, RecordingPlayer.fit(1440, 720, 1000, 1000));
        assertNull(RecordingPlayer.fit(0, 0, 1000, 1000));
        assertNull(RecordingPlayer.fit(720, 1440, 1000, 0));
    }
}
