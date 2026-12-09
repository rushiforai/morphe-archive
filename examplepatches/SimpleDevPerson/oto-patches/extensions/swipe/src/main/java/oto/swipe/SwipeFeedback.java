package oto.swipe;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

final class SwipeFeedback extends Drawable {
    // Oto's add-to-queue icon, create-playlist icon and remove control.
    private static final int QUEUE_ICON = 0x7f080324;
    private static final int PLAYLIST_ICON = 0x7f080209;
    private static final int REMOVE_ICON = 0x7f080232;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Drawable icon;
    private final boolean fromRight;
    private final float density;
    private final int color;
    private boolean ready;
    private int alpha = 255;

    SwipeFeedback(Context context, QueueSwipe.Action action, float density) {
        this.density = density;
        this.fromRight = action == QueueSwipe.Action.QUEUE;
        this.color = action == QueueSwipe.Action.QUEUE ? 0xff2257aa
                : action == QueueSwipe.Action.ADD_TO_PLAYLIST ? 0xff176845 : 0xffb2324a;
        int resource = fromRight ? QUEUE_ICON
                : action == QueueSwipe.Action.ADD_TO_PLAYLIST ? PLAYLIST_ICON : REMOVE_ICON;
        icon = context.getDrawable(resource).mutate();
        icon.setTint(Color.WHITE);
    }

    void setReady(boolean ready) { this.ready = ready; }

    @Override public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        paint.setColor(color);
        paint.setAlpha(ready ? alpha : alpha * 3 / 4);
        canvas.drawRect(bounds, paint);
        int size = Math.round(28 * density);
        int inset = Math.round(8 * density);
        if (bounds.width() < size + 2 * inset || bounds.height() < size) return;
        int left = fromRight ? bounds.right - inset - size : bounds.left + inset;
        int top = bounds.top + (bounds.height() - size) / 2;
        icon.setBounds(left, top, left + size, top + size);
        icon.setAlpha(alpha);
        icon.draw(canvas);
    }

    @Override public void setAlpha(int alpha) { this.alpha = alpha; }

    @Override public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        icon.setColorFilter(filter);
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
