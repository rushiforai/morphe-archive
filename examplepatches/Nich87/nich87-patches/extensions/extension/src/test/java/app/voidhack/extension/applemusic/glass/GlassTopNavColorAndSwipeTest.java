package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GlassTopNavColorAndSwipeTest {
    @Test public void acceptsFloatingHazeButtonsAndSearchButNotPanelsOrDecorations() {
        assertTrue(GlassTabletPolicy.isHazeControl(16f, 38f, 38f));
        assertTrue(GlassTabletPolicy.isHazeControl(20f, 454f, 56f));
        assertTrue(GlassTabletPolicy.isHazeControl(20f, 48f, 48f));
        assertFalse(GlassTabletPolicy.isHazeControl(20f, 454f, 180f));
        assertFalse(GlassTabletPolicy.isHazeControl(5f, 144f, 48f));
        assertFalse(GlassTabletPolicy.isHazeControl(16f, 0f, 38f));
        assertFalse(GlassTabletPolicy.isHazeControl(20f, Float.POSITIVE_INFINITY, 56f));
    }

    @Test public void unpacksComposeSrgbColorAndRejectsTransparentOrNonSrgb() {
        long appleBlueDark = 0xff0091ffL << 32;
        long appleBlueLight = 0xff0088ffL << 32;
        long transparent = 0L;
        long unspecified = 16L;
        long nonSrgb = (0xff0091ffL << 32) | 1L;

        assertEquals(0xff0091ff, GlassTabletPolicy.unpackComposeColor(appleBlueDark));
        assertEquals(0xff0088ff, GlassTabletPolicy.unpackComposeColor(appleBlueLight));
        assertEquals(0, GlassTabletPolicy.unpackComposeColor(transparent));
        assertEquals(0, GlassTabletPolicy.unpackComposeColor(unspecified));
        assertEquals(0, GlassTabletPolicy.unpackComposeColor(nonSrgb));
    }

    @Test public void skipsSwipeDecorationOnlyAtZeroOrNonFiniteDelta() {
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(0f));
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(-0f));
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(0.00005f));
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(-0.00005f));
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(Float.NaN));
        assertTrue(GlassTabletPolicy.shouldSkipSwipeDraw(Float.POSITIVE_INFINITY));
        assertFalse(GlassTabletPolicy.shouldSkipSwipeDraw(0.001f));
        assertFalse(GlassTabletPolicy.shouldSkipSwipeDraw(-0.001f));
        assertFalse(GlassTabletPolicy.shouldSkipSwipeDraw(0.5f));
        assertFalse(GlassTabletPolicy.shouldSkipSwipeDraw(-1f));
    }

    @Test public void detectsCrossWindowHost() {
        Object activityRoot = new Object();
        Object popupRoot = new Object();

        assertTrue(GlassTabletPolicy.isCrossWindowHost(popupRoot, activityRoot));
        assertFalse(GlassTabletPolicy.isCrossWindowHost(activityRoot, activityRoot));
        assertFalse(GlassTabletPolicy.isCrossWindowHost(null, activityRoot));
        assertFalse(GlassTabletPolicy.isCrossWindowHost(popupRoot, null));
    }
}
