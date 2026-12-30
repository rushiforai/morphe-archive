package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XTabTest {
    private enum Tab { HOME, EXPLORE, GROK, NOTIFICATIONS, DM }

    /** The data in these tests: a count, negative for unread without one. */
    private static final XTab.Data READER = new XTab.Data() {
        @Override
        public int badge(Object data) {
            return (int) data;
        }

        @Override
        public boolean unread(Object data) {
            return (int) data != 0;
        }
    };

    @Test
    public void keepsTheBarsOrderAndNames() {
        List<XTab> tabs = XTab.list(Arrays.asList(Tab.DM, Tab.HOME, Tab.GROK), new HashMap<>(), READER);
        assertEquals("[DM, HOME, GROK]", tabs.toString());
        assertEquals(Tab.HOME, tabs.get(1).tab);
    }

    @Test
    public void aNumberWinsOverTheDot() {
        Map<Object, Object> data = new HashMap<>();
        data.put(Tab.NOTIFICATIONS, 7);
        data.put(Tab.HOME, -1);
        List<XTab> tabs = XTab.list(Arrays.asList(Tab.HOME, Tab.NOTIFICATIONS, Tab.DM), data, READER);
        assertTrue(tabs.get(0).dot);
        assertEquals(0, tabs.get(0).badge);
        assertEquals(7, tabs.get(1).badge);
        assertFalse(tabs.get(1).dot);
        assertFalse(tabs.get(2).dot);
    }

    @Test
    public void worksBeforeAnyData() {
        assertEquals(1, XTab.list(Arrays.asList(Tab.HOME), null, READER).size());
    }

    @Test
    public void theUsualTabsComeInXsOrder() {
        List<XTab> usual = XTab.usual(java.util.Arrays.asList("HOME", "EXPLORE", "GROK", "NOTIFICATIONS", "DM", "COMMUNITIES", "SPACES"));
        assertEquals("[HOME, EXPLORE, GROK, NOTIFICATIONS, DM]", usual.toString());
        assertEquals("[]", XTab.usual(null).toString());
    }

    @Test
    public void onlyAColoredPageColorsTheBar() {
        assertEquals(0, XApp.surface(0xFF000000, 0xFFFFFFFF));
        assertEquals(0, XApp.surface(0xFFFFFFFF, 0xFF000000));
        assertEquals(0xFF232D38, XApp.surface(0xFF15202B, 0xFFFFFFFF));
    }
}
