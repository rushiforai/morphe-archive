/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.*;

import android.app.Activity;
import android.widget.FrameLayout;

import androidx.viewpager.widget.ViewPager;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.EnumSet;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Load pins ahead (#67): a pin page's pager keeps the chosen number of pins ready on each side
 * when Pinterest sets its offscreen page limit, and every other pager keeps what Pinterest asks.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LoadAheadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Pinterest sets its pin pager to one page on each side. */
    private static final int PINTEREST = 1;

    private Activity activity;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        activity.setContentView(new FrameLayout(activity));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LOAD_AHEAD));
        Settings.LOAD_PINS_AHEAD.save(true);
    }

    @After public void tearDown() {
        Settings.LOAD_PINS_AHEAD.resetToDefault();
        LoadAhead.PINS_AHEAD.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
    }

    /** A pager the pin page hook saw, the way onViewCreated hands it over before Pinterest sets its limit. */
    private ViewPager pinPager() {
        ViewPager pager = new ViewPager(activity);
        pager.pages(10);
        PinPageArrows.pager(pager);
        return pager;
    }

    @Test public void aPinPageKeepsTwoPinsReadyByDefault() {
        ViewPager pager = pinPager();
        assertEquals(2, LoadAhead.limit(pager, PINTEREST));
        assertEquals("a limit Pinterest asks below one gets the choice too", 2, LoadAhead.limit(pager, 0));
    }

    @Test public void theChosenNumberIsWhatThePagerGets() {
        ViewPager pager = pinPager();
        LoadAhead.PINS_AHEAD.save("3");
        assertEquals(3, LoadAhead.limit(pager, PINTEREST));
        LoadAhead.PINS_AHEAD.save("5");
        assertEquals(5, LoadAhead.limit(pager, PINTEREST));
    }

    @Test public void aSavedValueThatIsNoChoiceReadsAsTheFirst() {
        assertEquals(2, LoadAhead.number(""));
        assertEquals(2, LoadAhead.number(null));
        assertEquals(2, LoadAhead.number("4"));
        assertEquals(2, LoadAhead.number("50"));
        assertEquals(2, LoadAhead.number("x"));
        assertEquals(5, LoadAhead.number("5"));
    }

    @Test public void aLargerLimitPinterestAsksForIsKept() {
        ViewPager pager = pinPager();
        assertEquals(7, LoadAhead.limit(pager, 7));
    }

    @Test public void theArrowsSwitchIsntNeeded() {
        Settings.PIN_PAGE_ARROWS.resetToDefault();
        assertEquals(2, LoadAhead.limit(pinPager(), PINTEREST));
    }

    @Test public void offPinterestsNumberStays() {
        ViewPager pager = pinPager();
        Settings.LOAD_PINS_AHEAD.save(false);
        assertEquals(PINTEREST, LoadAhead.limit(pager, PINTEREST));
    }

    @Test public void pausedPinterestsNumberStays() {
        ViewPager pager = pinPager();
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(PINTEREST, LoadAhead.limit(pager, PINTEREST));
    }

    @Test public void withoutItsHookPinterestsNumberStays() {
        ViewPager pager = pinPager();
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertEquals(PINTEREST, LoadAhead.limit(pager, PINTEREST));
    }

    @Test public void everyOtherPagerKeepsWhatPinterestAsks() {
        ViewPager tabs = new ViewPager(activity);
        tabs.pages(3);
        assertEquals("a pager no pin page handed over", PINTEREST, LoadAhead.limit(tabs, PINTEREST));
        assertEquals(PINTEREST, LoadAhead.limit(null, PINTEREST));
    }
}
