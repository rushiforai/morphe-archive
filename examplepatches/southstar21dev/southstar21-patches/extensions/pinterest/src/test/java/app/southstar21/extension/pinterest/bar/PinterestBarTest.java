package app.southstar21.extension.pinterest.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class PinterestBarTest {
    @Test
    public void tabsAreKnownByTheirViewIds() {
        Set<String> ids = new HashSet<>();
        for (PinterestBar.Kind kind : PinterestBar.Kind.values()) {
            assertEquals(kind, PinterestBar.Kind.of(kind.viewId));
            ids.add(kind.viewId);
        }
        assertEquals(PinterestBar.Kind.values().length, ids.size());
        assertNull(PinterestBar.Kind.of("something_new"));
    }

    @Test
    public void howFarAwayStaysBetweenThereAndGone() {
        assertEquals(0f, PinterestBar.fraction(0f, 266), 0f);
        assertEquals(0.5f, PinterestBar.fraction(133f, 266), 0f);
        assertEquals(1f, PinterestBar.fraction(900f, 266), 0f);
        // Pulled up a little by a spring, or not laid out yet.
        assertEquals(0f, PinterestBar.fraction(-20f, 266), 0f);
        assertEquals(0f, PinterestBar.fraction(20f, 0), 0f);
    }

    @Test
    public void previewsStartWithTheThreeTabsEveryAccountHas() {
        assertEquals(3, PinterestApp.kinds.size());
        assertEquals('P', PinterestApp.INSTANCE.codeLetter());
        assertNull(PinterestApp.MENU.overlaps(null));
    }
}
