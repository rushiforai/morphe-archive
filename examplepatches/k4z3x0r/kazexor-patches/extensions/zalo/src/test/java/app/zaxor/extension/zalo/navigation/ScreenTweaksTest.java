/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class ScreenTweaksTest {
    @Test public void collapsesAllButTheOverflowAndRestoresOnlyWhatItHid() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout buttons = new LinearLayout(context);
        for (int i = 0; i < 4; i++) buttons.addView(new View(context));
        buttons.getChildAt(1).setVisibility(View.GONE);
        ScreenTweaks.collapse(buttons, true);
        assertEquals(View.GONE, buttons.getChildAt(0).getVisibility());
        assertEquals(View.GONE, buttons.getChildAt(2).getVisibility());
        assertEquals(View.VISIBLE, buttons.getChildAt(3).getVisibility());
        ScreenTweaks.collapse(buttons, false);
        assertEquals(View.VISIBLE, buttons.getChildAt(0).getVisibility());
        assertEquals(View.GONE, buttons.getChildAt(1).getVisibility());
    }
}
