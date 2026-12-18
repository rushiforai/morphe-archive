package app.laftel.extension.shared;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** A small switch: a rounded track with a round thumb, right and accent-colored when on. */
public final class SwitchDrawable extends Drawable {
    private static final int ON_TRACK = 0xFF816BFF;
    private static final int OFF_TRACK = 0x66FFFFFF;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int width;
    private final int height;
    private final float inset;
    private boolean on;
    private int offTrack = OFF_TRACK;

    /** The current state of a switch, read when accessibility services ask. */
    public interface State {
        boolean isOn();
    }

    /** Announces the view as a switch with its state. */
    public static void announceAsSwitch(View view, State state) {
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                try {
                    info.setChecked(state.isOn());
                } catch (Throwable ex) {
                    Utils.logException("Switch state failure", ex);
                }
            }
        });
    }

    public SwitchDrawable(float density) {
        width = Math.round(30 * density);
        height = Math.round(18 * density);
        inset = 2.5f * density;
    }

    /** Track color when off (default: light, for the video). */
    public void setOffColor(int color) {
        if (offTrack == color) return;
        offTrack = color;
        invalidateSelf();
    }

    public void setOn(boolean value) {
        if (on == value) return;
        on = value;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        android.graphics.Rect bounds = getBounds();
        rect.set(bounds);
        float radius = rect.height() / 2f;
        paint.setColor(on ? ON_TRACK : offTrack);
        canvas.drawRoundRect(rect, radius, radius, paint);
        float thumb = radius - inset;
        float cx = on ? rect.right - radius : rect.left + radius;
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(cx, rect.centerY(), thumb, paint);
    }

    @Override
    public int getIntrinsicWidth() {
        return width;
    }

    @Override
    public int getIntrinsicHeight() {
        return height;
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
