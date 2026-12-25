package app.template.extension.zalo.video;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SendVideoQualityTest {
    private static final int ZALO = 1_300_000;

    @Test
    public void shortVideoGetsTheTopSettings() {
        assertArrayEquals(new int[] {1080, 8_000_000, 60}, SendVideoQuality.choose(2160, 10_000, 20, 50_000_000, 60, ZALO));
        assertArrayEquals(new int[] {1080, 8_000_000, 0}, SendVideoQuality.choose(1080, 10_000, 20, 0, 30, ZALO));
    }

    @Test
    public void longVideoStaysWithinTheSizeLimit() {
        int[] minute = SendVideoQuality.choose(1080, 60_000, 20, 17_000_000, 30, ZALO);
        assertArrayEquals(new int[] {720, 2_385_510, 0}, minute);
        assertNull(SendVideoQuality.choose(1080, 180_000, 20, 17_000_000, 30, ZALO));
    }

    @Test
    public void smallSourceIsNotEnlarged() {
        assertArrayEquals(new int[] {720, 5_000_000, 0}, SendVideoQuality.choose(720, 10_000, 20, 20_000_000, 30, ZALO));
        assertArrayEquals(new int[] {480, 2_500_000, 0}, SendVideoQuality.choose(480, 10_000, 20, 20_000_000, 60, ZALO));
        assertNull("source has no more detail", SendVideoQuality.choose(1080, 10_000, 20, 800_000, 30, ZALO));
    }

    @Test
    public void unknownLengthKeepsZaloSettings() {
        assertNull(SendVideoQuality.choose(1080, 0, 20, 17_000_000, 30, ZALO));
    }
}
