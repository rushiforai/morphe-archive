package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Self-drawn rounded horizontal progress bar replacing stock MD2 horizontal ProgressBar.
 */
final class HarpyLinearProgress extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private HarpyTheme theme;
    private int max = 100;
    private int progress;

    HarpyLinearProgress(Context context, HarpyTheme theme) {
        super(context);
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
    }

    void setTheme(HarpyTheme theme) {
        if (theme == null) return;
        this.theme = theme;
        invalidate();
    }

    void setMax(int max) {
        this.max = Math.max(1, max);
        invalidate();
    }

    void setProgress(int progress) {
        int clamped = Math.max(0, Math.min(max, progress));
        if (clamped == this.progress) return;
        this.progress = clamped;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;
        float r = h / 2f;

        paint.setColor(HarpyTheme.withAlpha(theme.text, 0x1F));
        rect.set(0f, 0f, w, h);
        canvas.drawRoundRect(rect, r, r, paint);

        float frac = (float) progress / (float) max;
        float fillW = w * frac;
        if (fillW > 0f) {
            paint.setColor(theme.accent);
            rect.set(0f, 0f, Math.max(h, fillW), h);
            canvas.drawRoundRect(rect, r, r, paint);
        }
    }
}
