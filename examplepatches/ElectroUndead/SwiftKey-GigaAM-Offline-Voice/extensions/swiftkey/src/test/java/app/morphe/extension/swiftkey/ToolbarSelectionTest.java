package app.morphe.extension.swiftkey;

import org.junit.Test;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import static org.junit.Assert.*;

public class ToolbarSelectionTest {
    private LinkedHashMap<Integer, String> available() {
        LinkedHashMap<Integer, String> result = new LinkedHashMap<>();
        result.put(4, "GIF"); result.put(2, "Clipboard"); result.put(0, "Settings"); result.put(16, "More");
        return result;
    }
    @Test public void respectsOrderAndRemovesDuplicates() {
        assertEquals(Arrays.asList("Clipboard", "GIF", "More"),
            ToolbarSelection.choose(available(), Arrays.asList(2, 2, 4), 7));
    }
    @Test public void keepsOnlySelectedItemsWithoutEmptySlots() {
        assertEquals(Arrays.asList("Clipboard", "More"), ToolbarSelection.choose(available(), List.of(2), 7));
    }
    @Test public void preservesMoreAndLimitsToAvailableWidth() {
        assertEquals(Arrays.asList("Clipboard", "GIF", "More"),
            ToolbarSelection.choose(available(), Arrays.asList(2, 4, 0, 16), 3));
    }
    @Test public void unavailableSelectionFallsBackToSettings() {
        assertEquals(Arrays.asList("Settings", "More"), ToolbarSelection.choose(available(), List.of(999), 7));
    }
    @Test public void unavailableSettingsFallsBackToExistingFeature() {
        LinkedHashMap<Integer, String> items = available(); items.remove(0);
        assertEquals(Arrays.asList("GIF", "More"), ToolbarSelection.choose(items, List.of(), 1));
    }
    @Test public void parsesDamagedPreferencesWithoutDuplicatesOrMore() {
        assertEquals(Arrays.asList(2, 4), ToolbarSelection.parse("2,garbage,4,2,16,-3,"));
        assertEquals("2,4", ToolbarSelection.encode(Arrays.asList(2, 4, 2, 16, -1)));
    }
    @Test public void splitPlacesOverflowedSelectedItemsFirstInOverflow() {
        LinkedHashMap<Integer, String> items = new LinkedHashMap<>();
        items.put(1, "Themes");
        items.put(2, "Clipboard");
        items.put(3, "Emoji");
        items.put(4, "GIF");
        items.put(5, "Stickers");
        items.put(10, "Translator");
        items.put(15, "Resize");
        items.put(0, "Settings");
        items.put(21, "Incognito");
        items.put(16, "More");
        List<Integer> requested = Arrays.asList(1, 2, 3, 4, 5, 10, 15, 0);
        ToolbarSelection.Split<String> split = ToolbarSelection.split(items, requested, 7);
        assertEquals(Arrays.asList("Themes", "Clipboard", "Emoji", "GIF", "Stickers", "Translator"), split.dynamic);
        assertEquals(List.of("More"), split.fixed);
        assertEquals(Arrays.asList("Resize", "Settings", "Incognito"), split.overflow);
    }
    @Test public void splitKeepsUnselectedStockItemsReachableInOverflow() {
        ToolbarSelection.Split<String> split = ToolbarSelection.split(available(), Arrays.asList(2, 4), 7);
        assertEquals(Arrays.asList("Clipboard", "GIF"), split.dynamic);
        assertEquals(List.of("More"), split.fixed);
        assertEquals(List.of("Settings"), split.overflow);
    }
    @Test public void capacityFitsEightIconsPlusMoreOn360dpScreen() {
        assertEquals(9, ToolbarHooks.computeCapacity(1080, 3.0f));
        assertEquals(9, ToolbarHooks.computeCapacity(Math.round(344 * 3f), 3.0f));
        assertEquals(10, ToolbarHooks.computeCapacity(Math.round(411 * 3f), 3.0f));
    }
    @Test public void effectiveCapacityRespectsManualOverrideAndClamps() {
        assertEquals(9, ToolbarHooks.effectiveCapacity(1080, 3.0f, 0));
        assertEquals(10, ToolbarHooks.effectiveCapacity(Math.round(411 * 3f), 3.0f, 0));
        assertEquals(11, ToolbarHooks.effectiveCapacity(1080, 3.0f, 10));
        assertEquals(3, ToolbarHooks.effectiveCapacity(1080, 3.0f, 1));
        assertEquals(13, ToolbarHooks.effectiveCapacity(1080, 3.0f, 99));
    }
    @Test public void splitOverflowOnlySelectedHidesUncheckedAndKeepsSettingsFallback() {
        LinkedHashMap<Integer, String> items = new LinkedHashMap<>();
        items.put(1, "Themes");
        items.put(2, "Clipboard");
        items.put(3, "Emoji");
        items.put(0, "Settings");
        items.put(47, "Feedback");
        items.put(16, "More");

        ToolbarSelection.Split<String> split = ToolbarSelection.split(
            items, Arrays.asList(1, 2, 3), 3, true);
        assertEquals(Arrays.asList("Themes", "Clipboard"), split.dynamic);
        assertEquals(List.of("More"), split.fixed);
        assertEquals(Arrays.asList("Emoji", "Settings"), split.overflow);

        ToolbarSelection.Split<String> withSettingsOnBar = ToolbarSelection.split(
            items, Arrays.asList(0, 2, 3), 3, true);
        assertEquals(Arrays.asList("Settings", "Clipboard"), withSettingsOnBar.dynamic);
        assertEquals(List.of("Emoji"), withSettingsOnBar.overflow);
    }
}
