/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Which of the side menu's rows Tumblr gets to add, by the tab and TumblrMart switches. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SideMenuTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void everyPatchIsIn() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
    }

    @After
    public void restore() {
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_EXPLORE_TAB.resetToDefault();
        Settings.HIDE_COMMUNITIES_TAB.resetToDefault();
        Settings.HIDE_NOTIFICATIONS_TAB.resetToDefault();
        Settings.HIDE_TUMBLRMART.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
    }

    @Test
    public void withEverySwitchOffTheMenuKeepsAllItsRows() {
        assertEquals(Arrays.asList("Home", "Explore", "Communities", "Activity", "TumblrMart", "Go Premium"), build());
    }

    @Test
    public void eachSwitchTakesOutOnlyItsOwnRows() {
        Settings.HIDE_EXPLORE_TAB.save(true);
        assertEquals(Arrays.asList("Home", "Communities", "Activity", "TumblrMart", "Go Premium"), build());
        Settings.HIDE_EXPLORE_TAB.resetToDefault();

        Settings.HIDE_COMMUNITIES_TAB.save(true);
        assertEquals(Arrays.asList("Home", "Explore", "Activity", "TumblrMart", "Go Premium"), build());
        Settings.HIDE_COMMUNITIES_TAB.resetToDefault();

        Settings.HIDE_NOTIFICATIONS_TAB.save(true);
        assertEquals(Arrays.asList("Home", "Explore", "Communities", "TumblrMart", "Go Premium"), build());
        Settings.HIDE_NOTIFICATIONS_TAB.resetToDefault();

        Settings.HIDE_TUMBLRMART.save(true);
        assertEquals("TumblrMart and Go Premium go together",
                Arrays.asList("Home", "Explore", "Communities", "Activity"), build());
    }

    @Test
    public void everySwitchOnLeavesHomeAndCountsEachRow() {
        Settings.HIDE_EXPLORE_TAB.save(true);
        Settings.HIDE_COMMUNITIES_TAB.save(true);
        Settings.HIDE_NOTIFICATIONS_TAB.save(true);
        Settings.HIDE_TUMBLRMART.save(true);
        assertEquals(Arrays.asList("Home"), build());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(SideMenu.ROW_LEFT_OUT + " 5"));
    }

    @Test
    public void aSwitchWhosePatchIsLeftOutLeavesItsRow() {
        Settings.HIDE_EXPLORE_TAB.save(true);
        Settings.HIDE_TUMBLRMART.save(true);
        PatchFamilyForTests.inBuild(EnumSet.complementOf(EnumSet.of(PatchFamily.HIDE_EXPLORE_TAB)));
        assertEquals(Arrays.asList("Home", "Explore", "Communities", "Activity"), build());
    }

    @Test
    public void pauseAColdStartOrABuildWithoutTheRowHookKeepTumblrsRows() {
        Settings.HIDE_EXPLORE_TAB.save(true);
        Settings.HIDE_TUMBLRMART.save(true);
        List<String> all = Arrays.asList("Home", "Explore", "Communities", "Activity", "TumblrMart", "Go Premium");

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertEquals("paused", all, build());
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> assertEquals("before the settings are ready", all, build()));

        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SIDE_MENU_FLAGS));
        assertEquals("only the flag is in this build", all, build());
    }

    @Test
    public void aMissingListIsPassedOver() {
        assertFalse(SideMenu.explore(null, "Explore"));
        Settings.HIDE_EXPLORE_TAB.save(true);
        assertFalse(SideMenu.explore(null, "Explore"));
    }

    /** The drawer's rows in Tumblr's order, Home added by Tumblr's own call. */
    private static List<String> build() {
        List<Object> rows = new ArrayList<>();
        rows.add("Home");
        SideMenu.explore(rows, "Explore");
        SideMenu.communities(rows, "Communities");
        SideMenu.activity(rows, "Activity");
        SideMenu.tumblrMart(rows, "TumblrMart");
        SideMenu.premium(rows, "Go Premium");
        List<String> names = new ArrayList<>();
        for (Object row : rows) names.add((String) row);
        return names;
    }
}
