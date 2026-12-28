package app.tubestream.extension.stremio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.view.View;

/**
 * Thin arc with a fading tail that circles a faint track. It is driven by the clock, not by an
 * animator, so it keeps turning when the phone has system animations turned off.
 */
final class LoadingRingView extends View {
    private static final long TURN_MS = 900L;

    private final Paint scrim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float stroke;

    LoadingRingView(Context context) {
        super(context);
        stroke = 3.5f * context.getResources().getDisplayMetrics().density;
        scrim.setColor(Color.argb(115, 0, 0, 0));
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(stroke);
        track.setColor(Color.argb(38, 255, 255, 255));
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(stroke);
        head.setColor(Color.WHITE);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        SweepGradient tail = new SweepGradient(w / 2f, h / 2f,
                new int[]{Color.TRANSPARENT, Color.WHITE, Color.TRANSPARENT},
                new float[]{0f, 0.75f, 0.7501f});
        tail.setLocalMatrix(new Matrix());
        arc.setShader(tail);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float outer = Math.min(cx, cy);
        float r = outer * 0.66f;
        canvas.drawCircle(cx, cy, outer, scrim);
        canvas.drawCircle(cx, cy, r, track);
        canvas.save();
        canvas.rotate((SystemClock.uptimeMillis() % TURN_MS) * 360f / TURN_MS, cx, cy);
        canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 0f, 270f, false, arc);
        // Bright rounded tip at the leading end (270 degrees) makes the direction clear
        canvas.drawCircle(cx, cy - r, stroke / 2f, head);
        canvas.restore();
        if (isShown()) postInvalidateOnAnimation();
    }
}
