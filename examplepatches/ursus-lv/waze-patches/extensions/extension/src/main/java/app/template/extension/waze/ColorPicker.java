package app.template.extension.waze;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

import java.util.function.IntConsumer;

/** A field with the shades of one hue, and below it a bar with all hues. */
@SuppressLint("ViewConstructor")
final class ColorPicker extends View {
    private static final int[] HUES = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF,
            0xFFFF00FF, 0xFFFF0000};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF shades = new RectF();
    private final RectF hues = new RectF();
    private final IntConsumer onChange;
    private final float density;
    private final int alpha;
    /** Hue from 0 to 360, and saturation and brightness from 0 to 1. */
    private final float[] color = new float[3];
    private boolean changesHue;

    ColorPicker(Context context, int color, IntConsumer onChange) {
        super(context);
        this.onChange = onChange;
        density = getResources().getDisplayMetrics().density;
        alpha = Color.alpha(color);
        Color.colorToHSV(color, this.color);
        setContentDescription("Color picker");
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        // Room for the marks at the edges.
        float edge = 10 * density;
        float bar = 24 * density;
        hues.set(edge, height - edge - bar, width - edge, height - edge);
        shades.set(edge, edge, width - edge, hues.top - 2 * edge);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float corner = 8 * density;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        int hue = Color.HSVToColor(new float[]{color[0], 1, 1});
        paint.setShader(new LinearGradient(shades.left, 0, shades.right, 0, 0xFFFFFFFF, hue,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(shades, corner, corner, paint);
        paint.setShader(new LinearGradient(0, shades.top, 0, shades.bottom, 0, 0xFF000000,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(shades, corner, corner, paint);
        paint.setShader(new LinearGradient(hues.left, 0, hues.right, 0, HUES, null,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(hues, corner, corner, paint);
        paint.setShader(null);

        mark(canvas, shades.left + color[1] * shades.width(),
                shades.top + (1 - color[2]) * shades.height(), Color.HSVToColor(color));
        mark(canvas, hues.left + color[0] / 360 * hues.width(), hues.centerY(), hue);
    }

    private void mark(Canvas canvas, float x, float y, int fill) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x66000000);
        canvas.drawCircle(x, y, 10 * density, paint);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(x, y, 9 * density, paint);
        paint.setColor(fill);
        canvas.drawCircle(x, y, 6.5f * density, paint);
    }

    @Override
    @SuppressLint("ClickableViewAccessibility")
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                changesHue = event.getY() > (shades.bottom + hues.top) / 2;
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                break;
            default:
                return true;
        }
        if (changesHue) {
            // The end of the bar is the same red as its start.
            color[0] = part(event.getX() - hues.left, hues.width()) * 359.9f;
        } else {
            color[1] = part(event.getX() - shades.left, shades.width());
            color[2] = 1 - part(event.getY() - shades.top, shades.height());
        }
        invalidate();
        onChange.accept(Color.HSVToColor(alpha, color));
        return true;
    }

    private static float part(float position, float size) {
        return Math.max(0, Math.min(1, position / size));
    }
}
