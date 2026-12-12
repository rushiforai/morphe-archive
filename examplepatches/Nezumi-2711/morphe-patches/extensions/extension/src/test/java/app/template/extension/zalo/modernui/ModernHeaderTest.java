package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ModernHeaderTest {
    @Test
    public void pillShowsOnlyOnPillPagesAtTheTop() {
        assertTrue(ModernHeader.showPill(ModernHeader.KIND_MESSAGES, true));
        assertTrue(ModernHeader.showPill(ModernHeader.KIND_CONTACTS, true));
        assertFalse(ModernHeader.showPill(ModernHeader.KIND_MESSAGES, false));
        assertFalse(ModernHeader.showPill(ModernHeader.KIND_OTHER, true));
    }

    @Test
    public void headerHeightFollowsTheShownPartOfThePill() {
        assertEquals(100, ModernHeader.headerHeight(100, 52, 0f));
        assertEquals(126, ModernHeader.headerHeight(100, 52, 0.5f));
        assertEquals(152, ModernHeader.headerHeight(100, 52, 1f));
        // Animator overshoot is clamped.
        assertEquals(152, ModernHeader.headerHeight(100, 52, 1.2f));
        assertEquals(100, ModernHeader.headerHeight(100, 52, -0.1f));
    }

    @Test
    public void pagesArePaddedByTheirHeader() {
        assertEquals(152, ModernHeader.overlap(100, 52, ModernHeader.KIND_MESSAGES));
        assertEquals(152, ModernHeader.overlap(100, 52, ModernHeader.KIND_CONTACTS));
        assertEquals(100, ModernHeader.overlap(100, 52, ModernHeader.KIND_OTHER));
    }
}
