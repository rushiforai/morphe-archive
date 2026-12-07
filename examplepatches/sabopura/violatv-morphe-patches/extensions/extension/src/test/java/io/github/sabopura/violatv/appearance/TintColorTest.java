package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Stream Tint's colours: the stream's main colour, the tint at the same lightness, and text that keeps reading. */
public class TintColorTest {
    /** A warm stream (a sunset's red orange) and a cold one (blue green), as the design's pictures show them. */
    static final int WARM = 0xFFD2603A;
    static final int COLD = 0xFF2A9FA8;

    private static double[] stream(int color) {
        return StreamTint.stream(color);
    }

    private static int[] filled(int color, int count) {
        int[] pixels = new int[count];
        Arrays.fill(pixels, color);
        return pixels;
    }

    private static double hue(double[] ab) {
        return Math.toDegrees(Math.atan2(ab[1], ab[0]));
    }

    @Test
    public void theMainColourIsTheHueMostOfTheChromaLiesIn() {
        // Two thirds warm, a third cold, a few black and white pixels: warm wins, with its own hue.
        int[] pixels = new int[336];
        for (int i = 0; i < pixels.length; i++) pixels[i] = i % 3 == 0 ? COLD : WARM;
        pixels[0] = 0xFF000000;
        pixels[1] = 0xFFFFFFFF;
        double[] found = TintColor.dominant(pixels);
        assertEquals(hue(stream(WARM)), hue(found), 1.0);
        assertEquals(Math.hypot(stream(WARM)[0], stream(WARM)[1]), Math.hypot(found[0], found[1]), 0.005);
        // Only cold: its hue.
        assertEquals(hue(stream(COLD)), hue(TintColor.dominant(filled(COLD, 336))), 1.0);
    }

    @Test
    public void greyBlackAndBlankFramesSayWhatTheyCan() {
        assertArrayEquals("a grey picture is a grey stream", new double[] {0, 0}, TintColor.dominant(filled(0xFF6E6E70, 336)), 0);
        assertNull("a black frame tells nothing", TintColor.dominant(filled(0xFF000000, 336)));
        assertNull("nor does a white one", TintColor.dominant(filled(0xFFFFFFFF, 336)));
        assertNull("nor nothing", TintColor.dominant(new int[0]));
        // Mostly black with a little colour: too little to read.
        int[] pixels = filled(0xFF000000, 336);
        for (int i = 0; i < 20; i++) pixels[i] = WARM;
        assertNull(TintColor.dominant(pixels));
        assertEquals(0, TintColor.bin(-Math.PI));
        assertEquals(TintColor.BINS - 1, TintColor.bin(Math.PI));
    }

    @Test
    public void aNewColourMustDifferEnough() {
        double[] warm = stream(WARM);
        double[] grey = {0, 0};
        assertTrue(TintColor.differs(null, warm));
        assertTrue(TintColor.differs(warm, grey));
        assertTrue(TintColor.differs(grey, warm));
        assertFalse(TintColor.differs(grey, new double[] {0.01, 0}));
        assertFalse(TintColor.differs(warm, new double[] {warm[0] + 0.03, warm[1]}));
        assertTrue(TintColor.differs(warm, stream(COLD)));
    }

    @Test
    public void theTintKeepsLightnessAndAlpha() {
        for (int base : new int[] {Nocturne.BG, Nocturne.S1, Nocturne.S2, Nocturne.LINE, 0xD90C0B11}) {
            int tinted = TintColor.tint(base, TintColor.SURFACE, stream(WARM), 1, true);
            assertEquals(ReadableNames.oklab(base)[0], ReadableNames.oklab(tinted)[0], 0.012);
            assertEquals(base >>> 24, tinted >>> 24);
            double[] lab = ReadableNames.oklab(tinted);
            assertEquals("its hue is the stream's", hue(stream(WARM)), Math.toDegrees(Math.atan2(lab[2], lab[1])), 12);
        }
        assertEquals("a grey stream tints nothing", Nocturne.BG, TintColor.tint(Nocturne.BG, TintColor.SCREEN, new double[] {0, 0}, 1, true));
        assertEquals("strength 0 tints nothing", Nocturne.BG, TintColor.tint(Nocturne.BG, TintColor.SCREEN, stream(WARM), 0, true));
        // By day the chroma is held to 0.45 of the night's; the accent takes the stream's own, up to 0.13.
        double night = chroma(TintColor.tint(0xFF808080, TintColor.SCREEN, stream(COLD), 1, true));
        double day = chroma(TintColor.tint(0xFF808080, TintColor.SCREEN, stream(COLD), 1, false));
        assertTrue(day < night * 0.6);
        assertTrue(chroma(TintColor.tint(Nocturne.ACC, TintColor.ACCENT, stream(WARM), 1, true)) <= TintColor.ACCENT_CHROMA + 0.01);
        assertTrue(chroma(TintColor.tint(Nocturne.ACC, TintColor.ACCENT, stream(WARM), 1, false)) > 0.1);
    }

