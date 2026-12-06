/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public final class RetroLoader extends View {
    private static final int SPOKES = 12;
    private static final long FRAME_MS = 83;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int color = Color.WHITE;
    private int phase;
    private boolean running;

    public RetroLoader(Context context) {
        super(context);
    }

    public void setColor(int color) {
        this.color = color;
        invalidate();
    }

    public void setRunning(boolean running) {
        if (this.running == running) return;
        this.running = running;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!running) return;
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f;
        paint.setColor(color);
        for (int i = 0; i < SPOKES; i++) {
            paint.setAlpha(40 + 215 * ((i + phase) % SPOKES) / (SPOKES - 1));
            canvas.save();
            canvas.rotate(i * 360f / SPOKES, centerX, centerY);
            canvas.drawRoundRect(centerX - radius * .11f, centerY - radius * .82f,
                    centerX + radius * .11f, centerY - radius * .38f,
                    radius * .11f, radius * .11f, paint);
            canvas.restore();
        }
        phase = (phase + 1) % SPOKES;
        postInvalidateDelayed(FRAME_MS);
    }
}
