/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.time.Duration;

@RunWith(RobolectricTestRunner.class)
public class ScreenTweaksTest {
    private static LinearLayout header() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout buttons = new LinearLayout(context);
        for (int i = 0; i < 3; i++) buttons.addView(new View(context));
        buttons.getChildAt(1).setVisibility(View.GONE);
        return buttons;
    }

    private static void assertVisibility(LinearLayout buttons, int... expected) {
        assertEquals(expected.length, buttons.getChildCount());
        for (int i = 0; i < expected.length; i++) {
            assertEquals("child " + i, expected[i], buttons.getChildAt(i).getVisibility());
        }
    }

    @Test public void foldsEveryButtonIntoMoreAndUnfoldsUntilTheTimerEnds() {
        LinearLayout buttons = header();
        ScreenTweaks.syncHeader(buttons, true, 5);
        ScreenTweaks.syncHeader(buttons, true, 5);
        assertVisibility(buttons, View.GONE, View.GONE, View.GONE, View.VISIBLE);

        buttons.getChildAt(3).performClick();
        assertVisibility(buttons, View.VISIBLE, View.GONE, View.VISIBLE, View.GONE);

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(4));
        ScreenTweaks.syncHeader(buttons, true, 5);
        assertVisibility(buttons, View.VISIBLE, View.GONE, View.VISIBLE, View.GONE);

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));
        assertVisibility(buttons, View.GONE, View.GONE, View.GONE, View.VISIBLE);
    }

    @Test public void turningOffRemovesMoreAndRestoresOnlyWhatItHid() {
        LinearLayout buttons = header();
        ScreenTweaks.syncHeader(buttons, true, 5);
        ScreenTweaks.syncHeader(buttons, false, 5);
        assertVisibility(buttons, View.VISIBLE, View.GONE, View.VISIBLE);
    }
}
