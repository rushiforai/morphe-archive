package fr.josselinonduty.snapchat.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Draws a Lucide line icon (24x24 viewBox) from the Icons path table. */
public final class IconView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private String spec;
    private final float density;
    private float strokeMultiplier = 1.0f;

    public IconView(Context context, String iconKey, float sizeDp, int color) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        strokeMultiplier = fr.josselinonduty.snapchat.tools.IconPacks.strokeMultiplier();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
        setIcon(iconKey);
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidate();
    }

    public void setPack(String pack) {
        strokeMultiplier = fr.josselinonduty.snapchat.tools.IconPacks.strokeMultiplier(pack);
        invalidate();
    }

    public void setIcon(String key) {
        spec = key == null ? null : Icons.path(key);
        build();
        invalidate();
    }

    private void build() {
        path.reset();
        if (spec == null || spec.isEmpty()) return;
        String[] tok = spec.replaceAll("([MLCQZ])", " $1 ").trim().split("\\s+");
        int i = 0;
        float cx = 0f, cy = 0f, sx = 0f, sy = 0f;
        char cmd = 0;
        while (i < tok.length) {
            String t = tok[i];
            if (t.isEmpty()) { i++; continue; }
            char c = t.charAt(0);
            if (c == 'M' || c == 'L' || c == 'C' || c == 'Q' || c == 'Z') {
                cmd = c;
                i++;
                if (c == 'Z') {
                    path.close();
                    cx = sx; cy = sy;
                    continue;
                }
            }
            if (i >= tok.length) break;
            try {
                if (cmd == 'M') {
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.moveTo(cx, cy); sx = cx; sy = cy; cmd = 'L';
                } else if (cmd == 'L') {
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.lineTo(cx, cy);
                } else if (cmd == 'Q') {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.quadTo(x1, y1, cx, cy);
                } else if (cmd == 'C') {
                    float x1 = Float.parseFloat(tok[i++]), y1 = Float.parseFloat(tok[i++]);
                    float x2 = Float.parseFloat(tok[i++]), y2 = Float.parseFloat(tok[i++]);
                    cx = Float.parseFloat(tok[i++]); cy = Float.parseFloat(tok[i++]);
                    path.cubicTo(x1, y1, x2, y2, cx, cy);
                } else {
                    i++;
                }
            } catch (Throwable t2) {
                break;
            }
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        if (w == 0) w = Math.round(24f * density);
        if (h == 0) h = Math.round(24f * density);
        int s = Math.min(w, h);
        setMeasuredDimension(s, s);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (path.isEmpty()) return;
        float size = Math.min(getWidth(), getHeight());
        if (size <= 0f) return;
        float scale = size / 24f;
        // Stroke width is in 24-unit viewBox coordinates; canvas.scale() applies the size scaling.
        paint.setStrokeWidth(2.0f * strokeMultiplier);
        canvas.save();
        canvas.translate((getWidth() - size) / 2f, (getHeight() - size) / 2f);
        canvas.scale(scale, scale);
        canvas.drawPath(path, paint);
        canvas.restore();
    }
}
