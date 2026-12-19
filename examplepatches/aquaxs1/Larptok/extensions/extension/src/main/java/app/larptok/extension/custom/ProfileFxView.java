package app.larptok.extension.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;

/**
 * Draws the own profile's animations over a window: the avatar decoration around wherever the
 * avatar is, and the profile effect over the header above it. Lets every touch through. While the
 * avatar isn't on screen it only checks back twice a second.
 */
public final class ProfileFxView extends View {
    private static final long IDLE_CHECK_MS = 500;

    private final AvatarDecor decor = new AvatarDecor();
    private final Particles particles;
    private final int[] where = new int[2];
    private final int[] self = new int[2];
    private final Rect visible = new Rect();
    private String decorStyle = "none";
    private String effectType = "none";
    private Drawable file;
    private boolean shown;

    public ProfileFxView(Context context) {
        super(context);
        particles = new Particles(context.getResources().getDisplayMetrics().density);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setWillNotDraw(false);
        setTranslationZ(9999f); // Under the app effects, over TikTok.
    }

    public void reload() {
        decorStyle = ProfileFx.decor();
        effectType = ProfileFx.effect();
        file = "file".equals(decorStyle) ? ProfileFx.file() : null;
        if (file != null) file.setCallback(this);
        particles.reload(effectType, 2, 100, getWidth(), getHeight());
        invalidate();
    }

    @Override
    protected boolean verifyDrawable(Drawable who) {
        return who == file || super.verifyDrawable(who);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        shown = visibility == VISIBLE;
        particles.pause();
        if (shown) invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        shown = getWindowVisibility() == VISIBLE;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!shown || ("none".equals(decorStyle) && "none".equals(effectType))) return;
        View avatar = ProfileFx.target();
        if (avatar == null || avatar.getWindowToken() != getWindowToken() || !avatar.isShown()
                || !avatar.getGlobalVisibleRect(visible) || visible.height() < avatar.getHeight() * 0.9f) {
            particles.pause();
            postInvalidateDelayed(IDLE_CHECK_MS);
            return;
        }
        avatar.getLocationInWindow(where);
        getLocationInWindow(self);
        float cx = where[0] - self[0] + avatar.getWidth() / 2f;
        float cy = where[1] - self[1] + avatar.getHeight() / 2f;
        float r = Math.min(avatar.getWidth(), avatar.getHeight()) / 2f;
        float t = System.nanoTime() / 1e9f;

        if (!"none".equals(effectType)) {
            // A fixed-size area that ends just below the profile stats and scrolls with the header.
            int area = Math.round(r * 9);
            float bottom = cy + r * 3.2f;
            canvas.save();
            canvas.clipRect(0, 0, getWidth(), bottom);
            canvas.translate(0, bottom - area);
            particles.draw(canvas, getWidth(), area);
            canvas.restore();
        }
        decor.draw(canvas, decorStyle, cx, cy, r, t, file);
        postInvalidateOnAnimation();
    }
}
