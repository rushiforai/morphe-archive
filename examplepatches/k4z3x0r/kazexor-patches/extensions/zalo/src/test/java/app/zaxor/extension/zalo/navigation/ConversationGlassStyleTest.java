/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class ConversationGlassStyleTest {
    @Test public void stylesExistingMenuWithoutReplacingActionsOrControls() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout container = new FrameLayout(activity);
        FrameLayout content = new FrameLayout(activity);
        FrameLayout options = new FrameLayout(activity);
        View action = new View(activity);
        container.addView(content);
        content.addView(options);
        options.addView(action);
        ColorDrawable hostCard = new ColorDrawable(0xff123456);
        ColorDrawable hostList = new ColorDrawable(0xff345678);
        ColorDrawable hostAction = new ColorDrawable(0xff567890);
        content.setBackground(hostCard);
        content.setPaddingRelative(4, 5, 6, 7);
        content.setOutlineProvider(ViewOutlineProvider.BOUNDS);
        options.setBackground(hostList);
        action.setBackground(hostAction);
        int[] clicks = {0};
        action.setOnClickListener(view -> clicks[0]++);
        ConversationGlass.MenuStyle style = new ConversationGlass.MenuStyle(content, options);

        style.apply(false, false);
        style.apply(true, false);
        assertNotSame(hostCard, content.getBackground());
        assertNull(options.getBackground());
        assertSame(hostAction, action.getBackground());
        assertSame(container, content.getParent());
        assertSame(options, action.getParent());
        assertTrue(action.performClick());
        assertEquals(1, clicks[0]);
        style.restore();
        assertSame(hostCard, content.getBackground());
        assertSame(hostList, options.getBackground());
        assertSame(ViewOutlineProvider.BOUNDS, content.getOutlineProvider());
        assertFalse(content.getClipToOutline());
        assertEquals(4, content.getPaddingStart());
        assertEquals(6, content.getPaddingEnd());
    }

    @Test public void restoreRetainsNewHostBackground() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View content = new View(activity);
        View options = new View(activity);
        ConversationGlass.MenuStyle style = new ConversationGlass.MenuStyle(content, options);
        style.apply(false, false);
        ColorDrawable updated = new ColorDrawable(0xff778899);
        content.setBackground(updated);
        style.restore();
        assertSame(updated, content.getBackground());
    }
}
