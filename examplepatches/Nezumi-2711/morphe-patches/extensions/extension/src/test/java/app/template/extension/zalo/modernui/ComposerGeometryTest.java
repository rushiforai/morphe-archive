package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ComposerGeometryTest {
    private static final float WIDTH = 360f;

    @Test
    public void pillAndCircleFitTheDesign() {
        // Zalo's 48dp row with its paddings, on a bar content that ends at 760.
        float contentTop = 760f - ComposerGeometry.ROW_PAD_VERTICAL - ComposerGeometry.ROW;
        ComposerGeometry.Box pill = ComposerGeometry.pill(WIDTH, contentTop, contentTop + ComposerGeometry.ROW, true);
        assertEquals(10f, pill.left, 0.001f);
        assertEquals(44f, pill.height(), 0.001f);
        assertEquals(22f, pill.radius, 0.001f);
        assertEquals(8f, 760f - pill.bottom, 0.001f);
        ComposerGeometry.Box circle = ComposerGeometry.circle(WIDTH, pill);
        assertEquals(44f, circle.width(), 0.001f);
        assertEquals(44f, circle.height(), 0.001f);
        assertEquals(8f, circle.left - pill.right, 0.001f);
        assertEquals(WIDTH - 10f, circle.right, 0.001f);
        assertEquals(WIDTH - 10f, ComposerGeometry.pill(WIDTH, contentTop, 750f, false).right, 0.001f);
    }

    @Test
    public void zaloButtonsLandOnTheCircleAndThePillsEnd() {
        float contentRight = WIDTH - ComposerGeometry.ROW_PAD_END;
        // Gallery and Send are the rightmost 42dp of the row's content.
        assertEquals(WIDTH - 10f - 22f, contentRight - ComposerGeometry.BUTTON / 2f, 0.001f);
        float stickerRight = contentRight - ComposerGeometry.STICKER_MARGIN_END;
        assertEquals(WIDTH - 10f - 44f - 8f, stickerRight, 0.001f);
        // The button before the gallery ends where the sticker slot starts.
        float beforeGallery = contentRight - ComposerGeometry.BUTTON - ComposerGeometry.circleMargin(42f);
        assertEquals(stickerRight - 42f, beforeGallery, 0.001f);
    }

    @Test
    public void textEndsBeforeWhatIsAtItsRight() {
        // Send and close: the button, the gap and the sticker.
        assertEquals(93f, ComposerGeometry.inputMarginEnd(1, 200f, 42f), 0.001f);
        assertEquals(93f, ComposerGeometry.inputMarginEnd(2, 200f, 42f), 0.001f);
        // Buttons: the group, which holds the margin for the slot.
        assertEquals(200f, ComposerGeometry.inputMarginEnd(0, 200f, 42f), 0.001f);
        // A group not filled yet keeps the text off the slot; no sticker (listing chats) leaves no slot.
        assertEquals(93f, ComposerGeometry.inputMarginEnd(0, 0f, 42f), 0.001f);
        assertEquals(51f, ComposerGeometry.inputMarginEnd(1, 0f, 0f), 0.001f);
    }

    @Test
    public void gapRunsFromInsideThePillToTheRestingGap() {
        assertEquals(-44f, ComposerGeometry.gapAt(0f), 0.001f);
        assertEquals(0f, ComposerGeometry.gapAt(0.5f), 0.001f);
        assertEquals(8f, ComposerGeometry.gapAt(1f), 0.001f);
        float previous = ComposerGeometry.gapAt(-0.1f);
        for (int step = 1; step <= 130; step++) {
            float next = ComposerGeometry.gapAt(-0.1f + step * 0.01f);
            assertTrue("at " + step, next > previous);
            previous = next;
        }
    }

    @Test
    public void neckIsGoneAtBothRests() {
        assertEquals(0f, ComposerGeometry.neck(28f, 0f, ComposerGeometry.gapAt(0f)), 0.001f);
        assertEquals(0f, ComposerGeometry.neck(28f, 1f, 8f), 0.001f);
        assertEquals(28f, ComposerGeometry.neck(28f, 0.5f, 0f), 0.001f);
        assertEquals(0f, ComposerGeometry.taper(-10f), 0.001f);
        assertEquals(1f, ComposerGeometry.taper(2f), 0.001f);
    }

    @Test
    public void cardGrowsFromThePillIntoItsPlace() {
        ComposerGeometry.Box pill = new ComposerGeometry.Box(10f, 708f, 298f, 752f, 22f);
        ComposerGeometry.Box rest = new ComposerGeometry.Box(10f, 650f, 350f, 700f, 16f);
        ComposerGeometry.Box start = ComposerGeometry.card(pill, rest, 0f, 0f);
        assertEquals(pill.centerX(), start.centerX(), 0.001f);
        assertTrue(start.top >= pill.top && start.bottom <= pill.bottom);
        ComposerGeometry.Box end = ComposerGeometry.card(pill, rest, 1f, 1f);
        assertEquals(rest.left, end.left, 0.001f);
        assertEquals(rest.top, end.top, 0.001f);
        assertEquals(rest.right, end.right, 0.001f);
        assertEquals(rest.bottom, end.bottom, 0.001f);
        assertEquals(16f, end.radius, 0.001f);
    }
}
