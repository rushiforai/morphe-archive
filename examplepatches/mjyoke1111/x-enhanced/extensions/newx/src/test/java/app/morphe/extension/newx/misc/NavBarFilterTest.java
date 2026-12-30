package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NavBarFilterTest {
    private static final List<String> REGISTERED_TABS =
            Arrays.asList("HOME", "SEARCH", "GROK", "NOTIFICATIONS", "MESSAGES");

    @Test
    public void hidingEveryTabKeepsTheFirstTab() {
        NavBarConfig config = new NavBarConfig();
        for (String tab : REGISTERED_TABS) {
            config.setHidden(tab, true);
        }
        Map<Object, Object> input = tabMap("HOME", "SEARCH", "NOTIFICATIONS");

        Map<Object, Object> filtered = NavBarFilter.filter(input, config, REGISTERED_TABS, false);

        assertEquals(1, filtered.size());
        assertTrue(filtered.containsKey("HOME"));
        assertEquals("value:HOME", filtered.get("HOME"));
    }

    @Test
    public void reordersAndHidesConfiguredTabsWhilePreservingValues() {
        NavBarConfig config = new NavBarConfig();
        config.saveOrder(Arrays.asList("NOTIFICATIONS", "HOME", "SEARCH", "MESSAGES"));
        config.setHidden("SEARCH", true);
        Map<Object, Object> input = tabMap("HOME", "SEARCH", "NOTIFICATIONS", "MESSAGES");

        Map<Object, Object> filtered = NavBarFilter.filter(input, config, REGISTERED_TABS, false);

        assertEquals(
                Arrays.asList("NOTIFICATIONS", "HOME", "MESSAGES"),
                new ArrayList<>(filtered.keySet())
        );
        assertEquals("value:NOTIFICATIONS", filtered.get("NOTIFICATIONS"));
        assertEquals("value:HOME", filtered.get("HOME"));
        assertEquals("value:MESSAGES", filtered.get("MESSAGES"));
    }

    @Test
    public void unchangedConfigurationReturnsOriginalMapInstance() {
        NavBarConfig config = new NavBarConfig();
        Map<Object, Object> input = tabMap("HOME", "SEARCH", "NOTIFICATIONS");

        Map<Object, Object> filtered = NavBarFilter.filter(input, config, REGISTERED_TABS, false);

        assertSame(input, filtered);
    }

    @Test
    public void resetClearsStoredOrderAndHiddenTabs() {
        NavBarConfig config = new NavBarConfig();
        config.saveOrder(Arrays.asList("MESSAGES", "HOME"));
        config.setHidden("SEARCH", true);
        assertTrue(config.isHidden("SEARCH"));

        config.reset();

        assertFalse(config.isHidden("SEARCH"));
        assertEquals(
                Arrays.asList("HOME", "SEARCH", "MESSAGES"),
                config.orderedTabs(Arrays.asList("HOME", "SEARCH", "MESSAGES"))
        );
    }

    @Test
    public void nullAndEmptyMapsAreTolerated() {
        NavBarConfig config = new NavBarConfig();
        Map<Object, Object> empty = Collections.emptyMap();

        assertNull(NavBarFilter.filter(null, config, REGISTERED_TABS, false));
        assertSame(empty, NavBarFilter.filter(empty, config, REGISTERED_TABS, false));
    }

    private static Map<Object, Object> tabMap(String... tabIds) {
        Map<Object, Object> map = new LinkedHashMap<>();
        for (String id : tabIds) {
            map.put(id, "value:" + id);
        }
        return map;
    }
}
