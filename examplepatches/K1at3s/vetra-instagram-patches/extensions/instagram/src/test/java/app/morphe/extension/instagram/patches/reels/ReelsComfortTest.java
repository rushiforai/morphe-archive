/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ReelsComfortTest {
    @Test
    public void atEndNeedsAPlayingBar() {
        assertFalse(ReelsComfort.atEnd(0, 0));
        assertFalse(ReelsComfort.atEnd(1000, 500));
        assertFalse(ReelsComfort.atEnd(1000, 700));
        assertTrue(ReelsComfort.atEnd(1000, 800));
        assertTrue(ReelsComfort.atEnd(1000, 1000));
    }

    @Test
    public void clampKeepsGesturesInRange() {
        assertEquals(0.02f, ReelsComfort.clamp(-1f, 0.02f, 1f), 0.0001f);
        assertEquals(0.5f, ReelsComfort.clamp(0.5f, 0.02f, 1f), 0.0001f);
        assertEquals(1f, ReelsComfort.clamp(2f, 0.02f, 1f), 0.0001f);
    }

    @Test
    public void touchTargetIsTheTopmostViewThatReacts() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(activity);
        View reel = add(root, 0, 0, 200, 400);
        View button = add(root, 150, 100, 40, 40);
        View label = add(root, 0, 300, 100, 50);
        View sheet = add(root, 0, 200, 200, 200);
        reel.setClickable(true);
        button.setClickable(true);
        sheet.setClickable(true);
        sheet.setVisibility(View.INVISIBLE);
        activity.setContentView(root);
        root.measure(View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 200, 400);
        int[] at = new int[2];
        root.getLocationInWindow(at);

        assertSame(reel, ReelsComfort.touchTarget(root, at[0] + 10, at[1] + 10));
        assertSame(button, ReelsComfort.touchTarget(root, at[0] + 160, at[1] + 110));
        // Plain text doesn't take the touch, the Reel under it does.
        assertFalse(label.isClickable());
        assertSame(reel, ReelsComfort.touchTarget(root, at[0] + 10, at[1] + 310));
        // An open sheet covers the Reel.
        sheet.setVisibility(View.VISIBLE);
        assertSame(sheet, ReelsComfort.touchTarget(root, at[0] + 10, at[1] + 310));
        assertNull(ReelsComfort.touchTarget(root, at[0] + 500, at[1] + 10));
    }

    private static View add(FrameLayout parent, int left, int top, int width, int height) {
        View view = new View(parent.getContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        params.leftMargin = left;
        params.topMargin = top;
        parent.addView(view, params);
        return view;
    }
}
