/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** #32: with the switch on, the dashboard's row of tabs and its button to edit them are hidden. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class DashboardTabRowTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void aBuildWithThePatch() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_DASHBOARD_TAB_ROW.resetToDefault();
        HookStatus.clear();
    }

    /** A row of tabs as the dashboard's layout makes it, shown. */
    private static View row() {
        View row = new View(RuntimeEnvironment.getApplication());
        row.setVisibility(View.VISIBLE);
        return row;
    }

    @Test
    public void theSwitchStartsOffAndWaitsForARestart() {
        assertFalse(Settings.HIDE_DASHBOARD_TAB_ROW.defaultValue);
        assertTrue("the row is hidden as the dashboard's view is made", Settings.HIDE_DASHBOARD_TAB_ROW.rebootApp);
        View tabs = row();
        DashboardTabRow.hideRow(tabs);
        assertEquals("off, Tumblr's row stays", View.VISIBLE, tabs.getVisibility());
        assertFalse("off, Tumblr shows its button", DashboardTabRow.skipEditButton());
    }

    @Test
    public void theSwitchHidesTheRowAndKeepsItsButtonHidden() {
        Settings.HIDE_DASHBOARD_TAB_ROW.save(true);
        View tabs = row();
        DashboardTabRow.hideRow(tabs);
        assertEquals("gone, so the header closes up", View.GONE, tabs.getVisibility());
        assertTrue("Tumblr's method returns before it shows the button", DashboardTabRow.skipEditButton());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(DashboardTabRow.HIDDEN + " 1"));
        assertTrue(report, report.contains(DashboardTabRow.BUTTON + " 1"));
    }

    /** The row goes whatever it holds: the hook never looks at the tabs, only at the switch. */
    @Test
    public void aRowIsHiddenWhateverItHolds() {
        Settings.HIDE_DASHBOARD_TAB_ROW.save(true);
        android.widget.LinearLayout one = new android.widget.LinearLayout(RuntimeEnvironment.getApplication());
        one.addView(row());
        android.widget.LinearLayout three = new android.widget.LinearLayout(RuntimeEnvironment.getApplication());
        for (int tab = 0; tab < 3; tab++) three.addView(row());
        DashboardTabRow.hideRow(one);
        DashboardTabRow.hideRow(three);
        assertEquals(View.GONE, one.getVisibility());
        assertEquals(View.GONE, three.getVisibility());
        assertEquals("the tabs themselves are left as they were", View.VISIBLE, three.getChildAt(2).getVisibility());
    }

    @Test
    public void aMissingRowIsSkipped() {
        Settings.HIDE_DASHBOARD_TAB_ROW.save(true);
        DashboardTabRow.hideRow(null);
        assertTrue(HookStatus.missing(FamilyNames.HIDE_DASHBOARD_TAB_ROW).isEmpty());
    }

    @Test
    public void pauseABuildWithoutTheHookOrAColdStartLeaveTheRow() {
        Settings.HIDE_DASHBOARD_TAB_ROW.save(true);
        assertTrue("the control: the switch is on", DashboardTabRow.skipEditButton());

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        View paused = row();
        DashboardTabRow.hideRow(paused);
        assertEquals("a paused switch reads off", View.VISIBLE, paused.getVisibility());
        assertFalse(DashboardTabRow.skipEditButton());
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> {
            View cold = row();
            DashboardTabRow.hideRow(cold);
            assertEquals(View.VISIBLE, cold.getVisibility());
            assertFalse(DashboardTabRow.skipEditButton());
        });

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        View without = row();
        DashboardTabRow.hideRow(without);
        assertEquals("its hooks aren't in this build", View.VISIBLE, without.getVisibility());
        assertFalse(DashboardTabRow.skipEditButton());
    }

    /** A row that throws as it's hidden stays as Tumblr made it, and the report names it. */
    @Test
    public void aRowThatThrowsStaysAndTheReportSaysSo() {
        Settings.HIDE_DASHBOARD_TAB_ROW.save(true);
        View broken = new View(RuntimeEnvironment.getApplication()) {
            @Override public void setVisibility(int visibility) {
                if (visibility == View.GONE) throw new IllegalStateException("no row");
                super.setVisibility(visibility);
            }
        };
        DashboardTabRow.hideRow(broken);
        assertEquals(View.VISIBLE, broken.getVisibility());
        List<String> missing = HookStatus.missing(FamilyNames.HIDE_DASHBOARD_TAB_ROW);
        assertTrue(missing.toString(), missing.size() == 1 && missing.get(0).contains("tab row"));
    }
}
