package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class NavigationTabsTest {
    @Test
    public void resolvesStartTabIndexAcrossReorderedAndHiddenTabs() {
        List<String> visible = Arrays.asList(NavigationTabs.MESSAGE, NavigationTabs.PHONEBOOK,
            NavigationTabs.TIMELINE, NavigationTabs.ME);

        assertEquals(0, NavigationTabs.resolveStartTabIndex(visible, ""));
        assertEquals(0, NavigationTabs.resolveStartTabIndex(visible, null));
        assertEquals(0, NavigationTabs.resolveStartTabIndex(visible, NavigationTabs.MESSAGE));
        assertEquals(2, NavigationTabs.resolveStartTabIndex(visible, NavigationTabs.TIMELINE));
        assertEquals(3, NavigationTabs.resolveStartTabIndex(visible, NavigationTabs.ME));
        // Hidden tab gracefully falls back to 0.
        assertEquals(0, NavigationTabs.resolveStartTabIndex(visible, NavigationTabs.DISCOVERY));
        assertEquals(0, NavigationTabs.resolveStartTabIndex(Collections.emptyList(), NavigationTabs.ME));
    }

    @Test
    public void parsesOrderDeduplicatingAndAppendingMissingTabs() {
        List<String> parsed = NavigationTabs.parseOrder("ME,INVALID,TIMELINE,ME");
        assertEquals(Arrays.asList(
            NavigationTabs.ME,
            NavigationTabs.TIMELINE,
            NavigationTabs.MESSAGE,
            NavigationTabs.PHONEBOOK,
            NavigationTabs.DISCOVERY
        ), parsed);
    }
}
