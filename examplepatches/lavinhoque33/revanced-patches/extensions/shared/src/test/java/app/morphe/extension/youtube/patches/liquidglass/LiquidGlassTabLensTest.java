/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class LiquidGlassTabLensTest {
    private static final int BUTTON_COUNT = 3;
    private static final int BAR_HEIGHT = 56;

    private final List<Integer> clicks = new ArrayList<>();
    private FrameLayout bar;
    private LinearLayout buttons;
    private LiquidGlassTabLens lens;
    private float y;

    @Before
    public void setUp() throws Exception {
        LiquidGlassTestApp.install();
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        bar = new FrameLayout(activity);
        buttons = new LinearLayout(activity);
        for (int i = 0; i < BUTTON_COUNT; i++) {
            final int index = i;
            View button = new View(activity);
            button.setOnClickListener(v -> clicks.add(index));
            buttons.addView(button, new LinearLayout.LayoutParams(0, BAR_HEIGHT, 1));
        }
        bar.addView(buttons, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, BAR_HEIGHT));
        activity.setContentView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, BAR_HEIGHT));
        ShadowLooper.idleMainLooper();
        assertTrue(bar.isShown());
        assertTrue(buttons.getWidth() > 0);

        LiquidGlassCapsule glass = new LiquidGlassCapsule(bar, LiquidGlassCapsule.Kind.NAVIGATION, true);
        glass.capsule.set(0, 0, bar.getWidth(), bar.getHeight());
        lens = glass.lens;
        y = bar.getHeight() / 2f;
    }

    private float centerOf(int index) {
        View button = buttons.getChildAt(index);
        return button.getLeft() + button.getWidth() / 2f;
    }

    private MotionEvent touch(int action, float x, float touchY) {
        final long now = SystemClock.uptimeMillis();
        return MotionEvent.obtain(now, now, action, x, touchY, 0);
    }

    private MotionEvent send(int action, float x, float touchY) {
        return lens.onTouch(bar, touch(action, x, touchY));
    }

    @Test
    public void releaseOutsideTheBarOpensTheButtonUnderTheLens() {
        assertNotNull(send(MotionEvent.ACTION_DOWN, centerOf(0), y));
        send(MotionEvent.ACTION_MOVE, centerOf(2), y);
        assertTrue(lens.isLifted());

        assertNull(send(MotionEvent.ACTION_UP, centerOf(2), y - 10 * BAR_HEIGHT));
        assertFalse(lens.isLifted());

        ShadowLooper.idleMainLooper();
        assertEquals(List.of(2), clicks);
    }

    @Test
    public void barGetsOneCancelAndNothingAfterIt() {
        send(MotionEvent.ACTION_DOWN, centerOf(0), y);

        MotionEvent first = send(MotionEvent.ACTION_MOVE, centerOf(1), y);
        assertNotNull(first);
        assertEquals(MotionEvent.ACTION_CANCEL, first.getActionMasked());

        assertNull(send(MotionEvent.ACTION_MOVE, centerOf(2), y));
        // Another finger would press another button of the bar.
        assertNull(send(MotionEvent.ACTION_POINTER_DOWN, centerOf(0), y));
        assertNull(send(MotionEvent.ACTION_POINTER_UP, centerOf(0), y));
        assertNull(send(MotionEvent.ACTION_UP, centerOf(2), y));
    }

    @Test
    public void tapAndVerticalDragAreLeftToTheBar() {
        MotionEvent down = touch(MotionEvent.ACTION_DOWN, centerOf(1), y);
        MotionEvent up = touch(MotionEvent.ACTION_UP, centerOf(1), y);
        assertSame(down, lens.onTouch(bar, down));
        assertSame(up, lens.onTouch(bar, up));

        send(MotionEvent.ACTION_DOWN, centerOf(1), y);
        MotionEvent dragUp = touch(MotionEvent.ACTION_MOVE, centerOf(1), y - 2 * BAR_HEIGHT);
        assertSame(dragUp, lens.onTouch(bar, dragUp));
        assertFalse(lens.isLifted());
        assertFalse(lens.isPressed());

        ShadowLooper.idleMainLooper();
        assertTrue(clicks.isEmpty());
    }

    @Test
    public void cancelledDragOpensNothing() {
        send(MotionEvent.ACTION_DOWN, centerOf(0), y);
        send(MotionEvent.ACTION_MOVE, centerOf(2), y);

        MotionEvent cancel = touch(MotionEvent.ACTION_CANCEL, centerOf(2), y);
        lens.onTouch(bar, cancel);

        ShadowLooper.idleMainLooper();
        assertFalse(lens.isLifted());
        assertTrue(clicks.isEmpty());
    }
}
