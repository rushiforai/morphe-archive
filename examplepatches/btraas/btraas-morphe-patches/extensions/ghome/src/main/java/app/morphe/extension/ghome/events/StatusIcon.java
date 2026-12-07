package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * A small round status icon. The event icon shows a check (saved), cross (failed) or dots
 * (waiting); the video icon shows a download arrow, or a play triangle once saved. While active, a ring
 * shows the progress.
 */
final class StatusIcon extends View {
    private static final int GREY = Color.argb(200, 90, 90, 100);
    private static final int GREEN = Color.rgb(46, 160, 90);
    private static final int RED = Color.rgb(205, 60, 60);
    private static final int ACTIVE = Color.argb(220, 60, 60, 80);
    private static final int RING = Color.rgb(140, 190, 255);

    private final boolean video;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();
    private SaveStatus.State state = SaveStatus.State.NONE;
    private int progress = -1;
    private float spin;

    StatusIcon(Context context, boolean video) {
        super(context);
        this.video = video;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
    }

    void set(SaveStatus.State state, int progress) {
        this.state = state;
        this.progress = progress;
        setContentDescription(str((video ? "morphe_ghome_status_video" : "morphe_ghome_status_event"), state.name().toLowerCase(java.util.Locale.ROOT)));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float c = size / 2f;
        float r = c - size * 0.04f;
        fill.setColor(state == SaveStatus.State.DONE ? GREEN
                : state == SaveStatus.State.FAILED ? RED
                : state == SaveStatus.State.ACTIVE ? ACTIVE : GREY);
        canvas.drawCircle(c, c, r, fill);

        float line = size * 0.11f;
        stroke.setStrokeWidth(line);
        stroke.setColor(Color.WHITE);
        fill.setColor(Color.WHITE);
        if (state == SaveStatus.State.EXPIRED) fill.setAlpha(110);

        if (video && state != SaveStatus.State.DONE) {
            // A download arrow, with the progress ring around it while downloading.
            float s = size * 0.2f;
            canvas.drawLine(c, c - s, c, c + s * 0.8f, stroke);
            path.reset();
            path.moveTo(c - s * 0.8f, c);
            path.lineTo(c, c + s * 0.8f);
            path.lineTo(c + s * 0.8f, c);
            canvas.drawPath(path, stroke);
        } else if (video) {
            float s = size * 0.2f;
            path.reset();
            path.moveTo(c - s * 0.7f, c - s);
            path.lineTo(c + s, c);
            path.lineTo(c - s * 0.7f, c + s);
            path.close();
            canvas.drawPath(path, fill);
        } else if (state == SaveStatus.State.DONE) {
            path.reset();
            path.moveTo(c - size * 0.2f, c);
            path.lineTo(c - size * 0.05f, c + size * 0.15f);
            path.lineTo(c + size * 0.22f, c - size * 0.14f);
            canvas.drawPath(path, stroke);
        } else if (state == SaveStatus.State.FAILED) {
            float s = size * 0.16f;
            canvas.drawLine(c - s, c - s, c + s, c + s, stroke);
            canvas.drawLine(c + s, c - s, c - s, c + s, stroke);
        } else {
            float dot = size * 0.06f;
            for (int i = -1; i <= 1; i++) canvas.drawCircle(c + i * size * 0.18f, c, dot, fill);
        }
        fill.setAlpha(255);

        if (state == SaveStatus.State.ACTIVE) {
            stroke.setColor(RING);
            float inset = line / 2f + size * 0.02f;
            oval.set(inset, inset, size - inset, size - inset);
            if (progress >= 0) {
                canvas.drawArc(oval, -90, 360f * progress / 100f, false, stroke);
            } else {
                spin = (spin + 8) % 360;
                canvas.drawArc(oval, spin - 90, 90, false, stroke);
                postInvalidateOnAnimation();
            }
        }
    }
}
