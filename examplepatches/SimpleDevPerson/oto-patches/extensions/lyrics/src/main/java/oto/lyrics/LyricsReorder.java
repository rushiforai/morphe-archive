package oto.lyrics;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

final class LyricsReorder implements View.OnTouchListener {
    private static final int MOVE_UP = 0x00F01001;
    private static final int MOVE_DOWN = 0x00F01002;
    private final LinearLayout group;
    private final View row;
    private final int position;
    private final IntConsumer move;
    private final int touchSlop;
    private final float density;
    private final int[] location = new int[2];
    private final Rect viewport = new Rect();
    private final List<View> rows = new ArrayList<>();
    private final Runnable scrollFrame = this::scroll;
    private View scrollHost;
    private int pointer = MotionEvent.INVALID_POINTER_ID;
    private int destination;
    private float downY;
    private float fingerY;
    private float grabOffset;
    private float originalZ;
    private boolean dragging;

    private LyricsReorder(LinearLayout group, View row, int position, IntConsumer move) {
        this.group = group;
        this.row = row;
        this.position = position;
        this.move = move;
        touchSlop = ViewConfiguration.get(row.getContext()).getScaledTouchSlop();
        density = row.getResources().getDisplayMetrics().density;
    }

    static void attach(View handle, LinearLayout group, View row, int position, int count, IntConsumer move) {
        handle.setOnTouchListener(new LyricsReorder(group, row, position, move));
        handle.setFocusable(true);
        handle.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                if (position > 0) info.addAction(new AccessibilityNodeInfo.AccessibilityAction(MOVE_UP, "Sposta su"));
                if (position + 1 < count) info.addAction(new AccessibilityNodeInfo.AccessibilityAction(MOVE_DOWN, "Sposta giù"));
            }

            @Override
            public boolean performAccessibilityAction(View view, int action, Bundle arguments) {
                if (action == MOVE_UP && position > 0) {
                    move.accept(position - 1);
                    return true;
                }
                if (action == MOVE_DOWN && position + 1 < count) {
                    move.accept(position + 1);
                    return true;
                }
                return super.performAccessibilityAction(view, action, arguments);
            }
        });
    }

    @Override
    public boolean onTouch(View handle, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            pointer = event.getPointerId(0);
            downY = event.getRawY();
            group.getLocationOnScreen(location);
            grabOffset = downY - location[1] - row.getTop();
            group.requestDisallowInterceptTouchEvent(true);
        } else if (action == MotionEvent.ACTION_CANCEL) {
            finish(false);
        } else if (action == MotionEvent.ACTION_MOVE && pointer != MotionEvent.INVALID_POINTER_ID) {
            int index = event.findPointerIndex(pointer);
            if (index < 0) {
                finish(false);
                return true;
            }
            fingerY = event.getRawY() + event.getY(index) - event.getY();
            if (!dragging && Math.abs(fingerY - downY) > touchSlop) begin();
            if (dragging) {
                preview();
                group.removeCallbacks(scrollFrame);
                group.postOnAnimation(scrollFrame);
            }
        } else if (action == MotionEvent.ACTION_UP
                || (action == MotionEvent.ACTION_POINTER_UP && event.getPointerId(event.getActionIndex()) == pointer)) {
            if (dragging) {
                int index = event.getActionIndex();
                fingerY = event.getRawY() + event.getY(index) - event.getY();
                preview();
            }
            finish(true);
        }
        return true;
    }

    private void begin() {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof LinearLayout) rows.add(child);
        }
        scrollHost = null;
        for (ViewParent parent = group.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof ScrollView || parent.getClass().getName().equals("androidx.core.widget.NestedScrollView")) {
                scrollHost = (View) parent;
                break;
            }
        }
        dragging = true;
        originalZ = row.getTranslationZ();
        row.setTranslationZ(originalZ + 6 * density);
        row.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
    }

    private void preview() {
        group.getLocationOnScreen(location);
        float travel = group.getHeight() - row.getHeight();
        float top = Math.max(0, Math.min(travel, fingerY - location[1] - grabOffset));
        float center = top + row.getHeight() / 2f;
        destination = position;
        for (int i = 0; i < rows.size(); i++) {
            View other = rows.get(i);
            float midpoint = (other.getTop() + other.getBottom()) / 2f;
            if (i < position && center < midpoint) {
                destination = i;
                break;
            }
            if (i > position && center > midpoint) destination = i;
        }
        if (top == 0) destination = 0;
        if (top == travel) destination = rows.size() - 1;
        int gap = row.getHeight() + 1;
        for (int i = 0; i < rows.size(); i++) {
            if (i < position && i >= destination) rows.get(i).setTranslationY(gap);
            else if (i > position && i <= destination) rows.get(i).setTranslationY(-gap);
            else if (i != position) rows.get(i).setTranslationY(0);
        }
        row.setTranslationY(top - row.getTop());
    }

    private void scroll() {
        if (!dragging || scrollHost == null || !scrollHost.getGlobalVisibleRect(viewport)) return;
        group.getLocationOnScreen(location);
        float edge = 56 * density;
        float delta = 0;
        if (fingerY < viewport.top + edge && location[1] < viewport.top) {
            delta = -Math.min(1, (viewport.top + edge - fingerY) / edge);
        } else if (fingerY > viewport.bottom - edge && location[1] + group.getHeight() > viewport.bottom) {
            delta = Math.min(1, (fingerY - viewport.bottom + edge) / edge);
        }
        if (delta == 0 || !scrollHost.canScrollVertically(delta < 0 ? -1 : 1)) return;
        int pixels = Math.max(1, Math.round(14 * density * Math.abs(delta)));
        scrollHost.scrollBy(0, delta < 0 ? -pixels : pixels);
        preview();
        group.postOnAnimation(scrollFrame);
    }

    private void finish(boolean commit) {
        pointer = MotionEvent.INVALID_POINTER_ID;
        group.removeCallbacks(scrollFrame);
        group.requestDisallowInterceptTouchEvent(false);
        if (!dragging) return;
        dragging = false;
        row.setTranslationZ(originalZ);
        for (View item : rows) item.setTranslationY(0);
        rows.clear();
        if (commit && destination != position) move.accept(destination);
    }
}
