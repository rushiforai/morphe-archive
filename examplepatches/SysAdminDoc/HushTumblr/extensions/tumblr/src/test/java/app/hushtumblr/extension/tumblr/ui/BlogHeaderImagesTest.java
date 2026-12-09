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

/**
 * #24: "Hide cover pic in profiles (amoled)". A blog's page asks its theme whether to show the
 * header picture; with the switch on the answer is no, so Tumblr lays the page out the way it does
 * for a blog whose owner turned the picture off.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BlogHeaderImagesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void aBuildWithThePart() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_BLOG_HEADER_IMAGES.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void theSwitchStartsOffAndAPageKeepsItsPicture() {
        assertFalse(Settings.HIDE_BLOG_HEADER_IMAGES.defaultValue);
        assertFalse("a blog reads it each time its page opens", Settings.HIDE_BLOG_HEADER_IMAGES.rebootApp);
        assertTrue("a blog that shows its picture lost it", BlogHeaderImages.shown(1));
        assertFalse("a blog that hides its picture got one", BlogHeaderImages.shown(0));
    }

    @Test
    public void onItLeavesThePictureOff() {
        Settings.HIDE_BLOG_HEADER_IMAGES.save(true);
        assertFalse("the page still shows its header picture", BlogHeaderImages.shown(1));
        assertFalse("a blog that hides its picture got one", BlogHeaderImages.shown(0));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(BlogHeaderImages.HEADER_HIDDEN + " 1"));
    }

    @Test
    public void pausedThePageKeepsItsPicture() {
        Settings.HIDE_BLOG_HEADER_IMAGES.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertTrue(BlogHeaderImages.shown(1));
    }

    @Test
    public void aBuildWithoutThePartLeavesTumblrsAnswer() {
        Settings.HIDE_BLOG_HEADER_IMAGES.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.THEME_BACKGROUND));
        assertTrue(BlogHeaderImages.shown(1));
    }
}
