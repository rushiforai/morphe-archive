/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertFalse;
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

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Footer buttons on the right: the footer row is packed right and its three shares go plain while the switch is on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FooterButtonsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Object start = new Object();
    private final Object end = new Object();
    private final Object weighted = new Object();
    private final Object plain = new Object();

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
        Settings.FOOTER_BUTTONS_RIGHT.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void offTheFooterKeepsTumblrsLayoutAndOnItPacksTheButtonsRight() {
        assertFalse(Settings.FOOTER_BUTTONS_RIGHT.defaultValue);
        assertTrue("footers already drawn keep their layout, so it restarts", Settings.FOOTER_BUTTONS_RIGHT.rebootApp);
        assertSame(start, FooterButtons.arrangement(start, end));
        assertSame(weighted, FooterButtons.width(weighted, plain));

        Settings.FOOTER_BUTTONS_RIGHT.save(true);
        assertSame(end, FooterButtons.arrangement(start, end));
        assertSame(plain, FooterButtons.width(weighted, plain));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FooterButtons.GROUPED + " 1"));

        // A build whose right-edge arrangement or plain size never arrived keeps Tumblr's own.
        assertSame(start, FooterButtons.arrangement(start, null));
        assertSame(weighted, FooterButtons.width(weighted, null));
    }

    @Test
    public void pauseAColdStartOrABuildWithoutTheHookKeepTumblrsLayout() {
        Settings.FOOTER_BUTTONS_RIGHT.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("a paused switch reads off", start, FooterButtons.arrangement(start, end));
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> assertSame(weighted, FooterButtons.width(weighted, plain)));

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertSame("its hooks aren't in this build", start, FooterButtons.arrangement(start, end));
    }
}
