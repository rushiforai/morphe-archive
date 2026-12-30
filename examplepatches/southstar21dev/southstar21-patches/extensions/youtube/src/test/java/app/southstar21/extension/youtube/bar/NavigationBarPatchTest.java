package app.southstar21.extension.youtube.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import app.southstar21.extension.youtube.Colors;

public class NavigationBarPatchTest {
    @After
    public void undecided() {
        NavigationBarPatch.active = null;
    }

    @Test
    public void withOurBarThePagesGoBehindItWithoutYouTubesOwnBlur() {
        NavigationBarPatch.active = true;
        for (boolean original : new boolean[]{false, true}) {
            assertTrue(NavigationBarPatch.pagesBehindBar(original));
            assertTrue(NavigationBarPatch.translucentStyle(original));
            assertFalse(NavigationBarPatch.frostedBackground(original));
        }
        assertTrue(NavigationBarPatch.coversSystemButtons(true));
    }

    @Test
    public void withoutOurBarOrBeforeItsKnownEveryFlagKeepsItsAnswer() {
        for (Boolean active : new Boolean[]{null, false}) {
            NavigationBarPatch.active = active;
            for (boolean original : new boolean[]{false, true}) {
                assertEquals(original, NavigationBarPatch.pagesBehindBar(original));
                assertEquals(original, NavigationBarPatch.translucentStyle(original));
                assertEquals(original, NavigationBarPatch.frostedBackground(original));
                assertEquals(original, NavigationBarPatch.coversSystemButtons(original));
            }
        }
    }

    @Test
    public void aBarThatIsAwayDoesntChangeWhatThePagesDo() {
        NavigationBarPatch.onRoom(168, true);
        NavigationBarPatch.onRoom(0, false);
        assertTrue(NavigationBarPatch.pagesBehind());
        NavigationBarPatch.onRoom(168, false);
        assertFalse(NavigationBarPatch.pagesBehind());
        NavigationBarPatch.onRoom(168, true);
    }

    @Test
    public void withoutOurBarItsHeightStays() {
        NavigationBarPatch.active = false;
        assertEquals(168, NavigationBarPatch.barHeight(168));
    }

    @Test
    public void lightLabelsMeanADarkBar() {
        assertTrue(Colors.light(0xFFF1F1F1));
        assertTrue(Colors.light(0xFFFFFFFF));
        assertFalse(Colors.light(0xFF0F0F0F));
        assertFalse(Colors.light(0xFF606060));
    }

    @Test
    public void numbersOnBadges() {
        assertEquals(0, YouTubeBar.count(null));
        assertEquals(9, YouTubeBar.count("9+"));
        assertEquals(12, YouTubeBar.count("12"));
        assertEquals(3, YouTubeBar.count("\u0663"));
        assertEquals(0, YouTubeBar.count("new"));
    }
}
