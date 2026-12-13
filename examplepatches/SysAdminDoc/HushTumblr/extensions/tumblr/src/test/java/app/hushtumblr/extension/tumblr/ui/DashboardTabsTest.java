/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** #30: with the switch on, the dashboard's row of tabs is built without For you. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class DashboardTabsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A tab as Tumblr describes it, the text its {@code toString} builds. */
    private static Object tab(String id, String title, String address, String loggingId) {
        String description = "Tab(id=" + id + ", title=" + title + ", description=null, isHidden=false, isMoveable=true, "
                + "isHideable=true, timelineUri=" + address + ", searchTimelineUri=null, loggingId=" + loggingId
                + ", isNew=false, lab=null, isSponsored=false, isPinnable=true)";
        return new Object() {
            @Override public String toString() { return description; }
        };
    }

    private static final Object FOR_YOU = tab("stuff_for_you", "For you",
            "https://api.tumblr.com/v2/tabs/for_you?reblog_info=true", "stuff_for_you");
    private static final Object FOLLOWING = tab("following", "Following", "/v2/timeline/dashboard", "following");
    private static final Object YOUR_TAGS = tab("your_tags", "Your tags", "/v2/tabs/your_tags", "hubs");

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
        Settings.HIDE_FOR_YOU_TAB.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void theSwitchStartsOffAndWaitsForARestart() {
        assertFalse(Settings.HIDE_FOR_YOU_TAB.defaultValue);
        assertTrue("the row of tabs is built as the dashboard starts", Settings.HIDE_FOR_YOU_TAB.rebootApp);
        assertFalse(DashboardTabs.hidden(FOR_YOU, 0));
    }

    @Test
    public void withTheSwitchOnForYouIsLeftOutAndTheOtherTabsStay() {
        Settings.HIDE_FOR_YOU_TAB.save(true);
        assertTrue(DashboardTabs.hidden(FOR_YOU, 0));
        assertFalse(DashboardTabs.hidden(FOLLOWING, 0));
        assertFalse(DashboardTabs.hidden(YOUR_TAGS, 0));
        assertTrue(String.join("\n", HookStatus.report()),
                String.join("\n", HookStatus.report()).contains(DashboardTabs.HIDDEN + " 1"));
    }

    /** Either id or the address is enough, so a tab Tumblr renames on one of them is still For you. */
    @Test
    public void forYouIsKnownByItsIdItsLoggingIdOrItsAddress() {
        assertTrue(DashboardTabs.forYou(String.valueOf(tab("stuff_for_you", "x", "/v2/other", "other"))));
        assertTrue(DashboardTabs.forYou(String.valueOf(tab("other", "x", "/v2/other", "stuff_for_you"))));
        assertTrue(DashboardTabs.forYou(String.valueOf(tab("other", "x", "/v2/tabs/for_you", "other"))));
        assertFalse("a title is only a title", DashboardTabs.forYou(String.valueOf(tab("other", "stuff_for_you", "/v2/other", "other"))));
        assertFalse(DashboardTabs.forYou("stuff_for_you"));
        assertFalse(DashboardTabs.forYou(null));
    }

    /** A tab hidden in Tumblr's own tab settings stays hidden whatever the switch says. */
    @Test
    public void aTabTumblrHidesStaysHidden() {
        assertTrue(DashboardTabs.hidden(FOLLOWING, 1));
        assertTrue(DashboardTabs.hidden(null, 1));
        Settings.HIDE_FOR_YOU_TAB.save(true);
        assertTrue(DashboardTabs.hidden(YOUR_TAGS, 1));
        assertFalse(DashboardTabs.hidden(null, 0));
    }

    @Test
    public void aPausedHushTumblrAndABuildWithoutThePatchKeepForYou() {
        Settings.HIDE_FOR_YOU_TAB.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertFalse("a paused switch reads off", DashboardTabs.hidden(FOR_YOU, 0));
        PauseForTests.resume();
        assertTrue(DashboardTabs.hidden(FOR_YOU, 0));

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertFalse(DashboardTabs.hidden(FOR_YOU, 0));
    }

    /** A tab whose description throws keeps Tumblr's answer, and the report names it. */
    @Test
    public void aTabThatThrowsKeepsTumblrsAnswer() {
        Settings.HIDE_FOR_YOU_TAB.save(true);
        Object broken = new Object() {
            @Override public String toString() { throw new IllegalStateException("no description"); }
        };
        assertFalse(DashboardTabs.hidden(broken, 0));
        java.util.List<String> missing = HookStatus.missing(FamilyNames.HIDE_FOR_YOU_TAB);
        assertTrue(missing.toString(), missing.size() == 1 && missing.get(0).contains("dashboard tabs"));
    }
}
