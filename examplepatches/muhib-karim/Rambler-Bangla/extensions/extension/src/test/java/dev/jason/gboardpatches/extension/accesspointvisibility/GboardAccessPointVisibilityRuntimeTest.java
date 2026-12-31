package dev.jason.gboardpatches.extension.accesspointvisibility;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.FrameLayout;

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

    @Test public void hidingEveryItemReturnsAnEmptyList() {
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "sticker", true);
        GboardAccessPointVisibilityRuntime.setHidden(preferences, "translate", true);
        List<Object> points = Arrays.asList(new Point("sticker"), new Point("translate"));
        assertTrue(GboardAccessPointVisibilityRuntime.filterAccessPoints(points, preferences).isEmpty());
    }

    @Test public void hidingAllButOneItemKeepsOnlyTheRemainingItem() {
        assertTrue(GboardAccessPointVisibilityRuntime.setHidden(preferences, "sticker", true));
        assertTrue(GboardAccessPointVisibilityRuntime.setHidden(preferences, "translate", true));
        List<Object> filtered = GboardAccessPointVisibilityRuntime.filterAccessPoints(
                Arrays.asList(new Point("web_search"), new Point("sticker"), new Point("resize"), new Point("translate")), preferences);
        assertEquals(Arrays.asList("web_search", "resize"), Arrays.asList(((Point) filtered.get(0)).b, ((Point) filtered.get(1)).b));
    }

    @Test public void refreshControllerReplaysTheFilteredListIntoTheActiveController() {
        FakeController controller = new FakeController();
        GboardAccessPointVisibilityRuntime.refreshController(controller);
        assertEquals(1, controller.updateCount);
        assertEquals("sticker", controller.lastToken);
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

    @Test public void panelEditButtonIsHiddenWhenPanelHasNoItemsAndRestoredWhenItemsReturn() {
        Context context = RuntimeEnvironment.getApplication();
        FakeAccessPointsPanel panel = new FakeAccessPointsPanel(context, true);
        panel.editButton.setVisibility(View.VISIBLE);

        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.GONE, panel.editButton.getVisibility());

        panel.a.add(new Object());
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.VISIBLE, panel.editButton.getVisibility());

        panel.j = false;
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.GONE, panel.editButton.getVisibility());

        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(null);
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(new View(context));
    }

    @Test public void panelEditButtonFollowsQTrueThenSinglePageSetItemsAndLiveClearSequence() {
        Context context = RuntimeEnvironment.getApplication();
        FakeAccessPointsPanelWithField panel = new FakeAccessPointsPanelWithField(context, true);
        // Simulate Gboard mwv.F()/M(): q(true) runs while panel.a is still empty.
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.GONE, panel.f.getVisibility());

        // Single-page m(list) does not toggle PageIndicatorView; the new m()->o() hook restores f.
        panel.a.add(new Object());
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.VISIBLE, panel.f.getVisibility());

        // Live hide from 1 page to 0 items hides f again through m()->o().
        panel.a.clear();
        GboardAccessPointVisibilityRuntime.onAccessPointsPanelLayout(panel);
        assertEquals(View.GONE, panel.f.getVisibility());
    }

    private static final class Point {
        final String b;
        Point(String token) { this.b = token; }
    }

    static final class FakeAccessPointsPanel extends FrameLayout {
        final List<Object> a = new ArrayList<>();
        boolean j;
        final View editButton;

        FakeAccessPointsPanel(Context context, boolean editMode) {
            super(context);
            j = editMode;
            editButton = new View(context);
            editButton.setId(0x7f0b0089);
            addView(editButton);
        }
    }

    static final class FakeAccessPointsPanelWithField extends FrameLayout {
        final List<Object> a = new ArrayList<>();
        boolean j;
        final View f;

        FakeAccessPointsPanelWithField(Context context, boolean editMode) {
            super(context);
            j = editMode;
            f = new View(context);
            // Intentionally omit 0x7f0b0089 ID to verify field `f` lookup takes priority.
            addView(f);
        }
    }

    static final class FakeController {
        final Object j = new Object();
        int updateCount;
        String lastToken;
        public List<Object> w() { return Collections.singletonList(new Point("sticker")); }
        public void E(List<?> list) {
            updateCount++;
            lastToken = list.isEmpty() ? null : ((Point) list.get(0)).b;
        }
        public void G() { throw new AssertionError("E(List) should be used when the panel field exists"); }
    }
}
