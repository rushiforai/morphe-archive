package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import io.github.sabopura.violatv.appearance.CustomFonts;

/**
 * A preview on a group's page of the settings (goal S2: a setting that changes how something looks shows the
 * change at once): a rounded box pinned under the bar, which draws what it shows from the settings as they are
 * now, so the screen only has to redraw it after a change. A small "Preview" heading above marks it as an example.
 * A thin line rounds the box, so a preview drawn on the page's own colour (Home's dark background) still lines up with
 * the rows under it (QA 1.1.0, DESIGN-2). As the page scrolls, the preview folds in step to [FOLDED] of its height
 * without requesting a layout, so the scroll view never resizes or fights the finger (Q22-1).
 */
abstract class PreviewFrame extends View {
    final Palette palette;
    final TwitchStyle style;
    final boolean japanese;
    private final Path clip = new Path();
    private final RectF box = new RectF();
    private final Paint backdrop = new Paint();
    private final Paint tag = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** How the preview is drawn while folded: this much of its height. */
    static final float FOLDED = 0.55f;
    /** 0 open, 1 folded, between them as the page scrolls. */
    private float fold;
    /** The height open, in pixels, as last measured. */
    private int open;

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

    /** The height open for [width] pixels across: the box's height, its label and margins. */
    int openHeight(int width) {
        return Math.round(dp(heightDp() + 32));
    }

    /** The height open, as last measured. */
    int open() {
        return open;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        open = openHeight(width);
        setMeasuredDimension(width, open);
    }

    /**
     * Folds the preview in step with a page scrolled [scrollY] pixels down: 0 at the top, 1 once [scrollY] reaches
     * [foldsBy]. Only redraws, never requests a layout, so scrolling never shifts the rows under the finger.
     */
    void foldFor(int scrollY) {
        int travel = foldsBy();
        float amount = travel > 0 ? Math.max(0f, Math.min(1f, scrollY / (float) travel)) : 0f;
        if (amount == fold) return;
        fold = amount;
        invalidate();
    }

    /** How many pixels folding takes off the preview. */
    int foldsBy() {
        return Math.round(open * (1 - FOLDED));
    }

    /** The height the preview is drawn at now, in pixels. */
    int shownHeight() {
        return open - Math.round(foldsBy() * fold);
    }

    /** How many pixels of scrolled content have passed under the preview at [scrollY]. */
    int passedUnder(int scrollY) {
        return Math.max(0, scrollY - (open - shownHeight()));
    }

    /** Takes touches on the part of the preview now showing, so they don't reach rows scrolled behind it. */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return event != null && event.getY() < shownHeight();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int shown = shownHeight();
        backdrop.setColor(palette.background);
        canvas.drawRect(0, 0, getWidth(), shown, backdrop);
        float scale = shown / (float) Math.max(1, open);
        canvas.save();
        canvas.scale(scale, scale, getWidth() / 2f, 0);
        tag.setTypeface(CustomFonts.displayFace(style.semibold));
        tag.setTextSize(dp(12));
        tag.setColor(palette.header);
        canvas.drawText(japanese ? "見本" : "Preview", dp(18), dp(16), tag);
        box.set(dp(18), dp(22), getWidth() - dp(18), open - dp(10));
        clip.reset();
        clip.addRoundRect(box, dp(18), dp(18), Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        draw(canvas, box);
        canvas.restore();
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(dp(1));
        edge.setColor(palette.stageEdge);
        box.inset(dp(0.5f), dp(0.5f));
        canvas.drawRoundRect(box, dp(18), dp(18), edge);
        canvas.restore();
    }

    float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
