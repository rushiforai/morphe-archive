/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Hide badges beside names: Tumblr's badge helper is told a name has none while the switch is on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class NameBadgesTest {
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
        Settings.HIDE_NAME_BADGES.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void offTumblrDrawsTheBadgesAndOnItDrawsNone() {
        assertFalse(Settings.HIDE_NAME_BADGES.defaultValue);
        assertFalse("read each time a name is drawn, so no restart", Settings.HIDE_NAME_BADGES.rebootApp);
        assertFalse("off, the badges show", NameBadges.hidden());

        Settings.HIDE_NAME_BADGES.save(true);
        assertTrue(NameBadges.hidden());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(NameBadges.HIDDEN + " 1"));
    }

    @Test
    public void pauseAColdStartOrABuildWithoutTheHookShowTheBadges() {
        Settings.HIDE_NAME_BADGES.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertFalse("a paused switch reads off", NameBadges.hidden());
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> assertFalse(NameBadges.hidden()));

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertFalse("its hooks aren't in this build", NameBadges.hidden());
    }
}
