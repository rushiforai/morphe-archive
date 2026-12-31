package io.github.jibrilfr.truequeue.extension.swipe;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.jibrilfr.truequeue.extension.app.AppResources;

/**
 * The space that a swiped row leaves. It looks like the "Play next" gesture that the app already has in some playlists:
 * a picture, then a green background once the song is added when the finger is lifted.
 */
final class AddDrawable extends Drawable {

    /** The green of the gesture of the app. */
    private static final int READY_BACKGROUND = 0xFF2BA640;
    private static final int READY_ICON = 0xFFFFFFFF;
    private static final int ICON_SIZE_DP = 24;
    private static final int ICON_MARGIN_DP = 20;

    private final Paint background = new Paint();
    /** The picture of "Add to queue" in the menus of the app. */
    @Nullable
    private final Drawable icon;
    private final int waitingIconColor;
    private final int iconSize;
    private final int iconMargin;
    private boolean isReady;

    AddDrawable(Context context) {
        icon = AppResources.drawable(context, "yt_outline_experimental_queue_last_vd_theme_24");
        // The color of the texts, which depends on the theme of the app.
        waitingIconColor = new TextView(context).getCurrentTextColor() | 0xFF000000;
        iconSize = dp(context, ICON_SIZE_DP);
        iconMargin = dp(context, ICON_MARGIN_DP);
        background.setColor(READY_BACKGROUND);
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    /** @param ready If the song is added when the finger is lifted. */
    void setReady(boolean ready) {
        isReady = ready;
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        canvas.save();
        canvas.clipRect(bounds);
        if (isReady) canvas.drawRect(bounds, background);
        if (icon != null) {
            final int left = bounds.left + iconMargin;
            final int top = bounds.centerY() - iconSize / 2;
            icon.setBounds(left, top, left + iconSize, top + iconSize);
            icon.setTint(isReady ? READY_ICON : waitingIconColor);
            icon.draw(canvas);
        }
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        // Never faded.
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        // Never tinted.
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
