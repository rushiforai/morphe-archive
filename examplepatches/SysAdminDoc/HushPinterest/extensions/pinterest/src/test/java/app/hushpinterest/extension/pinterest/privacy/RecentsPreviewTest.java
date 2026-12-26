/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;

import java.util.EnumSet;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** Hide recent apps preview: what each of Pinterest's screens tells Android as it resumes and pauses. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class RecentsPreviewTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A screen that keeps what it was told, as Android would. */
    private static final class Screen extends Activity {
        Boolean pictured;

        @Override public void setRecentsScreenshotEnabled(boolean enabled) {
            pictured = enabled;
        }
    }

    @After
    public void restore() {
        PauseForTests.resume();
        Settings.HIDE_RECENTS_PREVIEW.resetToDefault();
        PatchFamilyForTests.inBuild(null);
    }

    /** Off to start, on as a screen resumes or pauses, and back on once paused or switched off. */
    @Test
    public void eachScreenIsLeftOutOfRecentAppsOnlyWhileTheSwitchIsOn() {
        PatchFamilyForTests.inBuild(EnumSet.of(PatchFamily.HIDE_RECENTS_PREVIEW));
        RecentsPreview.Watcher watcher = new RecentsPreview.Watcher();
        Screen screen = new Screen();
        watcher.onActivityResumed(screen);
        assertEquals("off to start, Android may picture it", Boolean.TRUE, screen.pictured);

        Settings.HIDE_RECENTS_PREVIEW.save(true);
        watcher.onActivityPaused(screen);
        assertEquals("the switch turned on while the screen showed", Boolean.FALSE, screen.pictured);
        assertTrue(RecentsPreview.hidden());

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        watcher.onActivityResumed(screen);
        assertEquals("paused, the picture comes back", Boolean.TRUE, screen.pictured);
        PauseForTests.resume();
        watcher.onActivityResumed(screen);
        assertEquals(Boolean.FALSE, screen.pictured);

        Settings.HIDE_RECENTS_PREVIEW.save(false);
        watcher.onActivityPaused(screen);
        assertEquals("switched off, the picture comes back", Boolean.TRUE, screen.pictured);

        Settings.HIDE_RECENTS_PREVIEW.save(true);
        PatchFamilyForTests.inBuild(EnumSet.noneOf(PatchFamily.class));
        assertFalse("a build without the patch", RecentsPreview.hidden());
    }

    /** Android 11 has no such call, so nothing is asked and the switch isn't offered. */
    @Test
    @Config(sdk = 30)
    public void olderAndroidIsLeftAlone() {
        PatchFamilyForTests.inBuild(EnumSet.of(PatchFamily.HIDE_RECENTS_PREVIEW));
        Settings.HIDE_RECENTS_PREVIEW.save(true);
        Screen screen = new Screen();
        new RecentsPreview.Watcher().onActivityResumed(screen);
        assertNull(screen.pictured);
        assertFalse(RecentsPreview.supported());
    }
}
