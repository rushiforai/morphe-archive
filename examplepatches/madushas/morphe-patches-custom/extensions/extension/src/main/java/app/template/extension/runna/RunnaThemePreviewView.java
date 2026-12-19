package app.template.extension.runna;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Miniature of the app screen, painted in a candidate palette.
 *
 * <p>A scaled-down copy of what a Runna screen looks like — page background, a
 * card with a rounded top, the week strip, an accent pill and a progress arc,
 * two text lines and a muted label, plus a tab bar — so a palette can be judged
 * as a whole instead of as five swatches.</p>
 */
public class RunnaThemePreviewView extends View {
    private int background = 0xFF181B21;
    private int surface = 0xFF252B34;
    private int accent = 0xFF35CCB6;
    private int text = 0xFFE2E8F0;
    private int secondary = 0xFF64748B;
    private boolean selected;
    private boolean compact;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public RunnaThemePreviewView(Context context) {
        super(context);
    }

    public RunnaThemePreviewView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /** Feeds a palette into the miniature. */
    public void setPalette(int background, int surface, int accent, int text, int secondary) {
        this.background = background;
        this.surface = surface;
        this.accent = accent;
        this.text = text;
        this.secondary = secondary;
        invalidate();
    }

    /** Draws the selection ring and the check mark when this palette is active. */
    public void setSelected(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    /** Drops the tab bar for the narrow card variant. */
    public void setCompact(boolean compact) {
        this.compact = compact;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0) return;
        float radius = dp(12);
        float unit = width / 100f;

        paint.setColor(background);
        rect.set(0, 0, width, height);
        canvas.drawRoundRect(rect, radius, radius, paint);

        // Header strip: the accent progress arc + a week label.
        paint.setColor(accent);
        canvas.drawRoundRect(rect(unit * 12, unit * 12, unit * 30, unit * 15), dp(4), dp(4), paint);
        paint.setColor(text);
        canvas.drawRoundRect(rect(unit * 36, unit * 13, unit * 58, unit * 14), dp(2), dp(2), paint);

        // Week strip: seven small pills, one filled with the accent.
        for (int day = 0; day < 7; day++) {
            boolean active = day == 3;
            paint.setColor(active ? accent : withAlpha(text, 0x22));
            float left = unit * 12 + day * unit * 11;
            canvas.drawRoundRect(rect(left, unit * 22, left + unit * 8, unit * 27), dp(3), dp(3), paint);
        }

        // Main card.
        paint.setColor(surface);
        canvas.drawRoundRect(rect(unit * 12, unit * 32, unit * 88, unit * 66), dp(6), dp(6), paint);
        // Card title and two lines of body text.
        paint.setColor(text);
        canvas.drawRoundRect(rect(unit * 18, unit * 38, unit * 54, unit * 41), dp(2), dp(2), paint);
        paint.setColor(withAlpha(text, 0x55));
        canvas.drawRoundRect(rect(unit * 18, unit * 45, unit * 78, unit * 46.5f), dp(1), dp(1), paint);
        canvas.drawRoundRect(rect(unit * 18, unit * 49, unit * 70, unit * 50.5f), dp(1), dp(1), paint);

        // Workout rows with coloured dots: accent, then a lighter dot.
        for (int row = 0; row < 3; row++) {
            float top = unit * (55 + row * 3.6f);
            paint.setColor(row == 0 ? accent : withAlpha(accent, 0x55));
            canvas.drawCircle(unit * 20, top, unit * 1.8f, paint);
            paint.setColor(withAlpha(text, 0x40));
            canvas.drawRoundRect(rect(unit * 25, top - unit * 1.2f, unit * 62, top + unit * 1.2f),
                    dp(1), dp(1), paint);
        }

        // Accent pill button.
        paint.setColor(accent);
        canvas.drawRoundRect(rect(unit * 12, unit * 70, unit * 52, unit * 74), dp(3), dp(3), paint);

        // Muted label line.
        paint.setColor(secondary);
        canvas.drawRoundRect(rect(unit * 12, unit * 78, unit * 48, unit * 80), dp(1), dp(1), paint);

        if (!compact) {
            // Tab bar.
            paint.setColor(withAlpha(text, 0x18));
            canvas.drawRoundRect(rect(0, unit * 84, width, height), 0, 0, paint);
            for (int tab = 0; tab < 4; tab++) {
                float cx = unit * (16 + tab * 23);
                paint.setColor(tab == 0 ? accent : secondary);
                canvas.drawCircle(cx, unit * 90, unit * 2.4f, paint);
            }
        }

        if (selected) {
            paint.setColor(withAlpha(accent, 0x22));
            canvas.drawRoundRect(rect(0, 0, width, height), radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(accent);
            canvas.drawRoundRect(rect(dp(1), dp(1), width - dp(1), height - dp(1)),
                    radius, radius, paint);
            // Check mark in the corner disc.
            paint.setStyle(Paint.Style.FILL);
            float cx = width - dp(14);
            float cy = dp(14);
            paint.setColor(accent);
            canvas.drawCircle(cx, cy, dp(9), paint);
            paint.setColor(0xFF000000);
            paint.setStrokeWidth(dp(1.8f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(cx - dp(4), cy, cx - dp(1), cy + dp(3), paint);
            canvas.drawLine(cx - dp(1), cy + dp(3), cx + dp(4), cy - dp(3), paint);
        }
    }

    private RectF rect(float left, float top, float right, float bottom) {
        rect.set(left, top, right, bottom);
        return rect;
    }

    private static int withAlpha(int colour, int alpha) {
        return (alpha << 24) | (colour & 0x00FFFFFF);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}