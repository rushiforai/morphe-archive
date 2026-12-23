package app.morphe.extension.pinedrama.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/**
 * What the feed tab and bottom tab option lists do with keys and PineDrama's runtime tags. The two
 * share their code apart from their tabs, their aliases and the tabs that can't be turned off:
 * Home and Profile along the bottom, none above the feed.
 */
public class TabOptionsBehaviourTest {
    @Test public void feedTabsParseSerializeAndNameTheirKeys() {
        assertEquals("FOLLOWING,HOT,AI_SERIES,SERIES,ACTIVITY", NavigationTabOptions.defaultEnabledKeys());
        // EXPLORE is a tab PineDrama doesn't have, as an older backup's list can still hold.
        String stored = "series, raw:Some_Tab ,EXPLORE,,HOT";
        assertEquals(List.of("SERIES", "RAW:some_tab", "HOT"),
                new ArrayList<>(NavigationTabOptions.parseEnabledKeys(stored)));
        assertEquals(List.of("SERIES", "RAW:some_tab", "HOT"),
                new ArrayList<>(NavigationTabOptions.parseObservedKeys(stored)));
        assertEquals("a tab above the feed was held on", List.of(),
                new ArrayList<>(NavigationTabOptions.parseEnabledKeys(null)));
        assertEquals("HOT,SERIES,RAW:some_tab",
                NavigationTabOptions.serializeEnabledKeys(NavigationTabOptions.parseObservedKeys(stored)));
        assertEquals("", NavigationTabOptions.serializeEnabledKeys(new LinkedHashSet<>()));

        List<String> named = new ArrayList<>();
        for (TabOption option : NavigationTabOptions.optionsForKeys(
                new LinkedHashSet<>(List.of("RAW:topic_food", "HOT")))) {
            named.add(option.key + "=" + option.label);
        }
        assertEquals(List.of("HOT=Short Video", "RAW:topic_food=Topic food"), named);

        // The tags PineDrama's own top tabs carry.
        assertEquals("HOT", NavigationTabOptions.normalizeRuntimeTag("For You"));
        assertEquals("AI_SERIES", NavigationTabOptions.normalizeRuntimeTag("homepage_ai_series"));
        assertEquals("SERIES", NavigationTabOptions.normalizeRuntimeTag("Drama"));
        assertEquals("FOLLOWING", NavigationTabOptions.normalizeRuntimeTag("Following"));
        assertEquals("ACTIVITY", NavigationTabOptions.normalizeRuntimeTag("Activity"));
        assertEquals("RAW:weird tab", NavigationTabOptions.normalizeRuntimeTag("  Weird,Tab\n "));
        assertNull(NavigationTabOptions.normalizeRuntimeTag(null));
        assertNull(NavigationTabOptions.normalizeRuntimeTag("   "));
        assertNotNull(NavigationTabOptions.findOption("hot"));
        assertNull(NavigationTabOptions.findOption("RAW:x"));
        assertEquals("Drama", NavigationTabOptions.findOption(" series ").label);
        assertNull(NavigationTabOptions.findOption("HOME"));
    }

    @Test public void bottomTabsKeepHomeAndProfileWhateverIsStored() {
        assertEquals("HOME,DISCOVER,REWARDS,MY_LIST,INBOX,PUBLISH,PROFILE",
                BottomNavigationTabOptions.defaultEnabledKeys());
        // FRIENDS and MALL aren't tabs PineDrama has.
        assertEquals(List.of("INBOX", "HOME", "PROFILE"),
                new ArrayList<>(BottomNavigationTabOptions.parseEnabledKeys("inbox,mall,friends")));
        assertEquals(List.of("INBOX", "REWARDS"),
                new ArrayList<>(BottomNavigationTabOptions.parseObservedKeys("inbox,rewards,hot")));
        Set<String> observed = BottomNavigationTabOptions.parseObservedKeys("inbox,rewards,raw:Now");
        assertEquals("HOME,REWARDS,INBOX,PROFILE,RAW:now",
                BottomNavigationTabOptions.serializeEnabledKeys(observed));

        List<String> named = new ArrayList<>();
        for (TabOption option : BottomNavigationTabOptions.optionsForKeys(observed)) {
            named.add(option.key + "=" + option.label);
        }
        assertEquals(List.of("REWARDS=Rewards", "INBOX=Inbox", "RAW:now=Now"), named);

        // The tags PineDrama's own bottom tabs carry.
        assertEquals("HOME", BottomNavigationTabOptions.normalizeRuntimeTag("HOME"));
        assertEquals("DISCOVER", BottomNavigationTabOptions.normalizeRuntimeTag("SERIES_DISCOVER"));
        assertEquals("REWARDS", BottomNavigationTabOptions.normalizeRuntimeTag("INCENTIVE_COIN"));
        assertEquals("MY_LIST", BottomNavigationTabOptions.normalizeRuntimeTag("MY_LIST"));
        assertEquals("INBOX", BottomNavigationTabOptions.normalizeRuntimeTag("NOTIFICATION"));
        assertEquals("PUBLISH", BottomNavigationTabOptions.normalizeRuntimeTag("PUBLISH"));
        assertEquals("PROFILE", BottomNavigationTabOptions.normalizeRuntimeTag("USER"));
        assertTrue(BottomNavigationTabOptions.isRequiredKey("HOME"));
        assertTrue(BottomNavigationTabOptions.isRequiredKey("PROFILE"));
        assertFalse(BottomNavigationTabOptions.isRequiredKey("INBOX"));
        assertEquals("Create", BottomNavigationTabOptions.findOption("publish").label);
    }
}
