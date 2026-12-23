/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.navigation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Each switch keeps its own kind of reload, and a reload asked for any other way goes on. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class FeedRefreshTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void reset() {
        Settings.KEEP_FOR_YOU_ON_TAB_TAP.resetToDefault();
        Settings.KEEP_FOR_YOU_ON_PULL_DOWN.resetToDefault();
    }

    @Test public void offByDefaultEveryReloadGoesOn() {
        assertFalse(FeedRefresh.keepTap("click_bottom_icon"));
        assertFalse(FeedRefresh.keepTap("click_top_icon"));
        assertFalse(FeedRefresh.keepPull());
    }

    @Test public void theTapSwitchKeepsHomeAndTopTabTapsOnly() {
        Settings.KEEP_FOR_YOU_ON_TAB_TAP.save(true);
        assertTrue(FeedRefresh.keepTap("click_bottom_icon"));
        assertTrue(FeedRefresh.keepTap("click_top_icon"));
        assertFalse("a reload that wasn't a tap was kept", FeedRefresh.keepTap("auto_refresh"));
        assertFalse(FeedRefresh.keepTap(null));
        assertFalse("the tap switch kept a pull", FeedRefresh.keepPull());
    }

    @Test public void thePullSwitchKeepsPullsOnly() {
        Settings.KEEP_FOR_YOU_ON_PULL_DOWN.save(true);
        assertTrue(FeedRefresh.keepPull());
        assertFalse("the pull switch kept a tap", FeedRefresh.keepTap("click_bottom_icon"));
    }
}
