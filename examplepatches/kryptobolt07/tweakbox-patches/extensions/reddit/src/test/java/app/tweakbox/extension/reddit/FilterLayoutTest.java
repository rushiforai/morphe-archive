package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FilterLayoutTest {
    @Test public void longNamesAreCutToTheLimitWithAnEllipsis() {
        assertEquals("pics", FilterLayout.shortened("pics"));
        assertEquals("a".repeat(FilterLayout.NAME_LENGTH), FilterLayout.shortened("a".repeat(FilterLayout.NAME_LENGTH)));
        String cut = FilterLayout.shortened("a".repeat(FilterLayout.NAME_LENGTH + 1));
        assertEquals(FilterLayout.NAME_LENGTH, cut.length());
        assertEquals('\u2026', cut.charAt(cut.length() - 1));
    }

    @Test public void roomLeavesTheOtherLabelsTheirWidth() {
        float room = FilterLayout.labelRoom(400, 0, 50, 60, 70);
        assertEquals(400 - 32 - 16 - 3 * (16 + 8 + 2 + 12) - 130, room, 0);
    }
}
