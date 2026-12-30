package app.southstar21.extension.instagram.menu;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import app.southstar21.extension.instagram.liquidglass.InstagramStyle;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * One of a part's looks as an icon: the part's own symbol in a Material shape, under glass or
 * plain, or a link for the part that goes with the style. The one chosen has a ring around it.
 */
final class PartIcon extends Drawable {
    private final int pick;
    private final Fluid.Palette palette;
    private final Drawable symbol;
    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private float chosen;

    /** @param symbol the part's line icon */
    PartIcon(int pick, String symbol, Fluid.Palette palette, float density) {
        this.pick = pick;
        this.palette = palette;
        this.density = density;
        int color = pick == InstagramStyle.FOLLOW ? palette.accentInk
                : pick == InstagramStyle.OWN ? palette.text : 0xFFFFFFFF;
        this.symbol = PatchIcons.line(pick == InstagramStyle.FOLLOW ? "link" : symbol, color, density, 24, 2f);
    }

    /** How much of the ring shows, 0 to 1. */
    void setChosen(float chosen) {
        if (this.chosen == chosen) return;
        this.chosen = chosen;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float cx = b.exactCenterX(), cy = b.exactCenterY(), r = Math.min(b.width(), b.height()) / 2f;
        float ring = 2.5f * density, disc = r - ring - 3.5f * density;
        if (chosen > 0f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(ring);
            paint.setColor(palette.accent);
            paint.setAlpha(Math.round(255 * Math.min(1f, chosen)));
            // It closes in on the icon as it appears.
            canvas.drawCircle(cx, cy, r - ring / 2f - (1f - chosen) * 3 * density, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(pick == InstagramStyle.SHAPED ? palette.accent
                : pick == InstagramStyle.FOLLOW ? palette.accentTint : palette.track);
        if (pick == InstagramStyle.SHAPED) {
            ExpressiveShapes.path(shape, ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_9, 0f, cx, cy, disc, 0f);
            canvas.drawPath(shape, paint);
        } else if (pick == InstagramStyle.GLASSY) {
            glass(canvas, cx, cy, disc);
        } else {
            canvas.drawCircle(cx, cy, disc, paint);
        }
        if (symbol == null) return;
        int half = Math.round(12 * density);
        symbol.setBounds(Math.round(cx) - half, Math.round(cy) - half, Math.round(cx) + half, Math.round(cy) + half);
        symbol.draw(canvas);
    }

    /** Clear glass over something colorful, lit from its top left. */
    private void glass(Canvas canvas, float cx, float cy, float r) {
        paint.setColor(0xFFFFFFFF);
        paint.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r,
                new int[]{0xFF6FC3F7, 0xFF2F6BEB, 0xFF7A5CF0}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, paint);
        float in = r * 0.76f;
        paint.setShader(new LinearGradient(cx - in, cy - in, cx + in, cy + in,
                new int[]{0x80FFFFFF, 0x1FFFFFFF, 0x59FFFFFF}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, in, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f * density);
        paint.setColor(0xD9FFFFFF);
        canvas.drawCircle(cx, cy, in, paint);
        paint.setStyle(Paint.Style.FILL);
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
