package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    public LinearLayout(Context context) { throw new RuntimeException(); }

    public void setOrientation(int orientation) { throw new RuntimeException(); }

    public void setGravity(int gravity) { throw new RuntimeException(); }

    public static class LayoutParams extends ViewGroup.LayoutParams {
        public float weight;
        public int gravity;
        public LayoutParams(int width, int height) { super(width, height); }
        public LayoutParams(int width, int height, float weight) { super(width, height); this.weight = weight; }
        public void setMargins(int left, int top, int right, int bottom) {}
    }
}
