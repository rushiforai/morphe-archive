package app.dualscreen.extension;

import android.content.Context;
import android.graphics.Color;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

/**
 * Full screen container for the video on the other display.
 * <p>
 * It ignores the layout params of its children, because YouTube can set its own layout params on
 * the video view at any time. The child is sized to fit the video aspect ratio and centered.
 */
public final class VideoHostLayout extends ViewGroup {

    /** Width / height of the video, or 0 to fill the screen. */
    private float aspect;

    public VideoHostLayout(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        setClipChildren(true);
    }

    void setAspect(float aspect) {
        if (Math.abs(this.aspect - aspect) > 0.001f) {
            this.aspect = aspect;
            requestLayout();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        final int height = MeasureSpec.getSize(heightMeasureSpec);
        setMeasuredDimension(width, height);

        int childWidth = width;
        int childHeight = height;
        if (aspect > 0 && width > 0 && height > 0) {
            if (width / (float) height > aspect) {
                childWidth = Math.round(height * aspect);
            } else {
                childHeight = Math.round(width / aspect);
            }
        }
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(
                    MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        final int width = r - l;
        final int height = b - t;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            final int left = (width - child.getMeasuredWidth()) / 2;
            final int top = (height - child.getMeasuredHeight()) / 2;
            child.layout(left, top, left + child.getMeasuredWidth(), top + child.getMeasuredHeight());
            resetTransform(child);
        }
        if (getChildCount() > 0) post(this::adoptVideoAspect);
    }

    @Override
    protected void dispatchDraw(android.graphics.Canvas canvas) {
        // YouTube animates the player with translation and scale, which is wrong here.
        for (int i = 0; i < getChildCount(); i++) resetTransform(getChildAt(i));
        super.dispatchDraw(canvas);
    }

    private static void resetTransform(View child) {
        if (child.getTranslationX() != 0) child.setTranslationX(0);
        if (child.getTranslationY() != 0) child.setTranslationY(0);
        if (child.getScaleX() != 1) child.setScaleX(1);
        if (child.getScaleY() != 1) child.setScaleY(1);
        if (child.getAlpha() != 1) child.setAlpha(1);
    }

    /**
     * If YouTube letterboxes the video inside the moved view, the surface shows the real
     * video aspect ratio. Use it, so the video uses as much of the screen as it can.
     */
    private void adoptVideoAspect() {
        if (getChildCount() == 0) return;
        View child = getChildAt(0);
        View surface = findSurface(child);
        if (surface == null || surface == child) return;
        final int sw = surface.getWidth();
        final int sh = surface.getHeight();
        final int cw = child.getWidth();
        final int ch = child.getHeight();
        if (sw <= 0 || sh <= 0 || cw <= 0 || ch <= 0) return;
        final float surfaceAspect = sw / (float) sh;
        final float childAspect = cw / (float) ch;
        final boolean letterboxed = (long) sw * sh < (long) cw * ch * 98 / 100;
        if (letterboxed && Math.abs(surfaceAspect - childAspect) / childAspect > 0.02f) {
            setAspect(surfaceAspect);
        }
    }

    static View findSurface(View view) {
        View best = null;
        if (view.getVisibility() != VISIBLE) return null;
        if ((view instanceof SurfaceView || view instanceof TextureView) && view.getAlpha() > 0
                && !isPatchView(view)) {
            best = view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findSurface(group.getChildAt(i));
                if (found != null && (best == null
                        || (long) found.getWidth() * found.getHeight() > (long) best.getWidth() * best.getHeight())) {
                    best = found;
                }
            }
        }
        return best;
    }

    /**
     * Views added by other patches, such as the ambient mode light of the Morphe patches.
     */
    private static boolean isPatchView(View view) {
        String name = view.getClass().getName();
        return name.startsWith("app.morphe.") || name.startsWith("app.revanced.");
    }

    @Override
    public boolean shouldDelayChildPressedState() {
        return false;
    }

    @Override
    protected boolean checkLayoutParams(LayoutParams p) {
        return true;
    }

    @Override
    protected LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
    }

    @Override
    public LayoutParams generateLayoutParams(android.util.AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    @Override
    protected LayoutParams generateLayoutParams(LayoutParams p) {
        return new LayoutParams(p);
    }
}
