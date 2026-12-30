package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.youtubemusic.settings.TestPreferences;

public class GlassLookTest {
    @Before
    public void setUp() {
        TestPreferences.load(new HashMap<>());
        NavbarStyle.reload();
    }

    @After
    public void tearDown() {
        TestPreferences.unload();
        NavbarStyle.reload();
    }

    /** The default look is the one the bar had when these were constants. */
    @Test
    public void defaultsAreTheLookBeforeItCouldBeChanged() {
        for (NavbarStyle s : new NavbarStyle[]{NavbarStyle.get(), NavbarStyle.miniPlayer()}) {
            assertEquals(4f, s.blurDp, 0f);
            assertEquals(0.60f, s.refraction, 0f);
            assertEquals(0.55f, s.opacity, 0f);
            assertEquals(1.25f, s.vibrancy, 0f);
            assertEquals(0.55f, s.edgeClarity, 0f);
            assertEquals(0.30f, s.glare, 0f);
            assertEquals(0.50f, s.shadow, 0f);
            assertTrue(s.bottomBlur);
            assertTrue(!s.edgeOnly);
            assertEquals(64, s.heightDp);
            assertEquals(8, s.sideMarginDp);
            assertEquals(8, s.bottomGapDp);
            assertEquals(1f, s.roundness, 0f);
            assertEquals(9, s.tabInsetDp);
            assertEquals(1f, s.selectionShade, 0f);
            assertEquals(10, s.selectionWidthDp);
            assertEquals(4, s.selectionInsetDp);
            assertEquals(1.30f, s.dropScale, 0f);
            assertTrue(s.southstar21);
            assertEquals(0.5f, s.edgeColors, 0f);
            assertTrue(s.haptics);
            assertEquals(48, s.songHeightDp);
            assertEquals(GlassLook.RING_RED, s.ring);
            assertTrue(s.lightweight());
        }
        assertEquals(32, LiquidGlassLens.extraTopDp(64, 4, 1.30f));
    }

    @Test
    public void theLensGrowsWithTheDrop() {
        assertEquals(32, LiquidGlassLens.extraTopDp(56, 10, 1.0f));
        // The largest the ranges allow: 80dp bar, no inset, 150%.
        int extra = LiquidGlassLens.extraTopDp(80, 0, 1.5f);
        assertTrue(extra / 2f >= (80 * 1.5f * 1.2f - 80) / 2f);
    }

    @Test
    public void onlyWhatDiffersFromTheDefaultIsStored() {
        TestPreferences prefs = TestPreferences.load(new HashMap<>());
        GlassLook.restore("opacity=80;blur=4");
        assertEquals(80, prefs.getInt("glass_look_opacity", -1));
        assertFalse(prefs.contains("glass_look_blur"));
        assertEquals("opacity=80;", GlassLook.state());
        assertEquals(0.80f, NavbarStyle.get().opacity, 0f);
        // The song bar has its own tint.
        assertEquals(0.55f, NavbarStyle.miniPlayer().opacity, 0f);
        GlassLook.restore("");
        assertFalse(prefs.contains("glass_look_opacity"));
        assertEquals(0.55f, NavbarStyle.get().opacity, 0f);
    }

    @Test
    public void valuesStayInTheirRanges() {
        GlassLook.restore("height=500;side_margin=-4;ring=9;nonsense=3;blur=x");
        Map<String, Integer> look = GlassLook.stored();
        assertEquals(80, (int) look.get(GlassLook.HEIGHT));
        assertEquals(0, (int) look.get(GlassLook.SIDE_MARGIN));
        assertEquals(GlassLook.RING_OFF, (int) look.get(GlassLook.RING));
        assertEquals(4, (int) look.get(GlassLook.BLUR));
    }

    @Test
    public void whatTheGarageAppliesIsKeptAndUndone() {
        Map<String, Integer> before = GlassLook.stored();
        before.put(GlassLook.LIGHTWEIGHT, 1);
        Map<String, Integer> draft = new HashMap<>(before);
        draft.put(GlassLook.HEIGHT, 72);
        draft.put(GlassLook.LIGHTWEIGHT, 0);
        assertFalse(NavbarStyle.of(draft, false).lightweight());
        // Nothing is stored by building it.
        assertEquals("", GlassLook.state());
        assertTrue(Settings.lightweightGlass());

        GlassGarage.keep(draft);
        assertEquals("height=72;", GlassLook.state());
        assertEquals(72, NavbarStyle.get().heightDp);
        assertFalse(Settings.lightweightGlass());

        GlassGarage.keep(before);
        assertEquals("", GlassLook.state());
        assertTrue(Settings.lightweightGlass());
    }
}
