package app.tweakbox.extension.reddit;

import android.app.AlertDialog;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import java.util.Map;
import java.util.WeakHashMap;

/** One main-thread observer per recording. No traversal of Reddit's view hierarchy or input interception. */
final class ControlMonitor implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
    private static final class Target {
        final String role;
        final boolean delegated;
        int width = -1, height, measuredWidth, measuredHeight, visibleWidth, visibleHeight, flags;

        Target(String role, boolean delegated) {
            this.role = role;
            this.delegated = delegated;
        }
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable pending = this::sample;
    private final WeakHashMap<View, Target> controls = new WeakHashMap<>();
    private final WeakHashMap<ViewTreeObserver, Boolean> windows = new WeakHashMap<>();
    private final Rect visible = new Rect();
    private final ControlReport report = new ControlReport();
    private boolean scheduled, closed;

    void watch(View view, String role, boolean delegated) {
        if (closed || view == null) return;
        Target previous = controls.get(view);
        if (previous != null && previous.role.equals(role)) return;
        controls.put(view, new Target(role, delegated));
        if (previous == null) view.addOnAttachStateChangeListener(this);
        if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
    }

    void dialog(AlertDialog dialog) {
        watch(dialog.getButton(AlertDialog.BUTTON_POSITIVE), "dialog.confirm", false);
        watch(dialog.getButton(AlertDialog.BUTTON_NEGATIVE), "dialog.cancel", false);
        watch(dialog.getButton(AlertDialog.BUTTON_NEUTRAL), "dialog.alternate", false);
        watch(dialog.getListView(), "dialog.options", true);
    }

    @Override public void onViewAttachedToWindow(View view) {
        if (closed) return;
        ViewTreeObserver observer = view.getViewTreeObserver();
        if (observer.isAlive() && windows.put(observer, true) == null) observer.addOnGlobalLayoutListener(this);
        // A view that stays 0x0 may never receive onLayout(changed=true).
        onGlobalLayout();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        Target target = controls.get(view);
        if (target != null) target.width = -1;
    }

    @Override public void onGlobalLayout() {
        if (scheduled || closed) return;
        scheduled = true;
        main.postDelayed(pending, 80);
    }

    private void sample() {
        scheduled = false;
        if (closed) return;
        try {
            for (Map.Entry<View, Target> entry : controls.entrySet()) {
                View view = entry.getKey();
                if (view != null && view.isAttachedToWindow()) inspect(view, entry.getValue());
            }
        } catch (RuntimeException failure) {
            Diagnostics.event("Control inspection unavailable");
        }
    }

    private void inspect(View view, Target target) {
        boolean shown = view.isShown() && view.getWindowVisibility() == View.VISIBLE;
        for (View v = view; shown && v != null; ) {
            shown = v.getAlpha() > 0;
            ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        boolean enabled = view.isEnabled(), clickable = view.isClickable() || view.isLongClickable();
        int flags = (shown ? 1 : 0) | (enabled ? 2 : 0) | (clickable ? 4 : 0);
        int w = view.getWidth(), h = view.getHeight(), mw = view.getMeasuredWidth(), mh = view.getMeasuredHeight();
        boolean inWindow = shown && view.getGlobalVisibleRect(visible);
        int vw = inWindow ? visible.width() : 0, vh = inWindow ? visible.height() : 0;
        if (w == target.width && h == target.height && mw == target.measuredWidth && mh == target.measuredHeight
                && vw == target.visibleWidth && vh == target.visibleHeight && flags == target.flags) return;
        target.width = w;
        target.height = h;
        target.measuredWidth = mw;
        target.measuredHeight = mh;
        target.visibleWidth = vw;
        target.visibleHeight = vh;
        target.flags = flags;
        String state = ControlReport.state(shown, enabled, clickable, target.delegated, w, h, vw, vh);
        report.sample(target.role, state, "measured=" + mw + "x" + mh + " bounds=" + w + "x" + h
                + " visible=" + vw + "x" + vh + " enabled=" + enabled + " clickable=" + clickable);
    }

    String text() {
        main.removeCallbacks(pending);
        sample();
        return report.text();
    }

    void close() {
        closed = true;
        main.removeCallbacks(pending);
        for (ViewTreeObserver observer : windows.keySet()) {
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
        }
        for (View view : controls.keySet()) view.removeOnAttachStateChangeListener(this);
        controls.clear();
        windows.clear();
    }
}
