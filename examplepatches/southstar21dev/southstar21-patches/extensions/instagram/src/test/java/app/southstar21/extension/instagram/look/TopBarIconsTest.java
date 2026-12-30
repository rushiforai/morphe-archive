package app.southstar21.extension.instagram.look;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TopBarIconsTest {
    private static final int TEXT = 0xFFF8F9F9;

    /** A drawing of 100 pixels: {@code icon} in the text's color, then {@code other} in another. */
    private static int[] drawing(int icon, int other, int color) {
        int[] out = new int[100];
        for (int i = 0; i < icon; i++) out[i] = TEXT;
        for (int i = icon; i < icon + other; i++) out[i] = color;
        return out;
    }

    @Test
    public void anIconInTheTextColorIsPlain() {
        assertEquals(TopBarIcons.PLAIN, TopBarIcons.kind(drawing(30, 0, 0), TEXT));
        assertEquals(TopBarIcons.PLAIN, TopBarIcons.kind(drawing(30, 8, 0xFFFF3040), TEXT));
    }

    @Test
    public void picturesAndColoredIconsAreNot() {
        assertEquals(TopBarIcons.OTHER, TopBarIcons.kind(drawing(78, 0, 0), TEXT));
        assertEquals(TopBarIcons.OTHER, TopBarIcons.kind(drawing(10, 30, 0xFFA52A2A), TEXT));
        assertEquals(TopBarIcons.OTHER, TopBarIcons.kind(drawing(30, 0, 0), 0xFF0C1014));
    }

    @Test
    public void nothingDrawnYetIsEmpty() {
        assertEquals(TopBarIcons.EMPTY, TopBarIcons.kind(new int[100], TEXT));
    }

    @Test
    public void theTitleKeepsItsColorAndTheLogoDoesNot() {
        assertTrue(TopBarIcons.isTitle("title_chevron"));
        assertTrue(TopBarIcons.isTitle("logo_chevron"));
        assertTrue(TopBarIcons.isTitle("action_bar_username_container"));
        assertFalse(TopBarIcons.isTitle("title_logo"));
        assertFalse(TopBarIcons.isTitle("title_logo_chevron_container"));
        assertFalse(TopBarIcons.isTitle("action_bar_title_view"));
    }
}
