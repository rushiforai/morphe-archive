package app.yydarlinker.aicaptions.appearance;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.TextPaint;

import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row;

/** Draws already-shaped plain-text cue layouts. The caller owns the viewport and animation. */
public final class CaptionAppearancePainter {
    private final Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path lines = new Path();
    private final RectF bounds = new RectF();
    private final TextPaint saved = new TextPaint();
    private final float density, padding, radius;

    public CaptionAppearancePainter(float density) {
        this.density = density;
        padding = 2 * density;
        radius = 4 * density;
    }

    public void draw(Canvas canvas, Layout layout, Row style) {
        window(canvas, contentBounds(layout, null), layout.getHeight(), style.windowColor());
        row(canvas, layout, style);
    }

    public record Cue(String text, CaptionRenderSpec spec, Typeface typeface) {}

    public record BilingualLayout(Layout primary, Layout secondary) {}

    /** Shapes the fixed cue roles with the same measurement contract used by single captions. */
    public static BilingualLayout layoutBilingual(Cue primary, Cue secondary, int innerWidth,
            float primaryPx, ResolvedCaptionAppearance appearance) {
        return new BilingualLayout(
                primary.spec.withTypeface(primary.typeface).layout(primary.text, primaryPx, innerWidth),
                secondary.spec.withTypeface(secondary.typeface).layout(secondary.text,
                        primaryPx * appearance.bilingual().secondaryRatio(), innerWidth));
    }

    public void drawBilingual(Canvas canvas, Layout primary, Layout secondary,
            ResolvedCaptionAppearance appearance) {
        float secondaryLeft = (primary.getWidth() - secondary.getWidth()) / 2f;
        Row firstStyle = appearance.bilingual().primary();
        Row secondStyle = appearance.bilingual().secondary();
        Layout top = appearance.primaryBelow() ? secondary : primary;
        Layout bottom = appearance.primaryBelow() ? primary : secondary;
        int offset = top.getHeight() + appearance.gapPx(density, primary.getPaint().getTextSize());
        bounds.setEmpty();
        includeLines(primary, 0);
        includeLines(secondary, secondaryLeft);
        window(canvas, bounds, offset + bottom.getHeight(), firstStyle.windowColor());
        if (top.getText().length() != 0)
            drawRow(canvas, top, appearance.primaryBelow() ? secondStyle : firstStyle,
                    appearance.primaryBelow() ? secondaryLeft : 0, 0);
        if (bottom.getText().length() != 0)
            drawRow(canvas, bottom, appearance.primaryBelow() ? firstStyle : secondStyle,
                    appearance.primaryBelow() ? 0 : secondaryLeft, offset);
    }

    private void drawRow(Canvas canvas, Layout layout, Row style, float left, int top) {
        int save = canvas.save();
        canvas.translate(left, top);
        row(canvas, layout, style);
        canvas.restoreToCount(save);
    }

    private RectF contentBounds(Layout first, Layout second) {
        bounds.setEmpty();
        includeLines(first, 0);
        if (second != null) includeLines(second, 0);
        return bounds;
    }

    private void includeLines(Layout layout, float left) {
        if (layout.getText().length() == 0) return;
        for (int line = 0; line < layout.getLineCount(); line++) {
            bounds.union(left + layout.getLineLeft(line) - padding, -padding,
                    left + layout.getLineRight(line) + padding, padding);
        }
    }

    private void window(Canvas canvas, RectF content, int height, int color) {
        if (color >>> 24 == 0 || content.isEmpty()) return;
        background.setColor(color);
        canvas.drawRoundRect(content.left, -padding, content.right, height + padding,
                radius, radius, background);
    }

    private void row(Canvas canvas, Layout layout, Row style) {
        if (style.lineColor() >>> 24 != 0) {
            // A single non-zero-winding path composites overlapping line backgrounds once.
            lines.rewind();
            for (int line = 0; line < layout.getLineCount(); line++) {
                lines.addRoundRect(layout.getLineLeft(line) - padding,
                        layout.getLineTop(line) - padding, layout.getLineRight(line) + padding,
                        layout.getLineBottom(line) + padding, radius, radius, Path.Direction.CW);
            }
            background.setColor(style.lineColor());
            canvas.drawPath(lines, background);
        }
        TextPaint paint = layout.getPaint();
        saved.set(paint);
        try {
            paint.clearShadowLayer();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(style.textColor());
            int edge = (style.edgeColor() & 0xFFFFFF) | (style.textColor() & 0xFF000000);
            switch (style.edge()) {
                case OUTLINE -> {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeJoin(Paint.Join.ROUND);
                    paint.setStrokeWidth(Math.max(1f, paint.getTextSize() / 14f));
                    paint.setColor(edge);
                    layout.draw(canvas);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(style.textColor());
                }
                case HARD, SOFT -> {
                    float offset = Math.max(1f, paint.getTextSize() * .065f);
                    // Paint already multiplies the shadow by its alpha for translucent text.
                    paint.setShadowLayer(style.edge() == ResolvedCaptionAppearance.Edge.HARD
                            ? .25f : offset, offset, offset, style.edgeColor());
                }
                case NONE -> {}
            }
            layout.draw(canvas);
        } finally {
            paint.set(saved);
        }
    }
}
