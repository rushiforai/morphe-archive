package app.laftel.extension.player;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** White sun and speaker icons of the brightness and volume controls (24 x 24 grid). */
final class LevelIcon extends Drawable {

    static final int BRIGHTNESS = 0;
    /** A sun with an "A". */
    static final int AUTO_BRIGHTNESS = 1;
    static final int VOLUME = 2;
    static final int MUTE = 3;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path speaker = new Path();
    private final int size;
    private int kind;

    LevelIcon(int kind, int size) {
        this.kind = kind;
        this.size = size;
        paint.setColor(0xFFFFFFFF);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(2f);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(10f);
        speaker.moveTo(3, 9);
        speaker.lineTo(7, 9);
        speaker.lineTo(12, 4);
        speaker.lineTo(12, 20);
        speaker.lineTo(7, 15);
        speaker.lineTo(3, 15);
        speaker.close();
    }

    void setKind(int value) {
        if (kind == value) return;
        kind = value;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
        if (kind == VOLUME || kind == MUTE) {
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(speaker, paint);
            paint.setStyle(Paint.Style.STROKE);
            if (kind == VOLUME) {
                canvas.drawArc(9, 7.5f, 18, 16.5f, -50, 100, false, paint);
                canvas.drawArc(7, 4, 22, 20, -50, 100, false, paint);
            } else {
                canvas.drawLine(16, 9.5f, 21, 14.5f, paint);
                canvas.drawLine(21, 9.5f, 16, 14.5f, paint);
            }
        } else {
            boolean letter = kind == AUTO_BRIGHTNESS;
            paint.setStyle(letter ? Paint.Style.STROKE : Paint.Style.FILL);
            float radius = letter ? 7f : 5f;
            canvas.drawCircle(12, 12, radius, paint);
            if (letter) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawText("A", 12, 15.6f, paint);
            }
            paint.setStyle(Paint.Style.STROKE);
            for (int i = 0; i < 8; i++) {
                canvas.save();
                canvas.rotate(i * 45, 12, 12);
                canvas.drawLine(12, letter ? 2 : 4, 12, letter ? 1.5f : 2, paint);
                canvas.restore();
            }
        }
        canvas.restore();
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    @Override
    public void setAlpha(int alpha) {
        if (paint.getAlpha() == alpha) return;
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
