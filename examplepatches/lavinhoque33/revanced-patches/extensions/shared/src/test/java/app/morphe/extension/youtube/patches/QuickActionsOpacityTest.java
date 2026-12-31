/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;

import com.facebook.litho.ComponentHost;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class QuickActionsOpacityTest {
    private FrameLayout container;
    private ComponentHost host;
    private View more;
    private Bitmap image;

    @Before
    public void layout() {
        var app = RuntimeEnvironment.getApplication();
        container = new FrameLayout(app);
        container.setId(View.generateViewId());
        host = new ComponentHost(app) {
            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            }
        };
        container.addView(host);
        var like = new View(app);
        more = new View(app);
        host.addView(like);
        host.addView(more);
        like.layout(4, 2, 20, 18);
        more.layout(80, 2, 116, 18);
        image = Bitmap.createBitmap(120, 20, Bitmap.Config.ARGB_8888);
    }

    private ColorDrawable mount(int left, int right, int color) {
        var drawable = new ColorDrawable(color);
        drawable.setBounds(left, 0, right, 20);
        drawable.setCallback(host);
        return drawable;
    }

    @Test
    public void onlyPillBackgroundsAndGlassFadeWithTheSlider() {
        var left = mount(0, 60, 0x80000000);
        var right = mount(76, 120, 0x80000000);
        var icon = mount(8, 16, Color.WHITE);
        var label = mount(90, 106, Color.YELLOW);
        boolean[] clicked = {false};
        more.setOnClickListener(view -> clicked[0] = true);

        for (int percent : new int[]{0, 50, 100}) {
            QuickActionsOpacity.bind(container, percent);
            image.eraseColor(Color.TRANSPARENT);
            var canvas = new Canvas(image);
            QuickActionsOpacity.draw(left, canvas);
            QuickActionsOpacity.draw(right, canvas);
            QuickActionsOpacity.draw(icon, canvas);
            QuickActionsOpacity.draw(label, canvas);

            int expected = 128 * percent / 100;
            assertEquals(expected, Color.alpha(image.getPixel(24, 10)));
            assertEquals(expected, Color.alpha(image.getPixel(84, 10)));
            assertEquals(expected, QuickActionsOpacity.glassAlpha(128));
            assertEquals(Color.WHITE, image.getPixel(10, 10));
            assertEquals(Color.YELLOW, image.getPixel(100, 10));
            assertEquals(128, right.getAlpha());
            clicked[0] = false;
            more.performClick();
            assertTrue(clicked[0]);
        }
    }

    @Test
    public void recycledHostUsesItsCurrentContainerAndNewMounts() {
        QuickActionsOpacity.bind(container, 0);
        var background = mount(76, 120, Color.BLACK);
        var canvas = new Canvas(image);
        QuickActionsOpacity.draw(background, canvas);
        assertEquals(Color.TRANSPARENT, image.getPixel(100, 10));

        var other = new FrameLayout(container.getContext());
        container.removeView(host);
        other.addView(host);
        QuickActionsOpacity.draw(background, canvas);
        assertEquals(Color.BLACK, image.getPixel(100, 10));

        other.removeView(host);
        container.addView(host);
        QuickActionsOpacity.draw(mount(76, 120, Color.RED), canvas);
        assertEquals(Color.BLACK, image.getPixel(100, 10));
    }
}
