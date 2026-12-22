package twitchster.extension.twitch;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;

/**
 * In landscape Twitch moves the whole player and chat (draggable_container) away from the
 * camera cutout and leaves the strip beside it showing whatever lies behind, which can be gray.
 * This draws black over that strip, on the window's overlay, so Twitch's own views are untouched.
 *
 * The strip is measured from the container and never wider than the system's own insets, so
 * nothing is painted when the player reaches the edge (for example with a "draw under cutout"
 * patch) or while the player is dragged.
 */
final class SideBars extends Drawable {
    private final Activity activity;
    private final View decor;
    private final Paint paint = new Paint();
    private final int[] location = new int[2];
    private int left, right;
    private boolean added;

    SideBars(Activity activity, View decor) {
        this.activity = activity;
        this.decor = decor;
        paint.setColor(Color.BLACK);
    }

    void update() {
        int newLeft = 0, newRight = 0;
        int width = decor.getWidth(), height = decor.getHeight();
        if (Settings.on(Settings.SIDE_BARS) && width > height && height > 0 && isLandscape() && !inPictureInPicture()) {
            int[] limit = insets();
            int id = Tweaks.id(activity, "draggable_container");
            View container = id != 0 ? decor.findViewById(id) : null;
            if (container != null && container.isShown() && container.getWidth() > 0 && !playerFills()) {
                // A mini player in the corner (PurpleTV) is not fullscreen video: no bars.
            } else if (container != null && container.isShown() && container.getWidth() > 0) {
                container.getLocationInWindow(location);
                newLeft = Math.min(location[0] + container.getPaddingLeft(), limit[0]);
                newRight = Math.min(width - location[0] - container.getWidth() + container.getPaddingRight(), limit[1]);
            } else if (container == null && limit[4] == 1 && playerFills()) {
                // Layout not recognised: the cutout's strips of a fullscreen window, but only with a
                // player on screen. A home screen with the status bar hidden (Twitchster's compact
                // landscape home in PurpleTV) is not a fullscreen video and keeps its strip.
                newLeft = limit[2];
                newRight = limit[3];
            }
            newLeft = Math.max(newLeft, 0);
            newRight = Math.max(newRight, 0);
        }
        if (!added) {
            if (newLeft == 0 && newRight == 0) return;
            decor.getOverlay().add(this);
            added = true;
        }
        if (newLeft != left || newRight != right || getBounds().width() != width || getBounds().height() != height) {
            left = newLeft;
            right = newRight;
            setBounds(0, 0, width, height);
            invalidateSelf();
            decor.invalidate();
        }
    }

    private boolean playerFills() {
        View player = Tweaks.player(activity, decor);
        return player != null && player.getHeight() >= decor.getHeight() * 0.7f;
    }

    private boolean isLandscape() {
        return activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private boolean inPictureInPicture() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInPictureInPictureMode();
    }

    /**
     * {widest left strip, widest right strip, cutout left, cutout right, 1 if the status bar is hidden}.
     * The first two take the system bars in as well, as Twitch insets the player by both.
     */
    private int[] insets() {
        int[] result = new int[5];
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null) return result;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Insets all = insets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets cutout = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
            result[0] = all.left;
            result[1] = all.right;
            result[2] = cutout.left;
            result[3] = cutout.right;
            result[4] = insets.isVisible(WindowInsets.Type.statusBars()) ? 0 : 1;
        } else {
            result[0] = insets.getStableInsetLeft();
            result[1] = insets.getStableInsetRight();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout != null) {
                    result[2] = cutout.getSafeInsetLeft();
                    result[3] = cutout.getSafeInsetRight();
                    result[0] = Math.max(result[0], result[2]);
                    result[1] = Math.max(result[1], result[3]);
                }
            }
            result[4] = (decor.getWindowSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0 ? 1 : 0;
        }
        return result;
    }

    @Override
    public void draw(Canvas canvas) {
        int width = getBounds().width(), height = getBounds().height();
        if (left > 0) canvas.drawRect(0, 0, left, height, paint);
        if (right > 0) canvas.drawRect(width - right, 0, width, height, paint);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
