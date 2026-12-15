package app.template.extension.zalo.update;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.template.extension.zalo.ui.ZaloUi;

/**
 * Two {@link MockScreen}s of one screen stacked: before the patch under, after it on top, shown right of
 * a vertical handle the user drags left and right.
 */
final class CompareView extends FrameLayout {
    private final View after;
    private final Rect clip = new Rect();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobEdge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrows = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float fraction = 0.5f;

    CompareView(Context context, WhatsNew.Mock mock, boolean dark, boolean vietnamese) {
        super(context);
        MockScreen before = MockScreen.build(context, mock, dark, vietnamese, false);
        MockScreen modern = MockScreen.build(context, mock, dark, vietnamese, true);
        after = modern.root;
        addView(before.root, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        addView(after, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        line.setColor(0xFFFFFFFF);
        line.setStrokeWidth(ZaloUi.px(context, 2));
        knob.setColor(0xFFFFFFFF);
        knobEdge.setStyle(Paint.Style.STROKE);
        knobEdge.setStrokeWidth(ZaloUi.px(context, 1));
        knobEdge.setColor(0x33000000);
        arrows.setColor(ZaloUi.accentColor(false));
        arrows.setStrokeWidth(ZaloUi.px(context, 2));
        arrows.setStrokeCap(Paint.Cap.ROUND);
        setWillNotDraw(false);
        ZaloUi.clipRounded(this, ZaloUi.px(context, 12));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setContentDescription(vietnamese ? "So sánh giao diện trước và sau" : "Before and after comparison");
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        applyClip();
    }

    private void applyClip() {
        clip.set(Math.round(getWidth() * fraction), 0, getWidth(), getHeight());
        after.setClipBounds(clip);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // Keep the drag here, not as a carousel swipe.
                getParent().requestDisallowInterceptTouchEvent(true);
                // fall through
            case MotionEvent.ACTION_MOVE:
                fraction = Math.max(0.04f, Math.min(0.96f, event.getX() / Math.max(1, getWidth())));
                applyClip();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        float x = getWidth() * fraction;
        float middle = getHeight() / 2f;
        float radius = ZaloUi.px(getContext(), 14);
        canvas.drawLine(x, 0, x, getHeight(), line);
        canvas.drawCircle(x, middle, radius, knob);
        canvas.drawCircle(x, middle, radius, knobEdge);
        float arm = radius * 0.35f;
        float gap = radius * 0.3f;
        // < >
        canvas.drawLine(x - gap, middle, x - gap - arm, middle - arm, arrows);
        canvas.drawLine(x - gap, middle, x - gap - arm, middle + arm, arrows);
        canvas.drawLine(x + gap, middle, x + gap + arm, middle - arm, arrows);
        canvas.drawLine(x + gap, middle, x + gap + arm, middle + arm, arrows);
    }

    /** The comparison under a "Before … After" legend, so the tags cover nothing of the screens. */
    static View withLegend(Context context, WhatsNew.Mock mock, boolean dark, boolean vietnamese) {
        android.widget.LinearLayout column = new android.widget.LinearLayout(context);
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.LinearLayout legend = new android.widget.LinearLayout(context);
        legend.addView(tag(context, vietnamese ? "Trước" : "Before", dark));
        legend.addView(new View(context), new android.widget.LinearLayout.LayoutParams(0, 1, 1));
        legend.addView(tag(context, vietnamese ? "Sau" : "After", dark));
        android.widget.LinearLayout.LayoutParams legendParams = new android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legendParams.bottomMargin = ZaloUi.px(context, 4);
        column.addView(legend, legendParams);
        column.addView(new CompareView(context, mock, dark, vietnamese),
            new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return column;
    }

    private static TextView tag(Context context, String value, boolean dark) {
        TextView tag = ZaloUi.text(context, value, dark);
        tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tag.setTypeface(Typeface.DEFAULT_BOLD);
        tag.setTextColor(ZaloUi.secondaryText(dark));
        return tag;
    }
}
