/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;
import app.zaxor.extension.zalo.ui.ZaloUi;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class TextBubbleLayoutTest {
    @Test public void originalIsPreservedUntilOptInAndDuringPause() {
        Context context = RuntimeEnvironment.getApplication();
        View row = new View(context);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        prefs.edit().clear().commit();
        int width = ZaloUi.px(context, 400);
        assertEquals(width, TextBubbleLayout.width(row, width));
        assertEquals(12, TextBubbleLayout.spacing(row, 12));
        prefs.edit().putInt(ZaxorPrefs.TEXT_BUBBLE_WIDTH, 75).apply();
        assertEquals(Math.round(width * .75f), TextBubbleLayout.width(row, width));
        assertEquals(12, TextBubbleLayout.spacing(row, 12));
        prefs.edit().putInt(ZaxorPrefs.TEXT_BUBBLE_SPACING, 150).apply();
        assertEquals(18, TextBubbleLayout.spacing(row, 12));
        assertEquals(18, TextBubbleLayout.spacing(row, 12));
        prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, true).apply();
        assertEquals(12, TextBubbleLayout.spacing(row, 12));
        assertEquals(width, TextBubbleLayout.width(row, width));
        prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, false)
            .putString(ZaxorPrefs.TEXT_BUBBLE_WIDTH, "invalid").putInt(ZaxorPrefs.TEXT_BUBBLE_SPACING, 999).apply();
        assertEquals(width, TextBubbleLayout.width(row, width));
        assertEquals(12, TextBubbleLayout.spacing(row, 12));
        prefs.edit().clear().commit();
    }

    @Test public void choicesStayIndependentOfColorAndUseDensityInsteadOfFontScale() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        prefs.edit().clear().putInt(ZaxorPrefs.TEXT_BUBBLE_WIDTH, 65).commit();
        LinearLayout list = new LinearLayout(context);
        TextBubbleLayout.addRows(list, context, false);
        assertEquals(1, list.getChildCount());
        LinearLayout group = (LinearLayout) list.getChildAt(0);
        assertEquals(2, group.getChildCount());
        assertTrue(group.getChildAt(0).hasOnClickListeners());
        assertTrue(group.getChildAt(1).hasOnClickListeners());
        View row = new View(context);
        int floor = ZaloUi.px(context, 160);
        assertEquals(floor, TextBubbleLayout.width(row, floor + 1));
        assertEquals(floor - 1, TextBubbleLayout.width(row, floor - 1));
        android.content.res.Configuration large = new android.content.res.Configuration(context.getResources().getConfiguration());
        large.fontScale = 2.0f;
        Context scaled = context.createConfigurationContext(large);
        assertEquals(2.0f, scaled.getResources().getConfiguration().fontScale, .01f);
        assertEquals(floor, TextBubbleLayout.width(new View(scaled), floor + 1));
        prefs.edit().clear().commit();
    }
}
