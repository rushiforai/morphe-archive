/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;

import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** The Search tab's page with nothing under its bar (#44), which keeps a search bar (#43). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SearchPageTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private FrameLayout page;
    private View list;
    private View spinner;
    private FrameLayout header;
    private View field;
    private View back;

    @Before public void page() {
        HookStatus.clear();
        page = UiHooksForTests.namedFrame("loading_container");
        spinner = new View(page.getContext());
        list = UiHooksForTests.named("swipe_container");
        header = UiHooksForTests.namedFrame("header_bar");
        FrameLayout row = new FrameLayout(page.getContext());
        field = UiHooksForTests.named("header_static_search_bar");
        row.addView(field);
        header.addView(row);
        back = UiHooksForTests.named("slp_back_button_container");
        page.addView(spinner);
        page.addView(list);
        page.addView(header);
        page.addView(back);
    }

    @After public void restore() {
        Settings.BLANK_SEARCH_PAGE.resetToDefault();
        Settings.HIDE_NAV_SEARCH.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offLeavesThePageAlone() {
        InterfaceControls.searchLanding(page);
        assertEquals(View.VISIBLE, list.getVisibility());
        assertEquals(View.VISIBLE, spinner.getVisibility());
    }

    @Test public void onLeavesOnlyTheSearchBar() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        InterfaceControls.searchLanding(page);
        assertEquals(View.GONE, list.getVisibility());
        assertEquals(View.GONE, spinner.getVisibility());
        assertEquals(View.VISIBLE, header.getVisibility());
        assertEquals(View.VISIBLE, back.getVisibility());
    }

    @Test public void whatPinterestShowsAgainFoldsOnTheNextLayout() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        InterfaceControls.searchLanding(page);
        list.setVisibility(View.VISIBLE);
        page.layout(0, 0, 100, 100);
        assertEquals(View.GONE, list.getVisibility());
    }

    @Test public void turningItOffBringsThePageBackOnTheNextLayout() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        InterfaceControls.searchLanding(page);
        Settings.BLANK_SEARCH_PAGE.save(false);
        page.layout(0, 0, 100, 100);
        assertEquals(View.VISIBLE, list.getVisibility());
        assertEquals(View.VISIBLE, spinner.getVisibility());
    }

    @Test public void aSecondCallAddsNoSecondWatcherAndKeepsWorking() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        InterfaceControls.searchLanding(page);
        InterfaceControls.searchLanding(page);
        Settings.BLANK_SEARCH_PAGE.save(false);
        InterfaceControls.searchLanding(page);
        assertEquals(View.VISIBLE, list.getVisibility());
    }

    /**
     * #63 (Galaxy A36): Blank Search page left the Search tab black and empty, since the page's
     * header held no search field there and everything else was folded. A page whose header holds
     * no search field on show is left whole, so the search field Pinterest puts elsewhere still
     * works, and that's counted. Once the header shows its field, the next layout folds the rest,
     * and a field that goes away again brings the page back.
     */
    @Test public void aHeaderWithNoSearchFieldLeavesThePageWhole() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        field.setVisibility(View.GONE);
        InterfaceControls.searchLanding(page);
        assertEquals(View.VISIBLE, list.getVisibility());
        assertEquals(View.VISIBLE, spinner.getVisibility());
        assertEquals(1, counted(InterfaceControls.SEARCH_PAGE_KEPT));
        field.setVisibility(View.VISIBLE);
        page.layout(0, 0, 100, 100);
        assertEquals(View.GONE, list.getVisibility());
        assertEquals(View.VISIBLE, header.getVisibility());
        ((FrameLayout) field.getParent()).removeView(field);
        page.layout(0, 0, 100, 120);
        assertEquals("the field left the header", View.VISIBLE, list.getVisibility());
        assertEquals(View.VISIBLE, spinner.getVisibility());
    }

    /**
     * #63 on a Galaxy S22 (Android 16): 14.46.0 builds the Search page with no header_bar. Its
     * search field sits in static_search_bar, a sibling of the results, so the page stayed whole.
     * That bar now counts as the header: it and the back button stay, the rest folds.
     */
    @Test public void aStaticSearchBarIsTheHeaderToo() {
        page.removeView(header);
        FrameLayout bar = UiHooksForTests.namedFrame("static_search_bar");
        ((FrameLayout) field.getParent()).removeView(field);
        bar.addView(field);
        page.addView(bar, 2);
        Settings.BLANK_SEARCH_PAGE.save(true);
        InterfaceControls.searchLanding(page);
        assertEquals(View.GONE, list.getVisibility());
        assertEquals(View.GONE, spinner.getVisibility());
        assertEquals(View.VISIBLE, bar.getVisibility());
        assertEquals(View.VISIBLE, back.getVisibility());
        assertEquals(0, counted(InterfaceControls.SEARCH_PAGE_KEPT));
    }

    /** A page with no header at all is left whole too. */
    @Test public void aPageWithNoHeaderIsLeftWhole() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        page.removeView(header);
        InterfaceControls.searchLanding(page);
        assertEquals(View.VISIBLE, list.getVisibility());
        assertEquals(View.VISIBLE, back.getVisibility());
    }

    /** Off, Pinterest decides where the page's search bar goes, the bottom bar included. */
    @Test public void offLeavesTheSearchBarWherePinterestPutsIt() {
        assertEquals(1, InterfaceControls.searchBarBelow(1));
        assertEquals(0, InterfaceControls.searchBarBelow(0));
    }

    /**
     * Blank keeps only the header, which Pinterest leaves empty when the bottom bar holds the
     * search bar, so the page would have nothing on it (#43). The bar goes back at the top.
     */
    @Test public void blankKeepsPinterestsSearchBarAtTheTop() {
        Settings.BLANK_SEARCH_PAGE.save(true);
        assertEquals(0, InterfaceControls.searchBarBelow(1));
        assertEquals(0, InterfaceControls.searchBarBelow(0));
        assertEquals(1, keptAtTheTop());
    }

    /** Hide Search button takes the bottom bar's search bar away, so the page keeps its own. */
    @Test public void hidingTheSearchButtonKeepsPinterestsSearchBarAtTheTop() {
        Settings.HIDE_NAV_SEARCH.save(true);
        assertEquals(0, InterfaceControls.searchBarBelow(1));
        assertEquals(1, keptAtTheTop());
    }

    private static long keptAtTheTop() {
        return counted("search bar kept at the top");
    }

    private static long counted(String counted) {
        String what = counted + " ";
        for (String line : HookStatus.report()) {
            int at = line.startsWith(FamilyNames.HIDE_SEARCH_HISTORY + ":") ? line.indexOf(what) : -1;
            if (at >= 0) return Long.parseLong(line.substring(at + what.length()).split(",")[0]);
        }
        return 0;
    }
}
