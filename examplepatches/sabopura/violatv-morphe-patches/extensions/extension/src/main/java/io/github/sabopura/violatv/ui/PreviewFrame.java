package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * A preview on a group's page of the settings (goal S2: a setting that changes how something looks shows the
 * change at once): a rounded box pinned under the bar, which draws what it shows from the settings as they are
 * now, so the screen only has to redraw it after a change. A small "Preview" heading above marks it as an example.
 */
abstract class PreviewFrame extends View {
    final Palette palette;
    final TwitchStyle style;
    final boolean japanese;
    private final Path clip = new Path();
    private final RectF box = new RectF();
    private final Paint tag = new Paint(Paint.ANTI_ALIAS_FLAG);

    PreviewFrame(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context);
        this.palette = palette;
        this.style = style;
        this.japanese = japanese;
        setContentDescription(japanese ? "見本" : "Preview");
    }

    /** The box's height, in dp. */
    abstract int heightDp();

    /** Draws the example into [box], already clipped to it. */
    abstract void draw(Canvas canvas, RectF box);

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(dp(heightDp() + 32)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        tag.setTypeface(style.semibold);
        tag.setTextSize(dp(12));
        tag.setColor(palette.header);
        canvas.drawText(japanese ? "見本" : "Preview", dp(18), dp(16), tag);
        box.set(dp(18), dp(22), getWidth() - dp(18), getHeight() - dp(10));
        clip.reset();
        clip.addRoundRect(box, dp(12), dp(12), Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        draw(canvas, box);
        canvas.restore();
    }

    float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
