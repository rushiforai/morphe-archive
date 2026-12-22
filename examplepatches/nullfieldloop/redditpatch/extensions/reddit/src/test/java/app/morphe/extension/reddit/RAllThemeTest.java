/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RAllThemeTest {
    @Test
    public void modeKeysRoundTripAndDefaultToFollow() {
        for (RAllTheme.Mode m : RAllTheme.Mode.values()) assertSame(m, RAllTheme.Mode.fromKey(m.key));
        assertSame(RAllTheme.Mode.FOLLOW, RAllTheme.Mode.fromKey(null));
        assertSame(RAllTheme.Mode.FOLLOW, RAllTheme.Mode.fromKey("purple"));
    }

    @Test
    public void followUsesRedditThenSystem() {
        assertTrue(RAllTheme.resolveDark(RAllTheme.Mode.FOLLOW, true, false));
        assertFalse(RAllTheme.resolveDark(RAllTheme.Mode.FOLLOW, false, true));
        assertTrue(RAllTheme.resolveDark(RAllTheme.Mode.FOLLOW, null, true));
        assertFalse(RAllTheme.resolveDark(RAllTheme.Mode.FOLLOW, null, false));
    }

    @Test
    public void fixedModesIgnoreRedditAndSystem() {
        assertFalse(RAllTheme.resolveDark(RAllTheme.Mode.LIGHT, true, true));
        assertTrue(RAllTheme.resolveDark(RAllTheme.Mode.DARK, false, false));
        assertTrue(RAllTheme.resolveDark(RAllTheme.Mode.BLACK, false, false));
    }

    @Test
    public void basePalettes() {
        assertSame(RAllTheme.LIGHT, RAllTheme.basePalette(RAllTheme.Mode.FOLLOW, false));
        assertSame(RAllTheme.DARK, RAllTheme.basePalette(RAllTheme.Mode.FOLLOW, true));
        assertSame(RAllTheme.BLACK, RAllTheme.basePalette(RAllTheme.Mode.BLACK, true));
        assertEquals(0xFF000000, RAllTheme.BLACK.bg);
        assertEquals(RAllTheme.DARK.accent, RAllTheme.BLACK.accent);
    }

    @Test
    public void textIsReadableInEveryPalette() {
        for (RAllTheme.Palette p : new RAllTheme.Palette[]{RAllTheme.LIGHT, RAllTheme.DARK, RAllTheme.BLACK}) {
            assertTrue(RAllTheme.contrast(p.text, p.bg) >= 4.5);
            assertTrue(RAllTheme.contrast(p.text2, p.bg) >= 4.5);
            assertTrue(RAllTheme.contrast(p.text, p.surface) >= 4.5);
            assertTrue(RAllTheme.contrast(p.text, p.pill) >= 4.5);
            assertTrue(RAllTheme.contrast(p.link, p.bg) >= 3.0);
            assertTrue(RAllTheme.contrast(0xFFFFFFFF, p.spoiler) >= 4.5);
        }
    }

    @Test
    public void morpheColorsReplaceOnlyWhatWasSet() {
        assertSame(RAllTheme.DARK, RAllTheme.DARK.withColors(null, null, null));
        RAllTheme.Palette p = RAllTheme.DARK.withColors(0xFF263756, null, null);
        assertEquals(0xFF263756, p.bg);
        assertNotEquals(RAllTheme.DARK.surface, p.surface);
        assertEquals(RAllTheme.DARK.accent, p.accent);
        assertEquals(RAllTheme.DARK.text, p.text);
        RAllTheme.Palette a = RAllTheme.LIGHT.withColors(null, 0xFFE4DCCB, 0xFF6750A4);
        assertEquals(RAllTheme.LIGHT.bg, a.bg);
        assertEquals(0xFFE4DCCB, a.pill);
        assertEquals(0xFF6750A4, a.accent);
        assertEquals(a.accent, a.upvote);
    }

    @Test
    public void paleAccentIsDarkenedOnLightPages() {
        int pale = 0xFF93D69A;
        RAllTheme.Palette p = RAllTheme.LIGHT.withColors(0xFFFCCFF3, null, pale);
        assertTrue(RAllTheme.contrast(p.accent, p.bg) >= RAllTheme.MIN_ACCENT_CONTRAST);
        assertEquals(0xFF1870F4, RAllTheme.readable(0xFF1870F4, 0xFFFFFFFF, false));
        // A pale accent already stands out on a dark page and is left alone there.
        assertEquals(0xFF81C784, RAllTheme.readable(0xFF81C784, 0xFF001029, true));
        assertEquals(0xFF81C784, RAllTheme.readable(0xFF81C784, 0xFF000000, true));
        // Material You's middle blue is lightened on dark blue and darkened on pink.
        assertTrue(RAllTheme.contrast(RAllTheme.readable(0xFF6076AC, 0xFF001029, true), 0xFF001029) >= 4.5);
        assertTrue(RAllTheme.contrast(RAllTheme.readable(0xFF6076AC, 0xFFFCCFF3, false), 0xFFFCCFF3) >= 4.5);
        int dark = RAllTheme.readable(0xFF0A1A3F, 0xFF0E1113, true);
        assertTrue(RAllTheme.contrast(dark, 0xFF0E1113) >= RAllTheme.MIN_ACCENT_CONTRAST);
    }

    @Test
    public void blendAndLuminance() {
        assertEquals(0xFF000000, RAllTheme.blend(0xFF000000, 0xFFFFFFFF, 0f));
        assertEquals(0xFFFFFFFF, RAllTheme.blend(0xFF000000, 0xFFFFFFFF, 1f));
        assertEquals(0xFF808080, RAllTheme.blend(0xFF000000, 0xFFFFFFFF, 0.5f));
        assertTrue(RAllTheme.luminance(0xFFFFFFFF) > 0.99);
        assertTrue(RAllTheme.luminance(0xFF000000) < 0.01);
        assertEquals(21.0, RAllTheme.contrast(0xFFFFFFFF, 0xFF000000), 0.01);
    }
}
