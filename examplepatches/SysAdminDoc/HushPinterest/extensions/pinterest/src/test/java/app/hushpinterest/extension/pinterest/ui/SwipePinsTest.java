/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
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
 * Swipe between pins (#67): Pinterest's two reasons to open a pin without its neighbors stop
 * counting with the switch, the arrows or the volume buttons on, and stand otherwise.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SwipePinsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SWIPE_BETWEEN_PINS,
                PatchFamily.Capability.PIN_PAGE_ARROWS, PatchFamily.Capability.VOLUME_KEYS,
                PatchFamily.Capability.PIN_PAGE_FULL_SCREEN));
    }

    @After public void tearDown() {
        Settings.SWIPE_BETWEEN_PINS.resetToDefault();
        Settings.PIN_PAGE_ARROWS.resetToDefault();
        Settings.VOLUME_KEYS_CHANGE_PINS.resetToDefault();
        Settings.PIN_PAGE_FULL_SCREEN.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
    }

    @Test public void offPinterestsReasonStands() {
        assertTrue(SwipePins.keep(1));
        assertFalse("an account Pinterest lets swipe", SwipePins.keep(0));
    }

    @Test public void onNoReasonCounts() {
        Settings.SWIPE_BETWEEN_PINS.save(true);
        assertFalse(SwipePins.keep(1));
        assertFalse(SwipePins.keep(0));
    }

    @Test public void theArrowsBringTheNeighborsTheyMoveTo() {
        Settings.PIN_PAGE_ARROWS.save(true);
        assertFalse(SwipePins.keep(1));
    }

    @Test public void theVolumeButtonsBringThemToo() {
        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        assertFalse(SwipePins.keep(1));
    }

    /** Its swipes move through the pin page's neighbors, so they have to be there. */
    @Test public void theFullScreenButtonBringsThemToo() {
        Settings.PIN_PAGE_FULL_SCREEN.save(true);
        assertFalse(SwipePins.keep(1));
    }

    @Test public void arrowsWhoseHookIsMissingChangeNothing() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SWIPE_BETWEEN_PINS));
        Settings.PIN_PAGE_ARROWS.save(true);
        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        Settings.PIN_PAGE_FULL_SCREEN.save(true);
        assertTrue(SwipePins.keep(1));
    }

    @Test public void pausedPinterestsReasonStands() {
        Settings.SWIPE_BETWEEN_PINS.save(true);
        Settings.PIN_PAGE_ARROWS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertTrue(SwipePins.keep(1));
    }

    @Test public void withoutItsHookTheSwitchReadsOff() {
        Settings.SWIPE_BETWEEN_PINS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertFalse(SwipePins.on());
    }
}
