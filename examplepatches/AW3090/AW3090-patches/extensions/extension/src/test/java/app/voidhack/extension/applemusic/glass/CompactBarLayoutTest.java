package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CompactBarLayoutTest {
    @Test public void playerOpensFromTheCompactPillAndReversesWithoutShowingTheTabBar() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, true);
        row.update(1f, 166);
        GlassPlayerMorph sheet = new GlassPlayerMorph();
        for (float slide : new float[]{0.01f, 0.5f, 0.99f, 0.5f, 0.01f}) {
            assertTrue(sheet.update(slide, true, 53 + row.left, 0, 53 + row.left + row.miniWidth,
                    126, 1080, 2400));
            assertEquals(234f * (1f - slide), sheet.left, 0.51f);
            assertEquals(1080 - sheet.left, sheet.right);
            assertEquals(2319 + 81 * slide, 2027 * (1 - slide) + row.sheetShift(slide) + sheet.bottom, 0.51f);
            assertEquals(0f, row.navigationFade, 0f);
            if (slide >= 0.6f) assertEquals(0f, row.sideAlpha(slide), 0f);
        }
        assertEquals(0f, row.sheetShift(1f), 0f);
        assertEquals(166f, row.sheetShift(0f), 0f);
        assertEquals(1f, row.sideAlpha(0f), 0f);
    }

    @Test public void shortcutsAndGrabberFollowTheSameTimelineInBothDirections() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, true);
        row.update(1f, 166);
        assertEquals(1f, row.sideAlpha(0.15f), 0f);
        assertEquals(0f, row.sideAlpha(0.6f), 0f);
        assertEquals(0f, GlassPlayerMorph.grabberAlpha(0.5f), 0f);
        assertEquals(0.5f, GlassPlayerMorph.grabberAlpha(0.75f), 0f);
        assertEquals(1f, GlassPlayerMorph.grabberAlpha(1f), 0f);
        assertEquals(0f, GlassPlayerMorph.grabberAlpha(0.2f), 0f);
    }

    @Test public void visibleShortcutsTakeOverGlassUntilTheMiniPlayerReturns() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, true);
        row.update(1f, 166);
        GlassPlayerMorph sheet = new GlassPlayerMorph();
        for (float slide : new float[]{0f, 0.001f, 0.15f, 0.35f, 0.1f, 0.6f, 1f, 0.35f, 0.001f, 0f}) {
            sheet.update(slide, true, 234, 0, 846, 126, 1080, 2400);
            int glassLayers = (sheet.miniAlpha > 0 ? 1 : 0) + (row.drawsSideGlass(slide) ? 1 : 0);
            assertEquals("slide " + slide, row.sideAlpha(slide) > 0f ? 1 : 0, glassLayers);
        }
    }

    @Test public void liveNavigationRefreshesThroughoutTheFadeButNotAtRest() {
        CompactBarLayout row = new CompactBarLayout(1100, 120, 35, 18, true);
        for (float progress : new float[]{0f, 0.3f, 0.55f, 1f, 0.75f, 0.3f, 0.15f, 0.04f, 0f}) {
            row.update(progress, 158);
            assertEquals(progress > 0f && progress < 0.55f, row.needsNavigationRedraw(true));
            assertFalse(row.needsNavigationRedraw(false));
        }
    }

    @Test public void repeatedLayoutOnlyRefreshesGlassIfTheGeometryChanges() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, true);
        assertTrue(row.update(1f, 165));
        assertFalse(row.update(1f, 165));
        assertTrue(row.update(1f, 174));
        assertEquals(174, row.shift);
        assertFalse(row.update(1f, 174));
        assertTrue(row.update(0.8f, 174));
    }

    @Test public void glassStaysUnderTheButtonsAsThePlayerMovesAndReverses() {
        // Odd sizes exercise half-pixel centers on fractional-density displays.
        CompactBarLayout row = new CompactBarLayout(935, 121, 35, 18, true);
        for (int i = 0; i <= 200; i++) {
            row.update(1f - Math.abs(100 - i) / 100f, 159);
            float center = row.left + row.miniWidth * 0.5f;
            assertEquals(78.5f, center + row.leftCenter(), 0f);
            assertEquals(856.5f, center + row.rightCenter(), 0f);
            assertEquals(159, row.shift + row.buttonY);
            if (row.buttonAlpha > 0f) {
                float radius = row.size * row.buttonScale * 0.5f;
                assertTrue(row.leftCenter() + radius <= -row.miniWidth * 0.5f);
                assertTrue(row.rightCenter() - radius >= row.miniWidth * 0.5f);
            }
        }
        assertEquals(0, row.left);
        assertEquals(row.width, row.miniWidth);
        assertEquals(0, row.shift);
        assertEquals(0f, row.buttonAlpha, 0f);
    }

    @Test public void noSearchLeavesTheRightSideForThePlayer() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, false);
        row.update(1f, 165);
        assertEquals(181, row.left);
        assertEquals(775, row.miniWidth);
        assertEquals(0f, row.rightCenter(), 0f);
        assertEquals(81f, row.left + row.miniWidth * 0.5f + row.leftCenter(), 0f);
        assertEquals(0, row.buttonY);
        assertEquals(1f, row.buttonAlpha, 0f);
        assertEquals(1f, row.buttonScale, 0f);
    }

    @Test public void animationDataPreservesBothInsetsSignedTravelAndFade() {
        for (boolean search : new boolean[] {false, true}) {
            CompactBarLayout row = new CompactBarLayout(1483, 202, 59, 30, search);
            for (int step = 0; step <= 100; step++) {
                row.update(step / 100f, 303);
                long geometry = row.geometry();
                int left = (int) geometry & 65535;
                int right = (int) (geometry >>> 16) & 65535;
                assertEquals(row.miniWidth, row.width - left - right);
                assertEquals(row.left, left);
                assertEquals(row.buttonY, ((int) (geometry >>> 32) & 65535) - 32768);
                assertEquals(row.buttonAlpha, (geometry >>> 48) / 65535f, 0.000008f);
                assertEquals(step < 100, row.animating());
            }
        }
    }
}
