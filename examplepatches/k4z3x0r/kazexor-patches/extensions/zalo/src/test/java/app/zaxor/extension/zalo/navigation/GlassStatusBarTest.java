/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class GlassStatusBarTest {
    private static final int LIGHT = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
    private static final int OTHER = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;

    @Test public void restoresOriginalAppearanceButKeepsUnrelatedFlags() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Window window = activity.getWindow();
        View decor = window.getDecorView();
        window.setStatusBarColor(Color.BLUE);
        decor.setSystemUiVisibility(0);

        GlassStatusBar.apply(window, decor, true);
        assertEquals(Color.TRANSPARENT, window.getStatusBarColor());
        assertEquals(LIGHT, decor.getSystemUiVisibility() & LIGHT);
        decor.setSystemUiVisibility(LIGHT | OTHER);
        GlassStatusBar.restore(window);

        assertEquals(Color.BLUE, window.getStatusBarColor());
        assertEquals(OTHER, decor.getSystemUiVisibility());
    }

    @Test public void staleDetachCannotReleaseNewOwnerOrOverwriteHostColor() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Window window = activity.getWindow();
        FrameLayout root = new FrameLayout(activity);
        View first = new View(activity);
        View next = new View(activity);
        root.addView(first);
        root.addView(next);
        activity.setContentView(root);
        window.setStatusBarColor(Color.BLUE);

        GlassStatusBar.apply(window, first, true);
        root.removeView(first);
        GlassStatusBar.apply(window, next, false);
        ShadowLooper.idleMainLooper();
        assertEquals(Color.TRANSPARENT, window.getStatusBarColor());

        window.setStatusBarColor(Color.RED);
        root.removeView(next);
        ShadowLooper.idleMainLooper();
        assertEquals(Color.RED, window.getStatusBarColor());
    }
}
