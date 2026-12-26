/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.robolectric.Robolectric;
import org.robolectric.Shadows;

/** What tests outside this package need of Select post text. */
public final class SelectableTextForTests {
    private SelectableTextForTests() {
    }

    /**
     * A post's paragraph on screen, the way Tumblr shows one: a text view with the post text ID
     * and a link movement method, laid out in an activity.
     */
    static TextView postText(CharSequence shown) {
        return laidOut(shown, false);
    }

    /**
     * A post's paragraph on the dashboard: the same text view, in a list whose fragment layout
     * blocks focus for everything inside it ({@code blocksDescendants} in Tumblr's {@code fragment_post_list}).
     */
    static TextView dashboardPostText(CharSequence shown) {
        return laidOut(shown, true);
    }

    private static TextView laidOut(CharSequence shown, boolean blockingList) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        TextView text = new TextView(activity);
        text.setId(View.generateViewId());
        text.setText(shown instanceof SpannableString ? shown : new SpannableString(shown));
        text.setMovementMethod(LinkMovementMethod.getInstance());
        FrameLayout frame = new FrameLayout(activity);
        frame.addView(text, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        if (blockingList) {
            RelativeLayout fragment = new RelativeLayout(activity);
            fragment.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            fragment.addView(frame);
            activity.setContentView(fragment);
        } else {
            activity.setContentView(frame);
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        SelectableText.useTextIdForTests(text.getId());
        return text;
    }

    /** A touch event of {@code action} on the character at {@code offset}, for a touch that went down at {@code downTime}. */
    static MotionEvent at(TextView text, int offset, int action, long downTime) {
        float x = text.getLayout().getPrimaryHorizontal(offset) + 1;
        float y = text.getLayout().getLineTop(text.getLayout().getLineForOffset(offset)) + 1;
        return MotionEvent.obtain(downTime, downTime + 600, action, x + text.getTotalPaddingLeft(), y + text.getTotalPaddingTop(), 0);
    }

    /** Whether a long press on a word in a post's paragraph selected it. */
    public static boolean aLongPressSelects() {
        TextView text = postText("A quiet morning by the lake");
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = at(text, 4, MotionEvent.ACTION_DOWN, downTime);
        try {
            return !SelectableText.touch(null, text, down) && SelectableText.longPress(down) && text.hasSelection();
        } finally {
            SelectableText.restore(text);
            SelectableText.useTextIdForTests(0);
        }
    }
}
