/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.general;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ToolbarButtonOrderTest {
    /** The name of an item is its id. A name that is not a button id stands for a button nothing manages. */
    private static List<String> arrange(List<String> toolbar, String saved) {
        return ToolbarButtonOrder.arrange(toolbar,
                name -> ToolbarButton.fromId(name) == null ? null : name,
                ToolbarButtonOrder.parse(saved));
    }

    @Test
    public void emptyOrderLeavesTheToolbarAsItIs() {
        List<String> toolbar = List.of("cast", "create", "notifications", "search", "overflow");
        assertEquals(toolbar, arrange(toolbar, ""));
        assertEquals(toolbar, arrange(toolbar, "  "));
        assertEquals(toolbar, arrange(toolbar, ",,"));
    }

    @Test
    public void movesGhostFirstAndSearchLast() {
        List<String> toolbar = List.of("create", "notifications", "ghost", "search", "settings");
        assertEquals(List.of("ghost", "create", "notifications", "settings", "search"),
                arrange(toolbar, "ghost,create,notifications,settings,search"));
    }

    @Test
    public void unmanagedItemsKeepTheirSlot() {
        List<String> toolbar = List.of("create", "companion", "search", "overflow", "ghost");
        assertEquals(List.of("ghost", "companion", "search", "overflow", "create"),
                arrange(toolbar, "ghost,search,create"));
    }

    @Test
    public void buttonsThatTheOrderDoesNotMentionKeepTheirSlot() {
        List<String> toolbar = List.of("cast", "create", "notifications", "search");
        assertEquals(List.of("cast", "search", "notifications", "create"), arrange(toolbar, "search,create"));
    }

    @Test
    public void idsThatTheToolbarDoesNotHaveAreIgnored() {
        List<String> toolbar = List.of("create", "search");
        assertEquals(List.of("search", "create"),
                arrange(toolbar, "downloads,search,ghost,unknown-button,create"));
        assertEquals(toolbar, arrange(toolbar, "ghost,downloads"));
    }

    @Test
    public void duplicatesCaseAndWhitespaceAreTolerated() {
        List<String> toolbar = List.of("create", "notifications", "search");
        assertEquals(List.of("search", "create", "notifications"),
                arrange(toolbar, " Search , CREATE,search,, create ,notifications"));
        assertEquals(List.of("search", "create", "notifications"),
                ToolbarButtonOrder.parse(" Search , CREATE,search,, create ,notifications"));
    }

    @Test
    public void arrangingTwiceChangesNothing() {
        List<String> toolbar = List.of("cast", "create", "x", "ghost", "search", "settings");
        for (String saved : List.of("search,ghost,cast", "settings,search,ghost,create,cast", "ghost", "downloads")) {
            List<String> once = arrange(toolbar, saved);
            assertEquals(saved, once, arrange(once, saved));
        }
    }

    @Test
    public void twoItemsWithTheSameIdKeepTheirOrder() {
        List<String> toolbar = List.of("search", "x", "search", "create");
        assertEquals(List.of("create", "x", "search", "search"), arrange(toolbar, "create,search"));
    }

    @Test
    public void theInputIsNotChanged() {
        List<String> toolbar = new ArrayList<>(List.of("create", "search"));
        List<String> arranged = arrange(toolbar, "search,create");
        assertEquals(List.of("create", "search"), toolbar);
        assertEquals(List.of("search", "create"), arranged);
    }

    @Test
    public void itemsWithARankAreSortedIntoTheirSlotsAndOthersStay() {
        List<String> items = List.of("c", "x", "a", "y", "b");
        Map<String, Integer> ranks = Map.of("a", 0, "b", 1, "c", 2);

        assertEquals(List.of("a", "x", "b", "y", "c"), ToolbarButtonOrder.arrangeByRank(items, ranks::get));
        assertEquals(items, ToolbarButtonOrder.arrangeByRank(items, item -> null));
    }

    @Test
    public void editorOrderIsTheDefaultOrderForAnEmptyOrAnUnknownSetting() {
        assertEquals(ToolbarButton.defaultOrder(), ToolbarButtonOrder.editorOrder(""));
        assertEquals(ToolbarButton.defaultOrder(), ToolbarButtonOrder.editorOrder("nonsense,,7"));
    }

    @Test
    public void editorOrderShowsAFullOrderAsSaved() {
        List<ToolbarButton> custom = List.of(ToolbarButton.GHOST, ToolbarButton.SEARCH, ToolbarButton.CAST,
                ToolbarButton.MESSAGES, ToolbarButton.CREATE, ToolbarButton.NOTIFICATIONS,
                ToolbarButton.DOWNLOADS, ToolbarButton.SETTINGS);
        assertEquals(custom, ToolbarButtonOrder.editorOrder(ToolbarButtonOrder.serialize(custom)));
    }

    @Test
    public void editorOrderAppliesAPartialOrderLikeTheToolbarDoes() {
        // Ghost and Search swap their slots, and every other button stays where it is.
        List<ToolbarButton> defaults = ToolbarButton.defaultOrder();
        List<ToolbarButton> expected = new ArrayList<>(defaults);
        expected.set(defaults.indexOf(ToolbarButton.GHOST), ToolbarButton.SEARCH);
        expected.set(defaults.indexOf(ToolbarButton.SEARCH), ToolbarButton.GHOST);

        assertEquals(expected, ToolbarButtonOrder.editorOrder("search,ghost"));
    }

    @Test
    public void serializedOrderRoundTrips() {
        List<ToolbarButton> custom = List.of(ToolbarButton.SETTINGS, ToolbarButton.GHOST, ToolbarButton.CAST);
        String serialized = ToolbarButtonOrder.serialize(custom);

        assertEquals("settings,ghost,cast", serialized);
        assertEquals(List.of("settings", "ghost", "cast"), ToolbarButtonOrder.parse(serialized));
        assertEquals("", ToolbarButtonOrder.serialize(List.of()));
    }

    @Test
    public void buttonIdsAreUniqueLowerCaseAndResolveBack() {
        Set<String> ids = new HashSet<>();
        for (ToolbarButton button : ToolbarButton.values()) {
            assertTrue(button.getId(), button.getId().matches("[a-z]+"));
            assertTrue(button.getId(), ids.add(button.getId()));
            assertSame(button, ToolbarButton.fromId(button.getId()));
            assertTrue(button.getLabelKey(), button.getLabelKey().startsWith("revanced_toolbar_button_order_"));
        }
        assertNull(ToolbarButton.fromId("nonsense"));
        assertNull(ToolbarButton.fromId(null));
    }

    @Test
    public void theIdsAreTheOnesWrittenToSavedSettings() {
        // Saved settings and imported settings hold these ids, so they never change once released.
        assertEquals("cast,messages,create,notifications,ghost,search,settings,downloads",
                ToolbarButtonOrder.serialize(ToolbarButton.defaultOrder()));
    }

    @Test
    public void iconNamesMapToTheButtonsYouTubeDrawsThemOn() {
        assertSame(ToolbarButton.CREATE, ToolbarButton.fromIconName("CREATION_ENTRY"));
        assertSame(ToolbarButton.CREATE, ToolbarButton.fromIconName("FAB_CAMERA"));
        assertSame(ToolbarButton.NOTIFICATIONS, ToolbarButton.fromIconName("TAB_ACTIVITY"));
        assertSame(ToolbarButton.NOTIFICATIONS, ToolbarButton.fromIconName("TAB_ACTIVITY_CAIRO"));
        assertSame(ToolbarButton.SEARCH, ToolbarButton.fromIconName("SEARCH"));
        assertSame(ToolbarButton.SEARCH, ToolbarButton.fromIconName("SEARCH_CAIRO"));
        assertSame(ToolbarButton.SEARCH, ToolbarButton.fromIconName("SEARCH_BOLD"));
        assertSame(ToolbarButton.SETTINGS, ToolbarButton.fromIconName("SETTINGS_CAIRO"));
        assertSame(ToolbarButton.DOWNLOADS, ToolbarButton.fromIconName("OFFLINE_DOWNLOAD"));
        assertSame(ToolbarButton.MESSAGES, ToolbarButton.fromIconName("MESSAGE_BUBBLE_OVERLAP"));
        assertNull(ToolbarButton.fromIconName("YOUTUBE_LOGO"));
        assertNull(ToolbarButton.fromIconName(null));

        assertTrue(ToolbarButton.CREATE.matchesIconName("FAB_CAMERA"));
        assertFalse(ToolbarButton.CREATE.matchesIconName("SEARCH"));
    }
}
