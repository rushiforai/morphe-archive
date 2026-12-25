/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class LiveBlackTest {
    private static FrameLayout surface() {
        FrameLayout frame = new FrameLayout(RuntimeEnvironment.getApplication());
        frame.setBackground(new ColorDrawable(0xff171717));
        frame.layout(0, 0, 800, 1200);
        return frame;
    }
    @Test public void restoresOriginalAndLeavesLaterHostChangeIntact() {
        FrameLayout root = surface();
        LiveBlack theme = new LiveBlack(root);
        ColorDrawable original = (ColorDrawable) root.getBackground();
        theme.apply(true);
        assertEquals(0xff000000, ((ColorDrawable) root.getBackground()).getColor());
        assertEquals(0xff171717, original.getColor());
        Object applied = root.getBackground();
        theme.apply(true);
        assertSame(applied, root.getBackground());
        theme.apply(false);
        assertSame(original, root.getBackground());
        theme.apply(true);
        root.setBackgroundColor(0xff4488cc);
        theme.apply(false);
        assertEquals(0xff4488cc, ((ColorDrawable) root.getBackground()).getColor());
        root.setBackground(original);
        theme.apply(true);
        GradientDrawable wallpaper = new GradientDrawable();
        root.setBackground(wallpaper);
        theme.apply(false);
        assertSame(wallpaper, root.getBackground());
    }
    @Test public void ignoresButtonsTintSmallAreasAndTextAndRestoresRemovedPanels() {
        FrameLayout root = surface(), child = surface(), button = surface(), tinted = surface(), small = surface();
        button.setClickable(true);
        tinted.setBackgroundTintList(ColorStateList.valueOf(0xff225577));
        small.layout(0,0,80,80);
        TextView text = new TextView(root.getContext());
        text.setBackgroundColor(0xff171717);
        text.layout(0,0,800,1200);
        root.addView(child); root.addView(button); root.addView(tinted); root.addView(small); root.addView(text);
        Object original = child.getBackground();
        LiveBlack theme = new LiveBlack(root);
        theme.apply(true);
        assertNotSame(original, child.getBackground());
        for (android.view.View v : new android.view.View[]{button,tinted,small,text})
            assertEquals(0xff171717, ((ColorDrawable) v.getBackground()).getColor());
        root.removeView(child);
        theme.apply(true);
        assertSame(original, child.getBackground());
        root.setSelected(true);
        theme.apply(true);
        assertEquals(0xff171717, ((ColorDrawable) root.getBackground()).getColor());
    }
    @Test public void respectsTransparencyAndDarkCustomColors() {
        assertFalse(LiveBlack.neutral(new ColorDrawable(0x99171717)));
        assertFalse(LiveBlack.neutral(new ColorDrawable(0xff18191a)));
        assertFalse(LiveBlack.neutral(new GradientDrawable()));
        assertFalse(LiveBlack.neutral(null));
        assertTrue(LiveBlack.neutral(new ColorDrawable(0xff121212)));
    }

    public static class MainActivity extends android.app.Activity {}

    @Test @Config(qualifiers = "night") public void respondsToPauseAndRemovesObserverOnDisable() {
        checkWindow(true);
    }

    @Test @Config(qualifiers = "notnight") public void lightWindowKeepsNeutralSurfaces() {
        checkWindow(false);
    }

    private void checkWindow(boolean dark) {
        try (org.robolectric.android.controller.ActivityController<MainActivity> window =
                org.robolectric.Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity activity = window.get();
            FrameLayout page = new FrameLayout(activity);
            ColorDrawable original = new ColorDrawable(0xff121212);
            page.setBackground(original);
            activity.setContentView(page);
            FrameLayout root = activity.findViewById(android.R.id.content);
            root.layout(0, 0, 800, 1200);
            page.layout(0, 0, 800, 1200);
            android.content.SharedPreferences prefs = app.zaxor.extension.zalo.settings.ZaxorPrefs.of(activity);
            prefs.edit().putBoolean("oled_live_black", true).commit();
            LiveBlack.update(activity, true);
            assertEquals(dark, original != page.getBackground());
            prefs.edit().putBoolean("zaxor_master_pause", true).commit();
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            assertSame(original, page.getBackground());
            prefs.edit().putBoolean("zaxor_master_pause", false).commit();
            LiveBlack.update(activity, true);
            assertEquals(dark, original != page.getBackground());
            LiveBlack.update(activity, false);
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            assertSame(original, page.getBackground());
        }
    }
}
