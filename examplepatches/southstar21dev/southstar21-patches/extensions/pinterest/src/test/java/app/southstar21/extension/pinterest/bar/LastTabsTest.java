package app.southstar21.extension.pinterest.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import app.southstar21.extension.pinterest.bar.PinterestBar.Kind;

public class LastTabsTest {
    @Test
    public void theNextStartHasTheSameTabsInTheSameOrder() {
        List<Kind> tabs = Arrays.asList(Kind.HOME, Kind.SEARCH, Kind.CREATE, Kind.NOTIFICATIONS, Kind.PROFILE);
        assertEquals(tabs, PinterestApp.read(PinterestApp.write(tabs, false)));
        assertEquals(tabs, PinterestApp.read(PinterestApp.write(tabs, true)));
        assertTrue(PinterestApp.write(tabs, true).contains("+inbox"));
    }

    @Test
    public void whatCannotBeABarGivesNone() {
        for (String odd : new String[]{"", "HOME", "HOME,HOME", "HOME,SOMETHING_NEW", "HOME,,PROFILE"}) {
            assertTrue(odd, PinterestApp.read(odd).isEmpty());
        }
    }
}
