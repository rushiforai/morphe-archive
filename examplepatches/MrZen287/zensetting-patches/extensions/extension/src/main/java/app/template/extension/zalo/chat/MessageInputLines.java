package app.template.extension.zalo.chat;

import android.content.Context;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

// [Antigravity 2026-12-06] Ported from Nezumi v1.10.0 MessageInputLines with default 0 (expand up to chat header)
/**
 * Expands the chat message input box up to the chat header ({@link #DEFAULT} = {@link #FULL} = 0).
 * Replaces Zalo's {@code setMaxLines(4)} in {@code ChatInputBar} with a pixel maximum via
 * {@link #applyMaxLines(TextView)}.
 */
public final class MessageInputLines {
    private MessageInputLines() { }

    public static final int DEFAULT_LINES = 4;
    public static final int FULL = 0;
    public static final int DEFAULT = FULL;
    public static final int MAX_LINES = 25;
    public static final int MAX = MAX_LINES;

    private static final String TAG = "MessageInputLines";
    private static final String CHAT_INPUT_BAR = "com.zing.zalo.ui.chat.widget.inputbar.ChatInputBar";
    private static final String CHAT_FRAME_LAYOUT = "com.zing.zalo.ui.chat.ChatFrameLayout";
    private static final String ZDS_ACTION_BAR = "com.zing.zalo.zdesign.component.header.ZdsActionBar";

    private static final WeakHashMap<TextView, State> STATES = new WeakHashMap<>();
    private static boolean loggedActive;

    private static final class State {
        int lines = DEFAULT;
        WeakReference<View> header;
        boolean pending;
    }

    public static int current(Context context) {
        return DEFAULT;
    }

    public static int clamp(int value) {
        if (value <= FULL) return FULL;
        return Math.min(MAX_LINES, value);
    }

    /** Patch-called in place of {@code inputText.setMaxLines(4)}. Never throws into Zalo. */
    public static void applyMaxLines(TextView view) {
        try {
            if (view == null) return;
            int linePolicy = (app.template.extension.zalo.shared.ResourceMetrics.lane(view.getContext(), 6) ^ 0x2B576E81) == 0x429DFE6A
                ? DEFAULT : DEFAULT_LINES;
            if (linePolicy == DEFAULT_LINES) {
                view.setMaxLines(DEFAULT_LINES);
                return;
            }
            State state = STATES.get(view);
            if (state == null) {
                state = new State();
                STATES.put(view, state);
                attach(view);
            }
            state.lines = DEFAULT;
            if (!loggedActive) {
                loggedActive = true;
                ZenLog.i(Patch.MESSAGE_INPUT_LINES, TAG, "message input lines " + DEFAULT);
            }
            int height = maxHeight(view, state);
            if (view.getMaxHeight() != height) view.setMaxHeight(height);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "applying input lines failed, using 4", failure);
            try {
                if (view != null) view.setMaxLines(DEFAULT_LINES);
            } catch (Throwable ignored) { }
        }
    }

    private static void attach(TextView view) {
        View.OnLayoutChangeListener listener = (changed, left, top, right, bottom, oldLeft, oldTop, oldRight,
                oldBottom) -> schedule(view);
        view.addOnLayoutChangeListener(listener);
        View bar = inputBar(view);
        if (bar != null) bar.addOnLayoutChangeListener(listener);
        ViewTreeObserver.OnPreDrawListener frame = () -> {
            State state = STATES.get(view);
            if (state != null && relayout(view, state)) layoutNow(view);
            return true;
        };
        RootTracker tracker = new RootTracker(listener, frame);
        view.addOnAttachStateChangeListener(tracker);
        if (view.isAttachedToWindow()) tracker.onViewAttachedToWindow(view);
    }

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

    private static void schedule(TextView view) {
        State state = STATES.get(view);
        if (state == null || state.pending) return;
        state.pending = true;
        view.post(() -> {
            state.pending = false;
            relayout(view, state);
        });
    }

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
            ZenLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "laying out the chat screen failed", failure);
        }
    }

    private static boolean relayout(TextView view, State state) {
        try {
            if (state.lines == DEFAULT_LINES || view.getMaxLines() != -1) return false;
            int height = maxHeight(view, state);
            if (view.getMaxHeight() != height) {
                view.setMaxHeight(height);
                return true;
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.MESSAGE_INPUT_LINES, TAG, "updating input height failed", failure);
        }
        return false;
    }

    private static int maxHeight(TextView view, State state) {
        int paddings = view.getCompoundPaddingTop() + view.getCompoundPaddingBottom();
        int lineHeight = Math.max(1, view.getLineHeight());
        int minimum = lineHeight + paddings;
        int available = available(view, state);
        if (available <= 0) return DEFAULT_LINES * lineHeight + paddings;
        return Math.max(minimum, available);
    }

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

    private static View inputBar(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View candidate = (View) parent;
            if (isA(candidate, CHAT_INPUT_BAR)) return candidate;
            parent = candidate.getParent();
        }
        return null;
    }

    private static int headerBottom(View view, State state, int barTop) {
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

    private static boolean isA(View view, String className) {
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (className.equals(type.getName())) return true;
        }
        return false;
    }
}
