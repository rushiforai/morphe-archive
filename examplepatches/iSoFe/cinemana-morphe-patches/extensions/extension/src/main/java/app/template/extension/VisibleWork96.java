package app.template.extension;

import android.view.View;

/** Cheap draw-time check. Do not use the visibility of a child that the patch itself hides. */
final class VisibleWork96 {
    private static final int PENDING_BIND96 = 0x7e960001;
    private VisibleWork96() {}
    // One pending pass per root; latest native state wins before the next UI pass.
    static boolean replacePending(View root, Runnable action) {
        boolean enqueue = root.getTag(PENDING_BIND96) == null;
        root.setTag(PENDING_BIND96, action);
        return enqueue;
    }
    static void runPending(View root) {
        Object pending = root.getTag(PENDING_BIND96);
        if (!(pending instanceof Runnable)) return;
        root.setTag(PENDING_BIND96, null);
        ((Runnable) pending).run();
    }
    static boolean visible(View root) {
        return root != null && root.isAttachedToWindow() && root.isShown()
                && root.getWindowVisibility() == View.VISIBLE;
    }
}
