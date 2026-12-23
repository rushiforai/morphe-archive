/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.navigation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** The row comes up without a screen reader, and its buttons take a finger's first tap. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class FeedButtonsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void reset() {
        Settings.SHOW_FEED_BUTTONS.resetToDefault();
    }

    private static View button() {
        View button = new View(Utils.getContext());
        button.setFocusableInTouchMode(true);
        return button;
    }

    @Test public void offTheRowIsPineDramasToDecide() {
        assertFalse(FeedButtons.showWithoutScreenReader());
        View button = button();
        FeedButtons.buttonShown(button);
        assertTrue("a button was changed with the switch off", button.isFocusableInTouchMode());
    }

    @Test public void onTheRowShowsAndTheFirstTapPresses() {
        Settings.SHOW_FEED_BUTTONS.save(true);
        assertTrue(FeedButtons.showWithoutScreenReader());
        View button = button();
        FeedButtons.buttonShown(button);
        assertFalse("the first tap would only move focus", button.isFocusableInTouchMode());
        assertTrue("a keyboard or a screen reader lost the button", button.isFocusable());
        FeedButtons.buttonShown(null);
    }
}
