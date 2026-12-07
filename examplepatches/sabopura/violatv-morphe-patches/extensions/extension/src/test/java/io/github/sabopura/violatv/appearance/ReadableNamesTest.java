package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** A chat name too dark (or too light) for its background keeps its hue and reads at 4.5 to 1; others stay. */
public class ReadableNamesTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
        ((Map<?, ?>) Fields.read(ReadableNames.class, "MADE")).clear();
    }

    private static double hue(int color) {
        double[] lab = ReadableNames.oklab(color);
        return Math.atan2(lab[2], lab[1]);
    }

    private static double chroma(int color) {
        double[] lab = ReadableNames.oklab(color);
        return Math.hypot(lab[1], lab[2]);
    }

    @Test
    public void aDarkNameOnTheNightChatLightensJustEnoughAndKeepsItsHue() {
        int navy = 0xFF1E2A8C;
        assertTrue(ReadableNames.contrast(navy, Nocturne.BG) < 4.5);
        int readable = ReadableNames.readable(navy, Nocturne.BG);
        double contrast = ReadableNames.contrast(readable, Nocturne.BG);
        assertTrue(contrast >= 4.5);
        assertTrue("no lighter than it needs", contrast < 4.8);
        assertEquals(hue(navy), hue(readable), 0.08);
        assertTrue(ReadableNames.oklab(readable)[0] > ReadableNames.oklab(navy)[0]);
    }

    @Test
    public void aLightNameOnTheDayChatDarkens() {
        int yellow = 0xFFFFFF00;
        int readable = ReadableNames.readable(yellow, Nocturne.DAY_S1);
        assertTrue(ReadableNames.contrast(readable, Nocturne.DAY_S1) >= 4.5);
        assertTrue(ReadableNames.oklab(readable)[0] < ReadableNames.oklab(yellow)[0]);
        assertEquals(hue(yellow), hue(readable), 0.08);
    }

    @Test
    public void aNameThatReadsStaysAndAnAdjustedOneKeepsItsAlphaAndAGentleChroma() {
        assertEquals(0xFF1E90FF, ReadableNames.readable(0xFF1E90FF, Nocturne.BG));
        int blue = ReadableNames.readable(0x800000FF, Nocturne.BG);
        assertEquals(0x80, blue >>> 24);
        assertTrue(ReadableNames.contrast(blue | 0xFF000000, Nocturne.BG) >= 4.5);
        assertTrue("held to 0.17", chroma(blue | 0xFF000000) <= ReadableNames.MOST_CHROMA + 0.005);
        assertTrue(ReadableNames.luminance(0xFFFFFFFF) > 0.99);
    }

    @Test
    public void theHookAdjustsOnlyWhileItAndNocturneAreOnAndNeverOverTheVideo() {
        int navy = 0xFF1E2A8C;
        int readable = ReadableNames.readable(navy, Nocturne.BG);
        assertEquals(readable, ReadableNames.color(navy, Nocturne.BG));
        assertEquals("the second time from what was worked out", readable, ReadableNames.color(navy, Nocturne.BG));
        assertEquals("a line over the video has no background", navy, ReadableNames.color(navy, 0));
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        assertEquals(navy, ReadableNames.color(navy, Nocturne.BG));
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        Switches.set(Features.INTERFACE_READABLE_NAMES, false);
        assertEquals(navy, ReadableNames.color(navy, Nocturne.BG));
    }

    @Test
    public void withStreamTintOnANameReadsOnTheLightestItsGlowCanMake() {
        int navy = 0xFF1E2A8C;
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        StreamTint.UNDER.clear();
        int readable = ReadableNames.color(navy, Nocturne.BG);
        assertEquals(ReadableNames.readable(navy, TintColor.weakest(Nocturne.BG, 1)), readable);
        assertTrue(ReadableNames.oklab(readable)[0] > ReadableNames.oklab(ReadableNames.readable(navy, Nocturne.BG))[0]);
        assertTrue(ReadableNames.contrast(readable, TintColor.weakest(Nocturne.BG, 1)) >= 4.5);
        StreamTint.UNDER.clear();
    }

    @Test
    public void whatIsWorkedOutIsKeptForAtMostSoManyPairs() {
        for (int i = 0; i < ReadableNames.KEPT + 50; i++) ReadableNames.color(0xFF000000 | i, Nocturne.BG);
        assertEquals(ReadableNames.KEPT, ((Map<?, ?>) Fields.read(ReadableNames.class, "MADE")).size());
    }

    @Test
    public void aFailureLeavesTheColourAndTurnsTheFeatureOff() {
        Object enabled = Fields.read(Settings.class, "enabled");
        // Only self-repair's switch is left to read: the feature's own read fails, its failure is still recorded.
        Fields.write(Settings.class, "enabled", new boolean[] {true});
        try {
            assertEquals(0xFF1E2A8C, ReadableNames.color(0xFF1E2A8C, Nocturne.BG));
        } finally {
            Fields.write(Settings.class, "enabled", enabled);
        }
        assertTrue(Guard.failed(Features.INTERFACE_READABLE_NAMES));
        assertFalse(ReadableNames.on());
    }
}
