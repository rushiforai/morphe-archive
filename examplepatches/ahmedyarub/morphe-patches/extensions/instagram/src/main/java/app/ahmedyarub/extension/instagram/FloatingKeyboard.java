package app.ahmedyarub.extension.instagram;

import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;

/**
 * The story viewer opens its reply panel (typed text, emoji reactions, send button) once the
 * keyboard is taller than the navigation bar. A floating keyboard takes up no space at the bottom
 * of the screen, so the panel never opened and what was typed went into a hidden field.
 */
@SuppressWarnings("unused")
public final class FloatingKeyboard {
    /** The view of the story viewer opened last. */
    private static WeakReference<View> storyView = new WeakReference<>(null);

    private FloatingKeyboard() {
    }

    /** Injection point: the story viewer's view was created. */
    public static void watch(Object fragment, View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        storyView = new WeakReference<>(view);
        Watcher watcher = new Watcher(fragment, view);
        view.addOnAttachStateChangeListener(watcher);
        if (view.isAttachedToWindow()) watcher.onViewAttachedToWindow(view);
    }

    /**
     * Injection point: the keyboard height the story viewer was told. With a floating keyboard
     * open, returns the smallest height it takes for an open keyboard.
     */
    public static int keyboardHeight(int height, int closedHeight) {
        return height <= closedHeight && isFloating(storyView.get()) ? closedHeight + 1 : height;
    }

    /** Injection point: whether the reply panel is opaque from the start, or faded in as a docked keyboard moves. */
    public static boolean showAtOnce(boolean atOnce) {
        return atOnce || isFloating(storyView.get());
    }

    /** Replaced at patch time with a call of the story viewer's keyboard height callback. */
    private static void onKeyboardHeightChanged(Object fragment, int height, boolean showAtOnce) {
    }

    /** A floating keyboard is visible, but its inset is no taller than the navigation bar's. */
    private static boolean isFloating(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || view == null) return false;
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null || !insets.isVisible(WindowInsets.Type.ime())) return false;
        int keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom;
        return keyboard > 0
                && keyboard <= insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom;
    }

    private static boolean isKeyboardVisible(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        return insets != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                && insets.isVisible(WindowInsets.Type.ime());
    }

    /**
     * Instagram's own height detector sees no change when a floating keyboard opens or closes, so
     * the callback is called from here. Docking it does change the height, which the detector reports.
     */
    private static final class Watcher
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<Object> fragment;
        private final View view;
        private boolean floating;

        Watcher(Object fragment, View view) {
            this.fragment = new WeakReference<>(fragment);
            this.view = view;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            view.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            view.getViewTreeObserver().removeOnPreDrawListener(this);
        }

        @Override
        public boolean onPreDraw() {
            boolean now = isFloating(view);
            if (now != floating) {
                floating = now;
                Logger.printInfo(() -> "FloatingKeyboard: floating keyboard " + (now ? "opened" : "closed or docked"));
                // Not while drawing: the callback changes the layout.
                if (now || !isKeyboardVisible(view)) view.post(this::report);
            }
            return true;
        }

        private void report() {
            Object target = fragment.get();
            // The height becomes that of an open keyboard in keyboardHeight() if one is floating.
            if (target != null && view.isAttachedToWindow()) onKeyboardHeightChanged(target, 0, true);
        }
    }
}
