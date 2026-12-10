/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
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

    /** On a Galaxy S22 the Search page's field sits in static_search_bar, with no header_bar (#63). */
    @Test public void aSecondPressFindsTheSearchBarInAStaticSearchBar() {
        window = new SearchWindow("static_search_bar");
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        assertEquals(1, window.downs);
        assertEquals(1, window.ups);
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
        assertEquals("the second is held from Pinterest", 1, window.press(window.searchTab, Screen.HOME_FEED));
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

    /**
     * #59 on a slow phone: the page shows its search bar well after a second, and Pinterest's handler
     * never gets the held press, so it can't select Search again or push another Search page on top
     * of typing.
     */
    @Test public void aHeldPressWaitsForASlowPhoneAndPinterestNeverRunsIt() {
        int[] pinterest = pinterestHandler();
        window.holder.setVisibility(View.GONE);
        assertEquals(0, window.press(window.searchTab, Screen.HOME_FEED));
        assertEquals(1, window.press(window.searchTab, Screen.HOME_FEED));
        window.later(2500, Screen.HOME_FEED);
        assertEquals(0, window.downs);
        window.holder.setVisibility(View.VISIBLE);
        window.later(100, Screen.SEARCH_LANDING);
        assertEquals(1, window.downs);
        assertEquals(1, counted("search bar tapped once the page showed"));
        window.later(InterfaceControls.SEARCH_WAIT_MS * 2, Screen.SEARCH_LANDING);
        assertEquals("Pinterest's handler never ran the held press", 0, pinterest[0]);
        assertEquals(0, counted("held press handed back"));
    }

    /** No press is lost: when the page never shows, Pinterest's handler gets the held press once. */
    @Test public void aHeldPressGoesBackToPinterestWhenThePageNeverShows() {
        int[] pinterest = pinterestHandler();
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals(1, window.press(window.searchTab, Screen.HOME_FEED));
        window.later(InterfaceControls.SEARCH_WAIT_MS - 100, Screen.HOME_FEED);
        assertEquals(0, pinterest[0]);
        window.later(200, Screen.HOME_FEED);
        assertEquals("handed back once, and the hook let it through", 1, pinterest[0]);
        assertEquals(1, counted("search bar never showed"));
        assertEquals(1, counted("held press handed back"));
        window.later(InterfaceControls.SEARCH_WAIT_MS * 2, Screen.HOME_FEED);
        assertEquals(1, pinterest[0]);
    }

    /** The floating bar's own search bar shows up while a press is held: Pinterest opens typing from that press. */
    @Test public void aHeldPressGoesBackToPinterestWhenTheFloatingBarShowsItsSearchBar() {
        int[] pinterest = pinterestHandler();
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals(1, window.press(window.searchTab, Screen.HOME_FEED));
        window.pill();
        window.later(100, Screen.SEARCH_LANDING);
        assertEquals(1, pinterest[0]);
        assertEquals(0, window.downs);
    }

    /** A Search tab that goes straight to typing (14.46.0's w2 and s2 variants) is left to Pinterest. */
    @Test public void pinterestsOwnTypingIsLeftAlone() {
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals("quick", 0, window.press(window.searchTab, Screen.SEARCH_TYPEAHEAD_TOP));
        window.later(InterfaceControls.SECOND_PRESS_MS + 1, Screen.SEARCH_TYPEAHEAD_TOP);
        assertEquals("slow", 0, window.press(window.searchTab, Screen.SEARCH_TYPEAHEAD_TOP));
        assertEquals(0, window.downs);
        assertEquals(0, counted("waiting for the search bar"));
        assertEquals(2, counted("typing was up already"));
        // Typing that shows while a press is held ends the wait without a tap or a press handed back.
        int[] pinterest = pinterestHandler();
        window.holder.setVisibility(View.GONE);
        window.later(InterfaceControls.SECOND_PRESS_MS + 1, Screen.HOME_FEED);
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals(1, window.press(window.searchTab, Screen.HOME_FEED));
        window.holder.setVisibility(View.VISIBLE);
        window.later(InterfaceControls.SEARCH_WAIT_MS * 2, Screen.SEARCH_TYPEAHEAD_TOP);
        assertEquals(0, window.downs);
        assertEquals(0, pinterest[0]);
        assertEquals(3, counted("typing was up already"));
    }

    /**
     * #59 and #48 on Android 11 and 15: the search bar's tap opens typing, and the keyboard is asked
     * for once typing's field has focus and its window has too (a request before that is dropped).
     */
    @Test public void theKeyboardIsAskedForOnceTypingsFieldAndItsWindowHaveFocus() {
        TypingField typing = new TypingField();
        window.text.setOnClickListener(view -> window.root.addView(typing));
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        typing.layout(0, 0, 300, 60);
        window.later(200, Screen.SEARCH_TYPEAHEAD_TOP);
        assertTrue(typing.requestFocus());
        window.later(200, Screen.SEARCH_TYPEAHEAD_TOP);
        assertFalse("not while the window has no focus", keyboardShown(typing));
        typing.windowFocus = true;
        window.later(100, Screen.SEARCH_TYPEAHEAD_TOP);
        assertTrue(keyboardShown(typing));
        assertEquals(1, counted("keyboard brought up"));
        window.later(InterfaceControls.KEYBOARD_WAIT_MS, Screen.SEARCH_TYPEAHEAD_TOP);
        assertEquals("asked once", 1, counted("keyboard brought up"));
    }

    /** A quick double tap gets the same deferred keyboard once the held press's tap opens typing. */
    @Test public void aHeldPressAlsoBringsUpTheKeyboard() {
        TypingField typing = new TypingField();
        typing.windowFocus = true;
        window.text.setOnClickListener(view -> {
            window.root.addView(typing);
            typing.layout(0, 0, 300, 60);
            typing.requestFocus();
        });
        window.holder.setVisibility(View.GONE);
        window.press(window.searchTab, Screen.HOME_FEED);
        assertEquals(1, window.press(window.searchTab, Screen.HOME_FEED));
        window.holder.setVisibility(View.VISIBLE);
        window.later(100, Screen.SEARCH_LANDING);
        window.later(100, Screen.SEARCH_TYPEAHEAD_TOP);
        assertTrue(keyboardShown(typing));
    }

    /** Typing whose one field never takes focus gets it after a moment, so the keyboard has a field to serve. */
    @Test public void theLoneFieldIsFocusedWhenNothingTakesFocus() {
        TypingField typing = new TypingField();
        typing.windowFocus = true;
        window.text.setOnClickListener(view -> {
            window.root.addView(typing);
            typing.layout(0, 0, 300, 60);
        });
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        window.later(InterfaceControls.KEYBOARD_FOCUS_MS - 100, Screen.SEARCH_TYPEAHEAD_TOP);
        assertFalse(typing.isFocused());
        window.later(200, Screen.SEARCH_TYPEAHEAD_TOP);
        assertTrue(typing.isFocused());
        assertTrue(keyboardShown(typing));
    }

    /** Two fields and no focus: nothing is guessed, and the outcome is counted. */
    @Test public void noFocusedFieldAmongSeveralAsksForNothing() {
        TypingField one = new TypingField();
        TypingField two = new TypingField();
        one.windowFocus = true;
        two.windowFocus = true;
        window.text.setOnClickListener(view -> {
            window.root.addView(one);
            window.root.addView(two);
            one.layout(0, 0, 300, 60);
            two.layout(0, 60, 300, 120);
        });
        assertEquals(1, window.press(window.searchTab, Screen.SEARCH_LANDING));
        window.later(InterfaceControls.KEYBOARD_WAIT_MS + 100, Screen.SEARCH_TYPEAHEAD_TOP);
        assertFalse(one.isFocused());
        assertFalse(two.isFocused());
        assertFalse(keyboardShown(one));
        assertEquals(1, counted("no text field took focus"));
    }

    /** Pinterest's bottom bar handler on the Search tab: the hook runs first, and a press it lets through counts. */
    private int[] pinterestHandler() {
        int[] handled = {0};
        window.searchTab.setOnClickListener(view -> {
            if (InterfaceControls.searchTabPress(window.bar, view) == 0) handled[0]++;
        });
        return handled;
    }

    private static boolean keyboardShown(View field) {
        InputMethodManager keyboard = field.getContext().getSystemService(InputMethodManager.class);
        return shadowOf(keyboard).isSoftInputVisible();
    }

    /** Typing's text field, with the window focus Android gives it once its window is in front. */
    private static final class TypingField extends EditText {
        boolean windowFocus;

        TypingField() {
            super(RuntimeEnvironment.getApplication());
        }

        @Override public boolean hasWindowFocus() {
            return windowFocus;
        }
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
