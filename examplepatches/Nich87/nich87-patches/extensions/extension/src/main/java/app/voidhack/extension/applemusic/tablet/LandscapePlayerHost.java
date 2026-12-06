package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.DisplayCutout;
import android.view.WindowInsets;
import android.widget.FrameLayout;

public final class LandscapePlayerHost extends FrameLayout {
    private final int[] location = new int[2];

    public LandscapePlayerHost(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        requestLayout();
        return super.onApplyWindowInsets(insets);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        WindowInsets insets = getRootWindowInsets();
        if (insets != null) {
            int left;
            int right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = safe.left;
                right = safe.right;
            } else {
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
                DisplayCutout cutout = Build.VERSION.SDK_INT >= 28 ? insets.getDisplayCutout() : null;
                if (cutout != null) {
                    left = Math.max(left, cutout.getSafeInsetLeft());
                    right = Math.max(right, cutout.getSafeInsetRight());
                }
            }
            // The player handles its own vertical insets. Only pad horizontal edges that overlap this host.
            getLocationInWindow(location);
            int width = MeasureSpec.getSize(widthSpec);
            int windowWidth = Math.max(width, getRootView().getWidth());
            left = Math.max(0, left - location[0]);
            right = Math.max(0, right - Math.max(0, windowWidth - location[0] - width));
            if (left != getPaddingLeft() || right != getPaddingRight()) {
                setPadding(left, getPaddingTop(), right, getPaddingBottom());
            }
        }
        super.onMeasure(widthSpec, heightSpec);
    }
}
