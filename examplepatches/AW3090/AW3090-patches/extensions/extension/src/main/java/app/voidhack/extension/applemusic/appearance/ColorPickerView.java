package app.voidhack.extension.applemusic.appearance;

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

/** Bảng màu: 16 màu có sẵn, ô đậm nhạt và thanh sắc độ. */
final class ColorPickerView extends View {
    private static final int[] SWATCHES = {
            0xFFD32F2F, 0xFFEF6C00, 0xFFFFC400, 0xFFAFB42B, 0xFF43A047, 0xFF386641, 0xFF1DE9B6, 0xFF00897B,
            0xFF00B8D4, 0xFF0061A4, 0xFF5C6BC0, 0xFF6750A4, 0xFF8E24AA, 0xFFD81B60, 0xFF795548, 0xFF546E7A};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF square = new RectF(), bar = new RectF();
    private final float[] hsv = new float[3];
    private final float d;
    private final IntConsumer onPick;
    private float cell;
    private int dragging;

    ColorPickerView(Context context, int color, IntConsumer onPick) {
        super(context);
        this.onPick = onPick;
        d = context.getResources().getDisplayMetrics().density;
        setColor(color);
    }

    /** Đồng bộ khi người dùng gõ mã HEX; không gọi lại onPick. */
    void setColor(int color) {
        Color.colorToHSV(color, hsv);
        invalidate();
    }

    private int color() {
        return Color.HSVToColor(hsv);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        cell = width / 8f;
        setMeasuredDimension(width, Math.round(cell * 2 + 180 * d + 32 * d + 36 * d));
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        cell = w / 8f;
        float top = cell * 2 + 12 * d;
        square.set(0, top, w, top + 180 * d);
        bar.set(0, square.bottom + 16 * d, w, square.bottom + 48 * d);
    }

    @Override protected void onDraw(Canvas canvas) {
        for (int i = 0; i < SWATCHES.length; i++) {
            float x = (i % 8) * cell, y = (i / 8) * cell, inset = 4 * d;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(SWATCHES[i]);
            canvas.drawRoundRect(x + inset, y + inset, x + cell - inset, y + cell - inset, 10 * d, 10 * d, paint);
            if (SWATCHES[i] == color()) ring(canvas, x + cell / 2, y + cell / 2, cell / 2 - 9 * d);
        }
        float radius = 12 * d;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        paint.setShader(new LinearGradient(square.left, 0, square.right, 0,
                Color.WHITE, Color.HSVToColor(new float[]{hsv[0], 1f, 1f}), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(square, radius, radius, paint);
        paint.setShader(new LinearGradient(0, square.top, 0, square.bottom,
                Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(square, radius, radius, paint);
        int[] hues = new int[7];
        for (int i = 0; i < 7; i++) hues[i] = Color.HSVToColor(new float[]{i * 60f % 360f, 1f, 1f});
        paint.setShader(new LinearGradient(bar.left, 0, bar.right, 0, hues, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bar, bar.height() / 2, bar.height() / 2, paint);
        paint.setShader(null);
        ring(canvas, square.left + hsv[1] * square.width(), square.top + (1 - hsv[2]) * square.height(), 10 * d);
        ring(canvas, clamp(bar.left + hsv[0] / 360f * bar.width(), bar.left + bar.height() / 2,
                bar.right - bar.height() / 2), bar.centerY(), 12 * d);
    }

    private void ring(Canvas canvas, float x, float y, float radius) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3 * d);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x, y, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = square.contains(x, y) ? 1 : bar.contains(x, y) ? 2 : 0;
                // Đang kéo trên bảng màu thì trang không được cuộn theo.
                if (dragging != 0) getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case MotionEvent.ACTION_UP:
                if (dragging == 0 && y >= 0 && y < cell * 2) {
                    int index = (int) (y / cell) * 8 + Math.min(7, Math.max(0, (int) (x / cell)));
                    Color.colorToHSV(SWATCHES[index], hsv);
                    onPick.accept(SWATCHES[index]);
                    invalidate();
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                break;
            default:
                return true;
        }
        if (dragging == 1) {
            hsv[1] = clamp((x - square.left) / square.width(), 0, 1);
            hsv[2] = 1 - clamp((y - square.top) / square.height(), 0, 1);
        } else if (dragging == 2) {
            hsv[0] = clamp((x - bar.left) / bar.width(), 0, 1) * 359.9f;
        } else {
            return true;
        }
        onPick.accept(color());
        invalidate();
        return true;
    }

    @Override public boolean performClick() {
        return super.performClick();
    }
}
