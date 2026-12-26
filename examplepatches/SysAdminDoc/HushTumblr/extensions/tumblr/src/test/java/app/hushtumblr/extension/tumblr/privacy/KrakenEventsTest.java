/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.privacy;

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
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Tumblr's own event log stays on the phone while Disable analytics is on, and works as Tumblr made it otherwise. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class KrakenEventsTest {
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
        Settings.DISABLE_ANALYTICS.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void eventsAndUploadsStopWhileTheSwitchIsOnAndGoThroughWhenItIsOff() {
        Settings.DISABLE_ANALYTICS.save(true);
        assertTrue("an event is dropped before it's queued", KrakenEvents.dropEvent());
        assertTrue("nothing already queued is posted", KrakenEvents.holdUpload());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(KrakenEvents.DROPPED + " 1"));
        assertTrue(report, report.contains(KrakenEvents.HELD + " 1"));

        Settings.DISABLE_ANALYTICS.save(false);
        assertFalse("Tumblr queues its event", KrakenEvents.dropEvent());
        assertFalse("and posts its batch", KrakenEvents.holdUpload());

        // A build where the guard didn't go in leaves Tumblr's log alone whatever the switch says.
        Settings.DISABLE_ANALYTICS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.KRAKEN_EVENTS)));
        assertFalse(KrakenEvents.dropEvent());
        assertFalse(KrakenEvents.holdUpload());
    }
}
