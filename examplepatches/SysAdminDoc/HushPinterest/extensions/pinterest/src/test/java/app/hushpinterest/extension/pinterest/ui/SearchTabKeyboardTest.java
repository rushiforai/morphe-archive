/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.ui.UiHooksForTests.Screen;
import app.hushpinterest.extension.pinterest.ui.UiHooksForTests.SearchWindow;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** A second press on Search goes to the search bar (#42, #59). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SearchTabKeyboardTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private SearchWindow window;

    @Before public void window() {
        HookStatus.clear();
        window = new SearchWindow();
        Settings.SEARCH_TAB_KEYBOARD.save(true);
    }

    @After public void restore() {
        Settings.SEARCH_TAB_KEYBOARD.resetToDefault();
        HookStatus.clear();
    }

    @Test public void aSecondPressTapsTheMiddleOfTheSearchBar() {
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(1, window.downs);
        assertEquals(1, window.ups);
        assertEquals("the holder's left, the bar's left, half its width", 10 + 30 + 100, window.x, 0.01f);
        assertEquals("the holder's top, the bar's top, half its height", 20 + 40 + 20, window.y, 0.01f);
    }

    @Test public void offLeavesThePressToPinterest() {
        Settings.SEARCH_TAB_KEYBOARD.save(false);
        assertEquals(0, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(0, window.downs);
    }

    @Test public void theFirstPressFromAnotherScreenStillNavigates() {
        assertEquals(0, window.press(window.searchTab, Screen.HOME_FEED));
        assertEquals(0, window.downs);
    }

    @Test public void anotherTabStillNavigates() {
        assertEquals(0, window.press(window.homeTab, Screen.SEARCH_LANDING));
        assertEquals(0, window.downs);
    }

    @Test public void aHiddenSearchBarLeavesThePressToPinterest() {
        window.holder.setVisibility(View.GONE);
        assertEquals(0, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(0, window.downs);
    }

    @Test public void aTapNothingTakesLeavesThePressToPinterest() {
        window.takesTouches = false;
        assertEquals(0, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals("no lift after a press nothing took", 0, window.ups);
        assertEquals(1, counted("search bar took no tap"));
    }

    @Test public void aTakenPressIsCounted() {
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(1, counted("search bar tapped"));
    }

    /** Pinterest's header gives the bar's text its click, and that click opens typing. */
    @Test public void theSearchTextsOwnClickOpensTyping() {
        int[] clicks = {0};
        window.text.setOnClickListener(view -> clicks[0]++);
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(1, clicks[0]);
        assertEquals("no touch was made up", 0, window.downs);
        assertEquals(1, counted("search bar tapped"));
    }

    /** A quick double tap from Home: the second press lands before the Search page is up (#59). */
    @Test public void aQuickSecondPressTapsTheSearchBarOnceThePageShowsIt() {
        window.holder.setVisibility(View.GONE);
        assertEquals("the first press navigates", 0, window.press(window.searchTab, Screen.HOME_FEED));
        assertEquals("the second goes on to Pinterest too", 0, window.press(window.searchTab, Screen.HOME_FEED));
        window.later(100, Screen.HOME_FEED);
        assertEquals("nothing is tapped before the page shows", 0, window.downs);
        window.holder.setVisibility(View.VISIBLE);
        window.later(100, Screen.SEARCH_LANDING);
        assertEquals(1, window.downs);
        assertEquals(1, window.ups);
        assertEquals(1, counted("waiting for the search bar"));
        assertEquals(1, counted("search bar tapped once the page showed"));
        window.later(InterfaceControls.SEARCH_WAIT_MS, Screen.SEARCH_LANDING);
        assertEquals("the bar is tapped once", 1, window.downs);
    }

    @Test public void aSecondPressAfterTheQuickWindowStillNavigates() {
        window.holder.setVisibility(View.GONE);
        assertEquals(0, window.press(window.searchTab, Screen.HOME_FEED));
        window.later(InterfaceControls.SECOND_PRESS_MS + 1, Screen.HOME_FEED);
        assertEquals(0, window.press(window.searchTab, Screen.HOME_FEED));
        window.holder.setVisibility(View.VISIBLE);
        window.later(InterfaceControls.SEARCH_WAIT_MS * 2, Screen.SEARCH_LANDING);
        assertEquals(0, window.downs);
        assertEquals(0, counted("waiting for the search bar"));
    }

    @Test public void aWaitingPressGivesUpWhenThePageNeverShows() {
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        window.press(window.searchTab, Screen.HOME_FEED);
        window.later(InterfaceControls.SEARCH_WAIT_MS + 100, Screen.HOME_FEED);
        window.holder.setVisibility(View.VISIBLE);
        window.later(InterfaceControls.SEARCH_WAIT_MS, Screen.SEARCH_LANDING);
        assertEquals(0, window.downs);
        assertEquals(1, counted("search bar never showed"));
    }

    @Test public void anotherTabDropsAWaitingPress() {
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals(0, window.press(window.homeTab, Screen.HOME_FEED));
        window.holder.setVisibility(View.VISIBLE);
        window.later(InterfaceControls.SEARCH_WAIT_MS, Screen.SEARCH_LANDING);
        assertEquals(0, window.downs);
    }

    /** The floating bar's own search bar opens typing from Pinterest's side, so the press stays Pinterest's. */
    @Test public void theFloatingBarsSearchBarIsLeftToPinterest() {
        window.pill();
        assertEquals(0, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(0, window.downs);
        assertEquals(1, counted("search bar is in the bottom bar"));
    }

    @Test public void aWaitingPressStopsWhenTheFloatingBarShowsItsSearchBar() {
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        window.press(window.searchTab, Screen.HOME_FEED);
        window.pill();
        window.holder.setVisibility(View.VISIBLE);
        window.later(InterfaceControls.SEARCH_WAIT_MS, Screen.SEARCH_LANDING);
        assertEquals(0, window.downs);
        assertEquals(1, counted("search bar is in the bottom bar"));
    }

    /** How many times the navigation family counted [what], from the report a support export carries. */
    private static long counted(String what) {
        for (String line : HookStatus.report()) {
            if (!line.startsWith(FamilyNames.HIDE_NAVIGATION_BUTTONS + ":")) continue;
            int at = line.indexOf("Counted: ");
            if (at < 0) return 0;
            for (String count : line.substring(at + "Counted: ".length()).split(", ")) {
                int space = count.lastIndexOf(' ');
                if (count.substring(0, space).equals(what)) return Long.parseLong(count.substring(space + 1));
            }
        }
        return 0;
    }
}
