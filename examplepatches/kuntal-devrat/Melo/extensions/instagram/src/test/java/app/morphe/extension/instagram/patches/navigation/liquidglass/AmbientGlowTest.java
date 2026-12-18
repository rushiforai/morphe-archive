package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class AmbientGlowTest {

    @Test
    public void extractEdgeColorsSkipsLetterboxBarsAndBoostsActiveEdges() {
        int w = 4;
        int h = 12;
        int[] pixels = new int[w * h];

        // Top 3 rows & bottom 3 rows are pure black letterbox bars.
        for (int y = 0; y < h; y++) {
            int rowColor;
            if (y < 3 || y >= 9) {
                rowColor = Color.BLACK;
            } else if (y < 6) {
                // Active top content: warm orange/coral
                rowColor = Color.rgb(210, 95, 45);
            } else {
                // Active bottom content: deep cyan/teal
                rowColor = Color.rgb(35, 165, 200);
            }
            for (int x = 0; x < w; x++) {
                pixels[y * w + x] = rowColor;
            }
        }

        int[] out = new int[4];
        float[] bounds = AmbientGlowDrawable.extractEdgeColors(pixels, w, h, out);

        assertEquals(3f / 12f, bounds[0], 0.01f);
        assertEquals(9f / 12f, bounds[1], 0.01f);

        // Top glow is predominantly warm red-orange, bottom glow is cool cyan-blue.
        assertTrue(Color.red(out[0]) > Color.blue(out[0]));
        assertTrue(Color.blue(out[2]) > Color.red(out[2]));
    }

    @Test
    public void boostAmbientColorElevatesDimHuesAndClampsNearBlack() {
        assertEquals(0xFF141820, AmbientGlowDrawable.boostAmbientColor(Color.rgb(4, 4, 4)));

        int boosted = AmbientGlowDrawable.boostAmbientColor(Color.rgb(24, 60, 120));
        float[] hsv = new float[3];
        Color.colorToHSV(boosted, hsv);
        assertTrue(hsv[2] >= 0.24f);
        assertTrue(hsv[1] > 0.7f);
    }
}
