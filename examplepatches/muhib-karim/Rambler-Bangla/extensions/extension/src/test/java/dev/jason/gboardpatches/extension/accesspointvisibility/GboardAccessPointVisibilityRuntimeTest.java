package dev.jason.gboardpatches.extension.accesspointvisibility;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public final class GboardAccessPointVisibilityRuntimeTest {
    private SharedPreferences preferences;

    @Before public void setUp() {
        preferences = RuntimeEnvironment.getApplication().getSharedPreferences("access-point-visibility-test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
    }

    @Test public void visibleListIsReturnedUntouchedWhenNothingIsHidden() {
        List<Object> points = Arrays.asList(new Point("web_search"), new Point("sticker"));
        assertEquals(points, GboardAccessPointVisibilityRuntime.filterAccessPoints(points, preferences));
    }

    @Test public void hiddenTokenIsRemovedAndOthersKeepTheirOrder() {
        assertTrue(GboardAccessPointVisibilityRuntime.setHidden(preferences, "sticker", true));
        List<Object> filtered = GboardAccessPointVisibilityRuntime.filterAccessPoints(
                Arrays.asList(new Point("web_search"), new Point("sticker"), new Point("translate")), preferences);
        assertEquals(2, filtered.size());
        assertEquals("web_search", ((Point) filtered.get(0)).b);
        assertEquals("translate", ((Point) filtered.get(1)).b);
    }

    @Test public void hidingEveryItemFallsBackToTheFullListSoTheToolbarNeverEmpties() {
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "sticker", true);
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "translate", true);
        List<Object> points = Arrays.asList(new Point("sticker"), new Point("translate"));
        assertEquals(points, GboardAccessPointVisibilityRuntime.filterAccessPoints(points, preferences));
    }

    @Test public void unknownItemsAndNullListsStaySafe() {
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "sticker", true);
        List<Object> points = new ArrayList<>();
        points.add("not-a-descriptor");
        points.add(null);
        points.add(new Point("sticker"));
        assertEquals(2, GboardAccessPointVisibilityRuntime.filterAccessPoints(points, preferences).size());
        assertSame(null, GboardAccessPointVisibilityRuntime.filterAccessPoints((List<Object>) null, preferences));
        assertFalse(GboardAccessPointVisibilityRuntime.isHidden(preferences, null));
    }

    @Test public void resetAndUnhideRestoreTheToken() {
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "ocr", true);
        assertTrue(GboardAccessPointVisibilityRuntime.isHidden(preferences, "ocr"));
        assertTrue(GboardAccessPointVisibilityRuntime.setHidden(preferences, "ocr", false));
        assertFalse(GboardAccessPointVisibilityRuntime.isHidden(preferences, "ocr"));
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "ocr", true);
        assertTrue(GboardAccessPointVisibilityRuntime.reset(preferences));
        assertFalse(GboardAccessPointVisibilityRuntime.isHidden(preferences, "ocr"));
    }

    @Test public void coldStartFallbackExcludesDisabledOptionalItemsUnlessHidden() {
        List<GboardAccessPointVisibilitySettingsFeature.Item> items = GboardAccessPointVisibilitySettingsFeature.buildItems(
                Collections.emptyList(), Collections.emptySet());
        List<String> tokens = new ArrayList<>();
        for (GboardAccessPointVisibilitySettingsFeature.Item item : items) tokens.add(item.token);
        assertTrue("stock item missing", tokens.contains("web_search"));
        assertTrue("stock item missing", tokens.contains("sticker"));
        for (String gated : new String[] {"rambler_enhancements", "custom_top_row_panel", "rambler_bangla_ai",
                "rambler_voice_orb", "rambler_voice_translate", "second_toolbar_toggle"}) {
            assertFalse("disabled optional item must not appear as a phantom toggle: " + gated, tokens.contains(gated));
        }
        List<GboardAccessPointVisibilitySettingsFeature.Item> withHidden = GboardAccessPointVisibilitySettingsFeature.buildItems(
                Collections.emptyList(), new HashSet<>(Collections.singletonList("rambler_bangla_ai")));
        GboardAccessPointVisibilitySettingsFeature.Item hiddenAi = null;
        for (GboardAccessPointVisibilitySettingsFeature.Item item : withHidden) {
            if ("rambler_bangla_ai".equals(item.token)) hiddenAi = item;
        }
        assertTrue("already-hidden optional token must remain visible to unhide", hiddenAi != null && "Bangla AI".equals(hiddenAi.label));
    }

    @Test public void liveCatalogShowsOnlyRegisteredItemsPlusHiddenTokens() {
        List<GboardAccessPointVisibilitySettingsFeature.Item> live = Arrays.asList(
                new GboardAccessPointVisibilitySettingsFeature.Item("sticker", "Sticker"),
                new GboardAccessPointVisibilitySettingsFeature.Item("rambler_enhancements", "Rambler"));
        List<GboardAccessPointVisibilitySettingsFeature.Item> items = GboardAccessPointVisibilitySettingsFeature.buildItems(
                live, new HashSet<>(Collections.singletonList("rambler_bangla_ai")));
        List<String> tokens = new ArrayList<>();
        for (GboardAccessPointVisibilitySettingsFeature.Item item : items) tokens.add(item.token);
        assertEquals(Arrays.asList("sticker", "rambler_enhancements", "rambler_bangla_ai"), tokens);
        assertFalse("unregistered stock item must not appear when live catalog is loaded", tokens.contains("ocr"));
        assertFalse("unregistered optional item must not appear when live catalog is loaded", tokens.contains("rambler_voice_translate"));
    }

    private static final class Point {
        final String b;
        Point(String token) { this.b = token; }
    }
}
