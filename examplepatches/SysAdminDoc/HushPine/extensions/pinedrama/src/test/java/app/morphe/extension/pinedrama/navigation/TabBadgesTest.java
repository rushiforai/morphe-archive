/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.navigation;

import static org.junit.Assert.assertEquals;

import android.view.View;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** A badge PineDrama shows stays hidden with the switch on, and is PineDrama's with it off. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class TabBadgesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void reset() {
        Settings.HIDE_TAB_BADGES.resetToDefault();
    }

    @Test public void offTheBadgesAreAsPineDramaAsked() {
        for (int asked : new int[]{View.VISIBLE, View.INVISIBLE, View.GONE}) {
            assertEquals(asked, TabBadges.countDotVisibility(asked));
            assertEquals(asked, TabBadges.tabDotVisibility(asked));
        }
    }

    @Test public void onTheCountAndTheDotStayGone() {
        Settings.HIDE_TAB_BADGES.save(true);
        assertEquals(View.GONE, TabBadges.countDotVisibility(View.VISIBLE));
        assertEquals(View.GONE, TabBadges.tabDotVisibility(View.VISIBLE));
    }
}
