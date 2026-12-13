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
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** #28: with the switch on, a post's notes open without focusing the reply box. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ReplyKeyboardTest {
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
        Settings.NO_REPLY_KEYBOARD.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void theSwitchStartsOffAndNeedsNoRestart() {
        assertFalse(Settings.NO_REPLY_KEYBOARD.defaultValue);
        assertFalse("read as each notes screen opens", Settings.NO_REPLY_KEYBOARD.rebootApp);
        assertTrue("off, Tumblr's own answer stands", ReplyKeyboard.focus(1));
        assertFalse(ReplyKeyboard.focus(0));
    }

    @Test
    public void withTheSwitchOnTheReplyBoxIsntFocused() {
        Settings.NO_REPLY_KEYBOARD.save(true);
        assertFalse(ReplyKeyboard.focus(1));
        assertFalse("notes that open without it stay that way", ReplyKeyboard.focus(0));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReplyKeyboard.KEPT_DOWN + " 1"));
    }

    @Test
    public void aPausedHushTumblrAndABuildWithoutThePatchKeepTumblrsAnswer() {
        Settings.NO_REPLY_KEYBOARD.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertTrue("a paused switch reads off", ReplyKeyboard.focus(1));
        PauseForTests.resume();
        assertFalse(ReplyKeyboard.focus(1));

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertTrue(ReplyKeyboard.focus(1));
    }
}