    private static double chroma(int color) {
        double[] lab = ReadableNames.oklab(color);
        return Math.hypot(lab[1], lab[2]);
    }

    /**
     * Every hue (5° apart) at three chromas, ten strengths, night and day: Nocturne's texts keep 4.5 to 1 on each
     * tinted surface and under the glow at its brightest, and the accent's text on the tinted accent.
     */
    @Test
    public void textKeepsReadingAtEveryHueAndStrength() {
        int[][] nights = {{Nocturne.BG, Nocturne.S1, Nocturne.S2}, {Nocturne.DAY_BG, Nocturne.DAY_S1, Nocturne.DAY_S2}};
        int[][] texts = {{Nocturne.TX1, Nocturne.TX2, Nocturne.TX3, Nocturne.ACC}, {Nocturne.DAY_TX1, Nocturne.DAY_TX2, Nocturne.DAY_TX3, Nocturne.DAY_ACC}};
        int[] accents = {Nocturne.ACC, Nocturne.DAY_ACC};
        int[] accentTexts = {Nocturne.ACC_TX, Nocturne.DAY_ACC_TX};
        double least = 99;
        for (int mode = 0; mode < 2; mode++) {
            boolean night = mode == 0;
            for (int degrees = 0; degrees < 360; degrees += 5) {
                for (double chroma : new double[] {0.05, 0.12, 0.25}) {
                    double[] stream = {chroma * Math.cos(Math.toRadians(degrees)), chroma * Math.sin(Math.toRadians(degrees))};
                    for (int step = 1; step <= 10; step++) {
                        double strength = step / 10.0;
                        int[] tinted = new int[3];
                        for (int i = 0; i < 3; i++) {
                            int base = nights[mode][i];
                            int role = i == 0 ? TintColor.SCREEN : TintColor.SURFACE;
                            tinted[i] = TintColor.tint(base, role, stream, TintColor.safe(base, role, stream, strength, night, texts[mode], base), night);
                            for (int text : texts[mode]) least = Math.min(least, ReadableNames.contrast(text, tinted[i]));
                        }
                        int glow = TintColor.glow(stream);
                        double opacity = TintColor.safeGlow(glow, TintColor.glowOpacity(stream, strength, night), nights[mode], tinted, texts[mode]);
                        for (int i = 0; i < 3; i++) {
                            for (int text : texts[mode]) least = Math.min(least, ReadableNames.contrast(text, TintColor.over(glow, opacity, tinted[i])));
                        }
                        int accent = TintColor.tint(accents[mode], TintColor.ACCENT, stream,
                            TintColor.safe(accents[mode], TintColor.ACCENT, stream, strength, night, new int[] {accentTexts[mode]}, accents[mode]), night);
                        least = Math.min(least, ReadableNames.contrast(accentTexts[mode], accent));
                    }
                }
            }
        }
        assertTrue("least contrast " + least, least >= 4.5);
    }

    @Test
    public void theGlowIsANightThingAndHoldsBackWhereTextWouldSuffer() {
        assertEquals(0, TintColor.glowOpacity(stream(WARM), 0.3, false), 0);
        assertEquals(0, TintColor.glowOpacity(new double[] {0, 0}, 0.3, true), 0);
        assertEquals(0.18, TintColor.glowOpacity(stream(WARM), 0.3, true), 1e-9);
        assertEquals(0.33, ReadableNames.oklab(TintColor.glow(stream(COLD)))[0], 0.01);
        // A text too dark to read on the glow at all holds it back to nothing.
        int glow = TintColor.glow(stream(WARM));
        double held = TintColor.safeGlow(glow, 0.6, new int[] {Nocturne.BG}, new int[] {Nocturne.BG}, new int[] {0xFF4A4A4A});
        assertTrue(held < 0.6);
        // Somewhere round the hue circle, white just readable on a mid grey would weaken: there the tint holds back as
        // far as it still reads.
        int[] white = {0xFFFFFFFF};
        boolean heldBack = false;
        for (int degrees = 0; degrees < 360; degrees += 5) {
            double[] vivid = {0.25 * Math.cos(Math.toRadians(degrees)), 0.25 * Math.sin(Math.toRadians(degrees))};
            double safe = TintColor.safe(0xFF767676, TintColor.ACCENT, vivid, 1, true, white, 0xFF767676);
            if (safe >= 1) continue;
            heldBack = true;
            assertTrue(TintColor.reads(white, 0xFF767676, TintColor.tint(0xFF767676, TintColor.ACCENT, vivid, safe, true)));
        }
        assertTrue(heldBack);
    }

