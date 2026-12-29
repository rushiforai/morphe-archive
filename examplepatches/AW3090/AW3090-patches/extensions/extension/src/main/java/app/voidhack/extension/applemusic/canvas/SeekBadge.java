package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/** Mũi tên vòng tròn với số giây đã tua ở giữa. */
final class SeekBadge extends View {
    private final boolean forward;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint number = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tip = new Path();
    private final RectF circle = new RectF();
    private long seconds;

    SeekBadge(Context c, boolean forward) {
        super(c);
        this.forward = forward;
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setColor(0xFFFFFFFF);
        head.setColor(0xFFFFFFFF);
        number.setColor(0xFFFFFFFF);
        number.setTextAlign(Paint.Align.CENTER);
        number.setTypeface(Typeface.DEFAULT_BOLD);
        float d = getResources().getDisplayMetrics().density;
        // Bóng đổ để vẫn thấy rõ trên khung hình sáng.
        for (Paint p : new Paint[] {ring, head, number}) p.setShadowLayer(6 * d, 0, d, 0x99000000);
    }

    void show(long value) {
        seconds = value;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = size * 0.34f, arrow = size * 0.15f;
        ring.setStrokeWidth(size * 0.08f);
        circle.set(cx - r, cy - r, cx + r, cy + r);
        canvas.save();
        if (forward) canvas.scale(-1f, 1f, cx, cy);
        canvas.drawArc(circle, -90f, 300f, false, ring);
        tip.reset();
        tip.moveTo(cx - arrow, cy - r);
        tip.lineTo(cx + arrow * 0.15f, cy - r - arrow * 0.8f);
        tip.lineTo(cx + arrow * 0.15f, cy - r + arrow * 0.8f);
        tip.close();
        canvas.drawPath(tip, head);
        canvas.restore();
        number.setTextSize(size * (seconds < 100 ? 0.27f : 0.21f));
        canvas.drawText(Long.toString(seconds), cx, cy - (number.ascent() + number.descent()) / 2f, number);
    }
}
