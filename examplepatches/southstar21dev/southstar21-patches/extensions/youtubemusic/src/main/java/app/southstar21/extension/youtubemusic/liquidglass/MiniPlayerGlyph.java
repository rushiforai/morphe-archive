package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** The buttons' white glyphs: previous, play, pause, next. */
final class MiniPlayerGlyph extends Drawable {
    private final float density;

    static final int PREVIOUS = 0, PLAY = 1, PAUSE = 2, NEXT = 3;
    private int kind;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Path path = new android.graphics.Path();

    MiniPlayerGlyph(MiniPlayerGlass host, int kind) {
        this(host.density, kind);
    }

    MiniPlayerGlyph(float density, int kind) {
        this.density = density;
        this.kind = kind;
        paint.setColor(Color.WHITE);
    }

    void setKind(int kind) {
        if (this.kind == kind) return;
        this.kind = kind;
        invalidateSelf();
    }

    @Override
    public int getIntrinsicWidth() {
        return app.southstar21.extension.shared.settings.Dims.dp(density, 24);
    }

    @Override
    public int getIntrinsicHeight() {
        return app.southstar21.extension.shared.settings.Dims.dp(density, 24);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float u = b.width() / 24f;
        canvas.save();
        canvas.translate(b.left, b.top);
        canvas.scale(u, u);
        path.reset();
        switch (kind) {
            case PLAY:
                path.moveTo(7f, 4.5f);
                path.lineTo(19.5f, 12f);
                path.lineTo(7f, 19.5f);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case PAUSE:
                canvas.drawRoundRect(6f, 5f, 10f, 19f, 1f, 1f, paint);
                canvas.drawRoundRect(14f, 5f, 18f, 19f, 1f, 1f, paint);
                break;
            case NEXT:
                path.moveTo(5f, 6f);
                path.lineTo(14.5f, 12f);
                path.lineTo(5f, 18f);
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawRoundRect(16f, 6f, 18.5f, 18f, 1f, 1f, paint);
                break;
            default:
                path.moveTo(19f, 6f);
                path.lineTo(9.5f, 12f);
                path.lineTo(19f, 18f);
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawRoundRect(5.5f, 6f, 8f, 18f, 1f, 1f, paint);
                break;
        }
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
