package io.github.sabopura.violatv.appearance;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import io.github.sabopura.violatv.playback.Tools;

/**
 * Clear Stage's line drawings, on Nocturne's 24-unit grid with round ends and corners and no fill. Nocturne draws its
 * lines 1.6 wide; beside Twitch's own heavier icons in the message bar (the emote face) that reads faint, so these are
 * 2 wide, and 2.4 for a tool that is on (danmaku flying, the player muted). Danmaku off is crossed out with a gap cut
 * around the slash, as the player's danmaku button and Android's own "off" icons are. The settings' preview of the
 * appearance draws them too.
 */
public final class StageIcon extends Drawable {
    public static final String MORE = "more";
    static final String PIN = "pin";
    static final String PINNED = "pinned";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gap = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Rect area = new Rect();
    private String icon;
    private boolean active;

    public StageIcon(String icon, int color) {
        this.icon = icon;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
        gap.setStyle(Paint.Style.STROKE);
        gap.setStrokeCap(Paint.Cap.ROUND);
        gap.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    /** Draws [icon] from now on, heavier while [active]; true when that changed what shows. */
    boolean set(String icon, boolean active) {
        if (icon.equals(this.icon) && active == this.active) return false;
        this.icon = icon;
        this.active = active;
        invalidateSelf();
        return true;
    }

    void setColor(int color) {
        if (paint.getColor() == color) return;
        paint.setColor(color);
        invalidateSelf();
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        area.set(bounds);
    }

    @Override
    public void draw(Canvas canvas) {
        float unit = Math.min(area.width(), area.height()) / 24f;
        canvas.save();
        canvas.translate(area.left + (area.width() - 24 * unit) / 2, area.top + (area.height() - 24 * unit) / 2);
        canvas.scale(unit, unit);
        int layer = Tools.DANMAKU.equals(icon) && !active ? canvas.saveLayer(0, 0, 24, 24, null) : -1;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(active ? 2.4f : 2f);
        path.reset();
        trace(icon, active, path);
        canvas.drawPath(path, paint);
        if (PINNED.equals(icon)) {
            paint.setStyle(Paint.Style.FILL);
            path.reset();
            fill(icon, path);
            canvas.drawPath(path, paint);
        }
        if (layer >= 0) {
            gap.setStrokeWidth(4.4f);
            canvas.drawLine(4, 20, 20, 4, gap);
            canvas.drawLine(4, 20, 20, 4, paint);
            canvas.restoreToCount(layer);
        }
        canvas.restore();
    }

    /** The lines of [icon] on the 24-unit grid. */
    static void trace(String icon, boolean active, Path path) {
        switch (icon) {
            case Tools.RELOAD:
                // A circle open at the right, turning clockwise into its top right end, where a corner makes the arrow.
                path.addArc(new RectF(4, 4, 20, 20), 15, 300);
                path.moveTo(13.4f, 6.3f);
                path.lineTo(17.7f, 6.3f);
                path.lineTo(17.7f, 2);
                break;
            case Tools.SLEEP:
                Path moon = new Path();
                moon.addCircle(11.5f, 12.5f, 8.5f, Path.Direction.CW);
                Path bite = new Path();
                bite.addCircle(17f, 7.5f, 6.5f, Path.Direction.CW);
                moon.op(bite, Path.Op.DIFFERENCE);
                path.addPath(moon);
                break;
            case Tools.QUALITY:
                path.addRoundRect(new RectF(3.5f, 6, 20.5f, 18), 2.5f, 2.5f, Path.Direction.CW);
                path.moveTo(7.5f, 9.5f);
                path.lineTo(7.5f, 14.5f);
                path.moveTo(10.5f, 9.5f);
                path.lineTo(10.5f, 14.5f);
                path.moveTo(7.5f, 12);
                path.lineTo(10.5f, 12);
                path.moveTo(13.5f, 9.5f);
                path.lineTo(13.5f, 14.5f);
                path.lineTo(14.8f, 14.5f);
                path.cubicTo(18, 14.5f, 18, 9.5f, 14.8f, 9.5f);
                path.close();
                break;
            case Tools.AUDIO_ONLY:
                path.addArc(new RectF(5, 4.5f, 19, 18.5f), 180, 180);
                path.addRoundRect(new RectF(4, 12.5f, 7.8f, 19.5f), 1.8f, 1.8f, Path.Direction.CW);
                path.addRoundRect(new RectF(16.2f, 12.5f, 20, 19.5f), 1.8f, 1.8f, Path.Direction.CW);
                break;
            case Tools.CAPTIONS:
                path.addRoundRect(new RectF(3.5f, 5.5f, 20.5f, 18.5f), 2.5f, 2.5f, Path.Direction.CW);
                path.moveTo(7, 11.2f);
                path.lineTo(17, 11.2f);
                path.moveTo(7, 14.8f);
                path.lineTo(13.8f, 14.8f);
                path.moveTo(15.8f, 14.8f);
                path.lineTo(17, 14.8f);
                break;
            case Tools.CATCH_UP:
                for (int x : new int[]{4, 11}) {
                    path.moveTo(x, 6);
                    path.lineTo(x + 5, 12);
                    path.lineTo(x, 18);
                }
                path.moveTo(20, 5);
                path.lineTo(20, 19);
                break;
            case Tools.SPEED:
                path.addArc(new RectF(4, 5, 20, 21), 135, 270);
                path.moveTo(12, 13);
                path.lineTo(15.6f, 9.4f);
                break;
            case Tools.DANMAKU:
                // Three lines of comments flying to the left, each with a dot ahead of it (the player's danmaku button).
                line(path, 7.6f, 9.6f, 19.5f);
                line(path, 12, 6.5f, 15);
                line(path, 16.4f, 8.5f, 17.5f);
                break;
            case Tools.MUTE:
                path.moveTo(4, 9.5f);
                path.lineTo(7.5f, 9.5f);
                path.lineTo(12, 5.5f);
                path.lineTo(12, 18.5f);
                path.lineTo(7.5f, 14.5f);
                path.lineTo(4, 14.5f);
                path.close();
                if (active) {
                    path.moveTo(15.5f, 9.5f);
                    path.lineTo(20.5f, 14.5f);
                    path.moveTo(20.5f, 9.5f);
                    path.lineTo(15.5f, 14.5f);
                } else {
                    path.moveTo(15.2f, 9);
                    path.quadTo(17.2f, 12, 15.2f, 15);
                    path.moveTo(17.8f, 6.8f);
                    path.quadTo(21.6f, 12, 17.8f, 17.2f);
                }
                break;
            case Tools.LOCK:
                path.addRoundRect(new RectF(5, 10.5f, 19, 20), 2.5f, 2.5f, Path.Direction.CW);
                path.moveTo(8, 10.5f);
                path.lineTo(8, 8);
                path.cubicTo(8, 3, 16, 3, 16, 8);
                path.lineTo(16, 10.5f);
                break;
            case Tools.CHAPTERS:
                for (float y : new float[] {7, 12, 17}) {
                    path.moveTo(5, y);
                    path.lineTo(5.01f, y);
                    path.moveTo(9, y);
                    path.lineTo(20, y);
                }
                break;
            case MORE:
                // A 2x2 grid of rounded tiles: unmistakable next to Twitch's vertical three dots (QA 1.1.0, Q21-5).
                path.addRoundRect(new RectF(4.5f, 4.5f, 10.5f, 10.5f), 1.5f, 1.5f, Path.Direction.CW);
                path.addRoundRect(new RectF(13.5f, 4.5f, 19.5f, 10.5f), 1.5f, 1.5f, Path.Direction.CW);
                path.addRoundRect(new RectF(4.5f, 13.5f, 10.5f, 19.5f), 1.5f, 1.5f, Path.Direction.CW);
                path.addRoundRect(new RectF(13.5f, 13.5f, 19.5f, 19.5f), 1.5f, 1.5f, Path.Direction.CW);
                break;
            case PIN:
            case PINNED:
                path.moveTo(9, 4);
                path.lineTo(15, 4);
                path.moveTo(10, 4);
                path.lineTo(10, 9.5f);
                path.lineTo(7, 13.5f);
                path.lineTo(17, 13.5f);
                path.lineTo(14, 9.5f);
                path.lineTo(14, 4);
                path.moveTo(12, 13.5f);
                path.lineTo(12, 20);
                break;
            default:
                break;
        }
    }

    /** The filled parts: the head of a pin that is set. */
    static void fill(String icon, Path path) {
        if (PINNED.equals(icon)) {
            path.moveTo(10, 4);
            path.lineTo(10, 9.5f);
            path.lineTo(7, 13.5f);
            path.lineTo(17, 13.5f);
            path.lineTo(14, 9.5f);
            path.lineTo(14, 4);
            path.close();
        }
    }

    private static void line(Path path, float y, float left, float right) {
        path.moveTo(left - 3, y);
        path.lineTo(left - 2.99f, y);
        path.moveTo(left, y);
        path.lineTo(right, y);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
