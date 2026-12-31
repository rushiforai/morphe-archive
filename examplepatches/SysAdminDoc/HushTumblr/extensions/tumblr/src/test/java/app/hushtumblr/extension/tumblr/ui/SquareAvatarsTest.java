/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.EnumSet;
import java.util.Locale;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Square avatars: a circle avatar comes back as Tumblr's square while the switch is on, and every other shape as it was. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SquareAvatarsTest {
    /** Tumblr's avatar shape as 47.7.0.108 declares it, its toString lower case. */
    public enum Shape {
        UNKNOWN, CIRCLE, SQUARE;

        @Override public String toString() {
            return super.toString().toLowerCase(Locale.US);
        }
    }

    /** An enum with a circle and no square, which keeps its circle. */
    enum Round { CIRCLE }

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
        Settings.SQUARE_AVATARS.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void offEveryShapeStaysAndOnACircleComesBackSquare() {
        assertFalse(Settings.SQUARE_AVATARS.defaultValue);
        assertTrue("avatars already drawn keep their shape, so it restarts", Settings.SQUARE_AVATARS.rebootApp);
        assertSame(Shape.CIRCLE, SquareAvatars.shape(Shape.CIRCLE));

        Settings.SQUARE_AVATARS.save(true);
        assertSame(Shape.SQUARE, SquareAvatars.shape(Shape.CIRCLE));
        assertSame(Shape.SQUARE, SquareAvatars.shape(Shape.SQUARE));
        assertSame(Shape.UNKNOWN, SquareAvatars.shape(Shape.UNKNOWN));
        assertNull(SquareAvatars.shape(null));
        Object other = new Object();
        assertSame(other, SquareAvatars.shape(other));
        assertSame("an enum without a square keeps its circle", Round.CIRCLE, SquareAvatars.shape(Round.CIRCLE));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(SquareAvatars.SQUARED + " 1"));
    }

    @Test
    public void pauseAColdStartOrABuildWithoutTheHookKeepTheCircle() {
        Settings.SQUARE_AVATARS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("a paused switch reads off", Shape.CIRCLE, SquareAvatars.shape(Shape.CIRCLE));
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> assertSame(Shape.CIRCLE, SquareAvatars.shape(Shape.CIRCLE)));

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertSame("its hook isn't in this build", Shape.CIRCLE, SquareAvatars.shape(Shape.CIRCLE));
    }
}
