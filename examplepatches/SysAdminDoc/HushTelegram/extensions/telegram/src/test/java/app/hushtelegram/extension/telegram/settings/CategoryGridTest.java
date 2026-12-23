/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 *
 * The cases follow HushGram's CategoryGridTest (https://github.com/SysAdminDoc/HushGram at
 * 28c5df9ec, GPL-3.0), for HushTelegram's grid, whose tiles open the category pages and Changed
 * switches.
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * The main page's categories as a grid of tiles: the same categories in the same order, Changed
 * switches last, opened on their own pages, with a switch on the list view's small card that is
 * kept like the list view.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class CategoryGridTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTelegramPreferenceFragment page;

    @Before public void open() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
    }

    @After public void close() {
        controller.close();
        PatchFamily.inBuildForTests = null;
        org.robolectric.RuntimeEnvironment.getApplication()
                .getSharedPreferences(SettingsNavigation.VIEW_STORE, Context.MODE_PRIVATE).edit().clear().commit();
        PauseForTests.resume();
    }

    /**
     * One tile per category, in the order the group cards list them, then Changed switches, each
     * with the row's name and what its page holds on its colored tile. The group names and the rows
     * give way to the one grid row.
     */
    @Test public void theGridShowsEveryCategoryInTheGroupCardsOrder() {
        List<String> ids = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        List<String> details = new ArrayList<>();
        int groupNames = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (row instanceof SettingsNavigation.GroupLabel) groupNames++;
            String id;
            if (SettingsNavigation.CHANGED.equals(row.getKey())) id = SettingsNavigation.CHANGED_PAGE;
            else if (row.getKey() != null && row.getKey().startsWith("section_")) id = row.getKey().substring("section_".length());
            else continue;
            ids.add(id);
            titles.add(String.valueOf(row.getTitle()));
            details.add(row.getSummary() == null ? null : String.valueOf(row.getSummary()));
        }
        assertEquals("13 categories and Changed switches", 14, ids.size());
        assertEquals(SettingsNavigation.CHANGED_PAGE, ids.get(ids.size() - 1));
        assertEquals(5, groupNames);
        int rows = list().getCount();
        assertFalse(contains(CategoryGrid.KEY));

        tap(SettingsNavigation.GRID_TOGGLE);
        assertTrue(page.navigation.gridMode());
        assertEquals("the grid row in place of five names and fourteen rows", rows - 19 + 1, list().getCount());
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            assertFalse("a group's name over the grid", row instanceof SettingsNavigation.GroupLabel);
            assertFalse("a category row beside the grid", row.getKey() != null && row.getKey().startsWith("section_"));
            assertNotEquals("Changed switches beside the grid", SettingsNavigation.CHANGED, row.getKey());
        }
        assertTrue("the grid isn't above Report a problem",
                position(CategoryGrid.KEY) < position(SettingsNavigation.REPORT));

        CategoryGrid grid = (CategoryGrid) list().getItemAtPosition(position(CategoryGrid.KEY));
        List<String> shown = new ArrayList<>();
        for (CategoryGrid.Tile tile : grid.tiles()) shown.add(tile.id);
        assertEquals(ids, shown);

        View bound = boundGrid();
        List<View> tiles = tiles(bound);
        assertEquals(ids.size(), tiles.size());
        for (int i = 0; i < tiles.size(); i++) {
            View tile = tiles.get(i);
            assertEquals(titles.get(i), ((TextView) tile.findViewById(android.R.id.title)).getText().toString());
            TextView detail = tile.findViewById(android.R.id.summary);
            if (details.get(i) == null) assertNull(ids.get(i) + " has a line its row lacks", detail);
            else assertEquals(details.get(i), detail.getText().toString());
            ImageView icon = (ImageView) ((ViewGroup) tile).getChildAt(0);
            assertEquals(ids.get(i), CategoryTiles.colorOf(ids.get(i)),
                    ((GradientDrawable) icon.getBackground()).getColor().getDefaultColor());
            assertSame(tile, CategoryGrid.tileOf(bound, ids.get(i)));
        }
        // Two columns on a phone, seven lines of two.
        assertEquals(7, ((ViewGroup) bound).getChildCount());
        for (int line = 0; line < 7; line++) {
            assertEquals(2, tiles(((ViewGroup) bound).getChildAt(line)).size());
        }
    }

    /** A screen 600 dp wide or more fits three tiles on a line, and the last line keeps a column's width. */
    @Test @Config(qualifiers = "w700dp-h844dp-night-xhdpi")
    public void aWideScreenGetsThreeColumns() {
        page.navigation.showAsGrid(true);
        View bound = boundGrid();
        LinearLayout first = (LinearLayout) ((ViewGroup) bound).getChildAt(0);
        assertEquals(3, first.getChildCount());
        assertEquals(3, tiles(first).size());
        assertEquals(14, tiles(bound).size());
        assertEquals(5, ((ViewGroup) bound).getChildCount());
        ViewGroup last = (ViewGroup) ((ViewGroup) bound).getChildAt(4);
        assertEquals(3, last.getChildCount());
        assertEquals(2, tiles(last).size());
    }

    /** Laid out, the outer tiles' edges sit where the cards above and below start and end. */
    @Test public void theTilesLineUpWithTheCardsAroundThem() {
        page.navigation.showAsGrid(true);
        list().setSelection(0);
        layout(dialog.getView());
        View row = list().getChildAt(position(CategoryGrid.KEY) - list().getFirstVisiblePosition());
        assertNotNull("the grid isn't on screen", row);
        int[] at = new int[2];
        row.getLocationInWindow(at);
        int listLeft = at[0];
        int listRight = listLeft + row.getWidth();
        assertTrue("the grid row has no width", row.getWidth() > 0);
        int side = Math.round(ScreenColors.CARD_INSET * list().getResources().getDisplayMetrics().density);
        int left = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        for (View tile : tiles(row)) {
            tile.getLocationInWindow(at);
            assertTrue("a tile has no width", tile.getWidth() > 0);
            left = Math.min(left, at[0]);
            right = Math.max(right, at[0] + tile.getWidth());
        }
        assertEquals(listLeft + side, left, 1);
        assertEquals(listRight - side, right, 1);
    }

    /**
     * A tile opens its category's page with the page's name in a screen reader's focus, and Back
     * puts that focus on the same tile, not on the grid's first one.
     */
    @Test public void aTileOpensItsPageAndBackComesBackToTheTile() {
        AccessibilityManager a11y = controller.get().getSystemService(AccessibilityManager.class);
        Shadows.shadowOf(a11y).setEnabled(true);
        Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        page.navigation.showAsGrid(true);
        list().setSelection(0);
        layout(dialog.getView());
        for (String id : new String[]{"Privacy", "Links"}) {
            View tile = CategoryGrid.tileOf(visibleGrid(), id);
            assertNotNull("no tile for " + id, tile);
            int seen = Shadows.shadowOf(a11y).getSentAccessibilityEvents().size();
            assertTrue(tile.performClick());
            ShadowLooper.idleMainLooper();
            assertEquals(id, page.navigation.route());
            layout(dialog.getView());
            assertEquals(id, focusedTitle(a11y, seen));

            seen = Shadows.shadowOf(a11y).getSentAccessibilityEvents().size();
            assertTrue(page.navigation.back());
            layout(dialog.getView());
            assertEquals("", page.navigation.route());
            assertTrue("Back left the grid", page.navigation.gridMode());
            assertTrue(contains(CategoryGrid.KEY));
            assertEquals(id, focusedTitle(a11y, seen));
        }
    }

    /** A tile reads as a button with its category's name and line, and a screen reader's tap opens it. */
    @Test public void aTileIsAButtonNamedByItsCategory() {
        Preference link = (Preference) list().getItemAtPosition(position("section_Links"));
        String expected = link.getSummary() == null ? String.valueOf(link.getTitle())
                : link.getTitle() + "\n" + link.getSummary();
        page.navigation.showAsGrid(true);
        View tile = CategoryGrid.tileOf(boundGrid(), "Links");
        assertNotNull(tile);
        assertTrue(tile.isClickable());
        assertTrue(tile.isFocusable());
        AccessibilityNodeInfo info = tile.createAccessibilityNodeInfo();
        assertEquals(android.widget.Button.class.getName(), String.valueOf(info.getClassName()));
        assertEquals(expected, String.valueOf(info.getContentDescription()));
        assertTrue(info.isClickable());
        assertTrue(info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK));
        ImageView icon = (ImageView) ((ViewGroup) tile).getChildAt(0);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, icon.getImportantForAccessibility());

        assertTrue(tile.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        ShadowLooper.idleMainLooper();
        assertEquals("Links", page.navigation.route());
    }

    /** The Changed switches tile opens that page, and Back comes home to the grid. */
    @Test public void theChangedTileOpensChangedSwitches() {
        page.navigation.showAsGrid(true);
        View tile = CategoryGrid.tileOf(boundGrid(), SettingsNavigation.CHANGED_PAGE);
        assertNotNull("no Changed switches tile", tile);
        assertTrue(tile.performClick());
        ShadowLooper.idleMainLooper();
        assertEquals(SettingsNavigation.CHANGED_PAGE, page.navigation.route());
        assertTrue(page.navigation.back());
        assertTrue(page.navigation.gridMode());
        assertTrue(contains(CategoryGrid.KEY));
    }

    /**
     * The switch sits under Show all settings as a list on the same small grey card, names what a
     * tap shows, and the choice is kept when settings opens again, outside the saved settings.
     */
    @Test public void theSwitchSharesTheListCardAndTheChoiceIsKept() {
        Map<String, Object> before = savedValues();
        int listRow = position(SettingsNavigation.LIST_TOGGLE);
        assertEquals(listRow + 1, position(SettingsNavigation.GRID_TOGGLE));
        Preference toggle = row(SettingsNavigation.GRID_TOGGLE);
        Preference listToggle = row(SettingsNavigation.LIST_TOGGLE);
        assertEquals(CategoryTiles.GREY, CategoryTiles.color(toggle));
        assertEquals("Show categories as a grid", String.valueOf(toggle.getTitle()));
        assertSame("the grid switch is off the list view's card",
                page.navigation.group(listToggle), page.navigation.group(toggle));
        assertNotSame(page.navigation.group(toggle), page.navigation.group(row(SettingsNavigation.REPORT)));
        assertNotSame(page.navigation.group(toggle), page.navigation.group(page.backupRows().get(0)));

        tap(SettingsNavigation.GRID_TOGGLE);
        assertTrue(page.navigation.gridMode());
        assertEquals("Show categories as rows", String.valueOf(row(SettingsNavigation.GRID_TOGGLE).getTitle()));
        assertTrue(controller.get().getSharedPreferences(SettingsNavigation.VIEW_STORE, Context.MODE_PRIVATE)
                .getBoolean(SettingsNavigation.GRID_VIEW, false));

        reopenOn("");
        assertTrue("the grid wasn't kept", page.navigation.gridMode());
        assertTrue(contains(CategoryGrid.KEY));
        assertEquals("Show categories as rows", String.valueOf(row(SettingsNavigation.GRID_TOGGLE).getTitle()));

        tap(SettingsNavigation.GRID_TOGGLE);
        assertFalse(page.navigation.gridMode());
        assertFalse(contains(CategoryGrid.KEY));
        assertTrue(contains("section_Privacy"));
        assertEquals("Show categories as a grid", String.valueOf(row(SettingsNavigation.GRID_TOGGLE).getTitle()));
        reopenOn("");
        assertFalse(page.navigation.gridMode());
        assertTrue(contains("section_Privacy"));
        assertEquals(before, savedValues());
    }

    /** A search and the long list both show rows, with no grid and no switch, and the grid comes back after. */
    @Test public void searchAndTheListViewSetTheGridAside() {
        page.navigation.showAsGrid(true);
        assertTrue(contains(CategoryGrid.KEY));

        EditText search = findSearch(dialog.getView());
        assertNotNull("no search box", search);
        search.setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertFalse("the grid over search results", contains(CategoryGrid.KEY));
        assertFalse(contains(SettingsNavigation.GRID_TOGGLE));
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(page.navigation.back());
        assertTrue(contains(CategoryGrid.KEY));
        assertTrue(contains(SettingsNavigation.GRID_TOGGLE));

        page.navigation.showAsList(true);
        assertFalse("the grid over the long list", contains(CategoryGrid.KEY));
        assertFalse(contains(SettingsNavigation.GRID_TOGGLE));
        assertTrue(contains(Settings.HIDE_ADS.key));
        page.navigation.showAsList(false);
        assertTrue(page.navigation.gridMode());
        assertTrue(contains(CategoryGrid.KEY));
    }

    /** The grid row drawn the way the list draws it, unattached. */
    private View boundGrid() {
        int at = position(CategoryGrid.KEY);
        assertTrue("no grid on the page", at >= 0);
        return list().getAdapter().getView(at, null, list());
    }

    /** The grid row the list has on screen. */
    private View visibleGrid() {
        View row = list().getChildAt(position(CategoryGrid.KEY) - list().getFirstVisiblePosition());
        assertNotNull("the grid isn't on screen", row);
        return row;
    }

    /** Every tile under [view], in drawing order. */
    private static List<View> tiles(View view) {
        List<View> found = new ArrayList<>();
        if (CategoryGrid.TILE_TAG.equals(view.getTag())) found.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) found.addAll(tiles(group.getChildAt(i)));
        }
        return found;
    }

    private static EditText findSearch(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findSearch(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The first text of the last view that took accessibility focus from event [from] on. */
    private static String focusedTitle(AccessibilityManager a11y, int from) {
        String title = null;
        List<android.view.accessibility.AccessibilityEvent> events = Shadows.shadowOf(a11y).getSentAccessibilityEvents();
        for (int i = from; i < events.size(); i++) {
            android.view.accessibility.AccessibilityEvent event = events.get(i);
            if (event.getEventType() != android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) continue;
            title = event.getText().isEmpty() ? null : String.valueOf(event.getText().get(0));
        }
        return title;
    }

    private static void layout(View root) {
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1688, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, 1688);
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1688, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, 1688);
    }

    /** Closes the screen and shows it again the way a restart does, on [state]. */
    private void reopenOn(String state) {
        if (dialog != null && dialog.isAdded()) dialog.dismissAllowingStateLoss();
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        dialog = SettingsDialog.onPage(state);
        dialog.show(controller.get().getFragmentManager(), "hushtelegram_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = page(dialog);
        assertNotNull(page.navigation);
    }

    private static HushTelegramPreferenceFragment page(SettingsDialog dialog) {
        return (HushTelegramPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
    }

    private ListView list() { return dialog.getView().findViewById(android.R.id.list); }

    private boolean contains(String key) {
        return position(key) >= 0;
    }

    private int position(String key) {
        for (int i = 0; i < list().getCount(); i++) {
            if (key.equals(((Preference) list().getItemAtPosition(i)).getKey())) return i;
        }
        return -1;
    }

    private Preference row(String key) {
        int at = position(key);
        assertTrue("no row " + key, at >= 0);
        return (Preference) list().getItemAtPosition(at);
    }

    private static Map<String, Object> savedValues() {
        Map<String, Object> values = new TreeMap<>();
        for (Setting<?> setting : Setting.allLoadedSettings()) values.put(setting.key, setting.savedValue());
        return values;
    }

    private void tap(String key) {
        int at = position(key);
        assertTrue("No visible row " + key, at >= 0);
        View row = list().getAdapter().getView(at, null, list());
        assertTrue(list().performItemClick(row, at, list().getAdapter().getItemId(at)));
        ShadowLooper.idleMainLooper();
    }
}
