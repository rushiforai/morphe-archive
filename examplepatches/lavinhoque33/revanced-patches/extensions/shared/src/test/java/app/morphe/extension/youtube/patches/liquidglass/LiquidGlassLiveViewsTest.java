/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import static org.junit.Assert.assertEquals;

import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class LiquidGlassLiveViewsTest {
    @Test
    public void refreshCapturesTheFeedDrawnBeforeTheCircleButNotThePlayerOrForeground() {
        var app = RuntimeEnvironment.getApplication();
        var root = new FrameLayout(app);
        var refresh = new FrameLayout(app) {
            {
                setChildrenDrawingOrderEnabled(true);
            }
            @Override
            protected int getChildDrawingOrder(int count, int position) {
                return (position + 1) % count;
            }
        };
        var feed = new View(app);
        var player = new View(app);
        var circle = new View(app);
        var foreground = new View(app);
        root.addView(refresh);
        root.addView(foreground);
        refresh.addView(circle);
        refresh.addView(feed);
        refresh.addView(player);
        refresh.setBackgroundColor(Color.MAGENTA);
        for (View view : List.of(feed, player, circle, foreground)) view.layout(0, 0, 100, 100);
        var views = new ArrayList<View>();
        LiquidGlassLiveViews.collectViewsBehind(circle, player, true, views);
        assertEquals(List.of(refresh, feed), views);
    }
}
