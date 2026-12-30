package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class SmallBlurTest {
    @Test
    public void anEvenPictureStaysAsItIs() {
        int[] pixels = new int[20 * 9];
        Arrays.fill(pixels, 0xFF4080C0);
        SmallBlur.blur(pixels, 20, 9, 3);
        for (int p : pixels) assertEquals(0xFF4080C0, p);
    }

    @Test
    public void aDotSpreadsEvenly() {
        int w = 21, h = 21;
        int[] pixels = new int[w * h];
        Arrays.fill(pixels, 0xFF000000);
        pixels[10 * w + 10] = 0xFFFFFFFF;
        SmallBlur.blur(pixels, w, h, 1);
        int middle = pixels[10 * w + 10] & 0xFF, beside = pixels[10 * w + 11] & 0xFF;
        assertTrue(middle > beside && beside > 0);
        assertEquals(beside, pixels[10 * w + 9] & 0xFF);
        assertEquals(beside, pixels[9 * w + 10] & 0xFF);
        assertEquals(0, pixels[10 * w + 14] & 0xFF);
    }

    @Test
    public void aWideBlurFitsASmallPicture() {
        int[] pixels = {0xFF000000, 0xFFFFFFFF, 0xFF000000, 0xFFFFFFFF};
        SmallBlur.blur(pixels, 2, 2, 5);
        for (int p : pixels) assertEquals(0xFF, p >>> 24);
    }

    @Test
    public void noiseIsTheSamePictureButAChangeInOnePartIsNot() {
        int[] a = new int[320], b = new int[320];
        Arrays.fill(a, 0xFF404040);
        for (int i = 0; i < b.length; i++) b[i] = i % 2 == 0 ? 0xFF424242 : 0xFF3E3E3E;
        assertFalse(SmallBlur.differ(a, b));
        for (int i = 100; i < 110; i++) b[i] = 0xFF808080;
        assertTrue(SmallBlur.differ(a, b));
    }
}
