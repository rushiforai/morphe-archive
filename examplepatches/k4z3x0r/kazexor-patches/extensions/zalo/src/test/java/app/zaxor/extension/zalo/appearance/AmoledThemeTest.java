/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.extension.zalo.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class AmoledThemeTest {
    @Test @Config(qualifiers = "night")
    public void individualCallDimsAboveBackgroundAndBelowControls() {
        Context context = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.TRUE_BLACK_CALL_SCREEN, false).apply();
        FrameLayout root = new FrameLayout(context);
        View background = new View(context);
        View controls = new View(context);
        root.addView(background);
        root.addView(controls);

        AmoledTheme.dimCallBackground(root, background);

        assertEquals(3, root.getChildCount());
        assertSame(background, root.getChildAt(0));
        View scrim = root.getChildAt(1);
        assertEquals(0x99000000, ((ColorDrawable) scrim.getBackground()).getColor());
        assertFalse(scrim.isClickable());
        assertFalse(scrim.isFocusable());
        assertSame(controls, root.getChildAt(2));
    }

    @Test @Config(qualifiers = "night")
    public void groupCallTrueBlackStaysBelowVideo() {
        Context context = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.TRUE_BLACK_CALL_SCREEN, true).apply();
        FrameLayout root = new FrameLayout(context);
        View video = new View(context);
        root.addView(video);

        AmoledTheme.dimCallBackground(root);

        assertEquals(2, root.getChildCount());
        assertEquals(Color.BLACK, ((ColorDrawable) root.getChildAt(0).getBackground()).getColor());
        assertSame(video, root.getChildAt(1));
    }

    @Test @Config(qualifiers = "notnight")
    public void lightCallDoesNotInsertScrimEvenWhenTrueBlackIsConfigured() {
        Context context = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.TRUE_BLACK_CALL_SCREEN, true).apply();
        FrameLayout root = new FrameLayout(context);
        View background = new View(context);
        root.addView(background);

        AmoledTheme.dimCallBackground(root, background);

        assertEquals(1, root.getChildCount());
        assertSame(background, root.getChildAt(0));
    }
}
