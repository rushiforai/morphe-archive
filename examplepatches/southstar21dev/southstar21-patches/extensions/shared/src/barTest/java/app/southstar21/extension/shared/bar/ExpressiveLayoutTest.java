package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExpressiveLayoutTest {
    private static final float D = 3f, PHONE = 388 * D, CENTER = 206 * D;
    private static final float[] NAMES = {44 * D, 41 * D, 74 * D, 52 * D, 49 * D};
    private static final float LONGEST = 74 * D;

    private static ExpressiveLayout at(int kind, int count, float position, float fold, float press, int pressed,
                                       float available) {
        ExpressiveLayout l = new ExpressiveLayout();
        l.set(kind, count, position, null, 1f, fold, press, pressed, CENTER, available, NAMES, LONGEST, false, D);
        return l;
    }

    @Test
    public void everyBarStaysInItsRoomAndItsTabsInOrder() {
        for (int kind = ExpressiveLayout.TOOLBAR; kind <= ExpressiveLayout.DOCKED; kind++) {
            for (int count = 1; count <= 5; count++) {
                for (float available : new float[]{296 * D, 336 * D, PHONE}) {
                    for (float p = 0; p <= count - 1; p += 0.25f) {
                        for (float fold = 0; fold <= 1f; fold += 0.25f) {
                            ExpressiveLayout l = at(kind, count, p, fold, 1f, 0, available);
                            String what = kind + " " + count + " " + available + " " + p + " " + fold;
                            assertTrue(what, l.right - l.left <= available + 0.01f || count == 5 && available < 336 * D);
                            assertEquals(what, CENTER, (l.left + l.right) / 2f, 0.01f);
                            for (int i = 1; i < count; i++) assertTrue(what, l.icon[i] >= l.icon[i - 1] - 0.01f);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void sixTabsFitEveryBarOnAPhone() {
        float[] wanted = {44 * D, 41 * D, 74 * D, 52 * D, 49 * D, 60 * D};
        for (int kind = ExpressiveLayout.TOOLBAR; kind <= ExpressiveLayout.GLOW; kind++) {
            for (float available : new float[]{336 * D, PHONE}) {
                // Names are cut to the room there is, as the bar measures them.
                float room = ExpressiveLayout.nameRoom(6, available, D), longest = 0f;
                float[] names = new float[6];
                for (int i = 0; i < 6; i++) longest = Math.max(longest, names[i] = Math.min(room, wanted[i]));
                for (int open = 0; open < 6; open++) {
                    ExpressiveLayout l = new ExpressiveLayout();
                    float[] opened = new float[6];
                    opened[open] = 1f;
                    l.split = 1f;
                    l.set(kind, 6, open, opened, 1f, 0f, 0f, -1, CENTER, available, names, longest, false, D);
                    String what = kind + " at " + available / D + " open " + open + ": " + (l.right - l.left) / D;
                    assertTrue(what, l.right - l.left <= available + 0.01f);
                    for (int i = 1; i < 6; i++) assertTrue(what, l.icon[i] - l.icon[i - 1] >= 26 * D);
                    for (int i = 0; i < 6; i++) assertEquals(what, i, l.tabAt(l.icon[i]));
                }
            }
        }
    }

    @Test
    public void selectionIsSharedBetweenTheTwoTabsItIsBetween() {
        ExpressiveLayout l = at(ExpressiveLayout.TOOLBAR, 5, 1.25f, 0f, 0f, -1, PHONE);
        assertEquals(0.75f, l.on[1], 1e-4f);
        assertEquals(0.25f, l.on[2], 1e-4f);
        assertEquals(0f, l.on[0] + l.on[3] + l.on[4], 1e-4f);
        // A spring past the last tab keeps it selected, and carries the shape past it.
        l = at(ExpressiveLayout.TOOLBAR, 5, 4.1f, 0f, 0f, -1, PHONE);
        assertEquals(1f, l.on[4], 1e-4f);
        assertTrue(l.mark > l.icon[4]);
    }

    @Test
    public void toolbarIsAsDesignedAndFoldsToOneSlot() {
        ExpressiveLayout l = at(ExpressiveLayout.TOOLBAR, 5, 2f, 0f, 0f, -1, PHONE);
        assertEquals(344 * D, l.right - l.left, 0.01f);
        assertEquals(l.icon[2], l.mark, 0.01f);
        l = at(ExpressiveLayout.TOOLBAR, 5, 2f, 1f, 0f, -1, PHONE);
        assertEquals(64 * D, l.right - l.left, 0.01f);
        assertEquals(CENTER, l.icon[2], 0.01f);
        assertEquals(0f, l.alpha[0], 0f);
        assertEquals(1f, l.alpha[2], 0f);
        // Only the open tab is left to tap, wherever the tap lands.
        assertEquals(2, l.tabAt(CENTER - 20 * D));
    }

    @Test
    public void heldTilePushesIntoItsNeighboursWithoutTheBarGrowing() {
        for (int held = 0; held < 5; held++) {
            ExpressiveLayout rest = at(ExpressiveLayout.GROUP, 5, 0f, 0f, 0f, -1, PHONE);
            ExpressiveLayout l = at(ExpressiveLayout.GROUP, 5, 0f, 0f, 1f, held, PHONE);
            assertEquals(352 * D, l.right - l.left, 0.01f);
            assertEquals(16 * D, l.tabRight[held] - l.tabLeft[held] - (rest.tabRight[held] - rest.tabLeft[held]), 0.01f);
        }
        ExpressiveLayout folded = at(ExpressiveLayout.GROUP, 5, 3f, 1f, 0f, -1, PHONE);
        assertEquals(84 * D, folded.right - folded.left, 0.01f);
        assertEquals(CENTER, folded.icon[3], 0.01f);
    }

    @Test
    public void namedTabOpensToItsNameAndMirrors() {
        ExpressiveLayout l = at(ExpressiveLayout.NAMED, 5, 2f, 0f, 0f, -1, PHONE);
        assertEquals(74 * D + 67 * D, l.tabRight[2] - l.tabLeft[2], 0.01f);
        assertEquals(l.tabLeft[2] + 29.5f * D, l.icon[2], 0.01f);
        ExpressiveLayout rtl = new ExpressiveLayout();
        rtl.set(ExpressiveLayout.NAMED, 5, 2f, null, 1f, 0f, 0f, -1, CENTER, PHONE, NAMES, LONGEST, true, D);
        assertEquals(rtl.tabRight[2] - 29.5f * D, rtl.icon[2], 0.01f);
        l = at(ExpressiveLayout.NAMED, 5, 1f, 1f, 0f, -1, PHONE);
        assertEquals((16 + 41 + 67) * D, l.right - l.left, 0.01f);
    }

    @Test
    public void namesGetWhatRoomIsLeft() {
        float narrow = 336 * D;
        float room = ExpressiveLayout.nameRoom(5, narrow, D);
        assertTrue(room > 60 * D);
        assertTrue(ExpressiveLayout.restWidth(ExpressiveLayout.NAMED, 5, narrow, room, 1f, D) <= narrow + 0.01f);
        assertEquals(50 * D, ExpressiveLayout.namedTab(5, PHONE, 60 * D, 1f, D), 0.01f);
    }

    @Test
    public void noTabSelectedShowsNoSelection() {
        ExpressiveLayout l = new ExpressiveLayout();
        l.set(ExpressiveLayout.GROUP, 5, 0f, null, 0f, 0f, 0f, -1, CENTER, PHONE, NAMES, LONGEST, false, D);
        for (int i = 0; i < 5; i++) assertEquals(0f, l.on[i], 0f);
    }

    @Test
    public void tabsOpenOnTheirOwnSpringsAndOnlyTheirSizeOvershoots() {
        ExpressiveLayout l = new ExpressiveLayout();
        l.set(ExpressiveLayout.GROUP, 5, 1.5f, new float[]{-0.1f, 0f, 0f, 1.1f, 0f}, 1f, 0f, 0f, -1, CENTER, PHONE,
                NAMES, LONGEST, false, D);
        assertEquals(1f, l.on[3], 0f);
        assertEquals(0f, l.on[0] + l.on[1] + l.on[2] + l.on[4], 0f);
        assertTrue(l.tabRight[3] - l.tabLeft[3] > 104 * D);
        // What one tab gains the other gives, so the bar keeps its width.
        assertEquals(352 * D, l.right - l.left, 0.01f);
    }

    private static ExpressiveLayout glow(float split, float fold, int open) {
        ExpressiveLayout l = new ExpressiveLayout();
        float[] opened = new float[5];
        opened[open] = 1f;
        l.split = split;
        l.set(ExpressiveLayout.GLOW, 5, open, opened, 1f, fold, 0f, -1, CENTER, PHONE, NAMES, LONGEST, false, D);
        return l;
    }

    @Test
    public void glowIsOnePillThenARowOfButtonsAroundTheOpenTab() {
        ExpressiveLayout l = glow(0f, 0f, 1);
        assertEquals(330 * D, l.bodyRight - l.bodyLeft, 0.01f);
        l = glow(1f, 0f, 1);
        assertEquals(ExpressiveLayout.GLOW_SHAPE_DP * D, l.bodyRight - l.bodyLeft, 0.01f);
        assertEquals(l.icon[1], (l.bodyLeft + l.bodyRight) / 2f, 0.01f);
        for (int i = 0; i < 5; i++) {
            assertEquals(1f, l.button(i), 0.001f);
            // Every button can be touched, and none is under another.
            assertEquals(i, l.tabAt(l.icon[i]));
            assertTrue(l.tabLeft[i] >= l.left - 0.01f && l.tabRight[i] <= l.right + 0.01f);
            if (i > 0) assertTrue(l.tabLeft[i] > l.tabRight[i - 1]);
        }
    }

    @Test
    public void glowButtonsAtTheEndsPopOutFirst() {
        ExpressiveLayout l = glow(0.35f, 0f, 0);
        assertTrue(l.button(4) > l.button(1));
        l = glow(0f, 0f, 0);
        for (int i = 0; i < 5; i++) assertEquals(0f, l.button(i), 0.001f);
    }

    @Test
    public void glowFoldsToItsShapeInTheMiddle() {
        ExpressiveLayout l = glow(0f, 1f, 4);
        assertEquals(CENTER - ExpressiveLayout.GLOW_SHAPE_DP * D / 2f, l.bodyLeft, 0.01f);
        assertEquals(CENTER, l.icon[4], 0.01f);
        assertEquals(4, l.tabAt(CENTER));
    }

    @Test
    public void glowLightComesUpAndIsGoneAgain() {
        assertEquals(0f, ExpressiveGlow.brightness(0f), 0f);
        assertEquals(1f, ExpressiveGlow.brightness(0.4f), 0f);
        assertEquals(0f, ExpressiveGlow.brightness(2f), 0f);
    }

    @Test
    public void foldedNoneIsWiderThanTheAppAllows() {
        for (int kind = ExpressiveLayout.TOOLBAR; kind <= ExpressiveLayout.GLOW; kind++) {
            if (kind == ExpressiveLayout.DOCKED) continue;
            ExpressiveLayout l = new ExpressiveLayout();
            l.foldedMost = 62 * D;
            l.set(kind, 5, 2, null, 1f, 1f, 0f, -1, CENTER, PHONE, NAMES, LONGEST, false, D);
            assertTrue(kind + " " + (l.right - l.left) / D, l.right - l.left <= 62 * D + 0.01f);
            assertEquals("" + kind, CENTER, l.icon[2], 0.01f);
            // Whole, it's as it always is.
            ExpressiveLayout usual = at(kind, 5, 2, 0f, 0f, -1, PHONE);
            l.set(kind, 5, 2, null, 1f, 0f, 0f, -1, CENTER, PHONE, NAMES, LONGEST, false, D);
            assertEquals("" + kind, usual.right - usual.left, l.right - l.left, 0.01f);
        }
    }
}
