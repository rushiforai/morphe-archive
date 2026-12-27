/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** #33: Expand board list on the list Save to sheet, all the way up at the size picked. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = BoardSheetTest.Peeks.class, instrumentedPackages = "app.hushpinterest.extension.pinterest.ui")
public class BoardSheetTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int SCREEN = 2000;
    private static final int HEADER = 100;
    /** The Profile tile, when it sits above the list rather than in it. */
    private static final int PROFILE = 120;
    /** Pinterest's sheet fills its box once it's laid out, as its list's layout makes it. */
    private static final int NATURAL = 1900;

    @After public void reset() {
        PauseForTests.resume();
        Settings.EXPAND_BOARD_LIST.resetToDefault();
        BoardSheet.SIZE.resetToDefault();
        BoardSheet.sheetIdForTests = null;
        BoardSheet.gridIdsForTests = null;
        HookStatus.clear();
    }

    /** Stands in for the sheet's fragment, which Pinterest hands over as an Object. */
    public static final class Fragment {
        private final View view;

        Fragment(View view) {
            this.view = view;
        }

        public View getView() {
            return view;
        }
    }

    /** Pinterest's views: a screen-high wrapper, the box the sheet sits in, the sheet, its header and its list. */
    private static final class Views {
        final FrameLayout root;
        final FrameLayout box;
        final LinearLayout sheet;
        final RecyclerView list;
        /** Pinterest's search box, in the fragment's view beside the box. */
        final EditText search;

        Views(Activity activity) {
            root = new FrameLayout(activity);
            box = new FrameLayout(activity);
            sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setId(View.generateViewId());
            View header = new View(activity);
            sheet.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, HEADER));
            list = new RecyclerView(activity);
            sheet.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            box.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, NATURAL));
            root.addView(box, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            search = new EditText(activity);
            root.addView(search, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            BoardSheet.sheetIdForTests = sheet.getId();
            layout();
        }

        /** Lays the views out after the list asked to, as a list does when its rows change. */
        void layout() {
            list.requestLayout();
            root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(SCREEN, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 1000, SCREEN);
            ShadowLooper.idleMainLooper();
            root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(SCREEN, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 1000, SCREEN);
        }

        int asked() {
            return sheet.getLayoutParams().height;
        }
    }

    private interface Check {
        void run(Views views) throws Exception;
    }

    private static void onSheet(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new Views(controller.get()));
        }
    }

    @Test public void offOrPausedTheSheetOpensPartWayAsItWas() throws Exception {
        onSheet(views -> {
            assertEquals("off by default", BoardSheet.COLLAPSED, UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED));
            assertEquals(NATURAL, views.asked());
            Settings.EXPAND_BOARD_LIST.save(true);
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            assertEquals("paused", BoardSheet.COLLAPSED, UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED));
            assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, views.box.getLayoutParams().height);
        });
    }

    @Test public void fullScreenIsTheDefaultAndFillsTheBox() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            assertEquals(BoardSheet.FULL, BoardSheet.size());
            assertEquals(BoardSheet.EXPANDED, UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED));
            assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, views.box.getLayoutParams().height);
            assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, views.asked());
            views.layout();
            assertEquals(SCREEN, views.sheet.getHeight());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("list sheet opened all the way"));
            assertTrue(report, report.contains("list sheet full screen"));
        });
    }

    @Test public void fitYourBoardsShowsTheHeaderAndEveryRowAndOnlyGrows() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            views.list.rangeForTests = 500;
            assertEquals(BoardSheet.EXPANDED, UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED));
            assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, views.box.getLayoutParams().height);
            assertEquals("the header plus the rows", HEADER + 500, views.asked());
            views.layout();
            assertEquals(HEADER + 500, views.sheet.getHeight());
            assertEquals("the box is the screen, so the sheet sits at its bottom", SCREEN, views.box.getHeight());

            views.search.setText("pa");
            views.list.rangeForTests = 300;
            views.layout();
            assertEquals("a search narrowing the list doesn't shrink it", HEADER + 500, views.asked());

            views.list.rangeForTests = 800;
            views.layout();
            assertEquals("more boards loading grow it", HEADER + 800, views.asked());

            views.list.rangeForTests = 9000;
            views.layout();
            assertEquals("never past the screen", SCREEN, views.asked());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("list sheet fitted to the boards"));
        });
    }

    /**
     * #48: Fit your boards opened as tall as Full screen. Before the list holds every row, its range
     * is the rows it laid out times how many there are, which runs past the real height when the
     * rows differ in height. Once the sheet grew and the list holds them all, the real height wins.
     */
    @Test public void fitDropsTheListsGuessOnceItHoldsEveryRow() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            views.list.rangeForTests = 2600;
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED);
            views.layout();
            assertEquals("a guess past the screen fills it", SCREEN, views.asked());

            views.list.rangeForTests = 450;
            views.layout();
            assertEquals("the list holds every row: their real height", HEADER + 450, views.asked());
            views.layout();
            assertEquals(HEADER + 450, views.sheet.getHeight());
            assertEquals("laying out again keeps it", HEADER + 450, views.asked());

            views.search.setText("pa");
            views.list.rangeForTests = 300;
            views.layout();
            assertEquals("a search narrowing the list still doesn't shrink it", HEADER + 450, views.asked());

            views.list.rangeForTests = 700;
            views.layout();
            assertEquals("more rows grow it", HEADER + 700, views.asked());
        });
    }

    /**
     * #67: with Fit your boards, a gap showed between the last board and Create board. The sheet
     * only grew, so once a row went away (the loading row after the last boards came in) it kept
     * the taller height and the rows no longer reached Create board, which Pinterest pins to the
     * bottom of the screen. With the search box empty and every row in view, the rows' real height
     * wins.
     */
    @Test public void fitShrinksToTheRowsWhenOneGoesAwayAndNothingIsSearched() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            views.list.rangeForTests = 600;
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED);
            views.layout();
            assertEquals("the boards and the loading row", HEADER + 600, views.asked());

            views.list.rangeForTests = 450;
            views.layout();
            assertEquals("the loading row went: the rows' real height", HEADER + 450, views.asked());
            views.layout();
            assertEquals(HEADER + 450, views.sheet.getHeight());

            views.search.setText("pa");
            views.list.rangeForTests = 200;
            views.layout();
            assertEquals("a search narrowing the list doesn't shrink it", HEADER + 450, views.asked());

            views.search.setText("");
            views.list.rangeForTests = 450;
            views.layout();
            assertEquals("clearing the search shows every board at the same height", HEADER + 450, views.asked());
        });
    }

    @Test public void anEmptyListKeepsTheSheetAsItIsUntilRowsCome() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            views.list.rangeForTests = 0;
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED);
            assertEquals(NATURAL, views.asked());
            views.list.rangeForTests = 400;
            views.layout();
            assertEquals(HEADER + 400, views.asked());
        });
    }

    @Test public void showingTheSheetAgainAddsNoSecondFitter() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            views.list.rangeForTests = 500;
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED);
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.EXPANDED);
            views.search.setText("pa");
            views.list.rangeForTests = 300;
            views.layout();
            assertEquals("one fitter, which remembers the tallest", HEADER + 500, views.asked());
        });
    }

    @Test public void otherStatesAndAMissingSheetGoThroughUntouched() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            assertEquals("hidden stays hidden", 5, UiHooks.boardSheetState(new Fragment(views.root), 5));
            assertEquals(NATURAL, views.asked());
            assertEquals("no view yet still opens all the way", BoardSheet.EXPANDED,
                    UiHooks.boardSheetState(new Fragment(null), BoardSheet.COLLAPSED));
            assertEquals("nothing that looks like a fragment", BoardSheet.EXPANDED,
                    UiHooks.boardSheetState(new Object(), BoardSheet.COLLAPSED));
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("list sheet not found"));
        });
    }

    @Test public void anUnknownSavedSizeReadsAsFullScreen() {
        BoardSheet.SIZE.save("half");
        assertEquals(BoardSheet.FULL, BoardSheet.size());
        BoardSheet.SIZE.save(BoardSheet.FIT);
        assertEquals(BoardSheet.FIT, BoardSheet.size());
        BoardSheet.SIZE.save(BoardSheet.OWN);
        assertEquals(BoardSheet.OWN, BoardSheet.size());
    }

    @Test public void pinterestsOwnHeightLeavesTheSheetWherePinterestOpensIt() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.OWN);
            views.list.rangeForTests = 500;
            assertEquals("part way up, as Pinterest asked", BoardSheet.COLLAPSED,
                    UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED));
            assertEquals(BoardSheet.EXPANDED, UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.EXPANDED));
            assertEquals(NATURAL, views.asked());
            assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, views.box.getLayoutParams().height);
            views.layout();
            assertEquals("no fitter came along", NATURAL, views.asked());
            assertEquals("the grid sheet keeps its height too", 73, UiHooks.saveSheetHeight(73));
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("list sheet left at Pinterest's height"));
        });
    }

    @Test public void fitCountsProfileAndTheListsPaddingAndStopsAtTheTopOfTheScreen() throws Exception {
        onSheet(views -> {
            Settings.EXPAND_BOARD_LIST.save(true);
            BoardSheet.SIZE.save(BoardSheet.FIT);
            View profile = new View(views.sheet.getContext());
            views.sheet.addView(profile, 1, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, PROFILE));
            views.list.setPadding(0, 24, 0, 40);
            views.list.rangeForTests = 500;
            views.layout();
            UiHooks.boardSheetState(new Fragment(views.root), BoardSheet.COLLAPSED);
            int fitted = HEADER + PROFILE + 24 + 500 + 40;
            assertEquals("the header, Profile, the list's padding and every row", fitted, views.asked());
            views.layout();
            assertEquals(fitted, views.sheet.getHeight());
            assertEquals("the list then holds every row with nothing to scroll", 24 + 500 + 40, views.list.getHeight());
            views.layout();
            assertEquals("laying out again keeps it", fitted, views.asked());

            views.box.setPadding(0, 30, 0, 0);
            ((ViewGroup.MarginLayoutParams) views.sheet.getLayoutParams()).topMargin = 50;
            views.list.rangeForTests = 9000;
            views.layout();
            assertEquals("a list longer than the screen stops at the box's top", SCREEN - 30 - 50, views.asked());
        });
    }

    /** The height Pinterest gives the grid Save to sheet, sized for three boards, how much of it shows at rest, and its footer's. */
    private static final int GRID = 1400, PEEK = 1200, FOOTER = 200;

    /** What the patch writes into the peek stubs, for the stand-in behavior. */
    @Implements(value = BoardSheet.class, isInAndroidSdk = false)
    public static class Peeks {
        @Implementation protected static int peekOf(Object behavior) { return ((BottomSheetBehavior) behavior).peek; }
        @Implementation protected static void peekTo(Object behavior, int peek) {
            ((BottomSheetBehavior) behavior).peek = peek;
            ((BottomSheetBehavior) behavior).kept = peek;
        }
    }

    /** The sheet's layout params, which hold its bottom sheet behavior as the coordinator's do. */
    private static final class Behaved extends FrameLayout.LayoutParams {
        final Object behavior;

        Behaved(Object behavior) {
            super(ViewGroup.LayoutParams.MATCH_PARENT, GRID, Gravity.BOTTOM);
            this.behavior = behavior;
        }
    }

    /** The grid Save to sheet's views: the sheet resting on the bottom of the screen, and its footer pinned there over it. */
    private static final class Grid {
        final FrameLayout root;
        final LinearLayout sheet;
        final RecyclerView list;
        final View footer;
        final BottomSheetBehavior behavior = new BottomSheetBehavior(PEEK);

        Grid(Activity activity, int rows) {
            this(activity, rows, true);
        }

        Grid(Activity activity, int rows, boolean behaved) {
            root = new FrameLayout(activity);
            FrameLayout coordinator = new FrameLayout(activity);
            sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setId(View.generateViewId());
            sheet.addView(new View(activity), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, HEADER));
            list = new RecyclerView(activity);
            list.rangeForTests = rows;
            sheet.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            coordinator.addView(sheet, behaved ? new Behaved(behavior)
                    : new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, GRID, Gravity.BOTTOM));
            footer = new View(activity);
            footer.setId(View.generateViewId());
            coordinator.addView(footer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, FOOTER, Gravity.BOTTOM));
            root.addView(coordinator, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            BoardSheet.gridIdsForTests = new int[]{sheet.getId(), footer.getId()};
            layout();
        }

        void layout() {
            list.requestLayout();
            for (int pass = 0; pass < 2; pass++) {
                root.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(SCREEN, View.MeasureSpec.EXACTLY));
                root.layout(0, 0, 1000, SCREEN);
                ShadowLooper.idleMainLooper();
            }
        }
    }

    /**
     * Fit your boards has the grid sheet rest with its boards ending where its footer starts: its
     * bottom sheet shows that much of it at rest, and Pinterest's controller keeps the same to put
     * back. Its height stays Pinterest's, taller than that, so a drag up has room and doesn't close it.
     */
    @Test public void fitRestsTheGridSheetWhereItsBoardsEndAtTheFooterAndKeepsItsHeight() throws Exception {
        Settings.EXPAND_BOARD_LIST.save(true);
        BoardSheet.SIZE.save(BoardSheet.FIT);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Grid grid = new Grid(controller.get(), 600);
            UiHooks.saveSheetView(grid.root);
            grid.layout();
            int need = HEADER + 600 + FOOTER;
            assertEquals("the header, the boards and the footer's room show at rest", need, grid.behavior.peek);
            assertEquals("Pinterest's controller puts the same back", need, grid.behavior.kept);
            assertEquals("the boards end where Create new board starts", grid.footer.getTop(), SCREEN - need + HEADER + 600);
            assertEquals("the sheet keeps Pinterest's height", GRID, grid.sheet.getLayoutParams().height);
            assertTrue("room to go up from where it rests", grid.sheet.getLayoutParams().height > grid.behavior.peek);

            // More boards than Pinterest shows at rest rest where Pinterest has them.
            grid.list.rangeForTests = 1800;
            grid.layout();
            assertEquals(PEEK, grid.behavior.peek);
            assertEquals(GRID, grid.sheet.getLayoutParams().height);
        }

        // A sheet without a bottom sheet behavior, and Full screen, are left to Pinterest.
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Grid grid = new Grid(controller.get(), 600, false);
            UiHooks.saveSheetView(grid.root);
            grid.layout();
            assertEquals(GRID, grid.sheet.getLayoutParams().height);
            assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("grid sheet has no bottom sheet behavior"));
        }
        BoardSheet.SIZE.save(BoardSheet.FULL);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Grid grid = new Grid(controller.get(), 600);
            UiHooks.saveSheetView(grid.root);
            grid.layout();
            assertEquals(PEEK, grid.behavior.peek);
            assertEquals(GRID, grid.sheet.getLayoutParams().height);
        }
    }
}
