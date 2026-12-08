package app.onlynazril.extension.tiktok.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * The information mark in the app bar: an "i" inside a circle.
 * <p>
 * Drawn rather than set as text so the circle keeps its shape whatever font is imported, the same
 * reason the arrow, the chevron and the magnifier are drawn. The glyph is the one part that is text,
 * and it takes the screen's own face through {@link Fonts}: a hand-built "i" reads as a bar with a
 * dot at this size, and a hard-coded serif would disagree with every other line on the screen.
 */
public final class InfoIconView extends View {
    private static final float SIZE_DP = 20f;
    private static final float STROKE_DP = 1.6f;

    /** Logical 24x24 grid, the same one the other icons use. */
    private static final float VIEWPORT = 24f;
    private static final float CENTER = 12f;
    private static final float RADIUS = 9f;

    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);

    public InfoIconView(Context context) {
        super(context);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Tokens.dpFloat(context, STROKE_DP));
        glyph.setStyle(Paint.Style.FILL);
        glyph.setTextAlign(Paint.Align.CENTER);
        glyph.setTypeface(Fonts.face(true));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Tokens.dp(getContext(), SIZE_DP);
        setMeasuredDimension(
                resolveSize(size, widthMeasureSpec),
                resolveSize(size, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int color = isEnabled() ? Tokens.TEXT_SECONDARY : Tokens.TEXT_DISABLED;
        float scale = Math.min(getWidth(), getHeight()) / VIEWPORT;
        stroke.setColor(color);
        canvas.drawCircle(CENTER * scale, CENTER * scale, RADIUS * scale, stroke);

        // The glyph is measured in pixels and centred by its own box, so it stays inside the circle
        // whatever size the bar gives this view.
        glyph.setColor(color);
        glyph.setTextSize(12f * scale);
        float baseline = CENTER * scale - (glyph.descent() + glyph.ascent()) / 2f;
        canvas.drawText("i", CENTER * scale, baseline, glyph);
    }
}
