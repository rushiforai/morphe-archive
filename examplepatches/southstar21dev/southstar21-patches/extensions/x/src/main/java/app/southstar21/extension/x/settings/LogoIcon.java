package app.southstar21.extension.x.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.shared.bar.Logo;

/**
 * The Orbit 21 mark as the icon of a row: as wide as the icon beside it, in the logo's own colors. This small
 * its shadow and rim would only blur it, so it goes without.
 */
@SuppressLint("ViewConstructor")
final class LogoIcon extends View {
    private final int size;
    private final CardGuard guard;
    private final Path[] mark = Logo.mark();
    private final RectF box = new RectF();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean dark, drawn;

    LogoIcon(Context context, int size, CardGuard guard) {
        super(context);
        this.size = size;
        this.guard = guard;
        // The row says what it is.
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        RectF part = new RectF();
        for (Path shape : mark) {
            shape.computeBounds(part, true);
            box.union(part);
        }
        color();
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        color();
        invalidate();
    }

    private void color() {
        paint.setShader(new LinearGradient(0, box.top, 0, box.bottom,
                dark ? new int[]{0xFFFFFFFF, 0xFFC4C8CE, 0xFFDDE0E4} : new int[]{0xFF4A515B, 0xFF16191D, 0xFF2A2F35},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onMeasure(int width, int height) {
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            if (!drawn) guard.watch(true);
            drawn = true;
            float scale = getWidth() / box.width();
            canvas.translate(0, (getHeight() - box.height() * scale) / 2f);
            canvas.scale(scale, scale);
            canvas.translate(-box.left, -box.top);
            for (Path shape : mark) canvas.drawPath(shape, paint);
        } catch (Throwable t) {
            guard.failed(t);
        }
    }
}
