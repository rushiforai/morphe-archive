package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.voidhack.extension.applemusic.glass.LiquidGlass;
import app.voidhack.extension.applemusic.glass.PlayerCollapseDeadZone;

public final class LandscapePlayerHost extends FrameLayout {
    private final int[] location = new int[2];

    private boolean deadZoneActive;
    private boolean deadZoneSwallow;

    public LandscapePlayerHost(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // A child can finish its part of a multi-pointer gesture before the host sees the final UP.
        if (deadZoneActive && !disallowIntercept) return;
        super.requestDisallowInterceptTouchEvent(disallowIntercept);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            View page = LiquidGlass.currentPlayerPage(this);
            getRootView().getLocationOnScreen(location);
            int x = (int) (event.getRawX() - location[0]);
            int y = (int) (event.getRawY() - location[1]);
            deadZoneActive = PlayerCollapseDeadZone.protects(page, x, y);
            deadZoneSwallow = false;
        }
        if (!deadZoneActive) return super.dispatchTouchEvent(event);

        ViewParent parent = getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
        if (action == MotionEvent.ACTION_DOWN) {
            deadZoneSwallow = !super.dispatchTouchEvent(event);
        } else {
            if (!deadZoneSwallow) super.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                deadZoneActive = false;
                deadZoneSwallow = false;
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
            }
        }
        return true;
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        requestLayout();
        return super.onApplyWindowInsets(insets);
    }

    // Runs after every layout pass, so the buttons never keep a position from an earlier one.
    private final ViewTreeObserver.OnPreDrawListener arrange = () -> {
        LandscapeSpread.apply(this);
        return true;
    };

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(arrange);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(arrange);
        super.onDetachedFromWindow();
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
