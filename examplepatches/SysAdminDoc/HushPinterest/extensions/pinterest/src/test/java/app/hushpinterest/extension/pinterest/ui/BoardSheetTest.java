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
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** #33: Expand board list on the list Save to sheet, all the way up at the size picked. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BoardSheetTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int SCREEN = 2000;
    private static final int HEADER = 100;
    /** Pinterest's sheet fills its box once it's laid out, as its list's layout makes it. */
    private static final int NATURAL = 1900;

    @After public void reset() {
        PauseForTests.resume();
        Settings.EXPAND_BOARD_LIST.resetToDefault();
        BoardSheet.SIZE.resetToDefault();
        BoardSheet.sheetIdForTests = null;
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
    }
}
