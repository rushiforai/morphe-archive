package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.MotionEvent;
import android.view.View;

/** Hue is the angle (clockwise from 12 o'clock), saturation the distance from the centre. */
final class ColorWheel extends View {
    final float[] hsv = new float[3];
    Runnable onPicked;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    ColorWheel(Context c, int start) {
        super(c);
        Color.colorToHSV(start, hsv);
    }

    int color() {
        return Color.HSVToColor(hsv);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float dp = getResources().getDisplayMetrics().density;
        float x = getWidth() / 2f, y = getHeight() / 2f, r = x;
        SweepGradient sweep = new SweepGradient(x, y, new int[]{Color.RED, Color.YELLOW, Color.GREEN,
                Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED}, null);
        Matrix turn = new Matrix();
        turn.setRotate(-90, x, y);
        sweep.setLocalMatrix(turn);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(sweep);
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(new RadialGradient(x, y, r, Color.WHITE, 0x00ffffff, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(null);
        double a = Math.toRadians(hsv[0]);
        float mx = x + (float) Math.sin(a) * hsv[1] * r, my = y - (float) Math.cos(a) * hsv[1] * r;
        paint.setColor(color());
        canvas.drawCircle(mx, my, 11 * dp, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3 * dp);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(mx, my, 9.5f * dp, paint);
        paint.setStrokeWidth(2 * dp);
        paint.setColor(Color.BLACK);
        canvas.drawCircle(mx, my, 12 * dp, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float x = e.getX() - getWidth() / 2f, y = e.getY() - getHeight() / 2f;
        float r = getWidth() / 2f;
        hsv[0] = (float) (Math.toDegrees(Math.atan2(x, -y)) + 360) % 360;
        hsv[1] = Math.min(1f, (float) Math.hypot(x, y) / r);
        invalidate();
        // Apply on release: a new color reloads the screen.
        if (e.getAction() == MotionEvent.ACTION_UP && onPicked != null) onPicked.run();
        return true;
    }
}
