package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** The card's control icons, drawn as shapes (the extension has no image resources). */
final class Icon extends Drawable {
    static final int PLAY = 0, PAUSE = 1, PREVIOUS = 2, NEXT = 3, NOTE = 4, CLOSE = 5, LYRICS = 6;
    /** The layout button: one simple glyph for every layout (three rounded tiles, like Material's layout symbol). */
    static final int LAYOUT_BACKDROP = 7, LAYOUT_COVER = 8;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path(), bar = new Path();
    private final Matrix turn = new Matrix();
    private int kind;
    /** How far the icon is drawn to the side of its place (a skip button's nudge), in pixels. */
    private float shift;

    Icon(int kind, int color) {
        this.kind = kind;
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
    }

    void setColor(int color) {
        paint.setColor(color);
        invalidateSelf();
    }

    void setShift(float shift) {
        if (this.shift == shift) return;
        this.shift = shift;
        invalidateSelf();
    }

    void setKind(int kind) {
        if (this.kind == kind) return;
        this.kind = kind;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float s = Math.min(b.width(), b.height());
        float x = b.centerX() - s / 2f, y = b.centerY() - s / 2f;
        path.reset();
        path.setFillType(Path.FillType.WINDING);
        switch (kind) {
            case LAYOUT_BACKDROP:
            case LAYOUT_COVER: {   // the layout button: three rounded tiles (a tall one, two stacked), one glyph
                float r = s * 0.07f;
                path.addRoundRect(x + s * 0.18f, y + s * 0.2f, x + s * 0.44f, y + s * 0.8f, r, r, Path.Direction.CW);
                path.addRoundRect(x + s * 0.56f, y + s * 0.2f, x + s * 0.82f, y + s * 0.44f, r, r, Path.Direction.CW);
                path.addRoundRect(x + s * 0.56f, y + s * 0.56f, x + s * 0.82f, y + s * 0.8f, r, r, Path.Direction.CW);
                break;
            }
            case PLAY:
                triangle(x + s * 0.28f, y + s * 0.18f, x + s * 0.28f, y + s * 0.82f, x + s * 0.82f, y + s * 0.5f);
                break;
            case PAUSE:
                path.addRoundRect(x + s * 0.24f, y + s * 0.18f, x + s * 0.42f, y + s * 0.82f, s * 0.04f, s * 0.04f,
                        Path.Direction.CW);
                path.addRoundRect(x + s * 0.58f, y + s * 0.18f, x + s * 0.76f, y + s * 0.82f, s * 0.04f, s * 0.04f,
                        Path.Direction.CW);
                break;
            case PREVIOUS:
                path.addRect(x + s * 0.2f, y + s * 0.22f, x + s * 0.32f, y + s * 0.78f, Path.Direction.CW);
                triangle(x + s * 0.8f, y + s * 0.22f, x + s * 0.8f, y + s * 0.78f, x + s * 0.34f, y + s * 0.5f);
                break;
            case NEXT:
                triangle(x + s * 0.2f, y + s * 0.22f, x + s * 0.2f, y + s * 0.78f, x + s * 0.66f, y + s * 0.5f);
                path.addRect(x + s * 0.68f, y + s * 0.22f, x + s * 0.8f, y + s * 0.78f, Path.Direction.CW);
                break;
            case LYRICS:   // lines of text
                float r = s * 0.05f;
                path.addRoundRect(x + s * 0.16f, y + s * 0.22f, x + s * 0.84f, y + s * 0.32f, r, r, Path.Direction.CW);
                path.addRoundRect(x + s * 0.16f, y + s * 0.45f, x + s * 0.84f, y + s * 0.55f, r, r, Path.Direction.CW);
                path.addRoundRect(x + s * 0.16f, y + s * 0.68f, x + s * 0.58f, y + s * 0.78f, r, r, Path.Direction.CW);
                break;
            case CLOSE:   // an X: two bars turned 45 degrees
                for (float angle : new float[]{45f, -45f}) {
                    bar.reset();
                    bar.addRoundRect(x + s * 0.16f, y + s * 0.455f, x + s * 0.84f, y + s * 0.545f, s * 0.045f,
                            s * 0.045f, Path.Direction.CW);
                    turn.setRotate(angle, b.centerX(), b.centerY());
                    bar.transform(turn);
                    path.addPath(bar);
                }
                break;
            default:   // NOTE: a music note, for a song without a picture
                path.addCircle(x + s * 0.36f, y + s * 0.7f, s * 0.13f, Path.Direction.CW);
                path.addRect(x + s * 0.45f, y + s * 0.2f, x + s * 0.52f, y + s * 0.7f, Path.Direction.CW);
                triangle(x + s * 0.45f, y + s * 0.2f, x + s * 0.72f, y + s * 0.3f, x + s * 0.45f, y + s * 0.4f);
                break;
        }
        if (shift != 0f) {
            int saved = canvas.save();
            canvas.translate(shift, 0f);
            canvas.drawPath(path, paint);
            canvas.restoreToCount(saved);
        } else {
            canvas.drawPath(path, paint);
        }
    }

    private void triangle(float ax, float ay, float bx, float by, float cx, float cy) {
        path.moveTo(ax, ay);
        path.lineTo(bx, by);
        path.lineTo(cx, cy);
        path.close();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
