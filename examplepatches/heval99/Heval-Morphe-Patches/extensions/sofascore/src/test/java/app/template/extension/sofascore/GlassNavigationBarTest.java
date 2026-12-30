package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GlassNavigationBarTest {

    /** sRGB Compose colour long: ARGB in the high 32 bits, colour space id 0 in the low bits. */
    private static long srgb(int a, int r, int g, int b) {
        long argb = ((long) a << 24) | ((long) r << 16) | ((long) g << 8) | b;
        return argb << 32;
    }

    private static int alpha(long color) {
        return (int) ((color >>> 56) & 0xFF);
    }

    @Test
    public void darkSurfaceGetsNinetyPercent() {
        long dark = srgb(255, 0x27, 0x2c, 0x32); // surface_P, dark theme
        long out = GlassNavigationBar.glass(dark);
        assertEquals(230, alpha(out));
        assertEquals(srgb(230, 0x27, 0x2c, 0x32), out);
    }

    @Test
    public void amoledSurfaceGetsNinetyPercent() {
        long amoled = srgb(255, 0x14, 0x14, 0x14); // surface_P with AMOLED black
        assertEquals(srgb(230, 0x14, 0x14, 0x14), GlassNavigationBar.glass(amoled));
    }

    @Test
    public void lightSurfaceStaysStock() {
        long white = srgb(255, 0xFF, 0xFF, 0xFF); // surface_P, light theme
        assertEquals(white, GlassNavigationBar.glass(white));
    }

    @Test
    public void colouredBackgroundStaysStock() {
        long red = srgb(255, 0xE3, 0x06, 0x13); // a team colour: dark by luminance, not grey
        long navy = srgb(255, 0x0A, 0x1E, 0x50);
        assertEquals(red, GlassNavigationBar.glass(red));
        assertEquals(navy, GlassNavigationBar.glass(navy));
    }

    @Test
    public void luminanceAndNeutralSplit() {
        assertEquals(true, GlassNavigationBar.isDark(srgb(255, 0x14, 0x14, 0x14)));
        assertEquals(false, GlassNavigationBar.isDark(srgb(255, 0xFF, 0xFF, 0xFF)));
        assertEquals(true, GlassNavigationBar.isNeutral(srgb(255, 0x27, 0x2c, 0x32)));
        assertEquals(false, GlassNavigationBar.isNeutral(srgb(255, 0xE3, 0x06, 0x13)));
    }

    @Test
    public void tintedMaterialYouBarsAreGlassToo() {
        // Tone 30 of the neutral2 palette: 35 (vibrant) and 46 (fruit salad) between the channels.
        for (int[] c : new int[][] {{0x2f, 0x49, 0x52}, {0x24, 0x4b, 0x52}}) {
            assertEquals(230, alpha(GlassNavigationBar.glass(srgb(255, c[0], c[1], c[2]))));
            assertEquals(89, alpha(GlassNavigationBar.frosted(srgb(255, c[0], c[1], c[2]))));
        }
    }

    @Test
    public void nonSrgbIsUnchanged() {
        long p3 = srgb(255, 0x14, 0x14, 0x14) | 0x2L;
        assertEquals(p3, GlassNavigationBar.glass(p3));
        assertEquals(p3, GlassNavigationBar.withAlpha(p3, 0.5f));
    }

    @Test
    public void alreadyTranslucentIsKept() {
        long c = srgb(100, 0x14, 0x14, 0x14);
        assertEquals(c, GlassNavigationBar.glass(c));
    }

    @Test
    public void frostedSurfacesAreClearlyTranslucent() {
        // Over the blur: white 40% (102), dark grey and AMOLED black 35% (89).
        assertEquals(srgb(102, 0xFF, 0xFF, 0xFF), GlassNavigationBar.frosted(srgb(255, 0xFF, 0xFF, 0xFF)));
        assertEquals(srgb(89, 0x27, 0x2c, 0x32), GlassNavigationBar.frosted(srgb(255, 0x27, 0x2c, 0x32)));
        assertEquals(srgb(89, 0x14, 0x14, 0x14), GlassNavigationBar.frosted(srgb(255, 0x14, 0x14, 0x14)));
    }

    @Test
    public void frostedKeepsTeamColoursAndOtherSpaces() {
        long red = srgb(255, 0xE3, 0x06, 0x13);
        long p3 = srgb(255, 0xFF, 0xFF, 0xFF) | 0x2L;
        assertEquals(red, GlassNavigationBar.frosted(red));
        assertEquals(p3, GlassNavigationBar.frosted(p3));
    }
}
