package androidx.coordinatorlayout.widget;

import android.content.Context;
import android.view.ViewGroup;

public class CoordinatorLayout extends ViewGroup {
    public CoordinatorLayout(Context context) {
        super(context);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
    }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public int gravity;
        public int insetEdge;
        public int dodgeInsetEdges;

        public LayoutParams(int width, int height) {
            super(width, height);
        }
    }
}
