package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.DialogInterface;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;

/**
 * Crash boundary for Snippets &amp; Scripts settings UI callbacks. The settings screens run inside
 * the keyboard process, so a failing dialog or view callback is logged and dropped instead of
 * taking the keyboard down with it.
 */
public final class GboardTopRowSwipeUiSafety {
    private static final String TAG = "GboardPatches";

    private GboardTopRowSwipeUiSafety() {
    }

    public static void run(String operation, Runnable action) {
        if (action == null) return;
        try {
            action.run();
        } catch (Throwable failure) {
            logFailure(operation, failure);
        }
    }

    public static Runnable runnable(String op, Runnable action) { return action == null ? null : () -> run(op, action); }
    public static View.OnClickListener click(String op, View.OnClickListener l) { return l == null ? null : v -> run(op, () -> l.onClick(v)); }
    public static CompoundButton.OnCheckedChangeListener checkedChange(String op, CompoundButton.OnCheckedChangeListener l) {
        return l == null ? null : (b, checked) -> run(op, () -> l.onCheckedChanged(b, checked));
    }

    public static View.OnLongClickListener longClick(String op, View.OnLongClickListener l) {
        return l == null ? null : view -> {
            try { return l.onLongClick(view); }
            catch (Throwable failure) { logFailure(op, failure); return false; }
        };
    }

    public static View.OnTouchListener touch(String op, View.OnTouchListener l) {
        return l == null ? null : (view, event) -> {
            try { return l.onTouch(view, event); }
            catch (Throwable failure) { logFailure(op, failure); return false; }
        };
    }

    public static DialogInterface.OnClickListener dialogClick(String op, DialogInterface.OnClickListener l) {
        return l == null ? null : (d, which) -> run(op, () -> l.onClick(d, which));
    }

    public static DialogInterface.OnShowListener show(String op, DialogInterface.OnShowListener l) {
        return l == null ? null : d -> run(op, () -> l.onShow(d));
    }

    public static DialogInterface.OnDismissListener dismiss(String op, DialogInterface.OnDismissListener l) {
        return l == null ? null : d -> run(op, () -> l.onDismiss(d));
    }

    private static void logFailure(String operation, Throwable failure) {
        try {
            Log.w(TAG, "Snippets & Scripts UI callback failed: " + operation, failure);
        } catch (Throwable ignored) {
        }
    }
}
