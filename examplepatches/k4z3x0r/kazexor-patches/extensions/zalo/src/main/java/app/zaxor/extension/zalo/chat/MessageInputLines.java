/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * "Message input lines": how tall the chat message input grows before it scrolls. Replaces Zalo's
 * {@code setMaxLines(4)} in ChatInputBar (text entered / send shown states) with a pixel maximum:
 * {@code min(lines * lineHeight + paddings, space up to the header)}, or just that space for 0.
 * The empty-input collapse to one line (ChatInputBar.o()) is left to Zalo.
 *
 * <p>{@code setMaxLines} and {@code setMaxHeight} share one maximum in TextView, so the last call
 * wins: while ours is in force {@code getMaxLines()} is -1, after Zalo's collapse it is 1. A layout
 * listener keeps the maximum in step with the keyboard and rotation, only while ours is in force.
 */
public final class MessageInputLines {
    private MessageInputLines() { }

    /** Zalo's own maximum; the patch changes nothing while this is the setting. */
    public static final int DEFAULT_LINES = 4;
    /** Setting value meaning "as tall as the space up to the header allows". */
    public static final int FILL = 0;
    public static final int MAX_LINES = 25;

    private static final String TAG = "MessageInputLines";
    private static final String CHAT_INPUT_BAR = "com.zing.zalo.ui.chat.widget.inputbar.ChatInputBar";
    private static final String CHAT_FRAME_LAYOUT = "com.zing.zalo.ui.chat.ChatFrameLayout";
    private static final String ZDS_ACTION_BAR = "com.zing.zalo.zdesign.component.header.ZdsActionBar";

    /** Per input view: the lines in force and the cached header. Main thread only. */
    private static final WeakHashMap<TextView, State> STATES = new WeakHashMap<>();

    private static boolean loggedActive;

    private static final class State {
        int lines = DEFAULT_LINES;
        WeakReference<View> header;
        boolean pending;
    }

    /** The stored setting: 0 (fill) or 1..25; anything else is clamped into 1..25. */
    public static int lines(android.content.Context context) {
        return clamp(ZaxorPrefs.integer(context, ZaxorPrefs.MESSAGE_INPUT_LINES, DEFAULT_LINES));
    }

    public static int clamp(int value) {
        if (value == FILL) return FILL;
        return Math.max(1, Math.min(MAX_LINES, value));
    }

