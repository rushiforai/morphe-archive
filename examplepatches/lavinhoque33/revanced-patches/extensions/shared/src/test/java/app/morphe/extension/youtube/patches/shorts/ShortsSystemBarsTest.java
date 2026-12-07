/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;

import android.graphics.Insets;
import android.view.WindowInsets;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
@SuppressWarnings("deprecation")
public class ShortsSystemBarsTest {
    private static final int STATUS_BAR = 96;
    private static final int NAVIGATION_BAR = 63;
    private static final int KEYBOARD = 900;

    @Test
    @Config(sdk = 34)
    public void theBarsOfTheSystemAreTheirOwnInsetsAndTheKeyboardIsNotOneOfThem() {
        WindowInsets insets = new WindowInsets.Builder()
                .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, STATUS_BAR, 0, 0))
                .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR))
                .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, KEYBOARD))
                .build();

        assertEquals(STATUS_BAR, ShortsSystemBars.statusBarHeight(insets));
        assertEquals(NAVIGATION_BAR, ShortsSystemBars.navigationBarHeight(insets));
    }

    @Test
    @Config(sdk = 34)
    public void aBarTheSystemHidesHasNoHeight() {
        WindowInsets insets = new WindowInsets.Builder()
                .setInsets(WindowInsets.Type.statusBars(), Insets.NONE)
                .setInsetsIgnoringVisibility(WindowInsets.Type.statusBars(), Insets.of(0, STATUS_BAR, 0, 0))
                .setVisible(WindowInsets.Type.statusBars(), false)
                .setInsets(WindowInsets.Type.navigationBars(), Insets.NONE)
                .setInsetsIgnoringVisibility(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR))
                .setVisible(WindowInsets.Type.navigationBars(), false)
                .build();

        assertEquals(0, ShortsSystemBars.statusBarHeight(insets));
        assertEquals(0, ShortsSystemBars.navigationBarHeight(insets));
    }

    @Test
    @Config(sdk = 29)
    public void beforeAndroid11TheKeyboardIsLeftOutOfTheNavigationBarWithTheStableInset() {
        WindowInsets withKeyboard = new WindowInsets.Builder()
                .setSystemWindowInsets(Insets.of(0, STATUS_BAR, 0, KEYBOARD))
                .setStableInsets(Insets.of(0, STATUS_BAR, 0, NAVIGATION_BAR))
                .build();
        WindowInsets immersive = new WindowInsets.Builder()
                .setSystemWindowInsets(Insets.of(0, 0, 0, 0))
                .setStableInsets(Insets.of(0, STATUS_BAR, 0, NAVIGATION_BAR))
                .build();

        assertEquals(STATUS_BAR, ShortsSystemBars.statusBarHeight(withKeyboard));
        assertEquals(NAVIGATION_BAR, ShortsSystemBars.navigationBarHeight(withKeyboard));
        // Hidden bars, as in the immersive mode, reserve nothing.
        assertEquals(0, ShortsSystemBars.statusBarHeight(immersive));
        assertEquals(0, ShortsSystemBars.navigationBarHeight(immersive));
    }
}