    /**
     * Chatters' names made readable on the weakest the tint can show (any hue, chroma and strength, night and day):
     * each reads 4.5 to 1 on the tinted chat and under the glow at its brightest, whatever the stream.
     */
    @Test
    public void namesMadeReadableOnTheWeakestReadUnderEveryTintAndGlow() {
        int[] chats = {Nocturne.BG, Nocturne.DAY_BG};
        int[][] texts = {{Nocturne.TX1, Nocturne.TX2, Nocturne.TX3, Nocturne.ACC}, {Nocturne.DAY_TX1, Nocturne.DAY_TX2, Nocturne.DAY_TX3, Nocturne.DAY_ACC}};
        double least = 99;
        for (int mode = 0; mode < 2; mode++) {
            boolean night = mode == 0;
            int chat = chats[mode];
            int weakest = TintColor.weakest(chat, 1);
            List<Integer> names = new ArrayList<>();
            for (int degrees = 0; degrees < 360; degrees += 15) {
                for (double lightness = 0.1; lightness < 0.95; lightness += 0.1) {
                    names.add(ReadableNames.readable(ReadableNames.srgb(lightness, 0.15, Math.toRadians(degrees)), weakest));
                }
            }
            for (int degrees = 0; degrees < 360; degrees += 5) {
                for (double chroma : new double[] {0.03, 0.05, 0.08, 0.12, 0.25}) {
                    double[] stream = {chroma * Math.cos(Math.toRadians(degrees)), chroma * Math.sin(Math.toRadians(degrees))};
                    for (int step = 1; step <= 10; step++) {
                        double strength = step / 10.0;
                        int tinted = TintColor.tint(chat, TintColor.SCREEN, stream, TintColor.safe(chat, TintColor.SCREEN, stream, strength, night, texts[mode], chat), night);
                        int glow = TintColor.glow(stream);
                        double opacity = TintColor.safeGlow(glow, TintColor.glowOpacity(stream, strength, night), new int[] {chat}, new int[] {tinted}, texts[mode]);
                        int glowing = TintColor.over(glow, opacity, tinted);
                        for (int name : names) {
                            least = Math.min(least, Math.min(ReadableNames.contrast(name, tinted), ReadableNames.contrast(name, glowing)));
                        }
                    }
                }
            }
        }
        assertTrue("least contrast " + least, least >= 4.5);
        // By night the names' background is lighter than the chat's own, by day darker.
        assertTrue(ReadableNames.luminance(TintColor.weakest(Nocturne.BG, 1)) > ReadableNames.luminance(Nocturne.BG));
        assertTrue(ReadableNames.luminance(TintColor.weakest(Nocturne.DAY_BG, 1)) < ReadableNames.luminance(Nocturne.DAY_BG));
    }

    @Test
    public void aSurfaceThatIsNotOpaqueIsJudgedOverTheScreen() {
        assertEquals(Nocturne.S1, TintColor.seen(Nocturne.S1, Nocturne.BG));
        assertEquals(0xFF808080, TintColor.seen(0x80FFFFFF, 0xFF000000));
        // Twitch's message box by night (#8C53535F over its screen): its mid-grey text holds the tint back far less
        // than the grey taken opaque would.
        int box = 0x8C53535F;
        int[] texts = {0xFFEFEFF1, 0xFFDEDEE3, 0xFFADADB8, 0xFFBF94FF};
        double[] green = {-0.1, 0.08};
        double over = TintColor.safe(box, TintColor.SURFACE, green, 1, true, texts, 0xFF0E0E10);
        assertEquals(1, over, 1e-9);
        // A line carries no text, so nothing holds its tint back.
        assertEquals(1, TintColor.safe(0x21FFFFFF, TintColor.LINE, green, 1, true, new int[0], 0xFF0E0E10), 1e-9);
        int border = TintColor.tint(0x7A53535F, TintColor.LINE, green, 1, true);
        assertNotEquals(0x7A53535F, border);
        assertEquals(0x7A, border >>> 24);
    }

    @Test
    public void mixingMovesThroughOklabAndAlpha() {
        assertEquals(Nocturne.BG, TintColor.mix(Nocturne.BG, Nocturne.S1, 0));
        assertEquals(Nocturne.S1, TintColor.mix(Nocturne.BG, Nocturne.S1, 1));
        assertEquals(Nocturne.S1, TintColor.mix(Nocturne.S1, Nocturne.S1, 0.5));
        int half = TintColor.mix(0x00000000, 0xFFFFFFFF, 0.5);
        assertEquals(128, half >>> 24);
        assertEquals(0xFF808080, TintColor.over(0xFFFFFFFF, 0.5, 0xFF000000));
        assertEquals(0, TintColor.ease(-1), 0);
        assertEquals(1, TintColor.ease(2), 0);
        assertEquals(0.5, TintColor.ease(0.5), 1e-9);
        assertTrue(TintColor.ease(0.25) < 0.25);
    }
}
