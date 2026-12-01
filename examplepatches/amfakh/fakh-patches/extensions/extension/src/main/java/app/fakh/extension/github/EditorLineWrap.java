/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.text.method.Touch;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.EditText;

import app.fakh.extension.shared.Features;

/** Keeps the lines of the file editor from wrapping. */
@SuppressWarnings("unused")
public final class EditorLineWrap {
    private static final String FEATURE = "fakh_editor_no_wrap";

    private EditorLineWrap() {
    }

    /**
     * @param flag One of the app's feature flags.
     * @return Whether the flag has to be on: it picks the native text field for the editor, and the switch is on.
     */
    public static boolean forcesNativeField(Enum<?> flag) {
        return flag.name().equals("FILE_EDITOR_BINDER_CRASH_FIX") && Features.on(FEATURE);
    }

    /** Lets long lines of the editor's text field scroll sideways while the switch is on. */
    public static void apply(EditText field) {
        if (!Features.on(FEATURE)) return;
        field.setHorizontallyScrolling(true);
        field.setOnTouchListener(new SidewaysScroll(ViewConfiguration.get(field.getContext()).getScaledTouchSlop()));
    }

    /** Scrolls a text field with a sideways drag, which Android uses to move the cursor instead. */
    private static final class SidewaysScroll implements View.OnTouchListener {
        private final int slop;
        private float downX;
        private float downY;
        private float lastX;
        private long tapped;
        // Whether the finger has not moved far enough yet to tell what the drag is.
        private boolean undecided;
        private boolean scrolling;

        SidewaysScroll(int slop) {
            this.slop = slop;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = lastX = event.getX();
                    downY = event.getY();
                    // A drag right after a tap selects text.
                    undecided = event.getEventTime() - tapped > ViewConfiguration.getDoubleTapTimeout();
                    scrolling = false;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (!scrolling && !starts((EditText) view, event)) return false;
                    EditText field = (EditText) view;
                    int distance = (int) (lastX - event.getX());
                    lastX -= distance;
                    // Stops at the ends of the longest line in view, as the field's own scrolling does.
                    Touch.scrollTo(field, field.getLayout(), field.getScrollX() + distance, field.getScrollY());
                    return true;
                case MotionEvent.ACTION_POINTER_UP:
                    // Follows the finger that stays when the first one lifts.
                    if (event.getActionIndex() == 0) lastX = event.getX(1);
                    return scrolling;
                case MotionEvent.ACTION_UP:
                    if (Math.hypot(event.getX() - downX, event.getY() - downY) <= slop) tapped = event.getEventTime();
                    return scrolling;
                default:
                    return scrolling;
            }
        }

        /** Takes the drag over from the field if it goes sideways and does not follow a long press. */
        private boolean starts(EditText field, MotionEvent event) {
            float x = Math.abs(event.getX() - downX);
            float y = Math.abs(event.getY() - downY);
            if (!undecided || Math.max(x, y) <= slop) return false;
            undecided = false;
            if (y >= x || event.getEventTime() - event.getDownTime() >= ViewConfiguration.getLongPressTimeout()) {
                return false;
            }
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            field.onTouchEvent(cancel);
            cancel.recycle();
            scrolling = true;
            return true;
        }
    }
}
