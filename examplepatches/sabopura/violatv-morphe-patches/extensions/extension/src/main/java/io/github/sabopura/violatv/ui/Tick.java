package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CheckBox;

/**
 * A check box drawn like the ones in Twitch's player options (Twitch 32.2.0, the chat modes of the video
 * layout): a 20 dp square with rounded corners, filled with the switch's purple and a dark tick when
 * checked, an outline when not. Like [Toggle], it is not focusable itself: the whole row is the touch and
 * TalkBack target, and the row reports it as a check box with its state.
 */
final class Tick extends View {
    private final Palette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Path mark = new Path();
    private boolean on;

    Tick(Context context, Palette palette) {
        super(context);
        this.palette = palette;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void set(boolean on) {
        this.on = on;
        invalidate();
    }

    /** What the row tells TalkBack: a check box, and whether it is checked. */
    static void describe(AccessibilityNodeInfo info, boolean on) {
        info.setClassName(CheckBox.class.getName());
        info.setCheckable(true);
        info.setChecked(on);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int size = Math.round(24 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float dp = getResources().getDisplayMetrics().density;
        box.set(3 * dp, 3 * dp, 21 * dp, 21 * dp);
        if (on) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.switchOn);
            canvas.drawRoundRect(box, 3 * dp, 3 * dp, paint);
            mark.reset();
            mark.moveTo(7 * dp, 12.5f * dp);
            mark.lineTo(10.5f * dp, 16 * dp);
            mark.lineTo(17 * dp, 8.5f * dp);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.2f * dp);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(palette.background);
            canvas.drawPath(mark, paint);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * dp);
            paint.setColor(palette.secondary);
            box.inset(dp, dp);
            canvas.drawRoundRect(box, 2 * dp, 2 * dp, paint);
        }
    }
}
