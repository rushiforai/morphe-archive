package app.southstar21.extension.x.navbar;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import app.southstar21.extension.x.XHooks;

/**
 * The line X shows on top of its own bar while a post is being sent. X draws it itself, here in a capsule above
 * our bar. Without an upload it has no height.
 */
final class UploadStrip extends FrameLayout {
    private static final int SIDE_DP = 22, WIDEST_DP = 420, GAP_DP = 8, ROUND_DP = 18;
    /** The page comes first. */
    private static final int LATER_MS = 300;

    private final GradientDrawable ground = new GradientDrawable();
    private final Runnable fill = this::fill;
    private final float density;
    private View line;
    private Object content, shown;
    private boolean broken;

    UploadStrip(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        ground.setCornerRadius(ROUND_DP * density);
    }

    void show(Object above) {
        ground.setColor(XApp.INSTANCE.stripColor());
        if (above == null || above == content) return;
        content = above;
        removeCallbacks(fill);
        if (line != null) fill();
        else postDelayed(fill, LATER_MS);
    }

    /** Fails on its own: the bar does without it. */
    private void fill() {
        if (broken || shown == content || !isAttachedToWindow()) return;
        try {
            if (line == null) {
                View made = Bridge.composeView(getContext());
                made.setBackground(ground);
                made.setClipToOutline(true);
                Bridge.setContent(made, content);
                line = made;
                addView(made, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
            } else {
                Bridge.setContent(line, content);
            }
            shown = content;
        } catch (Throwable t) {
            broken = true;
            Log.e(XHooks.TAG, "The upload line stopped", t);
            if (line != null) line.setVisibility(GONE);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (line == null && content != null) postDelayed(fill, LATER_MS);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(fill);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int width, int height) {
        int wide = MeasureSpec.getSize(width);
        int high = 0;
        if (line != null && line.getVisibility() != GONE) {
            int room = Math.min(wide - 2 * Math.round(SIDE_DP * density), Math.round(WIDEST_DP * density));
            line.measure(MeasureSpec.makeMeasureSpec(Math.max(0, room), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            high = line.getMeasuredHeight();
        }
        setMeasuredDimension(wide, high == 0 ? 0 : high + Math.round(GAP_DP * density));
    }
}
