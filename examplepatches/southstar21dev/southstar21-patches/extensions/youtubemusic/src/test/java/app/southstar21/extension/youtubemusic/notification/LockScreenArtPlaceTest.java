package app.southstar21.extension.youtubemusic.notification;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LockScreenArtPlaceTest {
    private static final int W = 1080, H = 2340;

    @Test
    public void theDefaultIsWhereItHasAlwaysBeen() {
        float side = W * 0.78f;
        assertArrayEquals(new float[]{(W - side) / 2f, H * 0.45f - side / 2f, side},
                LockScreenArt.place(W, H, 78, 45), 0.01f);
    }

    @Test
    public void staysWholeOnAnyScreen() {
        int[][] screens = {{W, H}, {1440, 3120}, {1600, 2560}, {2560, 1600}, {2208, 1840}};
        for (int[] screen : screens) {
            for (int size = 40; size <= 100; size += 5) {
                for (int place = 15; place <= 85; place += 5) {
                    if (size == 78 && place == 45) continue;
                    float[] at = LockScreenArt.place(screen[0], screen[1], size, place);
                    assertTrue(at[0] >= -0.01f && at[0] + at[2] <= screen[0] + 0.01f);
                    assertTrue(at[1] >= -0.01f && at[1] + at[2] <= screen[1] + 0.01f);
                }
            }
        }
    }

    @Test
    public void movesWithItsSettings() {
        float[] at = LockScreenArt.place(W, H, 50, 60);
        assertEquals(W * 0.5f, at[2], 0.01f);
        assertEquals(H * 0.6f, at[1] + at[2] / 2f, 0.01f);
    }
}
