package app.template.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import app.template.extension.zalo.settings.SearchIndex.Location;

public class SearchIndexTest {
    private static EnumSet<Location> groups(long mask) {
        EnumSet<Location> groups = EnumSet.noneOf(Location.class);
        for (Location location : Location.values()) {
            if (location.icon != null && SearchIndex.hasRows(location, mask)) groups.add(location);
        }
        return groups;
    }

    @Test
    public void onlyGroupsWithAppliedRowsAreShown() {
        EnumSet<Location> always = EnumSet.of(Location.GENERAL, Location.SETTINGS_BACKUP, Location.UPDATES);
        assertEquals(always, groups(0));
        EnumSet<Location> withPrivacy = EnumSet.copyOf(always);
        withPrivacy.add(Location.PRIVACY);
        assertEquals(withPrivacy, groups(NezumiSettingsPage.FEATURE_LOCKED_CHATS));
        assertEquals(EnumSet.complementOf(EnumSet.of(Location.PAGE, Location.MAIN)), groups(-1L));
    }

    @Test
    public void everyIconIsBundled() throws Exception {
        List<String> bundled = Files.readAllLines(Paths.get("../../patches/src/main/resources/zalo/icons/index.txt"));
        int checked = 0;
        // Ids have gaps, so the last one is above count().
        for (int id = SearchIndex.BASE_ID; checked < SearchIndex.count() && id < SearchIndex.BASE_ID + 10000; id++) {
            SearchIndex.Entry entry = SearchIndex.byId(id);
            if (entry == null) continue;
            assertTrue(entry.key(), bundled.contains("nezumi_ic_" + entry.icon() + ".xml"));
            checked++;
        }
        assertEquals(SearchIndex.count(), checked);
        for (Location location : Location.values()) {
            if (location.icon != null) assertTrue(location.name(), bundled.contains("nezumi_ic_" + location.icon + ".xml"));
        }
    }

    @Test
    public void noIconRepeatsOnAPage() {
        Map<Location, Map<String, String>> pages = new EnumMap<>(Location.class);
        int checked = 0;
        for (int id = SearchIndex.BASE_ID; checked < SearchIndex.count() && id < SearchIndex.BASE_ID + 10000; id++) {
            SearchIndex.Entry entry = SearchIndex.byId(id);
            if (entry == null) continue;
            // Both are four rounded squares.
            String icon = entry.icon().equals("grid_view") ? "more_grid" : entry.icon();
            String other = pages.computeIfAbsent(entry.location(), location -> new HashMap<>())
                .put(icon, entry.key());
            assertNull(entry.location() + " " + entry.icon() + ": " + other + " and " + entry.key(), other);
            checked++;
        }
        assertEquals(SearchIndex.count(), checked);
    }

    @Test
    public void noTwoGroupButtonsShareAnIcon() {
        Set<String> icons = new HashSet<>();
        for (Location location : Location.values()) {
            if (location.icon != null) assertTrue(location.name(), icons.add(location.icon));
        }
    }

    @Test
    public void everyGroupHasAButton() {
        EnumSet<Location> buttons = EnumSet.noneOf(Location.class);
        for (Location[] cluster : NezumiSettingsPage.CLUSTERS) {
            for (Location location : cluster) assertTrue("twice: " + location, buttons.add(location));
        }
        assertEquals(EnumSet.complementOf(EnumSet.of(Location.PAGE, Location.MAIN)), buttons);
    }
}
