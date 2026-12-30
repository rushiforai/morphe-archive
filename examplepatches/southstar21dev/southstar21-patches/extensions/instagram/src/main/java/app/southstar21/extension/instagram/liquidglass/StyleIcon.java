package app.southstar21.extension.instagram.liquidglass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;

/** A style's tile, as a patch's: a plain disc, a piece of clear glass, or one of Material's shapes. */
public final class StyleIcon extends Drawable {
    private final int style, accent, size;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();

    public StyleIcon(Context context, int style, Fluid.Palette palette, float sizeDp) {
        this.style = style;
        this.accent = palette.accent;
        this.size = Dims.dp(context.getResources().getDisplayMetrics().density, sizeDp);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect at = getBounds();
        float s = Math.min(at.width(), at.height());
        canvas.save();
        canvas.translate(at.exactCenterX() - s / 2f, at.exactCenterY() - s / 2f);
        // On a 38 unit grid.
        canvas.scale(s / 38f, s / 38f);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(style == InstagramStyle.GLASS ? new LinearGradient(3, 0, 35, 38,
                new int[]{0xFF6FC3F7, 0xFF2F6BEB, 0xFF7A5CF0}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP) : null);
        paint.setColor(style == InstagramStyle.EXPRESSIVE ? accent : 0xFF5B606E);
        paint.setAlpha(255);
        canvas.drawRoundRect(0, 0, 38, 38, 11, 11, paint);
        if (style == InstagramStyle.GLASS) {
            paint.setShader(new LinearGradient(11, 9, 27, 29,
                    new int[]{0xA6FFFFFF, 0x1FFFFFFF, 0x73FFFFFF}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(19, 19, 10.5f, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.6f);
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(19, 19, 10.2f, paint);
            paint.setStyle(Paint.Style.FILL);
        } else {
            paint.setShader(null);
            paint.setColor(0xFFFFFFFF);
            if (style == InstagramStyle.SOLID) {
                canvas.drawCircle(19, 19, 10.5f, paint);
            } else {
                ExpressiveShapes.path(shape, ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_9, 0f, 19, 19, 12.5f, 0f);
                canvas.drawPath(shape, paint);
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
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
