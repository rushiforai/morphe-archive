/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Always ask for a board: what the three hooks answer. The router and the grid ask whether a Save
 * Pinterest would send straight to the profile should open the Save to sheet, and the experience
 * check asks whether the server's quick save should be turned down. Names are 14.46.0's.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SaveToBoardTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** Stands in for Pinterest's experience enum, by the names 14.46.0's carries. */
    public enum Experience { ANDROID_QUICKSAVE, ANDROID_QUICKSAVE_BOARD_CREATE_EDU, ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP }

    /** Stands in for the router's own call that opens the Save to sheet. */
    private static final Runnable PICKER = () -> { };

    @Before public void on() {
        Settings.ALWAYS_ASK_FOR_BOARD.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.ALWAYS_ASK_FOR_BOARD.resetToDefault();
        Settings.BOARD_ORDER_WHEN_SAVING.resetToDefault();
    }

    @Test public void startsOff() {
        Settings.ALWAYS_ASK_FOR_BOARD.resetToDefault();
        assertFalse(Settings.ALWAYS_ASK_FOR_BOARD.get());
        assertFalse(SaveToBoard.opensPicker(PICKER));
        assertFalse(SaveToBoard.asksForBoard());
        assertFalse(SaveToBoard.skipsHolidaySave());
        assertFalse(SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE));
    }

    @Test public void onEverySaveThatSkipsThePickerOpensItInstead() {
        assertTrue("a pin page Save goes to the sheet", SaveToBoard.opensPicker(PICKER));
        assertTrue("a grid or long-press Save goes to the sheet", SaveToBoard.asksForBoard());
        assertTrue("a Holiday finds pin takes the path to the sheet", SaveToBoard.skipsHolidaySave());
        assertTrue("the server's quick save is turned down", SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE));
    }

    @Test public void theBoardOrderSwitchDoesntHaveToBeOn() {
        Settings.BOARD_ORDER_WHEN_SAVING.save(false);
        assertTrue(SaveToBoard.opensPicker(PICKER));
        assertTrue(SaveToBoard.asksForBoard());
        assertTrue(SaveToBoard.skipsHolidaySave());
        assertTrue(SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE));
    }

    @Test public void withNoSheetToOpenTheProfileSaveStays() {
        assertFalse("nothing to open means Pinterest's own path", SaveToBoard.opensPicker(null));
    }

    @Test public void onlyTheQuickSaveExperienceIsTurnedDown() {
        assertFalse("its board-create tip is a different experience",
                SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE_BOARD_CREATE_EDU));
        assertFalse(SaveToBoard.declinesQuicksave(Experience.ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP));
        assertFalse("an unreadable experience stays", SaveToBoard.declinesQuicksave(null));
        assertFalse("a non-enum stays", SaveToBoard.declinesQuicksave("ANDROID_QUICKSAVE"));
    }

    @Test public void offOrPausedNothingChanges() {
        Settings.ALWAYS_ASK_FOR_BOARD.save(false);
        assertFalse(SaveToBoard.opensPicker(PICKER));
        assertFalse(SaveToBoard.asksForBoard());
        assertFalse(SaveToBoard.skipsHolidaySave());
        assertFalse(SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE));
        Settings.ALWAYS_ASK_FOR_BOARD.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(SaveToBoard.opensPicker(PICKER));
        assertFalse(SaveToBoard.asksForBoard());
        assertFalse(SaveToBoard.skipsHolidaySave());
        assertFalse(SaveToBoard.declinesQuicksave(Experience.ANDROID_QUICKSAVE));
    }
}
