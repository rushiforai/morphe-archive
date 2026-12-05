package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Temporarily hosts the active Zalo dock in a Zen dialog. */
public final class DialogDock extends FrameLayout {
    private static final WeakHashMap<Activity, WeakReference<View>> docks = new WeakHashMap<>();

    private final View dock;
    private final Runnable onNavigate;
    private ViewGroup originalParent;
    private ViewGroup.LayoutParams originalParams;
    private int originalIndex;

    public static DialogDock create(Activity activity, Runnable onNavigate) {
        int id = activity.getResources().getIdentifier("sliding_tabs", "id", activity.getPackageName());
        View dock = id == 0 ? null : activity.findViewById(id);
        if (dock == null) {
            WeakReference<View> cached = docks.get(activity);
            dock = cached == null ? null : cached.get();
        }
        if (dock == null || !(dock.getParent() instanceof ViewGroup)) return null;
        docks.put(activity, new WeakReference<>(dock));
        return new DialogDock(activity, dock, onNavigate);
    }

    private DialogDock(Activity activity, View dock, Runnable onNavigate) {
        super(activity);
        this.dock = dock;
        this.onNavigate = onNavigate;
        setMinimumHeight(Math.max(dock.getHeight(), Math.round(52 * getResources().getDisplayMetrics().density)));
    }

    @Override protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        if (dock != null && isAttachedToWindow()) post(this::syncDock);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(this::syncDock);
    }

    @Override protected void onDetachedFromWindow() {
        restoreDock();
        super.onDetachedFromWindow();
    }

    private void syncDock() {
        if (!isAttachedToWindow() || !isShown()) {
            restoreDock();
        } else if (originalParent == null && dock.getParent() instanceof ViewGroup && dock.getParent() != this) {
            originalParent = (ViewGroup) dock.getParent();
            originalIndex = originalParent.indexOfChild(dock);
            originalParams = dock.getLayoutParams();
            originalParent.removeView(dock);
            addView(dock, new FrameLayout.LayoutParams(-1, -1));
        }
    }

    private void restoreDock() {
        if (originalParent == null || dock.getParent() != this) return;
        removeView(dock);
        originalParent.addView(dock, Math.min(originalIndex, originalParent.getChildCount()), originalParams);
        if (originalParent instanceof DialogDock && (!originalParent.isAttachedToWindow() || !originalParent.isShown())) {
            ((DialogDock) originalParent).restoreDock();
        }
        originalParent = null;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        boolean handled = super.dispatchTouchEvent(event);
        if (handled && event.getActionMasked() == MotionEvent.ACTION_UP) onNavigate.run();
        return handled;
    }
}