    /** Patch-called in place of {@code inputText.setMaxLines(4)}. Never throws into Zalo. */
    public static void applyMaxLines(TextView view) {
        try {
            int lines = lines(view.getContext());
            State state = STATES.get(view);
            if (lines == DEFAULT_LINES) {
                if (state != null) state.lines = DEFAULT_LINES;
                view.setMaxLines(DEFAULT_LINES);
                return;
            }
            if (state == null) {
                state = new State();
                STATES.put(view, state);
                attach(view);
            }
            state.lines = lines;
            if (!loggedActive) {
                loggedActive = true;
                ZaxorLog.i(Patch.MESSAGE_INPUT_LINES, TAG, "message input lines " + lines);
            }
            int height = maxHeight(view, state);
            if (view.getMaxHeight() != height) view.setMaxHeight(height);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "applying input lines failed, using 4", failure);
            try {
                if (view != null) view.setMaxLines(DEFAULT_LINES);
            } catch (Throwable ignored) {
                // Nothing left to fall back to.
            }
        }
    }

    /**
     * Recomputes on every layout of the input, its bar and the window, and before every frame: Zalo
     * animates the keyboard by moving the input bar with translationY (ChatFrameLayout
     * setInputBarAndViewAboveTranslationY), which ends without a layout pass, so a layout listener alone
     * would keep the height measured mid-animation.
     */
    private static void attach(TextView view) {
        View.OnLayoutChangeListener listener = (changed, left, top, right, bottom, oldLeft, oldTop, oldRight,
                oldBottom) -> schedule(view);
        view.addOnLayoutChangeListener(listener);
        View bar = inputBar(view);
        if (bar != null) bar.addOnLayoutChangeListener(listener);
        // Runs after layout, before drawing. Zalo animates the keyboard by laying the chat screen out
        // again every frame with a new bottom offset (ChatFrameLayout.setOffsetBottom), so the bar is
        // already placed with the old maximum by now. When the maximum changes, lay the chat screen out
        // again right here so this very frame is drawn at the new height: fixing it on the next frame
        // makes the input's top jump while the keyboard moves.
        ViewTreeObserver.OnPreDrawListener frame = () -> {
            State state = STATES.get(view);
            if (state != null && relayout(view, state)) layoutNow(view);
            return true;
        };
        RootTracker tracker = new RootTracker(listener, frame);
        view.addOnAttachStateChangeListener(tracker);
        if (view.isAttachedToWindow()) tracker.onViewAttachedToWindow(view);
    }

    /** Keeps the layout listener on the window's root view, and the frame listener, while the input is attached. */
    private static final class RootTracker implements View.OnAttachStateChangeListener {
        private final View.OnLayoutChangeListener listener;
        private final ViewTreeObserver.OnPreDrawListener frame;
        private View root;
        private ViewTreeObserver observer;

        RootTracker(View.OnLayoutChangeListener listener, ViewTreeObserver.OnPreDrawListener frame) {
            this.listener = listener;
            this.frame = frame;
        }

        @Override
        public void onViewAttachedToWindow(View attached) {
            View next = attached.getRootView();
            if (next != root) {
                if (root != null) root.removeOnLayoutChangeListener(listener);
                root = next;
                root.addOnLayoutChangeListener(listener);
            }
            ViewTreeObserver nextObserver = attached.getViewTreeObserver();
            if (nextObserver != observer) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(frame);
                observer = nextObserver;
                observer.addOnPreDrawListener(frame);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View detached) {
            if (root != null) root.removeOnLayoutChangeListener(listener);
            root = null;
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(frame);
            observer = null;
        }
    }

    /** Posts one recompute after the layout pass instead of changing the maximum during it. */
    private static void schedule(TextView view) {
        State state = STATES.get(view);
        if (state == null || state.pending) return;
        state.pending = true;
        view.post(() -> {
            state.pending = false;
            relayout(view, state);
        });
    }

    /**
     * Measures and lays out the chat screen (ChatFrameLayout, which always fills its own fixed size) at
     * its current size, so a new maximum takes effect before the frame is drawn.
     */
    private static void layoutNow(TextView view) {
        try {
            View host = null;
            for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (isA((View) parent, CHAT_FRAME_LAYOUT)) {
                    host = (View) parent;
                    break;
                }
            }
            if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0) return;
            host.measure(View.MeasureSpec.makeMeasureSpec(host.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(host.getHeight(), View.MeasureSpec.EXACTLY));
            host.layout(host.getLeft(), host.getTop(), host.getRight(), host.getBottom());
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "laying out the chat screen failed", failure);
        }
    }

    /** True when the maximum height was changed. */
    private static boolean relayout(TextView view, State state) {
        try {
            // Ours is in force only while the maximum is in pixels (-1); 1 means Zalo collapsed the
            // empty input, any other count means the setting went back to 4.
            if (state.lines == DEFAULT_LINES || view.getMaxLines() != -1) return false;
            int height = maxHeight(view, state);
            if (view.getMaxHeight() != height) {
                view.setMaxHeight(height);
                return true;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "updating input height failed", failure);
        }
        return false;
    }

    /**
     * {@code min(cap, available)}. available = input height + (bar top - header bottom) on screen: growing
     * the input moves the bar top up by the same amount, so the sum stays put and nothing feeds back.
     */
    private static int maxHeight(TextView view, State state) {
        int paddings = view.getCompoundPaddingTop() + view.getCompoundPaddingBottom();
        int lineHeight = Math.max(1, view.getLineHeight());
        int minimum = lineHeight + paddings;
        int available = available(view, state);
        int cap;
        if (state.lines == FILL) {
            // Until the first layout gives the space, stay at Zalo's size.
            if (available <= 0) return DEFAULT_LINES * lineHeight + paddings;
            cap = Integer.MAX_VALUE;
        } else {
            cap = state.lines * lineHeight + paddings;
        }
        int height = available > 0 ? Math.min(cap, available) : cap;
        return Math.max(minimum, height);
    }

    /** Pixels the input may take, or -1 when it is not laid out yet. */
    private static int available(TextView view, State state) {
        if (!view.isAttachedToWindow() || view.getHeight() == 0) return -1;
        View bar = inputBar(view);
        if (bar == null) bar = view;
        int[] location = new int[2];
        bar.getLocationOnScreen(location);
        int barTop = location[1];
        int headerBottom = headerBottom(view, state, barTop);
        if (headerBottom < 0) {
            Rect frame = new Rect();
            view.getWindowVisibleDisplayFrame(frame);
            headerBottom = frame.top;
        }
        int available = view.getHeight() + (barTop - headerBottom);
        return available > 0 ? available : -1;
    }

    /** The enclosing ChatInputBar, or null. */
    private static View inputBar(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View candidate = (View) parent;
            if (isA(candidate, CHAT_INPUT_BAR)) return candidate;
            parent = candidate.getParent();
        }
        return null;
    }

    /**
     * Screen bottom of the lowest shown header that starts above {@code barTop}, or -1. The header is cached
     * per input. It is matched by its top, not its bottom: mid keyboard animation the bar can sit above the
     * header's bottom, and rejecting the header then would let the input grow over it.
     */
    private static int headerBottom(TextView view, State state, int barTop) {
        View cached = state.header == null ? null : state.header.get();
        if (cached != null && cached.isShown() && cached.getRootView() == view.getRootView()) {
            int bottom = bottomOnScreen(cached);
            if (topOnScreen(cached) < barTop) return bottom;
        }
        View[] best = { null };
        int[] bestBottom = { -1 };
        findHeader(view.getRootView(), barTop, best, bestBottom, 0);
        state.header = best[0] == null ? null : new WeakReference<>(best[0]);
        return bestBottom[0];
    }

    private static void findHeader(View view, int barTop, View[] best, int[] bestBottom, int depth) {
        if (depth > 64 || view.getVisibility() != View.VISIBLE) return;
        if (isA(view, ZDS_ACTION_BAR)) {
            if (view.isShown() && view.getHeight() > 0) {
                int bottom = bottomOnScreen(view);
                if (topOnScreen(view) < barTop && bottom > bestBottom[0]) {
                    best[0] = view;
                    bestBottom[0] = bottom;
                }
            }
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            findHeader(group.getChildAt(index), barTop, best, bestBottom, depth + 1);
        }
    }

    private static int topOnScreen(View view) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return location[1];
    }

    private static int bottomOnScreen(View view) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return location[1] + view.getHeight();
    }

    /** True when {@code view}'s class is {@code className} or extends it. */
    private static boolean isA(View view, String className) {
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (className.equals(type.getName())) return true;
        }
        return false;
    }
}
